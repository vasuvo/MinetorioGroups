package io.vasuvo.minetoriogroups;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

/**
 * The fish of ATDisc's EvenMoreFish fork, read through its {@code AtdiscFishing} API by reflection, so this
 * plugin builds and runs without it. With the fork's stackable fish, all fish of a kind are the same item.
 */
final class FishItems {

    static final String PREFIX = "fish:";
    private static final String API = "com.oheers.fish.api.";

    private FishItems() {}

    /** Every fish by id: {@code fish:<zone>/<rarity>/<name>}, such as {@code fish:lakes/common/Yellow Perch}. */
    static Map<String, ItemStack> load(Plugin evenMoreFish) throws ReflectiveOperationException {
        Class<?> api = Class.forName(API + "atdisc.AtdiscFishing", true, evenMoreFish.getClass().getClassLoader());
        Object fishing = api.getMethod("get").invoke(null);
        if (fishing == null) {
            throw new IllegalStateException("EvenMoreFish hasn't started its ATDisc part");
        }
        Map<String, ItemStack> items = new LinkedHashMap<>();
        for (Object info : (List<?>) api.getMethod("getAllFish").invoke(fishing)) {
            Object key = get(info, "key");
            Method create = api.getMethod("createFishItem", key.getClass(), Player.class);
            if (create.invoke(fishing, key, null) instanceof ItemStack item) {
                items.put(id((String) get(info, "zone"), (String) get(key, "rarity"), (String) get(key, "fish")), item.asOne());
            }
        }
        return items;
    }

    static String id(String zone, String rarity, String name) {
        return PREFIX + (zone == null ? "none" : zone) + "/" + rarity.toLowerCase(Locale.ROOT) + "/" + name;
    }

    /** Called after EvenMoreFish reloads, which can change what a fish looks like. */
    static Class<? extends Event> reloadEvent(Plugin evenMoreFish) throws ClassNotFoundException {
        return Class.forName(API + "events.EMFPluginReloadEvent", true, evenMoreFish.getClass().getClassLoader())
            .asSubclass(Event.class);
    }

    private static Object get(Object record, String component) throws NoSuchMethodException, IllegalAccessException,
                                                                      InvocationTargetException {
        return record.getClass().getMethod(component).invoke(record);
    }
}
