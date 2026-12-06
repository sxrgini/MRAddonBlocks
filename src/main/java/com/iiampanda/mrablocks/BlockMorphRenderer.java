package com.iiampanda.mrablocks;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class BlockMorphRenderer extends EntityRenderer<BlockMorphEntity, BlockMorphRenderer.State>
{
    public static class State extends EntityRenderState
    {
        public final MovingBlockRenderState block = new MovingBlockRenderState();
        public float yaw;
        public boolean crouching;
    }

    public BlockMorphRenderer(EntityRendererProvider.Context context)
    {
        super(context);
        this.shadowRadius = 0.4F;
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public void extractRenderState(BlockMorphEntity entity, State state, float partialTicks)
    {
        super.extractRenderState(entity, state, partialTicks);
        state.yaw = net.minecraft.util.Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        state.crouching = entity.getPose() == net.minecraft.world.entity.Pose.CROUCHING;
        BlockState bs = BlockMorphs.renderState(BlockMorphs.blockOf(entity.block()));
        BlockPos pos = BlockPos.containing(entity.getX(), entity.getBoundingBox().maxY, entity.getZ());
        state.block.randomSeedPos = pos;
        state.block.blockPos = pos;
        state.block.blockState = bs;
        if(entity.level() instanceof ClientLevel level)
        {
            state.block.biome = level.getBiome(pos);
            state.block.cardinalLighting = level.cardinalLighting();
            state.block.lightEngine = level.getLightEngine();
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        poseStack.pushPose();
        if(state.crouching)
        {
            poseStack.translate(0.0F, 0.125F, 0.0F);
        }
        poseStack.mulPose(new org.joml.Matrix4f().rotateY((float)Math.toRadians(180.0F - state.yaw)));
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        collector.submitMovingBlock(poseStack, state.block, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
