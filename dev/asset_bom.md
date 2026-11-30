# Asset BOM

Assets that are placeholders or still missing, to be made by hand.  
Placeholders come from the script in `tools/create_placeholder_texture/`.

## Psychrometer, GUI slots and Spice Trader

| Path (under `common/src/main/resources/assets/spice_road/`) | Size | Status | Used for |
| :-- | :-- | :-- | :-- |
| `sounds/entity/villager/work_spice_trader*.ogg` | - | Missing | The Spice Trader working at its rack. Until it exists, `entity.villager.work_spice_trader` in `sounds.json` plays vanilla composter and berry bush sounds. |
| `sounds/item/psychrometer/finish_measuring.ogg` | - | Missing | A Psychrometer finishing a reading. Until it exists, `item.psychrometer.finish_measuring` in `sounds.json` plays vanilla amethyst chime. |

## Collapsed Wheelbarrow

| Path | Size | Status | Used for |
| :-- | :-- | :-- | :-- |
| `assets/spice_road/textures/item/spice_pottery_sherd.png` | 16x16 | Placeholder | The Spice Pottery Sherd item. |
| `assets/spice_road/textures/entity/decorated_pot/spice_pottery_pattern.png` | 16x16 | Placeholder | The pattern on a Decorated Pot made with the sherd. |
| `data/spice_road/structure/collapsed_wheelbarrow/plains.nbt` | - | Needs re-save | Re-save without tall grass (a vanilla processor can't decay both halves consistently). |

## Flavor Folio

| Path (under `common/src/main/resources/assets/spice_road/`) | Size | Status | Used for |
| :-- | :-- | :-- | :-- |
| `textures/item/flavor_folio.png` | 16x16 | Placeholder | The book item. |
| `textures/gui/flavor_folio/book.png` | 512x256 | Placeholder | Custom book GUI. |

## Flavor Folio articles

Every entry containing a red `TODO` needs its text written. Spice entries are in `en_us/entries/spices/<tier>/`, the rest in `en_us/entries/{basics,exploration,mechanics,grinder_minigame}/`. See `dev/flavor_folio_pages.md`.
