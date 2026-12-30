package io.vasuvo.minetoriogroups;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Assigns item ids to groups so that no id ever lands in two groups.
 *
 * <p>An id is a material name ({@code COBBLESTONE}) or {@code mt:} plus a Minetorio item name
 * ({@code mt:Copper Plate}), a fish (see {@link FishItems#load}) or a ValhallaMMO item
 * (see {@link ValhallaItems#list}). Group entries are ids, or patterns where {@code *} matches anything.
 * When several entries match an id, an exact entry wins, then the pattern with the most literal
 * characters. A remaining tie goes to the group listed first and is reported as a conflict.
 */
final class GroupResolver {

    /**
     * @param groups    group name to its ids; groups that matched nothing are left out
     * @param ungrouped ids no entry matched
     * @param conflicts ids whose best match was a tie between groups
     * @param unmatched entries that decided no id: typos, removed items, or entries always outranked
     */
    record Result(Map<String, List<String>> groups, List<String> ungrouped, List<String> conflicts,
                  List<String> unmatched) {}

    private record Entry(String group, String text, Pattern pattern, int rank) {
        static Entry of(String group, String text) {
            if (text.indexOf('*') < 0) {
                return new Entry(group, text, null, Integer.MAX_VALUE);
            }
            String regex = Pattern.quote(text).replace("*", "\\E.*\\Q");
            return new Entry(group, text, Pattern.compile(regex), text.replace("*", "").length());
        }

        boolean matches(String id) {
            return pattern == null ? text.equals(id) : pattern.matcher(id).matches();
        }
    }

    private GroupResolver() {}

    /** @param notGrouped entries for ids that deliberately get no group; they rank like any other entry */
    static Result resolve(Map<String, List<String>> config, List<String> notGrouped, Collection<String> ids) {
        List<Entry> entries = new ArrayList<>();
        config.forEach((group, texts) -> texts.forEach(text -> entries.add(Entry.of(group, text))));
        notGrouped.forEach(text -> entries.add(Entry.of(null, text)));

        Map<Entry, List<String>> won = new LinkedHashMap<>();
        entries.forEach(entry -> won.put(entry, new ArrayList<>()));
        List<String> ungrouped = new ArrayList<>();
        List<String> conflicts = new ArrayList<>();

        for (String id : new LinkedHashSet<>(ids)) {
            Entry best = null;
            Entry tied = null;
            for (Entry entry : entries) {
                if (!entry.matches(id)) {
                    continue;
                }
                if (best == null || entry.rank > best.rank) {
                    best = entry;
                    tied = null;
                } else if (entry.rank == best.rank && !java.util.Objects.equals(entry.group, best.group)) {
                    tied = entry;
                }
            }
            if (best == null) {
                ungrouped.add(id);
                continue;
            }
            if (tied != null) {
                conflicts.add(id + " (" + best.group + " / " + tied.group + ")");
            }
            won.get(best).add(id);
        }

        Map<String, List<String>> groups = new LinkedHashMap<>();
        Set<String> unmatched = new LinkedHashSet<>();
        won.forEach((entry, matched) -> {
            if (matched.isEmpty()) {
                unmatched.add(entry.text);
            } else if (entry.group != null) {
                groups.computeIfAbsent(entry.group, g -> new ArrayList<>()).addAll(matched);
            }
        });
        // Keep the config's group order, which an entry-by-entry walk already follows.
        return new Result(groups, ungrouped, conflicts, List.copyOf(unmatched));
    }
}
