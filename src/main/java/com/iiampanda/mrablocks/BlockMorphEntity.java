package com.iiampanda.mrablocks;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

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
    public HumanoidArm getMainArm()
    {
        return HumanoidArm.RIGHT;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output)
    {
        super.addAdditionalSaveData(output);
        output.putString("Block", block);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input)
    {
        super.readAdditionalSaveData(input);
        block = input.getStringOr("Block", "minecraft:stone");
    }
}
