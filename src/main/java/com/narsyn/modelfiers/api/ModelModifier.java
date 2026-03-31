package com.narsyn.modelfiers.api;

import net.minecraft.ResourceLocationException;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public record ModelModifier(List<Operation> operations, boolean hasOverlay) {

    public record Operation(
            List<ResourceLocation> matchSprites,
            ResourceLocation overlaySprite,
            ResourceLocation replaceSprite,
            Float uvModX,
            Float uvModY,
            Float uvModXOverlay,
            Float uvModYOverlay,
            Integer overlayTintIndex,
            Integer tintIndex,
            List<Direction> matchDirection
    ) {

        public static class Builder {
            private List<ResourceLocation> matchSprites;
            private ResourceLocation overlaySprite;
            private ResourceLocation replaceSprite;
            private Float uvModX;
            private Float uvModY;
            private Float uvModXOverlay;
            private Float uvModYOverlay;
            private Integer overlayTintIndex;
            private Integer tintIndex;
            private List<Direction> matchDirection;

            public Builder matchSprites(List<ResourceLocation> matchSprites) {
                this.matchSprites = matchSprites;
                return this;
            }
            public Builder matchSprite(ResourceLocation matchSprite) {
                this.matchSprites = List.of(matchSprite);
                return this;
            }

            public Builder overlaySprite(ResourceLocation overlaySprite) {
                this.overlaySprite = overlaySprite;
                return this;
            }

            public Builder replaceSprite(ResourceLocation replaceSprite) {
                this.replaceSprite = replaceSprite;
                return this;
            }

            public Builder uvModX(Float uvModX) {
                this.uvModX = uvModX;
                return this;
            }

            public Builder uvModY(Float uvModY) {
                this.uvModY = uvModY;
                return this;
            }

            public Builder uvModXOverlay(Float uvModX) {
                this.uvModXOverlay = uvModX;
                return this;
            }

            public Builder Overlay(Float uvModY) {
                this.uvModYOverlay = uvModY;
                return this;
            }

            public Builder overlayTintIndex(Integer overlayTintIndex) {
                this.overlayTintIndex = overlayTintIndex;
                return this;
            }

            public Builder tintIndex(Integer tintIndex) {
                this.tintIndex = tintIndex;
                return this;
            }

            public Builder matchDirection(List<Direction> matchDirection) {
                this.matchDirection = matchDirection;
                return this;
            }

            public Builder matchDirection(Direction matchDirection) {
                this.matchDirection = List.of(matchDirection);
                return this;
            }

            public Operation build() {
                return new Operation(matchSprites, overlaySprite, replaceSprite, uvModX, uvModY, uvModXOverlay, uvModYOverlay, overlayTintIndex, tintIndex, matchDirection);
            }
        }
    }
    public Set<ResourceLocation> spritesInOps(){
        Set<ResourceLocation> sprites = new java.util.HashSet<>();
        for(Operation op: this.operations()){
            sprites.addAll(op.matchSprites());
        }
        return sprites;
    }
    public static class Builder {
        private final List<Operation> operations = new ArrayList<>();
        private boolean usesOverlay = false;
        public Builder addOperation(Operation op) {
            operations.add(op);
            if(op.overlaySprite!=null){
                usesOverlay=true;
            }
            return this;
        }

        public ModelModifier build() {
            return new ModelModifier(List.copyOf(operations), usesOverlay);
        }
    }

}