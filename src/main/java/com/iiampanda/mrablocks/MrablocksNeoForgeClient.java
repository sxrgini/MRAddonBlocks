package com.iiampanda.mrablocks;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = Mrablocks.ID, dist = Dist.CLIENT)
public class MrablocksNeoForgeClient
{
    public MrablocksNeoForgeClient(IEventBus modBus)
    {
        BlockProvider.variantsOwned = () -> com.iiampanda.morph.common.biomass.Upgrades.has(com.iiampanda.morph.client.ClientState.DATA, com.iiampanda.morph.common.biomass.Upgrades.ID_MORPH_VARIANTS);
        modBus.addListener(EntityRenderersEvent.RegisterRenderers.class, event -> event.registerEntityRenderer(BlockMorphs.TYPE, BlockMorphRenderer::new));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event ->
        {
            var mc = net.minecraft.client.Minecraft.getInstance();
            if(mc.player != null && mc.level != null)
            {
                BlockEffects.tick(mc.player, true);
            }
        });
    }
}
