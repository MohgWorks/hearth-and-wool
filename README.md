# Hearth & Wool

Warm drinks, wool clothes and Fur Lining that work with the vanilla **Freezing** effect from Minecraft 26.4. For **Fabric** and **NeoForge**.

No temperature meter and no new survival system. It hooks into Freezing the way vanilla already handles it, so it sits fine next to bigger mods.

![Wool outfits around a campfire](docs/screenshots/1-cozy-outfits.jpg)

## Features

### Fur Lining
In vanilla 26.4, one piece of leather armor makes you immune to Freezing. That's useless once you're in diamond or netherite.

- Craft **Fur Lining** from 2 rabbit hide + 1 wool, or 1 leather + 1 wool.
- Put any armor piece and a Fur Lining in a crafting grid. You get the same piece back, **Fur-Lined**. Enchantments, trims, dye and durability stay.
- A Fur-Lined piece counts as freeze-proof, like leather. One lined boot is enough.
- A grindstone takes the lining off and gives it back (it also removes enchantments, as a grindstone always does).

### Warm drinks and the Warmth effect
Fill a **Mug** (3 bricks, like a bowl, makes 2) from water, then heat it in a furnace, smoker or campfire.

| Drink | Recipe (shapeless) | Food | Effect |
|---|---|---|---|
| Mug of Hot Water | cooked Mug of Water | | Warmth 0:30 |
| Hot Cocoa | hot water, cocoa beans, sugar, milk bucket | 4 | Warmth 3:00 |
| Spiced Cider | hot water, apple, sweet berries | 3 | Warmth 2:00, Regeneration 0:05 |
| Pine Needle Tea | hot water, 2 spruce leaves | 1 | Warmth 4:00 |
| Honey Milk | hot water, honey bottle, milk bucket | 3 | Warmth 2:00, cures Slowness |

Every drink cures Freezing right away and leaves your other effects alone (milk wipes everything). While **Warmth** lasts you can't freeze, powder snow doesn't build up the meter, new Freezing effects don't land, and the freeze meter thaws 3 times as fast. Drinks stack to 16 and give the mug back. Hot Cocoa and Honey Milk turn up in igloo and snowy village chests.

### Wool clothing
| Piece | Armor | Recipe |
|---|---|---|
| Knit Beanie | 1 | 5 wool (helmet shape) |
| Wool Sweater | 2 | 8 wool (chestplate shape) |
| Wool Trousers | 1 | 7 wool (leggings shape) |
| Fur Boots | 1 | 2 wool, 2 rabbit hide, 2 leather |
| Wool Scarf | 0, head slot | 3 wool, 2 string |

Every piece is freeze-proof. Beanie, sweater, trousers and scarf can be dyed in a crafting grid, like leather. **Cozy set bonus:** with 3 or more pieces on and a lit campfire within 4 blocks, natural health regeneration is twice as fast.

### Advancements
Toasty (drink something warm while Freezing), Dressed for the Weather (wear the full wool set), Lined Up (fur-line a netherite chestplate).

## For pack makers
- Freeze-proof wool is in the vanilla tag `minecraft:freeze_immune_wearables`.
- The lining recipe is data driven: `hearthandwool:fur_lining` recipe type with a `lining` ingredient.
- Tags: `hearthandwool:warm_drinks`, `hearthandwool:cozy_clothing` (counts for the set bonus).

## Requirements
- Minecraft 26.4 or 26.4.1, Java 25
- Fabric Loader 0.20.1+ with Fabric API, or NeoForge 26.4.1.0-beta+
- Install on both the server and the client.

## Building
```
./gradlew build
```
Jars land in `fabric/build/libs` and `neoforge/build/libs`. `tools/make_textures.py` and `tools/make_data.py` regenerate the textures and JSON.

## License
MIT. Made by MohgWorks.
