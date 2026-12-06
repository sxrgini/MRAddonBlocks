package com.iiampanda.mrablocks;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

public class BlockMorphEntity extends LivingEntity
{
    private String block = "minecraft:stone";

    public BlockMorphEntity(EntityType<? extends LivingEntity> type, Level level)
    {
        super(type, level);
    }

    public String block()
    {
        return block;
    }

    @Override
    public Iterable<ItemStack> getArmorSlots()
    {
        return List.of();
    }

    @Override
    public ItemStack getItemBySlot(EquipmentSlot slot)
    {
        return ItemStack.EMPTY;
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack)
    {
    }

    @Override
    public HumanoidArm getMainArm()
    {
        return HumanoidArm.RIGHT;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag)
    {
        super.addAdditionalSaveData(tag);
        tag.putString("Block", block);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag)
    {
        super.readAdditionalSaveData(tag);
        if(tag.contains("Block"))
        {
            block = tag.getString("Block");
        }
    }
}
