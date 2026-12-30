# What MinetorioGroups changes in Minetorio

MinetorioGroups is our own plugin. It changes how Minetorio behaves while the server runs; the author's jar stays
untouched. Minetorio is a paid plugin without public source, so it must not be copied or published.

Before updating Minetorio, run `python tools/fork.py hooks MinetorioGroups --jar <new jar>` in the ATDisc workspace. It checks that
everything this plugin reaches into is still there. How it works: `plugins/MODIFYING.md` in the workspace.

## C1: 148 storage group filters

- **What:** Adds the "Storage: ..." groups to the filter menu of movers, right after Minetorio's own. `GROUPS.md` lists them all with the reasons.
- **Why:** Minetorio's own groups overlap, which makes them hard to use for automatic storage.
- **Since:** 1.0.0 (26083df)
- **Status:** active
- **When updating:** Check `Added 172 group filters` (148 before 1.1.0, 167 before 1.2.0) in the log, and add new Minetorio items to `groups.yml`. A mover whose only filter is gone moves every item.

## C2: 13 fish groups

- **What:** Groups for the fish that players catch with our EvenMoreFish, by habitat and rarity. New built-in groups now reach a server whose
  `groups.yml` is older, and a group that would be empty matches nothing instead of letting movers pass everything.
- **Why:** One filter per chest instead of 166 single ones in the storage layout (user, 2026-12-30).
- **Since:** 1.1.0
- **Status:** active
- **When updating:** Uses `AtdiscFishing` and `EMFPluginReloadEvent` of our EvenMoreFish. A new fish zone lands in "Candy & Anywhere Fish" until it
  gets an entry.

## C3: 6 groups for gear by material

- **What:** Tools, weapons and armor by material, with ValhallaMMO's weapons and rare gear. They overlap with the groups by kind (Pickaxes, Helmets
  ...), which stay because movers may use them.
  Since 1.1.1 the turtle helmet is only in Royal & Rare Gear, with the rest of its set.
- **Why:** The gear chests of the storage layout needed up to 54 single filters (user, 2026-12-30).
- **Since:** 1.1.0
- **Status:** active
- **When updating:** Uses ValhallaMMO's `CustomItemRegistry`, `CustomRecipeRegistry`, `ItemBuilder`, `ModifierContext` and `DynamicItemModifier`.

## C4: 5 groups for ValhallaMMO's stackable items

- **What:** Special Food, Fish Dishes, Herbs & Vials, Fishing Supplies and Special Arrows. Special Arrows overlaps with Arrows, which also has the plain one.
- **Why:** These chests of the storage layout needed up to 38 single filters each (user, 2026-12-30).
- **Since:** 1.2.0
- **Status:** active
- **When updating:** Also reads the `bait_`, `fillet_` and `dish_` recipes of our ValhallaMMO, from `getGridRecipes` and `getCookingRecipes`. New dishes
  and bait join by themselves; other new items need an entry in `groups.yml`. Bait bought or crafted before its text changed doesn't match any more.

## C5: Belts, lifts and pipes in every color

- **What:** The groups take belts in any carpet color, lifts of any fence, and liquid pipes and junctions of andesite, granite or diorite. Before, only
  the one in Minetorio's item list matched, such as a blue Express Transport Belt.
- **Why:** Minetorio gives them the material they're crafted from, and all belts on ATDisc are white and all lifts oak, so most went to the
  overflow chest (user, 2026-12-30).
- **Since:** 1.2.1
- **Status:** active
- **When updating:** Check `lastCarpet`, `lastFence` and `lastWall` in Minetorio's `CrudeAssembler` for new items that follow a material.

## Updates from the author

| Date | Author's version | Our version | Notes |
| :--- | :--- | :--- | :--- |
| 2026-12-13 | 1.0.5 | 1.0.0 | First version |
