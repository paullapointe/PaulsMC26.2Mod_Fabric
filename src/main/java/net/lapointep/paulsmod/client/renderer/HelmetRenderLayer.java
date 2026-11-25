package net.lapointep.paulsmod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.lapointep.paulsmod.PaulsMod;
import net.lapointep.paulsmod.client.model.HelmetModel;
import net.lapointep.paulsmod.item.ModItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.SubmitNodeCollector;

public class HelmetRenderLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {
    private final HelmetModel helmetModel;
    private static final Identifier S_TEXTURE = Identifier.fromNamespaceAndPath(PaulsMod.MOD_ID, "textures/entity/s_helmet.png");
    private static final Identifier G_TEXTURE = Identifier.fromNamespaceAndPath(PaulsMod.MOD_ID, "textures/entity/g_helmet.png");
    private static final Identifier C_TEXTURE = Identifier.fromNamespaceAndPath(PaulsMod.MOD_ID, "textures/entity/c_helmet.png");

    public HelmetRenderLayer(RenderLayerParent<S, M> parent, EntityModelSet modelSet) {
        super(parent);
        this.helmetModel = new HelmetModel(modelSet.bakeLayer(HelmetModel.LAYER_LOCATION));
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, S state, float limbSwing, float limbSwingAmount) {
        if (state.headEquipment.is(ModItems.S_HELMET)) {
            poseStack.pushPose();
            this.getParentModel().head.translateAndRotate(poseStack);
            // In 1.21.4, we can use submitModel(Model, S, PoseStack, Identifier, light, light, light, crumblingOverlay)
            submitNodeCollector.submitModel(this.helmetModel, state, poseStack, S_TEXTURE, light, light, light, null);
            poseStack.popPose();
        }
        else if (state.headEquipment.is(ModItems.G_HELMET)) {
            poseStack.pushPose();
            this.getParentModel().head.translateAndRotate(poseStack);
            // In 1.21.4, we can use submitModel(Model, S, PoseStack, Identifier, light, light, light, crumblingOverlay)
            submitNodeCollector.submitModel(this.helmetModel, state, poseStack, G_TEXTURE, light, light, light, null);
            poseStack.popPose();
        }
        else if (state.headEquipment.is(ModItems.C_HELMET)) {
            poseStack.pushPose();
            this.getParentModel().head.translateAndRotate(poseStack);
            // In 1.21.4, we can use submitModel(Model, S, PoseStack, Identifier, light, light, light, crumblingOverlay)
            submitNodeCollector.submitModel(this.helmetModel, state, poseStack, C_TEXTURE, light, light, light, null);
            poseStack.popPose();
        }
    }
}
