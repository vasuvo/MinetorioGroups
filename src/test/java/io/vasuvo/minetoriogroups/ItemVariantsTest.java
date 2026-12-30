package io.vasuvo.minetoriogroups;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.bukkit.Material;
import org.junit.jupiter.api.Test;

class ItemVariantsTest {

    @Test
    void beltsLiftsAndPipesFollowTheirMaterial() {
        Set<String> belts = kinds("Express Transport Belt");
        assertEquals(16, belts.stream().filter(name -> !name.contains("MOSS")).count());
        assertEquals(kinds("Transport Belt"), belts);
        Set<String> lifts = kinds("Fast Transport Lift");
        assertTrue(lifts.containsAll(Set.of("OAK_FENCE", "WARPED_FENCE", "NETHER_BRICK_FENCE")));
        assertEquals(Set.of("ANDESITE_WALL", "GRANITE_WALL", "DIORITE_WALL"), kinds("Liquid Pipe"));
        assertEquals(Set.of("POLISHED_ANDESITE", "POLISHED_GRANITE", "POLISHED_DIORITE"), kinds("Liquid Junction"));
        assertEquals(Set.of(), kinds("Splitter"));
    }

    private static Set<String> kinds(String name) {
        return Arrays.stream(Material.values()).filter(type -> !type.isLegacy()).map(Material::name)
            .filter(material -> ItemVariants.isSameKind(name, material)).collect(Collectors.toSet());
    }
}
