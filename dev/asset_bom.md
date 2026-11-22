# Asset BOM

Assets that are placeholders or still missing, to be made by hand.  
Placeholders come from the script in `tools/create_placeholder_texture/`.

## Psychrometer, GUI slots and Spice Trader

| Path (under `common/src/main/resources/assets/spice_road/`) | Size | Status | Used for |
| :-- | :-- | :-- | :-- |
| `textures/item/dry_psychrometer.png` | 16x16 | Placeholder | The Dry Psychrometer: two parallel thermometers, one wrapped in dry cloth. |
| `textures/item/soaked_psychrometer.png` | 16x16 | Placeholder | The Soaked Psychrometer: the same, with the cloth wet and dripping (could be animated). |
| `textures/gui/spice_grinder/slot.png` | 18x18 | Placeholder, matches the old flat look | Item slot (16x16 item area plus 1 px border) of the Spice Rack and Spice Grinder GUIs, light mode. |
| `textures/gui/spice_grinder/slot_dark.png` | 18x18 | Placeholder | The same, dark mode. |
| `sounds/entity/villager/work_spice_trader*.ogg` | - | Missing | The Spice Trader working at its rack. Until it exists, `entity.villager.work_spice_trader` in `sounds.json` plays vanilla composter and berry bush sounds. |
| `sounds/item/psychrometer/finish_measuring.ogg` | - | Missing | A Psychrometer finishing a reading. Until it exists, `item.psychrometer.finish_measuring` in `sounds.json` plays vanilla amethyst chime. |

## Flavor Folio

| Path (under `common/src/main/resources/assets/spice_road/`) | Size | Status | Used for |
| :-- | :-- | :-- | :-- |
| `textures/item/flavor_folio.png` | 16x16 | Placeholder | The book item. |
| `textures/gui/flavor_folio/book.png` | 512x256 | Placeholder | Custom book GUI. |

## Flavor Folio articles

Every entry containing a red `TODO` needs its text written. Spice entries are in `en_us/entries/spices/<tier>/`, the rest in `en_us/entries/{basics,exploration,mechanics,grinder_minigame}/`. See `dev/flavor_folio_pages.md`.
