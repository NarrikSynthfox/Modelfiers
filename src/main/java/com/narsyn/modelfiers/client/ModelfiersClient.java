package com.narsyn.modelfiers.client;

import com.narsyn.modelfiers.Modelfiers;
import com.narsyn.modelfiers.api.ModelModifierRegistry;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.util.Map;

@Mod(value = Modelfiers.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = Modelfiers.MODID, value = Dist.CLIENT)
public class ModelfiersClient {
    @SubscribeEvent
    public static void onModelBake(ModelEvent.ModifyBakingResult event) {
        for (Map.Entry<ModelResourceLocation, BakedModel> entry : event.getModels().entrySet()) {
            ModelResourceLocation loc=entry.getKey();
            if (ModelModifierRegistry.containsBlock(loc)) {
                entry.setValue(new ModelfiersBakedModel(entry.getValue(), ModelModifierRegistry.baseString(loc.toString())));
            }
        }
    }
    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        ModelModifierRegistry.getAll().forEach((id,mod)->{
            ResourceLocation loc = ResourceLocation.parse(id);
            if(BuiltInRegistries.BLOCK.containsKey(loc) && mod.hasOverlay()){
                ChunkRenderTypeSet blockRenderTypes= ItemBlockRenderTypes.getRenderLayers(BuiltInRegistries.BLOCK.get(loc).defaultBlockState());
                if(!blockRenderTypes.contains(RenderType.cutout()))
                    ItemBlockRenderTypes.setRenderLayer(
                            BuiltInRegistries.BLOCK.get(loc),
                            renderType -> blockRenderTypes.contains(renderType) || renderType == RenderType.cutout()
                    );
            }
        });
    }
}
