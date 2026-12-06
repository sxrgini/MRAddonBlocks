package com.iiampanda.mrablocks;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;

public class BlockMorphRenderer extends EntityRenderer<BlockMorphEntity>
{
    public BlockMorphRenderer(EntityRendererProvider.Context context)
    {
        super(context);
        this.shadowRadius = 0.4F;
    }

    @Override
    public ResourceLocation getTextureLocation(BlockMorphEntity entity)
    {
        return InventoryMenu.BLOCK_ATLAS;
    }

    @Override
    public void render(BlockMorphEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int light)
    {
        BlockState bs = BlockMorphs.renderState(BlockMorphs.blockOf(entity.block()));
        float yaw = net.minecraft.util.Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        poseStack.pushPose();
        if(entity.getPose() == net.minecraft.world.entity.Pose.CROUCHING)
        {
            poseStack.translate(0.0F, 0.125F, 0.0F);
        }
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(bs, poseStack, buffer, light, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, light);
    }
}
