# `0.1.0`

## `0.1.0-alpha.16`
- **Changes:**
    - Spice Heart Groves (the central, large spice patch in each region) now generate their spices more sprawled out.
    - Chances of spice leaves becoming fruiting leaves, vines becoming fruiting segments, and the sapling drop chance were slightly tweaked.
    - The Biostimulant now places several saplings for tree Spices, depending on the spice's tier (by default 4 common, 3 uncommon, 2 rare, 1 epic), configurable per tier in `biostimulant.treeTries`. Vines still always place exactly one.
    - Updated textures: safflower (seeds, crops), star anise (raw, dried).
    - Replaced placeholder textures: flavor folio (item), spice sherd (item, block), basil (crops), garlic (spice, crops), sage (spice, seeds, crops).
    - All spice bushes now impede movement while inside their hitbox, and because capers and safflowers are thorny, they additionally deal damage like sweet berry bushes too.
    - Spice ingredients (raw and dried) can now be composted, with a 65% chance to increase the level, same as vanilla's wheat.
- **Fixes:**
    - Fixed Spice Maps being named after a variant (e.g. "Fresh Clove Map").
    - Fixed the "Seasoned with" tooltip listing processed variants (e.g. "Dried Mustard x1"). It now uses the Spice's plain name (e.g. "Mustard x1").
    - Fixed the Spice Grinder list not showing the custom name of a renamed Spice Mix. Mixes with the same contents but different names are listed separately, and the name is kept on a partly used jar handed back.
    - The Soil Analyzer will now only break `#replaceable` blocks above sampled blocks when they would lose support, meaning blocks like leaves will no longer be broken.
    - Wild spices now no longer drop extra seeds when harvested via right-click, compared to the non-wild variant planted on farmland.

<br>

## `0.1.0-alpha.15`
⚠️ The `harvestLuck.seedChanceBonus` and `biostimulant.successChance` server config options were removed. `biostimulant.tries` replaces the latter.  

- **Changes:**
    - Spice seeds and cuttings are now finite: you can move them around, but never gain more by harvesting.
        - Right-click harvesting a spice plant no longer drops a seed, since the plant stays.
        - Breaking an immature plant drops exactly one seed, and breaking a mature plant drops one seed plus the spice. This always happens, whoever or whatever breaks the plant, and Luck has no effect on seeds.
        - Botany Pots recipes no longer drop seeds, and Immersive Engineering Garden Cloche recipes return exactly one seed per cycle, next to the spice.
        - Saplings and vine segments are unaffected and stay renewable.
        - The Flavor Folio now mentions that seeds are finite until you unlock the Biostimulant.
    - The Biostimulant is now the only way to get more seeds, and no longer has a success chance. The number of plants it places depends on the local spice's tier (by default 12 common, 8 uncommon, 4 rare, 2 epic), configurable per tier. Trees and vines always place exactly one.
        - Using it where it can't place anything (spiceless regions, spices above the max tier, no room) is now refused and keeps the Biostimulant, instead of consuming it.
    - A Dry Psychrometer can now be soaked by right-clicking a block of water (source or flowing) or a water cauldron (which loses one level).
    - In Creative mode the Soil Analyzer now works on any block, or on air at the player's feet, for an instant reading.
- **Fixes:**
    - Fixed saffron and wasabi dropping no spice when harvested with FTB Ultimine's right-click crop harvesting, which skipped their hand-pick harvest and used up the seed. A connected player breaking a fully grown saffron or wasabi plant now drops the spice too (pistons, water, explosions and automation like Create's Deployer still only drop the seed), so right-click harvesting from other mods works the same way.
        - Added the `spice_road:connected_player` loot condition.
    - Fixed the Soil Analyzer result and its map waypoint using a raw or processed item name (e.g. Dried Fenugreek). They now use the Spice's plain name (e.g. `[Fenugreek]`), still in brackets and colored by Tier; the hover tooltip still shows the profile-bearing variant.

<br>

## `0.1.0-alpha.14`
- **Features:**
    - Added the Biostimulant: an expensive consumable that may spawn a small satellite patch of the Spice resolving where it is used. Works on spice-growable ground, or aquatic-growable ground under shallow water. Success chance and max tier are configurable; Spiceless Regions and over-tier Spices fail distinctly. Crafted from bone meal, dragon's breath and a ghast tear (yields 3).
        - Added the "Abiogenesis" advancement for successfully spawning a spice plant satellite with a Biostimulant.
    - Added Spice Description pages in JEI, EMI and the Flavor Folio, fed by `spice_road.viewer.spice_description.<id>` lang keys (`\n` for line breaks). Shown for each spice's planting item, raw item and processed variants; togglable in the client Recipe Viewers config.
- **Changes:**
    - Tweaked max worldgen distance, spacing and shifting for spice heart satellites, collapsed wheelbarrows and spice region hearts, to be more forgiving and a tad more sprawled out.
    - Flavor Folio spice info pages now show discovery as a `Discovered: yes/not yet` row in the facts table instead of a separate line below it.
    - Made it so beehives may generate on spice trees in tropical (0.002%) and temperate (0.02%) regions.
    - Made the holiday spice mix require sugar.
    - Adjusted textures for poultry spice mix, salad spice mix, spice pottery sherd.
- **Fixes:**
    - Fixed fully grown spice plants only dropping their seeds when broken or hand-picked outside the region of their spice, or, for Aquatic Spices, out of water. The Spice Region and water now only affect growth; a mature plant always drops its spice.
        - Removed the `spice_road:spice_region_supported` loot condition, which the plant loot tables no longer use.
    - Fixed missing configured feature for Tonka Trees, leading their regions to generate zero trees.
    - Fixed Flavor Folio `spice_description` pages failing for Spice Items not owned by The Spice Road, such as sugar and dried kelp. The page type now accepts an item id or bare path, not only a Spice id, and JEI/EMI now list them correctly too.
    - Fixed the Soil Analyzer result and its map waypoint naming the raw item of a Spice instead of the variant that has the spice profile (e.g. Allspice Berry instead of Dried Allspice).

<br>

## `0.1.0-alpha.13`
⚠️ The client config values for the automatic Soil Analyzer measurement waypoints will be reset to their defaults.  
  
- **Features:**
    - Added more spice mix presets: Berbere, Khmeli Suneli, Poultry, Spicy Furikake, for 16 total.
    - Added Wood and Stripped Wood (the six-sided bark variants) for every spice tree. They're crafted from 4 logs like in vanilla, can be crafted into planks and stripped with an axe, dropping the spice just like the logs do.
    - Added a spice profile to some vanilla items; Dried Kelp, Sugar.
        - Added tags to extend Dried Kelp and Sugar ingredients with more alternative items; `spice_road:spice/dried_kelp` and `spice_road:spice/sugar`.
- **Changes:**
    - Made some more spices require to be dried on a Drying Rack; allspice, fenugreek.
    - Edited some textures; coriander, dill, ginger, saffron.
    - Replaced more placeholder textures; all allspice blocks, ginger cuttings, horseradish.
    - Rebalanced Spice Mix trades: Spice Traders' mix offers now lock after at most 5 uses (was up to 16) and the wandering trader's after 3 (was 4), since Spice Mixes now have 4 uses each. Only affects offers rolled from now on, and can be changed via the `uses` of the trade entries.
    - Reworked the Soil Analyzer waypoint settings in the client config (`analysisWaypoints`): FTB Chunks and Xaero's Minimap now each have their own subsection (`ftbChunks`, `xaerosMinimap`) with `createDiscovered`, `createUnknown`, `createNone`, `namePattern` and `enabledOnCreation`, plus one toggle for each map mod (`ftbChunksEnabled`, `xaerosMinimapEnabled`) next to them, so the waypoint name, which results get one and whether it starts visible can differ per map mod. The old shared options and map toggles are gone, so these settings are reset to their defaults.
    - Soil Analyzer samples can no longer be cleared by sneak + right-clicking. Put the Soil Analyzer in a crafting grid on its own instead.
        - Added the `spice_road:crafting_clear_soil_samples` recipe type, which works like a shapeless recipe but only matches a Soil Analyzer holding samples, and returns it without them.
    - Flavor Folio and recipe viewer pages now draw better looking arrow, heated status and item slot sprites.
- **Fixes:**
    - Fixed Soil Analyzer not properly checking for the `spice_road:soil_analyzer_usable_on` tag.
    - Fixed Spice Profile widget entries for Allspice and Fenugreek not using the dried variant.
    - Fixed persisting white outline when clicking the "Restock" button in Spice Racks.

<br>

## `0.1.0-alpha.12`
- **Changes:**
    - Soil Analyzer can now sample many more types of surface blocks, like all kinds of sand, gravel, nylium, soul sand and clay. These can be modified via the `spice_road:soil_analyzer_usable_on` block tag.
- **Fixes:**
    - Fixed suspicious gravel around collapsed wheelbarrows not yielding any loot due to broken loot table.

<br>

## `0.1.0-alpha.11`

- **Features:**
    - Added the Collapsed Wheelbarrow, a small structure about as rare as villages that generates in many different biomes, and keeps its distance from villages. It holds a barrel of leftover goods (spice mixes, common and uncommon spices, empty jars, clutter and sometimes a spice map) and patches of suspicious gravel.
        - Configurable in the common config (`collapsedWheelbarrow`), where it can be turned off (restart required).
        - The loot is in the `spice_road:collapsed_wheelbarrow` loot table, and the suspicious gravel loot in `spice_road:collapsed_wheelbarrow/suspicious_gravel`. Datapacks can change the biomes via the `#spice_road:has_structure/collapsed_wheelbarrow/grass`, `.../sand` and `.../other` biome tags.
    - Added the Spice Pottery Sherd, which can be brushed out of the Collapsed Wheelbarrow's suspicious gravel.
    - Added support for [Xaero's Minimap](https://modrinth.com/mod/xaeros-minimap) (24.5.0 or newer) and [FTB Chunks](https://www.curseforge.com/minecraft/mc-mods/ftb-chunks-forge) (2101.1.0 or newer): when the Soil Analyzer finishes an analysis, a waypoint is created at the center of the samples. It is named `spice:<spice>` (`Unknown` or `None` when the result isn't known or there is none), colored by the Spice's Tier and starts out hidden.
        - Configurable in the client config (`analysisWaypoints`): which results get a waypoint (named and unknown by default, none is off), the name pattern (`%s` is replaced by the result), whether new waypoints start visible, and one toggle for each map mod.
        - What the waypoint tells is the same as the chat message, so Spices you haven't discovered yet stay "Unknown".
    - Added the `spice_road:random_mix_preset` loot function (turns a `spice_road:spice_mix` stack into a random preset, up to a `max_tier`) and the `spice_road:feature_enabled` loot condition (checks a `feature`, like the toggles in the common config).
    - Added the `#spice_road:spices/raw/<tier>` item tags, holding the raw items of the Spices of each tier.
    - Added a Flavor Folio article about the Collapsed Wheelbarrow.
- **Changes:**
    - Spice Mixes can now be used 4 times before the jar is empty, instead of once. Every use brings all the spices in the jar, in a crafting recipe or for one food in the Spice Grinder, and the mix comes back with one use fewer (the empty jar after the last). Partly used mixes show a bar and their uses left, and don't stack with fresh ones. Configurable with the server config option `spiceMix.uses`, which only affects newly made mixes. Mixes of the same contents are still one kind in the Spice Grinder, which counts and uses them per use and uses up partly used jars first. Mixes you already have count as fresh.
        - Spice Traders and wandering traders sell and buy mixes with all their uses left, for the same price as before.
        - The recipe remainder of a mix is now stack-sensitive on both loaders (NeoForge's `getCraftingRemainingItem`, Fabric's `getRecipeRemainder`), for mods that craft with the mix item.
    - Spice maps no longer generate in desert pyramid and woodland mansion chests. They can now be found in pillager outposts, shipwreck map chests, cartographer houses and Collapsed Wheelbarrows.
    - The `flavor.mixOpposingFactor` server config option now also applies to the points a Spice Mix gives in the Spice Grinder, not only to the numbers on its tooltip.
    - Axes with a flavor value of exactly 0 are now shown in gray in flavor tooltips.
- **Fixes:**
    - Fixed the shift hint of items that a datapack turned into spices (by giving them a Spice Profile) saying "Seasoned" instead of "Spice ingredient".
    - Psychrometer will now no longer appear to get successfully used without producing a reading when it's too sheltered.

<br>

## `0.1.0-alpha.10`

- **Features:**
    - Added the Psychrometer, which tells the Climate of the spot you stand in. Craft a Dry Psychrometer, then soak it by crafting it together with a water bucket or water bottle (the empty container is returned). Hold right-click with the Soaked Psychrometer for a while, outdoors, to get a reading.
        - It needs you to be at or above the world generation surface and the water level, or to have nothing but air above you up to that height (e.g. in a ravine), so caves and the insides of mountains can't be measured. Dimensions that find their ground by scanning down (the Nether and End scaffolds) skip this rule.
        - Every reading wears it, and when its durability runs out it dries out into a Dry Psychrometer instead of breaking. Enchantments and the name carry over.
        - Configurable in the server config (`psychrometer`): hold time (15 seconds by default) and whether the surface is required. The common config (`psychrometerItem`) can turn the items and their recipes off (recipes apply on `/reload`) and set how many readings a soaking lasts (8 by default, `0` keeps it soaked; restart required).
        - Datapacks can add other water containers with the `#spice_road:water_containers` item tag.
        - Added the `spice_road:crafting_soak_psychrometer` recipe type, which works like a shapeless recipe but only accepts plain water bottles as potions and carries the Psychrometer's enchantments and name over.
    - Added a Restock button to the Spice Rack GUI, which moves the spices from your inventory that the rack already contains into it. Hold Shift to move every spice and spice mix the rack accepts instead (sourced from main inventory, hotbar and off-hand).
    - Added many new colorful GUI themes, configurable via the client config, under "GUIs". The old toggle option has been replaced.
    - Added the new grayscale GUI theme "Darker". The previous "Dark" theme is about halfway between "Darker" and "Light".
    - Added a chain of advancements for the number of spices you have discovered: "Seed of an Idea" (1), "Budding Botanist" (5), "Seasoned Traveler" (10) and "Spice Connoisseur" (20), leading up to "Gone Where the Pepper Grows" (all).
    - Added a silent advancement for every spice, `spice_road:discovered_spice/<spice>` (e.g. `spice_road:discovered_spice/saffron`), granted when you discover it. They have no display, so they never show up as a toast or in the advancement screen, and are meant as parents or requirements for modpacks, datapacks and other mods.
        - Added the `spice_road:spice_discovered` criterion for datapacks, which is met by having discovered a given `spice` (a raw spice item ID), a `count` of different spices (a number or `min`/`max` range), or both.
    - Spice seeds (except rhizome cuttings and saplings) are now in the `c:seeds`, `minecraft:chicken_food` and `minecraft:parrot_food` item tags, so chickens and parrots are lured and fed with them.
    - The raw items of the flowering spices (lavender, nigella, safflower and saffron) are now in the `minecraft:bee_food` item tag, so bees are lured by and can be bred with them.
    - Rhizomes / cuttings are now in the `minecraft:pig_food` tag to match carrots, beetroot and potatoes.
- **Changes:**
    - The Soil Analyzer can now be enchanted with durability enchantments (Unbreaking and Mending) and Curse of Vanishing (as can the Soaked Psychrometer).
    - The progress bar rendered while using a Soil Analyzer or Soaked Psychrometer will now be smoother and its length can be configured in the client config.
    - The tier growth speed multipliers (`cultivation.growthSpeed`) now account for how many growth stages a spice plant, vine or fruiting leaf has, so `1.0` takes about as long to fully grow as vanilla wheat for all of them. Plants with fewer stages grow slower per stage than before, and vines and fruiting leaves are slower overall.
    - Common and uncommon spice maps can now be found in cartographer house chests in villages (35% and 20%). Like the other spice map loot, it's controlled by the server config. Datapacks can change it via the inject table `spice_road:inject/minecraft/chests/village/village_cartographer`.
    - Spice Traders now make different sounds while working, as previously they used the Mason's sounds.
    - Breaking a spice plant of any age now always drops its seeds, instead of only sometimes when mature. Bad Luck can still make it drop nothing, via the `harvestLuck.seedChanceBonus` config.
    - The Spice Rack and Spice Grinder GUIs now draw their item slots from a texture (`slot.png`) instead of plain gray squares.
    - The `gui.darkMode` client config option is now the `gui.theme` option, set to `LIGHT` or `DARK`. Each theme has its own texture folder, `textures/gui/themes/<theme>/`, holding the `background.png` and `slot.png` of the GUIs, so resource packs can restyle either one.
    - Right-click harvesting a spice plant now drops the same loot as breaking it (including the seeds, which didn't drop reliably before), while the plant stays. Datapack loot table changes and loot modifiers apply to it too.
    - With `tooltip.animateAxes` on, only the bars of flavor tooltips animate now. The numeric values show their final value right away. The option is now called "Animate Flavor Bars".
    - Spices are now discovered by having their seeds, cuttings, sapling or vine in your inventory, instead of the raw spice, since raw spices can be traded for. Discoveries you already made are kept.
    - "Found spices" are now called "discovered spices". The "Different Spices Found" statistic is now `spice_road:spices_discovered` and the criterion `spice_road:all_spices_found` is now `spice_road:all_spices_discovered`. The `/spice_road reset found_spices` command is now `reset discovered_spices`, and the `stats.foundScanIntervalTicks` server config option is now `stats.discoveryScanIntervalTicks`. Spices added by datapacks are no longer tracked.

<br>

## `0.1.0-alpha.9`
⚠️ **Contains changes that are potentially breaking.** Back up your config files and verify the `[region]` settings are the same!    
  
- **Changes:**
    - ⚠️ **POTENTIALLY BREAKING:** Config values were rebalanced, which might cause them to get reset upon updating. It's recommended you back up your config files and verify the worldgen-related settings (all settings under `[region]` in `spice_road-server.toml`) are the same.
    - Spice Groves and their satellites now have about 3x as many plants (and trees) and cover a wider area by default.
    - The Soil Analyzer now breaks `#minecraft:replaceable` blocks above a sample (like grass and flowers) as if broken by hand, instead of refusing the sample.
    - Improved textures for the Curry and Za'atar Spice Mixes, and a few other items.
    - Added new textures to replace placeholders, including for the spices Basil, Caper, Caraway, Cardamom, Dill, Fennel and Garlic.
    - Every harvest of a spice plant, vine, tree or leaf now yields exactly 1 spice, instead of 1-2 depending on the spice. How much spice you get is balanced through growth speed, fruiting leaves and ripening segments instead. The `plant.harvestYieldMultiplier` and `tree.harvestYieldMultiplier` server config options and the "Yield" line in the recipe viewer are gone, as are the `base` and `source` fields of the `spice_road:harvest_yield` loot function.
    - The Spice Trader no longer buys the raw form of spices that have a Processed Spice (it buys the processed one instead), and pays at least 4 emeralds for a Spice Mix. The trade catalog's `spice_road:spices` source gained a `prefer_processed` field and `spice_road:presets` a `min_value` field.
    - Luck now changes the spice yield by chance instead of scaling it: a harvest has a chance (the `harvestLuck.yieldBonus` config times the Luck level) to yield one extra spice per level of Luck, so up to 4 at the default Luck cap of 3. Bad Luck gives the same chance of the harvest yielding no spice at all. The `harvestLuck.yieldBonus` default is unchanged.
    - Added Sable weight tags for the following blocks and block tags: `#spice_road:drying_racks`, `#spice_road:spice_racks`, `spice_road:spice_grinder`.
    - Spice Mix tooltips (and the recipe viewer's Spice Mix presets) now show the unaveraged flavor values of the whole mix, while the bars are still scaled to the average spoonful.
    - In a Spice Mix, the weaker of two opposing flavors on the same axis (e.g. fiery and cooling) is now halved before they are added up, so mixes with opposing spices are less contradictory. Configurable with the server config option `flavor.mixOpposingFactor` (`1` disables it).
- **Fixes:**
    - Fixed order in which items are inserted into a Spice Rack when shift-clicking them inside the GUI.
    - Fixed non-fruiting Spice Tree leaves being left floating by leaf decay mods like [Leaves Be Gone.](https://modrinth.com/mod/leaves-be-gone)

<br>

## `0.1.0-alpha.8`

- **Features:**
    - Added the Soil Analyzer, which tells what spice grows in a spot. Hold right-click on a block of the `#minecraft:dirt` tag for a few seconds to take a Soil Sample, which removes the block and drops nothing. After 3 samples (each spread out from the others, but all within range of the first), it reports the Spice of the Spice Region at their center. Sneak + right-click on air or another block clears the samples.
        - Spices you haven't found yet read "Unknown spice", and regions without one read "No spice grows here".
        - In creative mode, a single instant sample is enough, and the Spice is always named, even if you haven't found it or it is above the highest Tier the analyzer can identify.
        - Protection mods can veto the block removal, and a sample is refused if the block above would pop off.
        - Configurable in the server config (`soilAnalyzer`): hold time, samples required, minimum spacing, maximum span, and the highest Tier it can identify. The common config (`soilAnalyzerItem`) can turn the item and its recipe off (recipe applies on `/reload`) and give it durability (restart required).
        - Added the "Soil Samples Taken" statistic (`spice_road:soil_samples_taken`), counting every sample
        - Added the "Soil Science" advancement for getting a reading in a region where a Spice grows, even an unknown one. This uses the new `spice_road:soil_analyzed` criterion for datapacks.
        - Recipes can be gated on the new `spice_road:feature_enabled` load condition (`neoforge:conditions` / `fabric:load_conditions`).
    - Added `/locate spice_tier <tier>`, which finds the nearest Spice Region whose Spice is of that Tier. It uses the same search radius as `/locate spice`.

<br>

## `0.1.0-alpha.7`
⚠️ **Contains changes that affect block interactions.** Any existing automated farms with epic tier spice plants will stop working!  

- **Changes:**
    - Removed harvest tool requirements. Spices that needed shears or a picking tool (clove, curry, nutmeg, caper, sesame, vanilla, saffron, wasabi) are now picked by right-clicking, with any item or an empty hand. The `#spice_road:picking_tools` item tag is gone, and `#spice_road:cutting_tools` only lists items that can cut a ripe plant as an optional shortcut, for one durability point. The `spice_road:connected_player` loot condition is gone too.
    - ⚠️ **BREAKING:** All epic spices (cinnamon, clove, nutmeg, vanilla, saffron and wasabi) now have to be hand-picked by a player. Automation like Create's Deployer can't harvest them, and breaking their plants or leaves drops none. Cinnamon bark only drops when a player strips the log.
    - Spice seeds, cuttings, saplings and leaves can now be composted, with a 30% chance per item like vanilla seeds, saplings and leaves. On NeoForge this is the `neoforge:compostables` data map, so datapacks can override it.
- **Fixes:**
    - Breaking a fully grown bush spice (basil, caper, oregano, parsley, rosemary, sage, sumac and thyme) now drops the spice. It only dropped seeds before, because the loot tables expected a growth stage that bushes never reach.
    - Flavor tooltips now measure text with exact, unrounded widths, so their bars and values stay aligned with fonts that have fractional glyph widths (e.g. from resource packs). The count-up animation also no longer restarts every frame on low frame rates.

<br>

## `0.1.0-alpha.6`
<!-- ⚠️ **Contains changes that affect world generation.** Existing chunks will not receive some of these features!  -->

- **Features:**
    - Added the Spice Trader villager, whose workstation is any Spice Rack. They trade loose spices and Spice Mix presets for emeralds and vice versa (common and uncommon tiers only). Trades are sampled from the village's climate bucket(s).
        - Each villager level has one buy offer and one sell offer, rolled from a datapack catalog at `data/<namespace>/spice_trade/*.json`. Prices come from per-tier rates in the server config (`spiceTrader`).
        - Spice Trader houses are added to vanilla plains, desert, savanna, snowy and taiga villages when a server starts, from `data/<namespace>/village_house/*.json`, with a generation chance similar to cartographers. They can be turned off in the config.
    - Wandering traders now have a small chance to sell common and uncommon spice seeds, cuttings or saplings, and the same Spice Mix presets as the Spice Trader. Each is a separate offer, with its own chance and prices in the server config (`wanderingTrader`), which can also turn them off entirely. How many entries each adds to the trader's offer pool is configurable too (`wanderingTraderPool` in the common config), to keep them findable next to other mods' offers. What they sell is loaded from `data/<namespace>/wandering_trade/*.json`.
    - Spice Racks can now be pre-stocked from a loot table and a loot seed, like chests. The loot is rolled when the rack first loads into a world (or when the container is opened or world is reloaded, for racks placed via command). The Spice Racks that generate inside villager houses will use the loot table for that specific village's climate (for example `data/spice_road/loot_table/racks/village/plains.json`).
- **Changes:**
    - Improved layouts of the custom Patchouli page types and JEI/EMI categories.
    - Fruiting spice leaves now grow about 8 times slower by default.
    - Cinnamon leaves drop saplings 3 times as often, since the tree is thin.
- **Fixes:**
    - NeoForge and Fabric loader versions are now more lenient and allow older patch versions than the project's default.
    - The Spice Grinder GUI now opens again, in item and block form. Its title color follows the client's dark mode setting, which the server wasn't able to read.
    - Harvesting or breaking a mature plant where its Spice Region doesn't support the Spice now always drops the seed, instead of leaving the player empty-handed.

<br>

## `0.1.0-alpha.5`
⚠️ **Contains breaking changes.** Existing worlds will be affected!  

- **Features:**
    - Spice Regions now work in every dimension, driven by datapacks. A Spice Dimension file at `data/<namespace>/spice_dimension/<dimension_path>.json` gives each Climate its Spices, and the Nether and the End ship as empty scaffolds, so they have no spices until a datapack fills their buckets.
        - Climates are open IDs (`spice_road:nether` and `spice_road:end` join the four existing ones). `buckets` add to or remove from a Climate's Spices (a plain list adds), and `rules` give biomes a Climate by temperature, precipitation and biome or biome tag, checked in order.
        - A biome can also be assigned a Climate with the biome tag `<namespace>:climate/<climate_path>`, which wins over the rules. Climates that a dimension doesn't list are ignored there.
        - Other settings: `surface` (`top` or `scan_down` with `start_y`, for dimensions with a ceiling or void), `allow_ponds`, `salt_offset` and `cell_scale_multiplier`.
        - Files of all datapacks are merged: buckets accumulate, rules of higher-priority packs go first, and `"replace": true` drops everything below it.
    - Spice plants, groves and Region Hearts can now generate in any dimension. Added the `no_ponds` outcome to `/spice_road admin sample_spices` for aquatic Hearts in dimensions that don't allow ponds.
    - Foods that could be seasoned but aren't can optionally lose saturation when eaten (off by default): their own saturation is multiplied by a configurable factor. If AppleSkin is installed, its tooltips show the penalized value.
    - Added new subcommands to `/spice_road reset`:
        - `/spice_road reset stats`: reset all collected statistics values to zero.
        - `/spice_road reset everything`: combination of all reset commands.
    - GUIs now have a `[?]` label in the top right corner that explains them in a few sentences. These labels can be toggled off in the client config.
    - Added placeholder textures for the Flavor Folio item, GUI background and page filler sprite.
- **Changes:**
    - ⚠️ **BREAKING:** The "participation award" is now the seasoning saturation modifier, and its range can go negative to take saturation away. Its config moved from `seasoning.participation` to `seasoning.saturationModifier`, so existing values reset to the defaults.
    - Which spice a Climate region resolves to is now picked differently, so the spices of existing Overworld regions are reshuffled.
    - Spice Maps, `/locate` and the admin commands only look at the dimension they are used in. Climate arguments of commands take any Climate; Climates of other mods are written as quoted IDs.
    - Non-hardy spices can only be planted in dimensions where some Climate Bucket has spices, unless planting restrictions are lifted in the config.
    - The `#spice_road:spice_racks`, `#spice_road:drying_racks` and `#spice_road:spice_storage` tags now also exist as item tags.
    - Updated the Flavor Folio:
        - Wrote some rudimentary entries to get the most important points across. Added default book textures, to be exchanged for custom textures shortly.
        - Item slots on the spice pages and in Spice Mix Presets work like Patchouli's own: Shift-click an item that has a page in the book to jump to it. Spice items can also be looked up from the inventory with the Patchouli lookup key.
    - The notches of the Spice Grinder GUI flavor bars are now shorter, except for every 5th one, which is longer, for easier counting.
- **Fixes:**
    - GUI backdrops are no longer dimmed two times.
    - Patchouli spice profile pages now correctly show the processed spice when available.
    - Improved alignment for the spice profile tooltip, in different client config constellations.
    - Filling and emptying order for spice rack slots is now 1->8 instead of 4->1, 8->5.
    - JEI and EMI now show every spice rack and drying rack wood type's recipe (11 each).

<br>

## `0.1.0-alpha.4`
⚠️ **Contains breaking changes.** Existing worlds will be affected!  
- **Features:**
    - Added some more original textures to replace their placeholders. Spice Mixes are now fully textured.
    - Added JEI and EMI categories (each can be hidden via client config):
        - Spice Profile: the flavor of every spice and Spice Mix preset, including datapack-added ones.
        - Spice Origin: each spice's tier, climate, whether it's hardy or region-bound, yield, plant, harvest action and tool, and seasons.
        - Drying: every Drying Rack recipe, with result chances and the drying time with and without heat.
    - Added the Spice Rack in every vanilla wood variant (crafted from 6 slabs around an iron ingot), which stores 8 stacks of spices and spice mixes and shows them off in a fancy way.
        - Has three models for when it is placed on the floor, on a wall or on a ceiling, and doesn't need a supporting block.
        - Right-click with a spice or spice mix to put it in, with an empty hand to open the GUI.
        - Hoppers and pipes can fill and empty it from any side, and a comparator reads how full it is.
        - Items it accepts can be extended with the `#spice_road:spice_rack_storable` item tag.
        - The Spice Grinder takes spices from nearby racks (`#spice_road:spice_racks` is part of `#spice_road:spice_storage`).
        - Configurable item display and item render distance on the client.
    - Added the Drying Rack in every vanilla wood variant, like the Spice Rack. The wood is taken from the slab in the bottom center of the recipe, and the rack's model uses that wood's planks.
        - Slabs of other woods, like modded ones, make the oak rack. Both racks are crafted from any slab in `#minecraft:wooden_slabs`.
        - The recipes use the type `spice_road:crafting_wood_rack`, a shaped recipe whose `variants` map each slab to the rack it makes.
        - All Drying Racks are in the `#spice_road:drying_racks` block tag.
    - The Spice Grinder can now be placed by sneaking and right-clicking any face of a block, in one of 4 rotations. It always stands on the block below its spot, which only needs to support its center (so fences and walls work too).
        - Placing keeps the run in progress, and right-clicking it opens the same GUI. Sneak with empty hands to pick it up again.
        - Only one player can use it at a time, and it drops itself with its run when broken or when its support is removed.
    - Added `dried_star_anise` and made holiday spice mix require it over raw Star Anise.
    - Added advancements:
        - Molcajete: craft a Spice Grinder. This is now the parent of advancements that require applying seasonings.
        - Where the Pepper Grows: have every raw spice in your inventory at least once. Added the criterion `spice_road:all_spices_found` for datapacks. Spices added to `#spice_road:spices/raw` by a datapack are included (and are the ones counted by the "Different Spices Found" statistic as well).
        - Nice Rack: fill a Spice Rack with full stacks. Added the criterion `spice_road:spice_rack_filled` for datapacks.
        - Mix-and-Match: craft a Spice Mix. Added the criterion `spice_road:spice_mix_crafted` for datapacks.
        - Made advancements grant experience points relative to the difficulty.
    - Added the (unfinished) Flavor Folio, an in-game guide book (requires the optional mod [Patchouli](https://modrinth.com/mod/patchouli)). Craft it from a book and any spice.
        - Has a page for every spice with its tier, climate, yield, plant and harvest, a flavor bar chart and whether you have found it yet, plus articles on the Drying Rack, Spice Rack, Spice Grinder and Spice Mixes.
        - Resource packs can add entries or translate the book, in `assets/spice_road/patchouli_books/flavor_folio/<locale>/`.
        - Added the Patchouli page types `spice_road:spice_info`, `spice_road:spice_profile`, `spice_road:drying_recipe`, `spice_road:mix_preset` and `spice_road:block_tag` for use in any Patchouli book.
    - Added the `/spice_road` command:
        - `reset found_spices` and `reset unlocked_cells` make you forget your own progress and zero its statistic, after a click-to-confirm. Operators can name another player. The server config option `commands.allowPlayerReset` can turn it off for everyone else.
        - `admin give_map <player> spice|tier|climate <value>` gives a player a Spice Map, located from where they stand at the time of running the command.
        - `admin toggle_cheat_mode` gives the operator unlimited spices in the Spice Grinder until the server stops.
        - `admin sample_spices [<radius>] [tier|climate|spice <value>]` surveys the Spice Regions around the operator and lists how many Region Hearts each spice got, plus how many regions are spiceless or barren, for balancing worldgen. The server config has a maximum radius and a time limit under `commands`.
- **Changes:**
    - ⚠️ **BREAKING:** The Drying Rack `spice_road:drying_rack` is replaced by one block per vanilla wood type, e.g. `spice_road:oak_drying_rack`. Existing racks in worlds disappear.
    - Spice Grinder doesn't consume spices anymore when player is in creative mode.
    - Spice Grinder GUI movement buttons have two warning colors now; yellow and red, with configurable steps-left-thresholds.
    - The Spice Grinder GUI shows the name the Grinder was renamed to, also while it is placed and picked back up.
    - Added the client config option `tooltip.showBars` (on by default) to hide the progress bars and brackets of spice profile tooltips, leaving only the flavor labels (and values, if enabled).
- **Fixes:**
    - Dried spices are now correctly used in the Spice Mix recipes.
    - `#spice/peppercorns` tag now correctly uses Dried Long Pepper.
    - JEI and EMI now tell Spice Mixes with different contents apart.
- **Known issues:**
    - The Patchouli guide book has practically no content yet.
    - Layout for the JEI/EMI plugin elements isn't very good yet.

<br>

## `0.1.0-alpha.3`
⚠️ **Contains breaking changes.** Existing worlds will be affected!  
- **Features:**
    - Added Spice Mix, which combines a jar (new item) with up to 8 spices in any configuration.
        - Added datapack-provided spice mix presets with a custom name and texture and JEI/EMI recipe.
            - Preset ingredients may be item tags (e.g. `spice_road:spice/cinnamon`), of which any combination of members counts.
        - Added 12 default spice mix presets (look up ingredients with JEI/EMI): bengali, biryani, cajun, curry, holiday, mediterranean, mexican, persian, pumpkin_spice, ras_el_hanout, salad, zaatar.
    - ⚠️ **BREAKING:** Added 6 new spices (spice regions in existing worlds will change):
        - Bushes: basil (temperate), oregano (arid), parsley (temperate).
        - Crops: garlic (temperate), sesame (tropical).
        - Trees: tonka (tropical).
    - Added the Drying Rack, which dries up to 2 items at once (one per side) into processed spices and more.
        - Dries faster while heated, by a heat source block next to it (`#spice_road:heat_sources`) or in a hot biome (`#spice_road:drying_always_heated`, the nether by default).
        - Right-click the left or right half to hang an item up or take one off (sneak with an empty hand for the input). Hoppers and pipes feed the left and right sides from the left and right, share the load from the top, front and back, and extract from below.
        - A redstone signal pauses it and a comparator reads its progress.
        - Added the `items_dried` statistic and the Hang Out to Dry advancement.
        - Has an input, an output and a secondary output per side. Drying recipes (`spice_road:drying`) can yield a second item, each with its own chance.
        - Default recipes include turning raw spices into processed spices, and bleaching dyes to make them brighter.
        - Configurable speed multipliers, sounds and particles.
    - Added 5 new processed spices, each with a drying recipe (longer for rarer spices): dried_clove, dried_long_pepper, dried_mustard, dried_nutmeg, dried_tonka.
        - Moved spice profile from the raw/fresh spices to their new dried/processed spice counterparts.
    - Added some more original textures to replace their placeholders.
    - Added optional GUI dark mode (can be enabled via client config).
- **Changes:**
    - Edited Spice Grinder GUI:
        - Adjusted layout to be more spacious, cohesive and hopefully more intuitive.
        - Added scroll bar to spice ingredient list.
        - Added notches to the spice profile value bars that can help estimate how many steps are left.
        - Added colored outlines around the movement buttons.
        - Added and improved sound effects when adding and removing spices and moving on the board.
        - Improved board cell sprites.
        - Better area for info and warning messages.
    - Reworked some more textures.
    - Rebalanced some spice profile values.

<br>

## `0.1.0-alpha.2`
⚠️ **Contains breaking changes.** Existing worlds will be affected!  
- **Features:**
    - Added Spice Grinder item to season any food items, up to 64 at a time.
        - Roguelite Mechanic involving a 9x9 board of cells that can apply positive effects (boons) or negative effects (banes). Cell positions are pseudo-random, seeded by the input food item, meaning every food has its own board.
        - Movement on the board costs spice profile points, depending on the movement direction.
        - Cells in the outer rings have better effects but cost more to unlock.
        - Unlocked cells are stored on the server, giving a nice sense of progression and repeatability.
    - When seasoned foods are eaten, additionally to their Spice-Grinder-acquired effects, their saturation will receive a boost depending on how many different kinds of spices were used (configurable).
        - Added a config option to add an overcap to the player saturation, so that the saturation boosts aren't wasted. Since this is a mixin and may potentially cause issues with other mods, it can be turned off.
        - If [AppleSkin](https://modrinth.com/mod/appleskin) is installed, its tooltips include the saturation boost of seasoned foods. The hunger bar above the toolbar unfortunately still shows the base value, as adding compatibility for that isn't as straightforward.
    - Added mod icon for in-game mod list.
    - Added spiceless regions with a configurable chance percentage (15% by default).
    - Added water surface decorations to spice ponds. Currently only includes lily pads. May be extended by datapacks to add other lily-pad-like blocks.
    - Rare spice maps now also spawn in shipwreck map chests, desert pyramids, pillager outposts, and woodland mansions. They are slightly more common than epic tier maps.
    - Added textures for the spice plants `Nigella` and `Safflower`.
    - The potion effects Luck and Bad Luck now affect spice drops: each level (capped at 3, configurable) scales the spice yield and the seed drop chance of every player harvest by 15% (also configurable). Guaranteed seed drops are unaffected.
    - Added recipes for the pots from [Botany Pots](https://modrinth.com/mod/botany-pots) and [Botany Trees](https://modrinth.com/mod/botany-trees) as well as the Garden Cloche from [Immersive Engineering](https://modrinth.com/mod/immersiveengineering), so they can be used to grow hardy spices (common and uncommon tiers). They can each be turned off in the new common config file. Applies on `/reload` or restart.
- **Changes:**
    - ⚠️ **BREAKING:** the spice plant and spice tree harvest yield multipliers now also apply to broken plants, vines and leaves, instead of only to right-click harvests. Existing loot tables of other packs that overwrite spice break drops need to use the new `spice_road:harvest_yield` loot function.
    - Fractional harvest yields of spice plants and vines are now rounded up or down at random, like on spice trees.
    - ⚠️ **BREAKING:** renamed `curry_leaf` to just `curry`.
    - Aquatic rhizomes now have a 2-block tall model, so they poke outside their water block.
    - Spice crops and rhizomes now drop seeds based on the tier and a configurable chance.
    - Reordered creative mode tab items.
    - Adjusted a whole bunch of textures.
    - Adjusted many default config values, especially regarding worldgen.
    - Tweaked amounts and sizes of spice ponds and satellite ponds generating, especially in arid biomes.
    - Rebalanced loot generation.
    - (Debug mode) improved F3 spice heart directions.
- **Fixes:**
    - Bonemealing vines outside their "natural randomTick" coords is now possible.
    - Vine-type spice trees growing on the same spot as other trees no longer generate floating vines.
    - Spice crop hitboxes now have a 14x14 footprint.
    - Spice bush hitboxes now start higher.
    - Spice bush with out-of-range age property (like when cycling it with the debug stick) no longer crashes the game.
    - Random errors & warnings: missing refmap, implicit config long->int cast, duplicate `spice_road.png` file.

<br>

## `0.1.0-alpha.1`
Features:
- Items/Blocks:
	- 36 spice plants of types tree, bush, vine, flower_patch, crop, rhizome.
    	- Spices are sourced from tree bark, fruiting leaves, bushes and vines, mature flower crops or spice crops, or rhizomes (of which some need to be grown in still or flowing water (configurable)).
    	- Harvesting can range from plainly picking them by clicking or breaking them, to requiring a harvesting tool, to entirely preventing automated harvesting for some of the highest tier spices (configurable).
    - Fancy and configurable tooltip that shows spice rarity and profile values.
- Worldgen:
	- Generate spice regions with a configurable size and rarity distribution, which pick which kind of spices will be native to that area. Biome climate will then further decide which kinds of spice plants can be randomly picked from.
	- Highly configurable worldgen, with sensible defaults for singleplayer and multiplayer.
	- Worldgen features for generating spices (spice patches, spice ponds, spice trees, spice satellite patches & groves).
	- Rare loot chests (shipwrecks, desert pyramids, pillager outposts, woodland mansion) have a chance to contain epic tier spice maps (configurable).
	- `/locate spice` and `/locate spice_climate` to find naturally generating spice groves.
- Crafting:
	- Crafting any food item with one or more spice items as the ingredients will sum up the spice values and apply them to the resulting food item.
	- Spices can currently only be applied via crafting, the Spice Grinder is not yet implemented.
- Trade:
	- Cartographers sell spice maps with the tier roughly equivalent to the Villager's tier (configurable).
- Advancements:
	- Everything Baguette: Buff yourself by eating a loaf of bread with every flavor axis close to maxed out in either direction.
	- Pie Purist: Feast on a pumpkin pie seasoned with cinnamon, nutmeg, ginger and cloves.
- Data components:
    - `spice_profile`: Holds an object which contains the 8 accumulated bipolar spice axis double values.  
      For example, on the `heat_cooling` axis, positive values contribute to heat, while negative ones contribute to cooling.
        - Spice profiles can be added via datapacks, to add items from other mods as valid spices with their own unique values.
        	- For the spice ingredients, the spice profile is not stored as a data component, but resolved using a registry at runtime, so that the datapack-added spices can stay compatible.
	- `flavor_contributors`: List of items that contributed to the values in `spice_profile`. Used for advancement triggers and max spices-of-type config.
- Compatibility:
	- Supports most other mod's recipe types that extend the default ones.
	- Supports Farmer's Delight pots and cutting boards, so spice_profile components get summed and carry over.
	- Supports Cooking For Blockheads' oven and toaster, so spice_profile components carry over.
	- Supports Sable global coordinate resolution, so spice regions can properly gate growth on sublevels.
	- Supports Serene Seasons season tags, to make all crops work with the season system.
- Debug:
	- Adds F3 overlay lines when the mod was compiled in debug mode that show the current spice climate, type, grove location and distance, and final worldgen seed.
	- Sensible log messages to debug runtime issues with the mod.

Known issues:
- Textures are currently mostly a mix of placeholders and unfinished programmer art.
- Water-dependent rhizomes should poke out of the water with their flowering parts.
- Seed/cutting drops are inconsistent.
- Amount of applications of the same kind of spice is currently uncapped.


<br>
