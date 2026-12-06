package com.iiampanda.mrablocks;

import com.iiampanda.morph.api.mob.trait.Trait;
import com.iiampanda.morph.api.morph.MorphVariant;
import com.iiampanda.morph.common.mode.BaseMode;
import com.iiampanda.morph.common.morph.MorphManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;

public class BlockMode extends BaseMode
{
    @Override
    public String name()
    {
        return "default";
    }

    @Override
    public boolean usesBiomass()
    {
        return true;
    }

    @Override
    public void onKill(ServerPlayer player, LivingEntity killed)
    {
    }

    @Override
    public boolean canShowSelector(Player player)
    {
        return selectorAllowed(player);
    }

    @Override
    public boolean canMorph(Player player)
    {
        return allowed(player) && notMidMorph(player);
    }

    @Override
    public boolean canMorphEver(Player player)
    {
        return allowed(player);
    }

    @Override
    public boolean canAcquire(Player player, MorphVariant variant)
    {
        return allowed(player) && BlockMorphs.isBlock(variant) && !MorphManager.data((ServerPlayer)player).contains(variant);
    }

    @Override
    public boolean owns(ServerPlayer player, MorphVariant variant)
    {
        return BlockMorphs.isBlock(variant) && MorphManager.data(player).contains(variant);
    }

    @Override
    public ArrayList<Trait<?>> traitsFor(Player player, MorphVariant variant)
    {
        return new ArrayList<>();
    }
}
