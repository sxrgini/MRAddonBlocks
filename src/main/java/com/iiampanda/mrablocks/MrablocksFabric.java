package com.iiampanda.mrablocks;

import com.iiampanda.morph.api.AddonApi;
import com.iiampanda.morph.api.morph.MorphVariant;
import com.iiampanda.morph.common.Morph;
import com.iiampanda.morph.common.morph.MorphManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class MrablocksFabric implements ModInitializer
{
    @Override
    public void onInitialize()
    {
        BlockMorphs.TYPE = Registry.register(BuiltInRegistries.ENTITY_TYPE, BlockMorphs.ENTITY_ID,
                EntityType.Builder.<BlockMorphEntity>of(BlockMorphEntity::new, MobCategory.MISC).sized(1.0F, 1.0F).eyeHeight(0.8F).noSave().noSummon().fireImmune().build(BlockMorphs.ENTITY_ID.toString()));
        FabricDefaultAttributeRegistry.register(BlockMorphs.TYPE, LivingEntity.createLivingAttributes());

        AddonApi.provider = new BlockProvider();
        AddonApi.keepAirborne = p -> BlockEffects.airLocked(p.getUUID());
        AddonApi.resourceNameKey = "mrablocks.blockmass";
        AddonApi.resourceAmountKey = "mrablocks.blockmass.amount";
        AddonApi.barFill = 0xFF7A8B99;
        AddonApi.barBack = 0xFF1C2228;
        AddonApi.barLabel = 0xFFD8E2EA;
        AddonApi.costUnit = "BM";
        AddonApi.biomassAlwaysUnlocked = true;
        AddonApi.modeFactory = BlockMode::new;
        Morph.mode = new BlockMode();
        AddonApi.hiddenUpgrades.add("biomass_abilities");
        AddonApi.hiddenUpgrades.add("biomass_ability_efficiency");
        com.iiampanda.morph.common.biomass.Upgrades.TREE.keySet().removeAll(AddonApi.hiddenUpgrades);

        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, be) ->
        {
            if(!(player instanceof ServerPlayer sp) || !(MorphManager.mode() instanceof BlockMode))
            {
                return;
            }
            Block block = state.getBlock();
            if(!BlockMorphs.morphable(block))
            {
                return;
            }
            boolean added = MorphManager.acquire(sp, BlockMorphs.variantFor(block));
            float hardness = Math.max(0F, state.getDestroySpeed(level, pos));
            MorphManager.addBiomass(sp, Math.min(6D, 0.5D + hardness));
            effect(sp, pos, added);
        });

        UseItemCallback.EVENT.register((player, level, hand) ->
        {
            if(player instanceof ServerPlayer sp && MorphManager.mode() instanceof BlockMode)
            {
                var stack = player.getItemInHand(hand);
                Block b = stack.is(Items.WATER_BUCKET) ? Blocks.WATER : stack.is(Items.LAVA_BUCKET) ? Blocks.LAVA : null;
                if(b != null && MorphManager.acquire(sp, BlockMorphs.variantFor(b)))
                {
                    effect(sp, sp.blockPosition(), true);
                }
            }
            return net.minecraft.world.InteractionResultHolder.pass(player.getItemInHand(hand));
        });

        ServerTickEvents.END_SERVER_TICK.register(server ->
        {
            for(ServerPlayer sp : server.getPlayerList().getPlayers())
            {
                BlockEffects.tick(sp, false);
            }
        });
        ServerPlayerEvents.LEAVE.register(sp -> BlockEffects.forget(sp.getUUID()));
    }

    private static void effect(ServerPlayer sp, net.minecraft.core.BlockPos pos, boolean newMorph)
    {
        MorphManager.sendData(sp);
        if(!newMorph)
        {
            return; // absorb animation only for the first block of each morph
        }
        com.iiampanda.morph.platform.Platform.sendToPlayer(sp, new com.iiampanda.morph.common.packet.Packets.Acquire(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 1F, 1F, newMorph, true));
    }
}
