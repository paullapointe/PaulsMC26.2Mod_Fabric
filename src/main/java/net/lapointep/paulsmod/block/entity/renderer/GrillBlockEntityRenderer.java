package net.lapointep.paulsmod.block.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.lapointep.paulsmod.block.entity.GrillBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class GrillBlockEntityRenderer implements BlockEntityRenderer<GrillBlockEntity, GrillBlockEntityRenderState> {
    private final ItemModelResolver itemModelResolver;

    public GrillBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        itemModelResolver = context.itemModelResolver();
    }

    @Override
    public GrillBlockEntityRenderState createRenderState() {
        return new GrillBlockEntityRenderState();
    }

    @Override
    public void extractRenderState(GrillBlockEntity blockEntity, GrillBlockEntityRenderState state,
                                   float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);

        state.level = blockEntity.getLevel();

        itemModelResolver.updateForTopItem(state.foodItemStackRenderState,
                blockEntity.getItem(GrillBlockEntity.FOOD_SLOT), ItemDisplayContext.FIXED, blockEntity.getLevel(), null, 0);

        itemModelResolver.updateForTopItem(state.potItemStackRenderState,
                blockEntity.getItem(GrillBlockEntity.POT_SLOT), ItemDisplayContext.FIXED, blockEntity.getLevel(), null, 0);
    }

    @Override
    public void submit(GrillBlockEntityRenderState state, PoseStack poseStack,
                       SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {

        float yOffset = 0.45f;
        // Render pot
        if (!state.potItemStackRenderState.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(0.5f, yOffset, 0.5f);
            poseStack.scale(0.6f, 0.6f, 0.6f);
            state.potItemStackRenderState.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
          //  yOffset = yOffset + 0.10f;
        }

        // Render food
        if (!state.foodItemStackRenderState.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(0.5f, 0.25f, 0.5f);
            poseStack.scale(0.5f, 0.5f, 0.5f);
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0f));
            state.foodItemStackRenderState.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
    }
}
