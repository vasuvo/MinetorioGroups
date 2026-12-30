package io.vasuvo.minetoriogroups;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.bukkit.inventory.ItemStack;

/**
 * All access to Minetorio's internals. It has no API for group filters and its jar is paid, so it
 * can't be a build dependency; everything goes through reflection.
 */
final class MinetorioHook {

    private static final String ROOT = "com.MT.xxxtrigger50xxx.";

    private final Map<String, List<ItemStack>> filterGroups;
    private final List<ItemStack> pickerItems;
    private final Method addGroupFilters;
    private final Method getMovers;
    private final Field cachedFilters;
    private final Method getAllItems;

    @SuppressWarnings("unchecked")
    MinetorioHook(ClassLoader loader) throws ReflectiveOperationException {
        Class<?> mover = Class.forName(ROOT + "Devices.Mover", true, loader);
        filterGroups = (Map<String, List<ItemStack>>) mover.getField("filterGroups").get(null);
        Field picker = mover.getDeclaredField("vanillaItems");
        picker.setAccessible(true);
        pickerItems = (List<ItemStack>) picker.get(null);
        addGroupFilters = mover.getMethod("addGroupFilters", String.class, String.class, ArrayList.class);
        getMovers = mover.getMethod("getMovers");
        cachedFilters = mover.getField("cachedFilters");
        getAllItems = Class.forName(ROOT + "Guide.ItemMenu", true, loader).getMethod("getAllItems");
    }

    /** True once Minetorio has filled in its own groups, which it does in one go shortly after enabling. */
    boolean ready() {
        return !filterGroups.isEmpty();
    }

    @SuppressWarnings("unchecked")
    List<ItemStack> minetorioItems() throws ReflectiveOperationException {
        return (List<ItemStack>) getAllItems.invoke(null);
    }

    /** Registers the groups and puts their icons right after Minetorio's own groups in the filter picker. */
    void addGroups(Map<String, List<ItemStack>> groups) throws ReflectiveOperationException {
        int ownGroups = filterGroups.size();
        for (String name : groups.keySet()) {
            if (filterGroups.containsKey(name)) {
                throw new IllegalStateException("Minetorio already has a group called " + name);
            }
        }
        int tail = pickerItems.size();
        for (Map.Entry<String, List<ItemStack>> group : groups.entrySet()) {
            addGroupFilters.invoke(null, null, group.getKey(), new ArrayList<>(group.getValue()));
        }
        List<ItemStack> added = pickerItems.subList(tail, pickerItems.size());
        List<ItemStack> icons = new ArrayList<>(added);
        added.clear();
        pickerItems.addAll(Math.min(ownGroups, pickerItems.size()), icons);
        rebuildMoverFilters();
    }

    /** Swaps the items of groups added before. Their icons in the filter picker keep the first item list. */
    void replaceGroups(Map<String, List<ItemStack>> groups) throws ReflectiveOperationException {
        groups.forEach((name, items) -> filterGroups.put(name, new ArrayList<>(items)));
        rebuildMoverFilters();
    }

    private void rebuildMoverFilters() throws ReflectiveOperationException {
        // A mover that already built its filter list before now would treat our groups as "no filter".
        // Null makes it rebuild the list. Minetorio's own clearCache() leaves this field alone.
        for (Object mover : (List<?>) getMovers.invoke(null)) {
            cachedFilters.set(mover, null);
        }
    }
}
