This library is for modifying baked models with overlays, sprite replacement, tinting, and UV modulo (for example, to use a single tile texture for a Fusion connected texture overlay.)

Usage
=======

```java
ModelModifierRegistry.register("minecraft:stone", new ModelModifier.Builder()
    .addOperation(new ModelModifier.Operation.Builder()
            .matchSprite(ResourceLocation.parse("minecraft:block/stone"))
            .overlaySprite(ResourceLocation.parse("your_mod_id:block/stone_overlay"))
            .overlayTintIndex(0)
            .build())
    .build());
```

This is a basic example of a tinted overlay on a block. The mod automatically sets the block to have a cutout rendering pass and the overlay quads are drawn on the cutout pass. Then just add a block/item color handler to the block. You can modify existing blocks with this, as long as you ensure that they would exist at the provided registry key, and it applies to all variants of the block currently, variant matching will be added later.

The available operation methods:

* .matchSprite(ResourceLocation spriteLoc)/.matchSprites(List\<ResourceLocation\> spriteLocs) - Match a single sprite or a list of sprites.
* .matchDirection(Direction dir)/.matchDirections(List\<Direction\> dir) - Match a single direction or list of directions.
* .overlaySprite(ResourceLocation spriteLoc) - Adds an overlay sprite.
* .replaceSprite(ResourceLocation spriteLoc) - Replace the matched sprite(s) with the supplied sprite
* .uvModX(float)/.uvModY(float) - Modulo settings for replacement sprite, 0.0f is no modulo applied.
* .uvModXOverlay(float)/.uvModYOverlay(float) - Modulo settings for overlay sprite, 0.0f is no modulo applied.
* .tintIndex(int) - sets the tint index of the matched quads, including if the sprite is replaced.
* .overlayTintIndex(int) - sets the tint index of the overlay quads