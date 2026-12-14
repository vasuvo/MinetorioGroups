package io.vasuvo.minetoriogroups;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class GroupResolverTest {

    private static Map<String, List<String>> config(Object... namesAndEntries) {
        Map<String, List<String>> config = new LinkedHashMap<>();
        for (int i = 0; i < namesAndEntries.length; i += 2) {
            @SuppressWarnings("unchecked")
            List<String> entries = (List<String>) namesAndEntries[i + 1];
            config.put((String) namesAndEntries[i], entries);
        }
        return config;
    }

    @Test
    void exactBeatsPatternAndLongerPatternBeatsShorter() {
        var result = GroupResolver.resolve(
            config("Terracotta", List.of("*_TERRACOTTA"), "Glazed", List.of("*_GLAZED_TERRACOTTA"),
                "Special", List.of("RED_TERRACOTTA")),
            List.of(), List.of("BLUE_TERRACOTTA", "RED_TERRACOTTA", "RED_GLAZED_TERRACOTTA"));
        assertEquals(Map.of("Terracotta", List.of("BLUE_TERRACOTTA"), "Glazed", List.of("RED_GLAZED_TERRACOTTA"),
            "Special", List.of("RED_TERRACOTTA")), result.groups());
        assertEquals(List.of(), result.conflicts());
    }

    @Test
    void tieGoesToFirstGroupAndIsReported() {
        var result = GroupResolver.resolve(config("A", List.of("STONE"), "B", List.of("STONE", "DIRT")),
            List.of(), List.of("STONE", "DIRT"));
        assertEquals(Map.of("A", List.of("STONE"), "B", List.of("DIRT")), result.groups());
        assertEquals(List.of("STONE (A / B)"), result.conflicts());
    }

    @Test
    void reportsLeftoversTyposAndSkipsNotGrouped() {
        var result = GroupResolver.resolve(config("Eggs", List.of("*EGG", "EGGG")),
            List.of("*_SPAWN_EGG"), List.of("EGG", "COW_SPAWN_EGG", "DIRT"));
        assertEquals(Map.of("Eggs", List.of("EGG")), result.groups());
        assertEquals(List.of("DIRT"), result.ungrouped());
        assertEquals(List.of("EGGG"), result.unmatched());
    }
}
