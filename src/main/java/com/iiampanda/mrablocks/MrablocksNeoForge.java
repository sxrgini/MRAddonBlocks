package com.iiampanda.mrablocks;

import com.iiampanda.morph.api.AddonApi;
import com.iiampanda.morph.common.Morph;
import com.iiampanda.morph.common.morph.MorphManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(Mrablocks.ID)
public class MrablocksNeoForge
{
    public MrablocksNeoForge(IEventBus modBus)
    {
        modBus.addListener(RegisterEvent.class, event -> event.register(Registries.ENTITY_TYPE, helper ->
        {
            ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, BlockMorphs.ENTITY_ID);
            BlockMorphs.TYPE = EntityType.Builder.<BlockMorphEntity>of(BlockMorphEntity::new, MobCategory.MISC).sized(1.0F, 1.0F).eyeHeight(0.8F).noSave().noSummon().fireImmune().build(key);
            helper.register(BlockMorphs.ENTITY_ID, BlockMorphs.TYPE);
        }));
        modBus.addListener(EntityAttributeCreationEvent.class, event -> event.put(BlockMorphs.TYPE, LivingEntity.createLivingAttributes().build()));

        AddonApi.provider = new BlockProvider();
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

        IEventBus bus = NeoForge.EVENT_BUS;
        bus.addListener(EventPriority.LOWEST, true, net.neoforged.neoforge.event.level.block.BreakBlockEvent.class, event ->
        {
            if(event.isCanceled() || !(event.getPlayer() instanceof ServerPlayer sp) || !(MorphManager.mode() instanceof BlockMode))
            {
                return;
            }
            var level = sp.level();
            var pos = event.getPos();
            var state = level.getBlockState(pos);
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
        bus.addListener(PlayerInteractEvent.RightClickItem.class, event ->
        {
            if(event.getEntity() instanceof ServerPlayer sp && MorphManager.mode() instanceof BlockMode)
            {
                var stack = sp.getItemInHand(event.getHand());
                Block b = stack.is(Items.WATER_BUCKET) ? Blocks.WATER : stack.is(Items.LAVA_BUCKET) ? Blocks.LAVA : null;
                if(b != null && MorphManager.acquire(sp, BlockMorphs.variantFor(b)))
                {
                    effect(sp, sp.blockPosition(), true);
                }
            }
        });
        bus.addListener(ServerTickEvent.Post.class, event ->
        {
            for(ServerPlayer sp : event.getServer().getPlayerList().getPlayers())
            {
                BlockEffects.tick(sp, false);
            }
        });
        bus.addListener(PlayerEvent.PlayerLoggedOutEvent.class, event -> BlockEffects.forget(event.getEntity().getUUID()));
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
