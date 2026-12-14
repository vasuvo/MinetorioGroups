package io.vasuvo.minetoriogroups;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.papermc.paper.registry.keys.ItemTypeKeys;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

/** Checks the shipped groups.yml against every item in the game and in Minetorio. */
class BundledGroupsTest {

    /** Minetorio items that only exist with WorldGuard or an economy plugin, so the test dump lacks them. */
    private static final Set<String> OPTIONAL =
        Set.of("mt:Region Pylon", "mt:Importer", "mt:Exporter", "mt:Fee Button");

    private final YamlConfiguration config = YamlConfiguration.loadConfiguration(new InputStreamReader(
        Objects.requireNonNull(getClass().getResourceAsStream("/groups.yml")), StandardCharsets.UTF_8));

    private static List<String> allItems() throws IOException {
        List<String> ids = new ArrayList<>();
        for (Field field : ItemTypeKeys.class.getFields()) {
            if (!field.getName().equals("AIR")) {
                ids.add(field.getName());
            }
        }
        // Dumped from Minetorio 1.0.5 with every optional feature switched on.
        ids.addAll(Files.readAllLines(Path.of("src/test/resources/minetorio-items.txt")));
        return ids;
    }

    private GroupResolver.Result resolve() throws IOException {
        return GroupResolver.resolve(
            MinetorioGroupsPlugin.readGroups(config), config.getStringList("not-grouped"), allItems());
    }

    @Test
    void everyItemIsInOneGroupOrLeftOutOnPurpose() throws IOException {
        GroupResolver.Result result = resolve();
        assertEquals(List.of(), result.ungrouped());
        assertEquals(List.of(), result.conflicts());
        assertEquals(List.of(), result.unmatched().stream().filter(entry -> !OPTIONAL.contains(entry)).toList());

        List<String> grouped = result.groups().values().stream().flatMap(List::stream).toList();
        assertEquals(grouped.size(), new LinkedHashSet<>(grouped).size());
    }

    /** Smaller groups save nothing over adding the items to a filter directly. */
    @Test
    void groupsHaveAtLeastThreeItems() throws IOException {
        List<String> small = resolve().groups().entrySet().stream()
            .filter(group -> group.getValue().size() < 3).map(java.util.Map.Entry::getKey).toList();
        // One item type, but over a hundred variants that can't be picked as "any enchanted book".
        assertEquals(List.of("Enchanted Books"), small);
    }

    @Test
    void documentListsEveryGroupWithItsSize() throws IOException {
        Matcher rows = Pattern.compile("^\\| \\*\\*(.+?)\\*\\* \\| (\\d+) \\|", Pattern.MULTILINE)
            .matcher(Files.readString(Path.of("GROUPS.md")));
        List<String> documented = new ArrayList<>();
        while (rows.find()) {
            documented.add(rows.group(1) + " " + rows.group(2));
        }
        List<String> actual = resolve().groups().entrySet().stream()
            .map(group -> group.getKey() + " " + group.getValue().size()).toList();
        assertEquals(actual, documented);
    }
}
