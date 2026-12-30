package io.vasuvo.minetoriogroups;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import org.bukkit.Material;
import org.bukkit.Registry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.MusicInstrumentMeta;
import org.bukkit.inventory.meta.OminousBottleMeta;
import org.bukkit.inventory.meta.PotionMeta;

/**
 * Minetorio filters compare whole items, so a plain {@code POTION} filter matches no real potion.
 * This lists the normal survival variants of such items so their group catches them.
 */
final class ItemVariants {

    private static final Set<String> STONES = Set.of("ANDESITE", "GRANITE", "DIORITE");

    private ItemVariants() {}

    static List<ItemStack> of(Material material) {
        List<ItemStack> out = new ArrayList<>();
        switch (material) {
            case POTION, SPLASH_POTION, LINGERING_POTION, TIPPED_ARROW ->
                Registry.POTION.forEach(type ->
                    add(out, material, PotionMeta.class, meta -> meta.setBasePotionType(type)));
            case ENCHANTED_BOOK -> {
                Registry<Enchantment> all = RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT);
                for (Enchantment enchantment : all) {
                    for (int i = enchantment.getStartLevel(); i <= enchantment.getMaxLevel(); i++) {
                        int level = i;
                        add(out, material, EnchantmentStorageMeta.class,
                            meta -> meta.addStoredEnchant(enchantment, level, true));
                    }
                }
            }
            case GOAT_HORN ->
                RegistryAccess.registryAccess().getRegistry(RegistryKey.INSTRUMENT).forEach(instrument ->
                    add(out, material, MusicInstrumentMeta.class, meta -> meta.setInstrument(instrument)));
            case OMINOUS_BOTTLE -> {
                for (int i = 0; i <= 4; i++) {
                    int amplifier = i;
                    add(out, material, OminousBottleMeta.class, meta -> meta.setAmplifier(amplifier));
                }
            }
            case FIREWORK_ROCKET -> {
                for (int i = 1; i <= 3; i++) {
                    int power = i;
                    add(out, material, FireworkMeta.class, meta -> meta.setPower(power));
                }
            }
            default -> { }
        }
        return out;
    }

    /**
     * Minetorio's belts take the color of the carpet they're crafted from, lifts the kind of fence, and pipes and
     * junctions the kind of stone. They keep it when they're broken. Its item list only has one of each.
     */
    static List<ItemStack> ofMinetorio(String name, ItemStack stack) {
        return Arrays.stream(Material.values())
            .filter(type -> !type.isLegacy() && type != stack.getType() && isSameKind(name, type.name()))
            .map(type -> {
                ItemStack variant = stack.clone();
                variant.setType(type); // As Minetorio does it, so the rest of the item stays the same.
                return variant;
            })
            .toList();
    }

    static boolean isSameKind(String name, String material) {
        if (name.endsWith("Transport Belt")) {
            return material.endsWith("_CARPET");
        }
        if (name.endsWith("Transport Lift")) {
            return material.endsWith("_FENCE");
        }
        return switch (name) {
            case "Liquid Pipe" -> STONES.contains(material.replace("_WALL", "")) && material.endsWith("_WALL");
            case "Liquid Junction" -> STONES.contains(material.replace("POLISHED_", "")) && material.startsWith("POLISHED_");
            default -> false;
        };
    }

    private static <M extends ItemMeta> void add(List<ItemStack> out, Material material, Class<M> type,
                                                 Consumer<? super M> edit) {
        ItemStack stack = new ItemStack(material);
        // Some plain items already are one of the variants, such as a flight 1 rocket.
        if (stack.editMeta(type, edit) && !stack.isSimilar(new ItemStack(material))) {
            out.add(stack);
        }
    }
}
