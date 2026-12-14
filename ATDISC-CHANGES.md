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
- **When updating:** Check `Added 148 group filters` in the log, and add new Minetorio items to `groups.yml`. A mover whose only filter is gone moves every item.

## Updates from the author

| Date | Author's version | Our version | Notes |
| :--- | :--- | :--- | :--- |
| 2026-12-13 | 1.0.5 | 1.0.0 | First version |
