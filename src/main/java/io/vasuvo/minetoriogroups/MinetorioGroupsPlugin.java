package io.vasuvo.minetoriogroups;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

public final class MinetorioGroupsPlugin extends JavaPlugin {

    private static final String FILE = "groups.yml";
    private static final String MINETORIO_PREFIX = "mt:";
    private static final int MAX_WAIT_TICKS = 200;

    private BukkitTask waiting;
    private int waited;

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

        YamlConfiguration config = loadConfig();
        String prefix = config.getString("name-prefix", "");
        GroupResolver.Result result = GroupResolver.resolve(
            readGroups(config), config.getStringList("not-grouped"), items.keySet());

        Map<String, List<ItemStack>> groups = new LinkedHashMap<>();
        result.groups().forEach((name, ids) -> {
            List<ItemStack> stacks = new ArrayList<>();
            ids.forEach(id -> stacks.addAll(items.get(id)));
            ids.stream().filter(id -> !id.startsWith(MINETORIO_PREFIX))
                .forEach(id -> stacks.addAll(ItemVariants.of(Material.valueOf(id))));
            groups.put(prefix + name, stacks);
        });
        hook.addGroups(groups);

        getLogger().info("Added " + groups.size() + " group filters covering "
            + result.groups().values().stream().mapToInt(List::size).sum() + " items.");
        warn("Items in no group (add them to groups.yml)", result.ungrouped());
        warn("Items claimed equally by two groups (the first one got them)", result.conflicts());
        if (!result.unmatched().isEmpty()) {
            // Normal for Minetorio items whose feature is off or needs another plugin.
            getLogger().info("Entries in groups.yml that matched nothing: " + String.join(", ", result.unmatched()));
        }
    }

    static Map<String, List<String>> readGroups(ConfigurationSection config) {
        Map<String, List<String>> groups = new LinkedHashMap<>();
        ConfigurationSection section = config.getConfigurationSection("groups");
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
            return YamlConfiguration.loadConfiguration(
                new InputStreamReader(getResource(FILE), StandardCharsets.UTF_8));
        }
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
        getLogger().log(java.util.logging.Level.SEVERE, "Group filters were NOT added: " + why
            + ". Movers that rely only on these groups will let every item through!", cause);
    }
}
