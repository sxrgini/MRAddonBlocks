package com.iiampanda.mrablocks;

import com.iiampanda.morph.api.morph.MorphVariant;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

public final class BlockMorphs
{
    public static final ResourceLocation ENTITY_ID = Mrablocks.id("block_morph");

    public static EntityType<BlockMorphEntity> TYPE;

    private BlockMorphs()
    {
    }

    public static boolean isBlock(MorphVariant variant)
    {
        return variant != null && variant.type.equals(ENTITY_ID);
    }

    public static MorphVariant variantFor(Block block)
    {
        CompoundTag tag = new CompoundTag();
        tag.putString("Block", BuiltInRegistries.BLOCK.getKey(block).toString());
        return new MorphVariant(ENTITY_ID, tag, false);
    }

    public static Block blockOf(MorphVariant variant)
    {
        return blockOf(variant.nbt.contains("Block") ? variant.nbt.getString("Block") : "minecraft:stone");
    }

    public static Block blockOf(String id)
    {
        ResourceLocation parsed = ResourceLocation.tryParse(id);
        if(parsed == null)
        {
            return Blocks.STONE;
        }
        return BuiltInRegistries.BLOCK.getOptional(parsed).orElse(Blocks.STONE);
    }

    public static boolean morphable(Block block)
    {
        if(block instanceof LiquidBlock)
        {
            return block == Blocks.WATER || block == Blocks.LAVA;
        }
        return block.defaultBlockState().getRenderShape() == RenderShape.MODEL;
    }

    public static BlockState renderState(Block block)
    {
        if(block == Blocks.WATER)
        {
            return Blocks.BLUE_ICE.defaultBlockState();
        }
        if(block == Blocks.LAVA)
        {
            return Blocks.MAGMA_BLOCK.defaultBlockState();
        }
        return block.defaultBlockState();
    }
}
