package io.vasuvo.minetoriogroups;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;
import java.util.stream.Stream;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

public final class MinetorioGroupsPlugin extends JavaPlugin {

    private static final String FILE = "groups.yml";
    static final String GROUPS = "groups";
    /** Groups that may share items with the others, but not with each other. */
    static final String OVERLAPPING = "overlapping-groups";
    private static final String MINETORIO_PREFIX = "mt:";
    private static final int MAX_WAIT_TICKS = 200;
    /** By then ValhallaMMO has told EvenMoreFish what fish are used for, which is part of a fish's lore. */
    private static final int FISH_REFRESH_TICKS = 200;

    private BukkitTask waiting;
    private int waited;
    /** Groups with fish in them: full group name to the ids of its items. */
    private final Map<String, List<String>> fishGroups = new LinkedHashMap<>();

    @Override
    public void onEnable() {
        MinetorioHook hook;
        try {
            Plugin minetorio = getServer().getPluginManager().getPlugin("Minetorio");
            hook = new MinetorioHook(minetorio.getClass().getClassLoader());
        } catch (ReflectiveOperationException | RuntimeException e) {
            fail("this Minetorio version isn't compatible", e);
            return;
        }
        // Minetorio fills its groups in a task 2 ticks after it enables. Ours is queued later for the same
        // tick, so it runs straight after, before any mover works with a group that doesn't exist yet.
        waiting = getServer().getScheduler().runTaskTimer(this, () -> {
            if (!hook.ready()) {
                if (++waited > MAX_WAIT_TICKS) {
                    waiting.cancel();
                    fail("Minetorio never set up its own groups", null);
                }
                return;
            }
            waiting.cancel();
            try {
                register(hook);
                keepFishUpToDate(hook);
            } catch (ReflectiveOperationException | RuntimeException e) {
                fail("registering them failed", e);
            }
        }, 2L, 1L);
    }

    private void register(MinetorioHook hook) throws ReflectiveOperationException {
        Map<String, List<ItemStack>> items = new LinkedHashMap<>();
        for (Material material : Material.values()) {
            if (!material.isLegacy() && material.isItem() && !material.isAir()) {
                items.put(material.name(), List.of(new ItemStack(material)));
            }
        }
        for (ItemStack stack : hook.minetorioItems()) {
            ItemStack one = stack.asOne();
            // Some Minetorio items come in several kinds under one name; they belong together.
            items.computeIfAbsent(MINETORIO_PREFIX + plainName(one), id -> new ArrayList<>()).add(one);
        }

        fish().forEach((id, stack) -> items.put(id, List.of(stack)));
        Map<String, List<ValhallaItems.Source>> valhalla = valhallaItems();
        List<String> ids = new ArrayList<>(items.keySet());
        ids.addAll(valhalla.keySet());

        YamlConfiguration config = loadConfig();
        String prefix = config.getString("name-prefix", "");
        YamlConfiguration builtIn = builtInConfig();
        Map<String, List<String>> wanted = withBuiltInGroups(readGroups(config, GROUPS), readGroups(builtIn, GROUPS));
        Map<String, List<String>> overlapping = withBuiltInGroups(
            readGroups(config, OVERLAPPING), readGroups(builtIn, OVERLAPPING));
        overlapping.keySet().removeAll(wanted.keySet());
        GroupResolver.Result result = GroupResolver.resolve(wanted, config.getStringList("not-grouped"), ids);
        GroupResolver.Result second = GroupResolver.resolve(overlapping, List.of(), ids);

        Map<String, List<String>> members = new LinkedHashMap<>();
        wanted.keySet().forEach(name -> members.put(name, result.groups().getOrDefault(name, List.of())));
        overlapping.keySet().forEach(name -> members.put(name, second.groups().getOrDefault(name, List.of())));
        Map<String, List<ItemStack>> groups = new LinkedHashMap<>();
        members.forEach((name, own) -> {
            List<ItemStack> stacks = new ArrayList<>();
            List<ItemStack> recolored = new ArrayList<>(); // Last, because a group's icon shows its first ten items.
            for (String id : own) {
                if (id.startsWith(ValhallaItems.PREFIX)) {
                    stacks.addAll(make(id, valhalla.get(id)));
                    continue;
                }
                stacks.addAll(items.get(id));
                if (id.startsWith(MINETORIO_PREFIX)) {
                    String kind = id.substring(MINETORIO_PREFIX.length());
                    items.get(id).forEach(stack -> recolored.addAll(ItemVariants.ofMinetorio(kind, stack)));
                }
                if (!id.startsWith(MINETORIO_PREFIX) && !id.startsWith(FishItems.PREFIX)) {
                    stacks.addAll(ItemVariants.of(Material.valueOf(id)));
                }
            }
            stacks.addAll(recolored);
            groups.put(prefix + name, stacks.isEmpty() ? List.of(nothing()) : stacks);
            if (own.stream().anyMatch(id -> id.startsWith(FishItems.PREFIX))) {
                fishGroups.put(prefix + name, own);
            }
        });
        hook.addGroups(groups);

        getLogger().info("Added " + groups.size() + " group filters covering "
            + members.values().stream().flatMap(List::stream).distinct().count() + " items.");
        warn("Items in no group (add them to groups.yml)", // ValhallaMMO has hundreds, and few need a group.
            result.ungrouped().stream().filter(id -> !id.startsWith(ValhallaItems.PREFIX)).toList());
        warn("Items claimed equally by two groups (the first one got them)",
            Stream.concat(result.conflicts().stream(), second.conflicts().stream()).toList());
        List<String> unmatched = Stream.concat(result.unmatched().stream(), second.unmatched().stream()).toList();
        if (!unmatched.isEmpty()) {
            // Normal for Minetorio items whose feature is off or needs another plugin.
            getLogger().info("Entries in groups.yml that matched nothing: " + String.join(", ", unmatched));
        }
    }

    /** The fish, or none if there is no EvenMoreFish, or one without ATDisc's additions. */
    private Map<String, ItemStack> fish() {
        Plugin evenMoreFish = getServer().getPluginManager().getPlugin("EvenMoreFish");
        if (evenMoreFish == null || !evenMoreFish.isEnabled()) {
            return Map.of();
        }
        try {
            return FishItems.load(evenMoreFish);
        } catch (ReflectiveOperationException | RuntimeException e) {
            getLogger().log(Level.WARNING, "Can't read EvenMoreFish's fish, so no group catches them", e);
            return Map.of();
        }
    }

    /** ValhallaMMO's items, or none without it. */
    private Map<String, List<ValhallaItems.Source>> valhallaItems() {
        Plugin valhalla = getServer().getPluginManager().getPlugin("ValhallaMMO");
        if (valhalla == null || !valhalla.isEnabled()) {
            return Map.of();
        }
        try {
            return ValhallaItems.list(valhalla);
        } catch (ReflectiveOperationException | RuntimeException e) {
            getLogger().log(Level.WARNING, "Can't read ValhallaMMO's items, so no group catches them", e);
            return Map.of();
        }
    }

    private List<ItemStack> make(String id, List<ValhallaItems.Source> sources) {
        List<ItemStack> stacks = new ArrayList<>();
        for (ValhallaItems.Source source : sources) {
            try {
                ItemStack stack = source.get();
                if (stack != null && !stack.isEmpty()) {
                    stacks.add(stack.asOne());
                }
            } catch (ReflectiveOperationException | RuntimeException e) {
                getLogger().log(Level.WARNING, "ValhallaMMO can't make " + id + ", so its group doesn't catch it", e);
            }
        }
        return stacks;
    }

    /** Reads the fish again a while after startup and after every EvenMoreFish reload. */
    private void keepFishUpToDate(MinetorioHook hook) {
        if (fishGroups.isEmpty()) {
            return;
        }
        getServer().getScheduler().runTaskLater(this, () -> refreshFish(hook), FISH_REFRESH_TICKS);
        try {
            getServer().getPluginManager().registerEvent(
                FishItems.reloadEvent(getServer().getPluginManager().getPlugin("EvenMoreFish")),
                new Listener() {}, EventPriority.MONITOR,
                (listener, event) -> getServer().getScheduler().runTask(this, () -> refreshFish(hook)), this);
        } catch (ClassNotFoundException e) {
            getLogger().warning("After an EvenMoreFish reload, the fish groups need a restart to catch changed fish.");
        }
    }

    private void refreshFish(MinetorioHook hook) {
        Map<String, ItemStack> fish = fish();
        Map<String, List<ItemStack>> groups = new LinkedHashMap<>();
        fishGroups.forEach((name, ids) -> {
            List<ItemStack> stacks = new ArrayList<>();
            ids.stream().map(fish::get).filter(Objects::nonNull).forEach(stacks::add);
            if (!stacks.isEmpty()) { // Otherwise the fish couldn't be read: the old items are better than none.
                groups.put(name, stacks);
            }
        });
        try {
            hook.replaceGroups(groups);
        } catch (ReflectiveOperationException | RuntimeException e) {
            getLogger().log(Level.WARNING, "Can't update the fish groups; fish may not match them", e);
        }
    }

    /** Matches no real item. A group must hold something: movers let everything through on an empty one. */
    private static ItemStack nothing() {
        ItemStack stack = new ItemStack(Material.BARRIER);
        stack.editMeta(meta -> meta.itemName(Component.text("Nothing in this group")));
        return stack;
    }

    /**
     * Adds the built-in groups the server's file doesn't have, so new ones arrive with a plugin update. They
     * come last: on a tie, the file's own group gets the item.
     */
    static Map<String, List<String>> withBuiltInGroups(Map<String, List<String>> own, Map<String, List<String>> builtIn) {
        Map<String, List<String>> all = new LinkedHashMap<>(own);
        builtIn.forEach(all::putIfAbsent);
        return all;
    }

    static Map<String, List<String>> readGroups(ConfigurationSection config, String key) {
        Map<String, List<String>> groups = new LinkedHashMap<>();
        ConfigurationSection section = config.getConfigurationSection(key);
        if (section != null) {
            section.getKeys(false).forEach(name -> groups.put(name, section.getStringList(name)));
        }
        return groups;
    }

    /** A broken file falls back to the built-in groups: movers let everything through if their group is gone. */
    private YamlConfiguration loadConfig() {
        File file = new File(getDataFolder(), FILE);
        if (!file.exists()) {
            saveResource(FILE, false);
        }
        YamlConfiguration config = new YamlConfiguration();
        try {
            config.load(file);
            return config;
        } catch (IOException | InvalidConfigurationException e) {
            getLogger().severe("Can't read " + FILE + ", using the built-in groups instead: " + e.getMessage());
            return builtInConfig();
        }
    }

    private YamlConfiguration builtInConfig() {
        return YamlConfiguration.loadConfiguration(new InputStreamReader(getResource(FILE), StandardCharsets.UTF_8));
    }

    private static String plainName(ItemStack stack) {
        // Minetorio names carry legacy colour codes, which end up as plain text in some components.
        String name = PlainTextComponentSerializer.plainText().serialize(stack.effectiveName());
        return name.replaceAll("\u00a7.", "").strip();
    }

    private void warn(String what, List<String> entries) {
        if (!entries.isEmpty()) {
            getLogger().warning(what + ": " + String.join(", ", entries));
        }
    }

    private void fail(String why, Throwable cause) {
        getLogger().log(Level.SEVERE, "Group filters were NOT added: " + why
            + ". Movers that rely only on these groups will let every item through!", cause);
    }
}
