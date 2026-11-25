package net.lapointep.paulsmod.client.model;

import net.lapointep.paulsmod.PaulsMod;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class HelmetModel extends EntityModel<LivingEntityRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(PaulsMod.MOD_ID, "s_helmet"), "main");
    private final ModelPart head;

    public HelmetModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);

        // element 0: [6, 0, 3] to [10, 5, 11] -> size [4, 5, 8]. MC coords: [6-8, 0-8, 3-8] = [-2, -8, -5]. 
        // Wait, Blockbench [6,0,3] to [10,5,11] in a 16x16x16 space. 
        // MC head is 8x8x8, from [-4, -8, -4] to [4, 0, 4].
        // BB 0,0,0 is min. MC Y=0 is head bottom. BB Y=0 is bottom.
        // BB X=8 is center. BB Z=8 is center? No, BB Z usually 0 to 16.
        // If BB [6,0,3] to [10,5,11] -> size 4,5,8.
        // BB X: 6 to 10 -> -2 to 2 in MC (centered on 8).
        // BB Y: 0 to 5 -> -8 to -3 in MC (head bottom is -8, top is 0).
        // BB Z: 3 to 11 -> -5 to 3 in MC (centered on 8).
        
        // Element 0
        head.addOrReplaceChild("cube_0", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-2.0F, -8.0F, -5.0F, 4.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.ZERO);

        // Element 1: [4, 0, 3] to [6, 5, 9] -> size [2, 5, 6]. BB X 4-6 -> -4 to -2. BB Z 3-9 -> -5 to 1.
        head.addOrReplaceChild("cube_1", CubeListBuilder.create().texOffs(0, 0) // placeholder texOffs
                .addBox(-4.0F, -8.0F, -5.0F, 2.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.ZERO);

        // Element 2: [10, 0, 3] to [12, 5, 9] -> size [2, 5, 6]. BB X 10-12 -> 2 to 4. BB Z 3-9 -> -5 to 1.
        head.addOrReplaceChild("cube_2", CubeListBuilder.create().texOffs(0, 0)
                .addBox(2.0F, -8.0F, -5.0F, 2.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.ZERO);

        // Element 3: [12, 4, 3] to [13, 9, 10] -> size [1, 5, 7]. BB X 12-13 -> 4 to 5. BB Y 4-9 -> -4 to 1. BB Z 3-10 -> -5 to 2.
        head.addOrReplaceChild("cube_3", CubeListBuilder.create().texOffs(0, 0)
                .addBox(4.0F, -12.0F, -5.0F, 1.0F, 5.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.ZERO);

        // Element 4: [3, 4, 3] to [4, 9, 10] -> size [1, 5, 7]. BB X 3-4 -> -5 to -4. BB Y 4-9 -> -4 to 1. BB Z 3-10 -> -5 to 2.
        head.addOrReplaceChild("cube_4", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-5.0F, -12.0F, -5.0F, 1.0F, 5.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.ZERO);

        // Element 5: [4, 5, 4] to [12, 10, 12] -> size [8, 5, 8]. BB X 4-12 -> -4 to 4. BB Y 5-10 -> -3 to 2. BB Z 4-12 -> -4 to 4.
        head.addOrReplaceChild("cube_5", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.0F, -13.0F, -4.0F, 8.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.ZERO);

        // Element 6: [7, 0, 2] to [9, 15, 3] -> size [2, 15, 1]. BB X 7-9 -> -1 to 1. BB Y 0-15 -> -8 to 7. BB Z 2-3 -> -6 to -5.
        head.addOrReplaceChild("cube_6", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-1.0F, -23.0F, -6.0F, 2.0F, 15.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.ZERO);

        // Element 7: [4, 8, 3] to [12, 10, 4] -> size [8, 2, 1]. BB X 4-12 -> -4 to 4. BB Y 8-10 -> 0 to 2. BB Z 3-4 -> -5 to -4.
        head.addOrReplaceChild("cube_7", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.0F, -18.0F, -5.0F, 8.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.ZERO);

        // Element 8: [3, 9, 6] to [4, 15, 8] -> size [1, 6, 2]. BB X 3-4 -> -5 to -4. BB Y 9-15 -> 1 to 7. BB Z 6-8 -> -2 to 0.
        head.addOrReplaceChild("cube_8", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-5.0F, -23.0F, -2.0F, 1.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.ZERO);

        // Element 9: [12, 9, 6] to [13, 15, 8] -> size [1, 6, 2]. BB X 12-13 -> 4 to 5. BB Y 9-15 -> 1 to 7. BB Z 6-8 -> -2 to 0.
        head.addOrReplaceChild("cube_9", CubeListBuilder.create().texOffs(0, 0)
                .addBox(4.0F, -23.0F, -2.0F, 1.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.ZERO);

        // Elements 10-13 are spikes, etc. 
        // Element 10: [4, 10, 9] to [5, 14, 10] -> [1, 4, 1]. BB X 4-5 -> -4 to -3. BB Y 10-14 -> 2 to 6. BB Z 9-10 -> 1 to 2.
        head.addOrReplaceChild("cube_10", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.0F, -22.0F, 1.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        // Element 11: [11, 10, 9] to [12, 14, 10] -> [1, 4, 1]. BB X 11-12 -> 3 to 4. BB Y 10-14 -> 2 to 6. BB Z 9-10 -> 1 to 2.
        head.addOrReplaceChild("cube_11", CubeListBuilder.create().texOffs(0, 0)
                .addBox(3.0F, -22.0F, 1.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        // Element 12: [10, 10, 3] to [11, 14, 4] -> [1, 4, 1]. BB X 10-11 -> 2 to 3. BB Y 10-14 -> 2 to 6. BB Z 3-4 -> -5 to -4.
        head.addOrReplaceChild("cube_12", CubeListBuilder.create().texOffs(0, 0)
                .addBox(2.0F, -22.0F, -5.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        // Element 13: [5, 10, 3] to [6, 14, 4] -> [1, 4, 1]. BB X 5-6 -> -3 to -2. BB Y 10-14 -> 2 to 6. BB Z 3-4 -> -5 to -4.
        head.addOrReplaceChild("cube_13", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-3.0F, -22.0F, -5.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.ZERO);

        // Elements 14-19 are visor/detail bits.
        // Element 14: [11, 5, 2] to [12, 8, 3] -> [1, 3, 1]. BB X 11-12 -> 3 to 4. BB Y 5-8 -> -3 to 0. BB Z 2-3 -> -6 to -5.
        head.addOrReplaceChild("cube_14", CubeListBuilder.create().texOffs(0, 0)
                .addBox(3.0F, -16.0F, -6.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        // Element 15: [10, 1, 2] to [11, 5, 3] -> [1, 4, 1]. BB X 10-11 -> 2 to 3. BB Y 1-5 -> -7 to -3. BB Z 2-3 -> -6 to -5.
        head.addOrReplaceChild("cube_15", CubeListBuilder.create().texOffs(0, 0)
                .addBox(2.0F, -13.0F, -6.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        // Element 16: [9, 0, 2] to [10, 1, 3] -> [1, 1, 1]. BB X 9-10 -> 1 to 2. BB Y 0-1 -> -8 to -7. BB Z 2-3 -> -6 to -5.
        head.addOrReplaceChild("cube_16", CubeListBuilder.create().texOffs(0, 0)
                .addBox(1.0F, -9.0F, -6.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        // Element 17: [6, 0, 2] to [7, 1, 3] -> [1, 1, 1]. BB X 6-7 -> -2 to -1. BB Y 0-1 -> -8 to -7. BB Z 2-3 -> -6 to -5.
        head.addOrReplaceChild("cube_17", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-2.0F, -9.0F, -6.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        // Element 18: [5, 1, 2] to [6, 5, 3] -> [1, 4, 1]. BB X 5-6 -> -3 to -2. BB Y 1-5 -> -7 to -3. BB Z 2-3 -> -6 to -5.
        head.addOrReplaceChild("cube_18", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-3.0F, -13.0F, -6.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.ZERO);
        // Element 19: [4, 5, 2] to [5, 8, 3] -> [1, 3, 1]. BB X 4-5 -> -4 to -3. BB Y 5-8 -> -3 to 0. BB Z 2-3 -> -6 to -5.
        head.addOrReplaceChild("cube_19", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4.0F, -16.0F, -6.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.ZERO);

        // Element 20: [5, 10, 4] to [11, 11, 10] -> [6, 1, 6]. BB X 5-11 -> -3 to 3. BB Y 10-11 -> 2 to 3. BB Z 4-10 -> -4 to 2.
        head.addOrReplaceChild("cube_20", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-3.0F, -19.0F, -4.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.ZERO);

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(LivingEntityRenderState state) {
        super.setupAnim(state);
    }

    public ModelPart getHead() {
        return head;
    }
}
