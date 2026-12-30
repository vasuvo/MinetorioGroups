package io.vasuvo.minetoriogroups;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

/** ValhallaMMO's own items, read by reflection from its item and recipe registries. */
final class ValhallaItems {

    static final String PREFIX = "vm:";
    private static final String ROOT = "me.athlaeos.valhallammo.";
    /** Loot versions of an item, whose stats grow with the player: the same thing for a group. */
    private static final Pattern LOOT_VERSION = Pattern.compile("_scaling(_with_skill)?$");
    /** Other recipes for the same bait. */
    private static final Pattern BAIT_VERSION = Pattern.compile("(_bound)?(_\\d+)?$");
    /** The same dish from another kind of oven. */
    private static final Pattern OVEN = Pattern.compile("_(smoker|furnace|campfire)$");

    interface Source {
        ItemStack get() throws ReflectiveOperationException;
    }

    private ValhallaItems() {}

    static String id(String valhallaId) {
        return PREFIX + LOOT_VERSION.matcher(valhallaId).replaceFirst("");
    }

    /**
     * Every item by id, such as {@code vm:iron_dagger}: ValhallaMMO's custom items and, for things that only
     * exist as a recipe, what a crafting recipe called {@code craft_...} makes. ATDisc's fishing recipes too:
     * {@code vm:bait_...}, {@code vm:fillet_...} and {@code vm:dish_...}. Items are made only when asked for.
     */
    static Map<String, List<Source>> list(Plugin valhalla) throws ReflectiveOperationException {
        ClassLoader loader = valhalla.getClass().getClassLoader();
        Map<String, List<Source>> items = new LinkedHashMap<>();

        Class<?> registry = Class.forName(ROOT + "item.CustomItemRegistry", true, loader);
        var processed = registry.getMethod("getProcessedItem", String.class);
        for (Object key : ((Map<?, ?>) registry.getMethod("getItems").invoke(null)).keySet()) {
            items.computeIfAbsent(id((String) key), id -> new ArrayList<>())
                .add(() -> (ItemStack) processed.invoke(null, key));
        }

        Class<?> recipes = Class.forName(ROOT + "crafting.CustomRecipeRegistry", true, loader);
        for (Map.Entry<?, ?> recipe : ((Map<?, ?>) recipes.getMethod("getGridRecipes").invoke(null)).entrySet()) {
            String id = gridId((String) recipe.getKey());
            if (id != null) {
                items.computeIfAbsent(id, key -> List.of(() -> crafted(loader, recipe.getValue())));
            }
        }
        for (Map.Entry<?, ?> recipe : ((Map<?, ?>) recipes.getMethod("getCookingRecipes").invoke(null)).entrySet()) {
            String id = cookingId((String) recipe.getKey());
            if (id != null) {
                items.computeIfAbsent(id, key -> List.of(() -> crafted(loader, recipe.getValue())));
            }
        }
        return items;
    }

    /** The item a crafting recipe makes, or null if the recipe isn't one that items are named after. */
    static String gridId(String recipe) {
        if (recipe.startsWith("craft_")) {
            return id(recipe.substring("craft_".length()));
        }
        if (recipe.startsWith("bait_")) {
            return PREFIX + BAIT_VERSION.matcher(recipe).replaceFirst("");
        }
        return recipe.startsWith("fillet_") ? PREFIX + recipe : null;
    }

    static String cookingId(String recipe) {
        return recipe.startsWith("dish_") ? PREFIX + OVEN.matcher(recipe).replaceFirst("") : null;
    }

    private static ItemStack crafted(ClassLoader loader, Object recipe) throws ReflectiveOperationException {
        Class<?> builderClass = Class.forName(ROOT + "item.ItemBuilder", true, loader);
        Class<?> contextClass = Class.forName(ROOT + "crafting.dynamicitemmodifiers.ModifierContext", true, loader);
        Object result = recipe.getClass().getMethod("getResult").invoke(recipe);
        Object builder = builderClass.getConstructor(ItemStack.class).newInstance(((ItemStack) result).clone());
        Object contextBuilder = contextClass.getMethod("builder", builderClass).invoke(null, builder);
        Object context = contextBuilder.getClass().getMethod("get").invoke(contextBuilder);
        Class<?> modifierClass = Class.forName(ROOT + "crafting.dynamicitemmodifiers.DynamicItemModifier", true, loader);
        List<Object> modifiers = new ArrayList<>();
        for (Object modifier : (List<?>) recipe.getClass().getMethod("getModifiers").invoke(recipe)) {
            // One that needs a player, such as quality by skill, would stop the item half finished.
            if (!(boolean) modifierClass.getMethod("requiresPlayer").invoke(modifier)) {
                modifiers.add(modifier);
            }
        }
        modifierClass.getMethod("modify", contextClass, List.class).invoke(null, context, modifiers);
        return (ItemStack) builderClass.getMethod("get").invoke(builder);
    }
}
