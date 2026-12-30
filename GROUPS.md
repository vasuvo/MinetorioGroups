# Storage groups

MinetorioGroups adds these 172 group filters to Minetorio's movers. They are made for an automatic
storage system: give each storage location its own group, or a few. An item is never in two of them, except arrows and gear, which is grouped
both by kind and [by material](#gear-by-material).

In a mover's filter menu they're called "Storage: Cobblestone", "Storage: Stone" and so on. Set the
Lookup to `storage` to see only these.

## How the groups were chosen

1. **One item, one group at most.** A test checks the whole item list of Minecraft 26.3 and Minetorio
   1.0.5 against this.
2. **Size follows expected volume.** Bulk items (cobblestone, iron, coal) share with few others. Things
   you keep a handful of (flowers, sherds, decorations) are in wide groups. Volumes are estimates from how
   items are obtained, not measurements from the server.
3. **When in doubt, smaller.** A mover can hold several groups, so small ones can be combined, but a big
   one can't be split. For example, use all the log groups together for one log storage.
4. **At least three items.** A mover can also filter on single items, so a smaller group wouldn't save any
   work. Those items are listed under [Add these directly](#add-these-directly).
5. **Things made from each other stay together** when they are mostly the same material (ingot, nugget,
   block). Raw materials and crafted building blocks are usually separate.

## Good to know

- **Don't mix in Minetorio's own groups** (the ones in stars, like `*Ingots*`) in the same storage. They
  overlap with these and with each other, so an item could go to two places.
- **End the line with a mover without filters into an overflow chest.** Filters compare whole items, so
  some things match no group: enchanted, renamed, dyed or trimmed gear, items that ValhallaMMO or another
  plugin has modified, filled shulker boxes and bundles, filled maps, written books, player heads with a
  skin, suspicious stew with an effect, books with several enchantments, and decorated fireworks.
  Filled liquid barrels and partly used oxygen tanks probably don't match either (not tested).
  Wear doesn't matter: damaged tools still match.
- **Potions, tipped arrows, single enchanted books, goat horns, ominous bottles and plain rockets do
  match.** The plugin adds each standard variant to the group.
- **Don't rename or remove a group that is in use.** A mover whose only filter is gone lets every item
  through. Adding items to a group, or moving them between groups, is safe.

The exact item lists are in [groups.yml](src/main/resources/groups.yml). The number in each row is how many
different items are in the group, not counting variants such as potion types.

## Stone and earth

Mined in bulk, so each group is one rock and its cut shapes.

| Group | Items | What's in it and why |
| :--- | ---: | :--- |
| **Cobblestone** | 8 | Plain and mossy cobblestone with their slabs, stairs and walls. The biggest bulk item, so it shares space only with its own shapes. |
| **Cobbled Deepslate** | 4 | Cobbled deepslate and its shapes. The deep-mining twin of cobblestone, and just as bulky. |
| **Stone** | 5 | Stone, smooth stone and their shapes. Smelted or silk-touched in bulk. Smooth stone is a step further along the same line. |
| **Stone Bricks** | 10 | All stone brick variants. Crafted for building, so kept apart from raw stone. |
| **Deepslate** | 16 | Solid deepslate, polished, bricks and tiles. Mostly building stock; the bulk drop is Cobbled Deepslate. |
| **Granite** | 7 | Granite, polished granite and shapes. Fills up from any large mine, so it's not merged with the other two. |
| **Diorite** | 7 | Same reasoning as Granite. |
| **Andesite** | 7 | Same reasoning as Granite. Minetorio pipes also use andesite, so a separate supply is handy. |
| **Tuff** | 14 | Tuff and all its polished and brick forms. Common at deepslate level. |
| **Calcite & Dripstone** | 3 | Cave blocks that turn up in small to medium amounts and have no other natural home. |
| **Amethyst** | 6 | Shards, blocks, buds and clusters, all from geodes. |
| **Cinnabar** | 13 | Cinnabar and all its shapes: one rock, one group. |
| **Sulfur Rock** | 15 | The Minecraft sulfur blocks and spikes. Named "Rock" because Minetorio has its own Sulfur item (see Factory Chemicals). |
| **Dirt** | 6 | Dirt, coarse and rooted dirt, grass, podzol and mycelium. Bulk dirt plus rarer relatives you'd look for next to it. |
| **Mud** | 7 | Mud, packed mud, mud bricks and muddy mangrove roots. |
| **Sandstone** | 20 | Every yellow and red sandstone block. A building material, so it doesn't compete with raw sand. |
| **Clay & Bricks** | 7 | Clay, clay balls, bricks and brick blocks: one production line. |
| **Snow & Ice** | 6 | Snowballs, snow and all three ices. |

## Ores and metals

Ingots are split per metal, because iron and copper dominate a Minetorio factory.

| Group | Items | What's in it and why |
| :--- | ---: | :--- |
| **Ore Blocks** | 18 | All silk-touched ores. Few people store these in quantity, so one group covers every metal. |
| **Iron** | 3 | Ingots, nuggets and blocks: one metal in three sizes. |
| **Copper** | 3 | Ingots, nuggets and the plain copper block. Weathered and cut copper is decoration (see Copper Blocks). |
| **Gold** | 3 | Ingots, nuggets and blocks. |
| **Netherite** | 4 | Ingots, scrap, blocks and ancient debris. Rare, but valuable enough to keep separate. |
| **Coal** | 3 | Coal, charcoal and coal blocks: the fuel store. |
| **Diamonds & Emeralds** | 4 | Both gems and their blocks. Low volume, so they share. |
| **Quartz** | 10 | Quartz and every quartz block. |

## Nether and End

| Group | Items | What's in it and why |
| :--- | ---: | :--- |
| **Netherrack** | 4 | Netherrack, both nyliums and magma blocks. Bulk from any Nether digging. |
| **Nether Bricks** | 12 | The brick item and all normal and red nether brick blocks. |
| **Basalt** | 3 | Basalt, polished and smooth. Bulk from basalt deltas or a generator. |
| **Blackstone** | 15 | All blackstone blocks, including gilded. Its button and pressure plate are with the other buttons. |
| **Nether Plants** | 9 | Fungi, roots, sprouts, vines and wart blocks. Nether wart itself is in Brewing Ingredients. |
| **End Stone** | 5 | End stone and its bricks. The End's bulk block. |
| **Purpur & Chorus** | 7 | Chorus fruit, chorus flowers and the purpur made from them. |

## Wood

Logs per tree, since players farm a few kinds heavily; made-on-demand parts together.

| Group | Items | What's in it and why |
| :--- | ---: | :--- |
| **Oak Logs** | 4 | Logs, wood and the stripped versions. |
| **Spruce Logs** | 4 | Logs, wood and the stripped versions. |
| **Birch Logs** | 4 | Logs, wood and the stripped versions. |
| **Jungle Logs** | 4 | Logs, wood and the stripped versions. |
| **Acacia Logs** | 4 | Logs, wood and the stripped versions. |
| **Dark Oak Logs** | 4 | Logs, wood and the stripped versions. |
| **Mangrove Logs** | 5 | Logs, wood and the stripped versions. Includes mangrove roots. |
| **Cherry Logs** | 4 | Logs, wood and the stripped versions. |
| **Pale Oak Logs** | 4 | Logs, wood and the stripped versions. |
| **Poplar Logs** | 4 | Logs, wood and the stripped versions. |
| **Crimson Stems** | 4 | Stems, hyphae and the stripped versions: the crimson tree's "logs". |
| **Warped Stems** | 4 | Same as Crimson Stems, for the warped tree. |
| **Bamboo** | 3 | Bamboo and bamboo blocks. Auto-farmed in bulk, so not mixed with logs. |
| **Planks** | 14 | Planks of every wood, plus bamboo mosaic. Made on demand, so one group is enough. |
| **Wooden Slabs & Stairs** | 28 | Both shapes in every wood. |
| **Wooden Fences & Gates** | 26 | Both in every wood. |
| **Wooden Doors & Trapdoors** | 26 | Both in every wood. Iron and copper ones are in Metal Fittings. |
| **Signs & Shelves** | 39 | Signs, hanging signs and shelves. Low-volume wooden wall items. |
| **Sticks & Ladders** | 4 | Sticks, ladders, scaffolding and bowls: small wood and bamboo parts. Sticks are the bulk, as tree farms drop them. |
| **Leaves** | 14 | All leaf blocks. |
| **Saplings** | 12 | All saplings, mangrove propagules and azaleas. The stock for an Auto Planter. |

## Plants

Decorative ones are rare in storage, so these groups are wide.

| Group | Items | What's in it and why |
| :--- | ---: | :--- |
| **Flowers** | 25 | Every flower, large and small. Rarely stored in quantity, so this is deliberately wide. |
| **Grass & Foliage** | 16 | Grasses, ferns, bushes, vines, leaf litter, glow lichen and dripleaf. Low-volume greenery that isn't a flower. |
| **Moss** | 5 | Green and pale moss, carpets and hanging moss. Bone meal produces it in bulk, so it's not in Grass & Foliage. |
| **Mushrooms** | 6 | Mushrooms and giant mushroom blocks. |
| **Resin** | 9 | Resin clumps, bricks and creaking hearts, all from the Pale Garden. |
| **Sculk** | 7 | All sculk blocks, the calibrated sensor and echo shards, all from the Deep Dark. |

## Crops and food

Auto-farmed crops get small groups.

| Group | Items | What's in it and why |
| :--- | ---: | :--- |
| **Root Crops** | 4 | Carrots, potatoes (also poisonous) and beetroot. Harvested together by the same farm. |
| **Melons & Pumpkins** | 4 | Both crops, melon slices and carved pumpkins. |
| **Sugar Cane & Paper** | 3 | Sugar cane, and the sugar and paper made from it. |
| **Berries & Cocoa** | 3 | Sweet berries, glow berries and cocoa beans. Small side crops. |
| **Seeds** | 6 | All seeds and pitcher pods. Wheat seeds pile up, so they need a place away from the crops. |
| **Raw Meat** | 5 | The five raw meats, ready to feed a smoker. |
| **Raw Fish** | 4 | All four fish. Fishing and guardian farms, not livestock. |
| **Cooked Food** | 8 | Cooked meat, cooked fish and baked potatoes: the output of a smoker. |
| **Meals & Snacks** | 11 | Crafted food, apples, golden apples and golden carrots. Enchanted golden apples are in Treasure. |

## Animal and mob drops

One farm's output per group.

| Group | Items | What's in it and why |
| :--- | ---: | :--- |
| **Wool** | 16 | The 16 plain wools. Bulk from an Auto Shearer, and needed for conveyors. |
| **Leather & Hides** | 4 | Leather, rabbit hide, and armadillo and turtle scutes. |
| **Eggs & Feathers** | 4 | The three chicken eggs and feathers: what a chicken farm or an Auto Plucker produces. |
| **Honey** | 6 | Honey, honeycomb, their blocks, hives and nests. |
| **Bones** | 3 | Bones, bone meal and bone blocks. |
| **Arrows** | 3 | Normal, spectral and tipped arrows. Also the ammo supply for Bow Turrets. |
| **String & Spider Eyes** | 3 | String, spider eyes and cobwebs: spider drops. |
| **Gunpowder & Explosives** | 6 | Gunpowder and what it's made into: TNT, fireworks and fire charges. End crystals join as a rare explosive. |
| **Blaze & Breeze** | 4 | Rods, blaze powder and wind charges. |

## Ocean

| Group | Items | What's in it and why |
| :--- | ---: | :--- |
| **Prismarine** | 13 | Shards, crystals, all prismarine blocks and sea lanterns: a guardian farm's output. |
| **Kelp** | 3 | Kelp, dried kelp and dried kelp blocks. Auto-farmed as fuel. |
| **Coral** | 30 | All living and dead coral, fans and blocks. |
| **Ocean Finds** | 7 | Seagrass, sea pickles, lily pads, sponges, nautilus shells and turtle eggs. Small amounts of everything else from the water. |

## Fish

What players catch with EvenMoreFish on ATDisc, by habitat as in the Angler's Journal. Shiny fish are with the normal ones.

| Group | Items | What's in it |
| :--- | :--- | :--- |
| **Lake Fish** | 20 | Lakes and rivers: common and uncommon. |
| **Rare Lake Fish** | 14 | Lakes and rivers: rare and epic. |
| **Sea Fish** | 10 | Common and uncommon. |
| **Rare Sea Fish** | 17 | Rare, epic and legendary. |
| **Cave Fish** | 16 | Common and uncommon. |
| **Rare Cave Fish** | 10 | Rare, epic and legendary. |
| **Lava Fish** | 9 | Nether and Fire Kingdom lava: common and uncommon. |
| **Rare Lava Fish** | 19 | Nether and Fire Kingdom lava: rare, epic and legendary. |
| **Sky Fish** | 10 | |
| **Abyss Fish** | 13 | |
| **End Fish** | 13 | |
| **City Fish** | 9 | Abandoned cities and skyscrapers. |
| **Candy & Anywhere Fish** | 6 | The Candy Kingdom's fish, those that bite in any water, and any new fish no other group has. |

- The four vanilla fish are here when they were caught. The same fish from a mob or a bucket is in **Raw Fish**.
- Fish caught before an update that changed their description don't match any more.

## ValhallaMMO items

What stacks from ValhallaMMO on ATDisc. Its arrows are in [Special Arrows](#gear-by-material), its gear further down.

| Group | Items | What's in it |
| :--- | ---: | :--- |
| **Special Food** | 25 | Food with effects: loot, plus Fisherman's Chowder, Crappie Pair and Fish Sauce. |
| **Fish Dishes** | 38 | Every cooked fish. A dish with Fish Sauce on it doesn't match. |
| **Herbs & Vials** | 12 | Alchemy herbs, the empty vial and the thrown ones. |
| **Fishing Supplies** | 32 | All bait, fishing materials such as Bog Resin and Brine Pearl, and trinkets such as the Lucky Sock and Star Chart. |

Vanilla items that fish are cut into, such as dyes and ingots, are in their usual groups.

## Coloured blocks

Sixteen colours each, so one material per group.

| Group | Items | What's in it and why |
| :--- | ---: | :--- |
| **Dyes & Ink** | 18 | All 16 dyes and both ink sacs, which are used the same way. |
| **Carpets & Wool Shapes** | 48 | Carpets, wool slabs and wool stairs. Crafted, so kept away from farmed wool. |
| **Concrete** | 48 | Concrete blocks, slabs and stairs. |
| **Concrete Powder** | 16 | Separate from concrete because it still has to go through water. |
| **Terracotta** | 17 | Plain and dyed terracotta. Mined in bulk in badlands. |
| **Glazed Terracotta** | 16 | Smelted decoration in small amounts, unlike normal terracotta. |
| **Glass** | 3 | Clear glass, panes and tinted glass. Smelted in bulk. |
| **Stained Glass** | 32 | Coloured glass and panes. |
| **Beds & Cushions** | 33 | Beds, the straw bed and cushions. |
| **Banners** | 26 | Banners and banner patterns. |
| **Candles** | 17 | Plain and coloured candles. |

## Crafted blocks

| Group | Items | What's in it and why |
| :--- | ---: | :--- |
| **Copper Blocks** | 39 | Weathered, waxed, cut and chiseled copper. There are many variants but little of each. |
| **Metal Fittings** | 68 | Copper and iron bars, chains, doors and trapdoors, plus copper grates, bulbs, statues and lightning rods. |
| **Lights** | 21 | Torches, lanterns, campfires, end rods, jack o'lanterns, shroomlights and froglights. |
| **Redstone Parts** | 16 | Repeaters, pistons, hoppers, observers and other components. |
| **Buttons & Pressure Plates** | 32 | All of them, in any material. Low volume. |
| **Rails & Minecarts** | 9 | All rails and minecarts. |
| **Boats** | 22 | Boats and rafts, with or without a chest. Unstackable, so they'd clog another group. |
| **Workstations** | 21 | Crafting table, furnaces, anvils and other blocks you use in place. |
| **Chests & Barrels** | 12 | Chests, trapped, ender and copper chests, and barrels. |
| **Shulker Boxes & Bundles** | 35 | Portable containers and shulker shells. Only **empty** ones match (see below). |
| **Decorations** | 13 | Paintings, item frames, armor stands, pots and mob heads. |
| **Books** | 5 | Books, book and quill, and both bookshelves. Enchanted books have their own group. |

## Gear

Mostly unstackable, so one kind per group.

| Group | Items | What's in it and why |
| :--- | ---: | :--- |
| **Pickaxes** | 7 | One tool per group, as Minetorio does. Auto Miners and Auto Breakers use these. |
| **Axes** | 7 | Supply for Auto Loggers. |
| **Shovels** | 7 | Same pattern as the other tools. |
| **Hoes** | 7 | Supply for Auto Harvesters. |
| **Swords & Spears** | 14 | The common melee weapons. Swords supply Auto Butchers. |
| **Bows & Special Weapons** | 5 | Bows, crossbows, tridents, maces and shields. |
| **Helmets** | 8 | Armor is split by slot: it doesn't stack, and mob farms drop a lot of it. |
| **Chestplates** | 8 | Same as Helmets, plus elytra, which use the same slot. |
| **Leggings** | 7 | Same as Helmets. |
| **Boots** | 7 | Same as Helmets. |
| **Animal Gear** | 33 | Saddles, leads, name tags, harnesses, animal armor and the two steering sticks. |
| **Hand Tools** | 5 | Shears, flint and steel, fishing rods, brushes and spyglasses. |
| **Buckets** | 12 | Empty and filled buckets, including mob buckets. Plain water, lava and milk buckets all match. |
| **Maps & Compasses** | 21 | Maps, compasses and clocks. Filled maps don't match (see below). |

## Magic and treasure

| Group | Items | What's in it and why |
| :--- | ---: | :--- |
| **Enchanted Books** | 1 | All single-enchantment books at every level. One item type, but still a group: books only match with their exact enchantment, so you'd have to add over a hundred by hand. |
| **Potions & Bottles** | 6 | Every standard potion, glass bottles, bottles o' enchanting and ominous bottles. |
| **Brewing Ingredients** | 8 | Nether wart, ghast tears, magma cream and other items mainly used for brewing. |
| **Smithing Templates** | 19 | All armor trims and the netherite upgrade. |
| **Pottery Sherds** | 23 | All sherds. Many kinds, very few of each. |
| **Music** | 25 | Discs, disc fragments, jukeboxes and goat horns. |
| **Treasure** | 12 | Rare valuables: totems, nether stars, beacons, trial keys, dragon egg and similar. Easy to keep behind a claim or lock. |

## Minetorio materials

Factory intermediates, made in bulk.

| Group | Items | What's in it and why |
| :--- | ---: | :--- |
| **Factory Plates** | 3 | Iron, copper and steel plates: the base of nearly every recipe. |
| **Circuits & Cable** | 4 | Copper cable and the three circuit tiers it feeds. |
| **Gears & Engines** | 5 | Gears, engine units, micro batteries and robot frames: mechanical parts. |
| **Factory Chemicals** | 5 | Plastic, sulfur, explosive, flint powder and solid fuel: refinery and chemical products. |
| **Uranium** | 5 | Ore, both isotopes and fuel cells. Easy to keep away from everything else. |
| **Science Packs** | 7 | All seven. Minetorio's own group leaves out the Production Science Pack. |
| **Rocket & Gas Supplies** | 6 | Rocket parts and fuel, low density structures, gas canisters and oxygen tanks. |

## Minetorio devices and gear

| Group | Items | What's in it and why |
| :--- | ---: | :--- |
| **Belts & Lifts** | 10 | All belts and lifts in every color, plus splitters and phasers. |
| **Pipes & Liquids** | 7 | Pipes and junctions of every stone, valves, pumps, silos and barrels. |
| **Movers & Robots** | 10 | Movers and their upgrades, collectors, crates and the robot network. |
| **Transport Devices** | 5 | Elevators, teleporters, train stations and locomotives: long-distance travel. |
| **Generators** | 17 | Everything that makes power, and the boilers and mirrors that help. |
| **Power Grid** | 13 | Batteries, pylons and power control: everything that stores or moves power. |
| **Crafting Machines** | 19 | Assemblers, furnaces, refineries and other machines that turn items into items. |
| **Farming & Mining Machines** | 12 | The Auto machines and the Deep Drill: everything that collects from the world. |
| **Utility Devices** | 13 | Devices that fit none of the other device groups. |
| **Space Devices** | 14 | Rocket silo, ship parts, cargo and other space-only devices. |
| **Device Upgrades** | 15 | Modules, spare parts, prisms, blades, kites and thermoelectric plates: things you put into a device. |
| **Defense Devices** | 9 | Turrets, artillery, mine layer and biter detector. |
| **Ammo & Charges** | 10 | Shells, missiles, grenades, mines and charges: anything used up by being fired or blown up. |
| **Suits & Power Armor** | 16 | Power armor and its chips, hazmat, space suit and oxygen mask. |
| **Minetorio Tools** | 11 | Wire, pipe and module tools, meters, special bows and the tunnel pickaxe. |

## Gear by material

The same gear as in [Gear](#gear), but by material, plus ValhallaMMO's weapons (daggers, rapiers, warhammers ...). These are the only groups that
share items with others, so use one way or the other in a storage. Elytra, shields, bows and crossbows are single filters.

| Group | Items | What's in it |
| :--- | ---: | :--- |
| **Mob Loot Gear** | 54 | Iron, gold, copper and chainmail tools, weapons and armor: smelts to nuggets. |
| **Diamond & Netherite Tools** | 8 |  |
| **Diamond & Netherite Weapons** | 20 | With tridents and maces. |
| **Diamond & Netherite Armor** | 8 | |
| **Royal & Rare Gear** | 44 | Royal diamond and netherite gear, the assassin and turtle sets and the cleaver. |
| **Leather, Wood & Stone Gear** | 30 |  |
| **Special Arrows** | 18 | Spectral arrows, all tipped arrows and ValhallaMMO's 16. Everything but the plain arrow, which **Arrows** also has. |

Plain gear matches, worn or not. Enchanted, renamed or crafted-to-a-quality gear doesn't, which goes for most ValhallaMMO weapons.
Their plain versions are in these groups all the same, for movers that compare less strictly.

## Add these directly

These have no group, because it would hold only one or two items. Add them to a mover as single items,
or they end up in the overflow chest. Many are bulk items that deserve their own storage.

| Add | Notes |
| :--- | :--- |
| Raw iron, raw iron block | Same for raw copper and raw gold. |
| Redstone dust, redstone block | Parts made from it are in **Redstone Parts**. |
| Lapis lazuli, lapis block | |
| Sand, red sand | |
| Gravel, flint | |
| Obsidian, crying obsidian | |
| Soul sand, soul soil | |
| Glowstone dust, glowstone | Fuel for Minetorio's Glowstone Generator. |
| Wheat, hay bale | |
| Cactus, cactus flower | |
| Rotten flesh | |
| Slime ball, slime block | |
| Ender pearl, eye of ender | |

## Left out on purpose

- **Creative-only or unobtainable items:** spawn eggs, command blocks, bedrock, barriers, infested blocks,
  spawners, budding amethyst, reinforced deepslate, farmland and similar.
- **Minetorio's debug devices:** Cold Fusion Reactor, Pollution Generator, Pollution Deleter and Item Forge.
- **Two Minetorio menu entries that aren't real items:** "Smoothstone" and "Any Concrete".

If a Minecraft or Minetorio update adds items that no pattern covers, the server log names them at startup.
