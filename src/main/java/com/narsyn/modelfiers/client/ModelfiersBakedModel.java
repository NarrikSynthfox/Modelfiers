package com.narsyn.modelfiers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.narsyn.modelfiers.Modelfiers;
import com.narsyn.modelfiers.api.ModelModifier;
import com.narsyn.modelfiers.api.ModelModifierRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.extensions.IBakedModelExtension;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import net.minecraft.util.RandomSource;

import java.util.*;

public class ModelfiersBakedModel implements BakedModel, IBakedModelExtension {
    public final ModelModifier modifier;
    public final BakedModel delegate;
    public final String registeredId;

    public ModelfiersBakedModel(BakedModel delegate, String modelId) {
        this.delegate = delegate;
        this.registeredId = modelId;
        modifier=ModelModifierRegistry.get(modelId);
    }

    @Override
    public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
        List<BakedQuad> originalQuads = delegate.getQuads(state, side, rand);
        return modifyQuads(originalQuads, null);
    }
    @Override
    public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource rand, @NotNull ModelData data, RenderType renderType) {
        List<BakedQuad> originalQuads = delegate.getQuads(state, side, rand, data, renderType);
        return modifyQuads(originalQuads, renderType);
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        ChunkRenderTypeSet original = delegate.getRenderTypes(state, rand, data);
        if(!modifier.hasOverlay()){
            return original;
        }
        return ChunkRenderTypeSet.union(
                ChunkRenderTypeSet.of(RenderType.cutout()),
                original
        );
    }

    @Override
    public List<RenderType> getRenderTypes(ItemStack itemStack, boolean fabulous){
        List<RenderType> original = delegate.getRenderTypes(itemStack, fabulous);
        if(!modifier.hasOverlay()){
            return original;
        }
        if(!original.contains(RenderType.cutout()))
            original.add(RenderType.cutout());
        return original;
    }

    @Override
    public BakedModel applyTransform(ItemDisplayContext transformType, PoseStack poseStack, boolean applyLeftHandTransform){
        return delegate.applyTransform(transformType, poseStack, applyLeftHandTransform);
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data){
        return delegate.getModelData(level, pos, state, data);
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data){
        return delegate.getParticleIcon(data);
    }

    @Override
    public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous){
        return delegate.getRenderPasses(stack, fabulous);
    }
    public @NotNull List<BakedQuad> modifyQuads(List<BakedQuad> originalQuads, @Nullable RenderType renderType){
        List<BakedQuad> modified = new ArrayList<>();
        List<ModelModifier.Operation> ops=modifier.operations();
        Set<ResourceLocation> spritesInOps = modifier.spritesInOps();
        for (BakedQuad quad : originalQuads) {
            TextureAtlasSprite sprite = quad.getSprite();
            ResourceLocation spriteLoc = sprite.contents().name();
            for (ModelModifier.Operation op : ops) {
                EnumSet<Direction> directionList = EnumSet.noneOf(Direction.class);
                if(!(op.matchDirection()==null || op.matchDirection().isEmpty())) {
                    directionList.addAll(op.matchDirection());
                }

                if (op.matchSprites().stream().anyMatch(s -> s.equals(spriteLoc))) {
                    if(op.replaceSprite()==null){
                        BakedQuad tinted = createTintedQuad(quad, op, directionList);
                        if(!modifier.hasOverlay()){
                            modified.add(tinted);
                        } else {
                            TextureAtlasSprite overlaySprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(op.overlaySprite());
                            BakedQuad overlay = createOverlayQuad(quad, op, overlaySprite, directionList);
                            if(renderType==null){
                                modified.add(tinted);
                                modified.add(overlay);
                            }
                            else{
                                if(renderType!=RenderType.cutout()){
                                    modified.add(tinted);
                                }else{
                                    modified.add(overlay);
                                }
                            }
                        }
                    }else{
                        TextureAtlasSprite replaceSprite= Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(op.replaceSprite());
                        BakedQuad replace = createReplaceQuad(quad, op, replaceSprite, directionList);
                        if(!modifier.hasOverlay()){
                            modified.add(replace);
                        }else {
                            TextureAtlasSprite overlaySprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(op.overlaySprite());
                            BakedQuad overlay = createOverlayQuad(quad, op, overlaySprite, directionList);
                            if(renderType==null){
                                modified.add(replace);
                                modified.add(overlay);
                            }
                            else{
                                if(renderType!=RenderType.cutout()){
                                    modified.add(replace);
                                }else{
                                    modified.add(overlay);
                                }
                            }
                        }
                    }
                }
                else{
                    if(!spritesInOps.contains(spriteLoc))
                        modified.add(quad);
                }
            }
        }
        return modified;
    }

    public BakedQuad createTintedQuad(BakedQuad quad, ModelModifier.Operation op, EnumSet<Direction> directions) {
        Direction quadDirection=quad.getDirection();
        int tintIndex=-1;
        if(op.tintIndex()!=null) tintIndex=op.tintIndex();
        if(directions.contains(quadDirection) || directions.isEmpty()){
            return new BakedQuad(
                    quad.getVertices().clone(),
                    tintIndex,
                    quad.getDirection(),
                    quad.getSprite(),
                    quad.isShade()
            );
        }else{
            return quad;
        }
    }

    public BakedQuad createReplaceQuad(BakedQuad original, ModelModifier.Operation op, TextureAtlasSprite overlaySprite, EnumSet<Direction> directions) {
        Direction quadDirection=original.getDirection();
        int tintIndex=-1;
        float uvModX=0.0f;
        float uvModY=0.0f;
        if(op.tintIndex()!=null) tintIndex=op.tintIndex();
        if(op.uvModX()!=null) uvModX=op.uvModX();
        if(op.uvModY()!=null) uvModY=op.uvModY();
        if(!directions.contains(quadDirection) && !directions.isEmpty()){
            return original;
        }else{
            int[] vertices = original.getVertices().clone();
            TextureAtlasSprite originalSprite = original.getSprite();

            for (int i = 0; i < 4; i++) {
                int base = i * 8;

                float x = Float.intBitsToFloat(vertices[base]);
                float y = Float.intBitsToFloat(vertices[base + 1]);
                float z = Float.intBitsToFloat(vertices[base + 2]);

                vertices[base]     = Float.floatToRawIntBits(x);
                vertices[base + 1] = Float.floatToRawIntBits(y);
                vertices[base + 2] = Float.floatToRawIntBits(z);
                float u = Float.intBitsToFloat(vertices[base + 4]);
                float v = Float.intBitsToFloat(vertices[base + 5]);
                float u0 = originalSprite.getU0();
                float v0 = originalSprite.getV0();
                float u1 = originalSprite.getU1();
                float v1 = originalSprite.getV1();
                float normalizedU = ((u - u0) / (u1 - u0));
                float normalizedV = ((v - v0) / (v1 - v0));
                if(uvModX!=0.0f) normalizedU%=uvModX;
                if(uvModY!=0.0f) normalizedV%=uvModY;
                float newU = overlaySprite.getU(normalizedU);
                float newV = overlaySprite.getV(normalizedV);
                vertices[base + 4] = Float.floatToRawIntBits(newU);
                vertices[base + 5] = Float.floatToRawIntBits(newV);
            }

            return new BakedQuad(
                    vertices,
                    tintIndex,
                    original.getDirection(),
                    overlaySprite,
                    original.isShade()
            );
        }
    }


    public BakedQuad createOverlayQuad(BakedQuad original, ModelModifier.Operation op, TextureAtlasSprite overlaySprite, EnumSet<Direction> directions) {
        Direction quadDirection=original.getDirection();
        int tintIndex=-1;
        float uvModX=0.0f;
        float uvModY=0.0f;
        if(op.uvModXOverlay()!=null) uvModX=op.uvModXOverlay();
        if(op.uvModYOverlay()!=null) uvModY=op.uvModYOverlay();
        if(op.overlayTintIndex()!=null) tintIndex=op.overlayTintIndex();
        if(!directions.contains(quadDirection) && !directions.isEmpty()){
            return original;
        }else{
            int[] vertices = original.getVertices().clone();
            TextureAtlasSprite originalSprite = original.getSprite();

            for (int i = 0; i < 4; i++) {
                int base = i * 8;

                float x = Float.intBitsToFloat(vertices[base]);
                float y = Float.intBitsToFloat(vertices[base + 1]);
                float z = Float.intBitsToFloat(vertices[base + 2]);

                vertices[base]     = Float.floatToRawIntBits(x);
                vertices[base + 1] = Float.floatToRawIntBits(y);
                vertices[base + 2] = Float.floatToRawIntBits(z);
                float u = Float.intBitsToFloat(vertices[base + 4]);
                float v = Float.intBitsToFloat(vertices[base + 5]);
                float u0 = originalSprite.getU0();
                float v0 = originalSprite.getV0();
                float u1 = originalSprite.getU1();
                float v1 = originalSprite.getV1();
                float normalizedU = (u - u0) / (u1 - u0);
                float normalizedV = (v - v0) / (v1 - v0);
                if(uvModX!=0.0f) normalizedU%=uvModX;
                if(uvModY!=0.0f) normalizedV%=uvModY;
                float newU = overlaySprite.getU(normalizedU);
                float newV = overlaySprite.getV(normalizedV);
                vertices[base + 4] = Float.floatToRawIntBits(newU);
                vertices[base + 5] = Float.floatToRawIntBits(newV);
            }

            return new BakedQuad(
                    vertices,
                    tintIndex,
                    original.getDirection(),
                    overlaySprite,
                    original.isShade()
            );
        }
    }

    @Override public boolean useAmbientOcclusion() { return delegate.useAmbientOcclusion(); }
    @Override public boolean isGui3d() { return delegate.isGui3d(); }
    @Override public boolean usesBlockLight() { return delegate.usesBlockLight(); }
    @Override public boolean isCustomRenderer() { return delegate.isCustomRenderer(); }
    @Override public @NotNull TextureAtlasSprite getParticleIcon() { return delegate.getParticleIcon(); }
    @Override public @NotNull ItemTransforms getTransforms() { return delegate.getTransforms(); }
    @Override public @NotNull ItemOverrides getOverrides() { return delegate.getOverrides(); }
}