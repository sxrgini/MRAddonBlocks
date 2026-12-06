package com.iiampanda.mrablocks;

import com.iiampanda.morph.api.MorphApi;
import com.iiampanda.morph.api.morph.MorphInfo;
import com.iiampanda.morph.api.morph.MorphVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.core.particles.ParticleTypes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class BlockEffects
{
    private static final Map<UUID, Vec3> ANCHORS = new HashMap<>();
    private static final Map<UUID, Double> LAST_VY = new HashMap<>();
    private static final Map<UUID, Boolean> LAST_GROUND = new HashMap<>();
    private static final Map<UUID, Boolean> LAST_SNEAK = new HashMap<>();
    private static final Map<UUID, Float> LOCK_YAW = new HashMap<>();
    private static final java.util.Set<UUID> AIR = new java.util.HashSet<>();

    private BlockEffects()
    {
    }

    public static Block morphBlock(Player player)
    {
        MorphInfo info = MorphApi.getMorphInfo(player);
        if(info == null || !info.isMorphed() || info.isTransitioning())
        {
            return null;
        }
        MorphVariant v = info.variant;
        return BlockMorphs.isBlock(v) ? BlockMorphs.blockOf(v) : null;
    }

    public static boolean isLocked(Player player)
    {
        return ANCHORS.containsKey(player.getUUID());
    }

    public static void forget(UUID id)
    {
        ANCHORS.remove(id);
        AIR.remove(id);
        LOCK_YAW.remove(id);
        LAST_VY.remove(id);
        LAST_GROUND.remove(id);
        LAST_SNEAK.remove(id);
    }

    /** The point on top of the closest block below (or at) the player's feet. */
    public static Vec3 anchorFor(Player player)
    {
        Level level = player.level();
        BlockPos feet = player.blockPosition();
        for(int dy = 0; dy <= 4; dy++)
        {
            BlockPos p = feet.below(dy);
            BlockState bs = level.getBlockState(p);
            if(!bs.getCollisionShape(level, p).isEmpty())
            {
                double top = p.getY() + bs.getCollisionShape(level, p).max(net.minecraft.core.Direction.Axis.Y);
                return new Vec3(p.getX() + 0.5D, top, p.getZ() + 0.5D);
            }
        }
        return new Vec3(player.getX(), player.getY(), player.getZ());
    }

    /** Called every tick for each player on the side that owns it (client: local player; server: all). */
    public static void tick(Player player, boolean client)
    {
        UUID id = player.getUUID();
        Block block = morphBlock(player);
        if(block == null)
        {
            forget(id);
            return;
        }
        boolean sneaking = player.isShiftKeyDown();
        boolean wasSneak = LAST_SNEAK.getOrDefault(id, false);
        LAST_SNEAK.put(id, sneaking);

        if(sneaking && !wasSneak)
        {
            if(!hasMass(player, client))
            {
                // not enough Blockmass: do not lock
            }
            else
            {
                boolean air = !player.onGround();
                Vec3 a = air ? player.position() : anchorFor(player);
                ANCHORS.put(id, a);
                LOCK_YAW.put(id, Math.round(player.yBodyRot / 90F) * 90F);
                if(air)
                {
                    AIR.add(id);
                }
                else
                {
                    AIR.remove(id);
                    if(!client && player instanceof ServerPlayer sp)
                    {
                        sp.connection.teleport(a.x, a.y, a.z, sp.getYRot(), sp.getXRot());
                    }
                }
            }
        }
        if(!sneaking)
        {
            ANCHORS.remove(id);
            AIR.remove(id);
            LOCK_YAW.remove(id);
        }
        Vec3 anchor = ANCHORS.get(id);
        if(anchor != null)
        {
            if(!hasMass(player, client) || (!client && player.level().getGameTime() % 20L == 0L && !drain(player)))
            {
                ANCHORS.remove(id);
            }
            else
            {
                Float lockYaw = LOCK_YAW.get(id);
                if(lockYaw != null)
                {
                    player.yBodyRot = lockYaw;
                    player.yBodyRotO = lockYaw;
                }
                player.setDeltaMovement(Vec3.ZERO);
                if(client)
                {
                    player.setPos(anchor.x, anchor.y, anchor.z);
                }
                else if(player instanceof ServerPlayer sp)
                {
                    if(AIR.contains(id))
                    {
                        sp.connection.resetFlyingTicks();
                    }
                    else if(player.distanceToSqr(anchor.x, anchor.y, anchor.z) > 0.25D)
                    {
                        player.setPos(anchor.x, anchor.y, anchor.z);
                    }
                }
                player.fallDistance = 0D;
                return;
            }
        }
        applyCharacteristics(player, block, client);
    }

    private static boolean hasMass(Player player, boolean client)
    {
        if(client)
        {
            return com.iiampanda.morph.client.ClientState.DATA.biomass >= 1D;
        }
        return player instanceof ServerPlayer sp && com.iiampanda.morph.common.morph.MorphManager.data(sp).biomass >= 1D;
    }

    private static boolean drain(Player player)
    {
        return player instanceof ServerPlayer sp && com.iiampanda.morph.common.morph.MorphManager.consumeBiomass(sp, 1D);
    }

    private static void applyCharacteristics(Player player, Block block, boolean client)
    {
        UUID id = player.getUUID();
        Level level = player.level();
        boolean ground = player.onGround();
        boolean wasGround = LAST_GROUND.getOrDefault(id, true);
        double lastVy = LAST_VY.getOrDefault(id, 0D);
        Vec3 dm = player.getDeltaMovement();

        if(block == Blocks.COBWEB)
        {
            player.makeStuckInBlock(block.defaultBlockState(), new Vec3(0.25D, 0.05D, 0.25D));
            player.fallDistance = 0D;
        }
        else if(block == Blocks.SWEET_BERRY_BUSH)
        {
            player.makeStuckInBlock(block.defaultBlockState(), new Vec3(0.8D, 0.75D, 0.8D));
        }
        else if(block == Blocks.POWDER_SNOW)
        {
            player.makeStuckInBlock(block.defaultBlockState(), new Vec3(0.9D, 1.5D, 0.9D));
        }

        if(block == Blocks.SLIME_BLOCK || block == Blocks.HONEY_BLOCK)
        {
            player.fallDistance = 0D;
        }
        else if(block == Blocks.HAY_BLOCK)
        {
            player.fallDistance *= 0.2D;
        }
        if(block == Blocks.WATER)
        {
            player.setAirSupply(player.getMaxAirSupply());
        }
        if(block == Blocks.LAVA || block == Blocks.MAGMA_BLOCK || block == Blocks.FIRE)
        {
            player.clearFire();
        }

        if(client)
        {
            if(block == Blocks.SLIME_BLOCK && ground && !wasGround && lastVy < -0.25D && !player.isShiftKeyDown())
            {
                player.setDeltaMovement(dm.x, Math.min(1.6D, -lastVy * 0.9D), dm.z);
            }
            else
            {
                float jump = block.getJumpFactor();
                if(!ground && wasGround && dm.y > 0D && jump != 1F)
                {
                    player.setDeltaMovement(dm.x, dm.y * jump, dm.z);
                }
                dm = player.getDeltaMovement();
                float speed = block.getSpeedFactor();
                if(speed != 1F)
                {
                    player.setDeltaMovement(dm.x * speed, dm.y, dm.z * speed);
                }
                float friction = block.getFriction();
                if(ground && Math.abs(friction - 0.6F) > 0.001F)
                {
                    float f = friction / 0.6F;
                    dm = player.getDeltaMovement();
                    player.setDeltaMovement(dm.x * f, dm.y, dm.z * f);
                }
            }
        }
        else
        {
            serverEffects(player, block, level);
        }
        LAST_GROUND.put(id, ground);
        LAST_VY.put(id, client ? (ground ? 0D : player.getDeltaMovement().y) : 0D);
    }

    private static void serverEffects(Player player, Block block, Level level)
    {
        if(!(level instanceof net.minecraft.server.level.ServerLevel sl))
        {
            return;
        }
        long t = level.getGameTime();
        if(block == Blocks.WATER || block == Blocks.LAVA)
        {
            List<Entity> near = level.getEntities(player, player.getBoundingBox().inflate(2.0D), e -> e instanceof LivingEntity && e != player);
            for(Entity e : near)
            {
                Vec3 away = e.position().subtract(player.position()).multiply(1D, 0D, 1D);
                if(away.lengthSqr() < 1.0E-4D)
                {
                    away = new Vec3(1D, 0D, 0D);
                }
                away = away.normalize().scale(0.12D);
                e.setDeltaMovement(e.getDeltaMovement().add(away.x, 0.02D, away.z));
                e.needsSync = true;
                if(block == Blocks.LAVA && t % 10 == 0 && e.distanceToSqr(player) < 6.25D)
                {
                    e.igniteForSeconds(3F);
                }
            }
            if(t % 3 == 0)
            {
                sl.sendParticles(block == Blocks.WATER ? ParticleTypes.SPLASH : ParticleTypes.DRIPPING_LAVA, player.getX(), player.getY() + 0.4D, player.getZ(), 6, 0.45D, 0.2D, 0.45D, 0.02D);
            }
        }
        else if(block == Blocks.CACTUS && t % 10 == 0)
        {
            AABB box = player.getBoundingBox().inflate(0.3D);
            for(Entity e : level.getEntities(player, box, x -> x instanceof LivingEntity))
            {
                e.hurtServer(sl, sl.damageSources().cactus(), 1F);
            }
        }
        else if(block == Blocks.MAGMA_BLOCK && t % 10 == 0)
        {
            AABB box = player.getBoundingBox().inflate(0.3D);
            for(Entity e : level.getEntities(player, box, x -> x instanceof LivingEntity))
            {
                e.igniteForSeconds(2F);
            }
        }
    }
}
