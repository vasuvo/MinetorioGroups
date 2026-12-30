# MinetorioGroups

Paper 26.3 plugin for the ATDisc server. It adds 172 "Storage: …" group filters to
[Minetorio](https://modrinth.com/plugin/minetorio)'s movers, made for automatic storage: no item
is in two groups (except gear, by kind and by material, and arrows), and items that need no group are listed to add directly. **[GROUPS.md](GROUPS.md) lists every group and the reasoning behind it.**

There are no commands or permissions. The groups appear in a mover's filter menu right after
Minetorio's own.

## Changing groups

Edit `plugins/MinetorioGroups/groups.yml` on the server and restart. The file explains its format. At
startup the log names any item that is in no group, or that two groups claim equally.

Never rename or remove a group that movers use: Minetorio ignores a filter whose group is gone, and a
mover without filters moves everything. The same happens if this plugin is missing or fails to start, which
it logs as `Group filters were NOT added`.

The server's file is only created once, so a new plugin version doesn't change it. New groups still arrive: the
plugin adds every built-in group that the file lacks. To get other changes, copy them over from
`src/main/resources/groups.yml`.

## How it works

Minetorio has no API for this, so `MinetorioHook` uses reflection on `Mover.addGroupFilters` and a few
fields. Tested with Minetorio 1.0.5 (the 1,693,057-byte premium jar). Check the startup line after every
Minetorio update. It should read `Added 172 group filters covering … items`.

The fish groups read the fish from our EvenMoreFish fork (`AtdiscFishing`, also by reflection): at startup, again 10
seconds later, and after an EvenMoreFish reload. Without that plugin they match nothing.
ValhallaMMO's weapons, rare gear, arrows, food, herbs, bait and fish dishes come from its item and recipe registries, once at startup.

## Build

`./gradlew build` runs the tests and puts the jar in `build/libs/`. The tests check that every Minecraft
and Minetorio item is in one group or left out on purpose, and that GROUPS.md matches `groups.yml`, including the item
counts. `src/test/resources/minetorio-items.txt` is a dump of Minetorio's items; refresh it when
Minetorio adds some. `fish.txt` is the same for ATDisc's fish, and
`valhalla-items.txt` for its ValhallaMMO items.
