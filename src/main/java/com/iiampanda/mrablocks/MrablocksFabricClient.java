package com.iiampanda.mrablocks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class MrablocksFabricClient implements ClientModInitializer
{
    @Override
    public void onInitializeClient()
    {
        BlockProvider.variantsOwned = () -> com.iiampanda.morph.common.biomass.Upgrades.has(com.iiampanda.morph.client.ClientState.DATA, com.iiampanda.morph.common.biomass.Upgrades.ID_MORPH_VARIANTS);
        EntityRendererRegistry.register(BlockMorphs.TYPE, BlockMorphRenderer::new);
        ClientTickEvents.END_CLIENT_TICK.register(mc ->
        {
            if(mc.player != null && mc.level != null)
            {
                BlockEffects.tick(mc.player, true);
            }
        });
    }
}
