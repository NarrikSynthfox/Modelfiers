package com.narsyn.modelfiers;

import com.narsyn.modelfiers.api.ModelModifier;
import com.narsyn.modelfiers.api.ModelModifierRegistry;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

import java.util.List;

@Mod(Modelfiers.MODID)
public class Modelfiers {
    public static final String MODID = "modelfiers";
    public static final Logger LOGGER = LogUtils.getLogger();
   public Modelfiers(IEventBus modEventBus, ModContainer modContainer) {
       NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("HELLO from server starting");
    }
}
