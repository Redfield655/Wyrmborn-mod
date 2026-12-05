package com.wyrmborn.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wyrmborn.WyrmbornMod;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

/**
 * Zweibeiniger Drache (passt in die Spieler-Hitbox): Kopf mit Kiefer/Hoernern/Augen, Arme mit Krallen,
 * digitigrade Beine, vierteiliger Schwanz und Fluegel mit Knochen und Hautbahnen.
 * Die Geometrie ist generiert (siehe createBodyLayer), die Animation ist rein code-basiert.
 *
 * Modellraum: +X = linke Seite, +Y = nach unten, +Z = Ruecken, Gesicht = -Z, Fuesse bei y = 24.
 */
public class DragonModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(WyrmbornMod.id("dragon"), "main");

    private static final float CLOSED = 1.30F;
    private static final float[] SEC_OPEN = {0.00F, 0.05F, 0.10F};
    private static final float[] PRI_OPEN = {0.10F, 0.25F, 0.40F, 0.55F, 0.72F};

    /** Alle Werte, die die Animation braucht (vom Renderer pro Frame gefuellt). */
    public static final class Input {
        public float time, limbSwing, limbAmt, headYaw, headPitch;
        public float flight, crouch, roar;
        public float open, lift, sweep, flutter, bank, speed01;
    }

    private final ModelPart root, torso, head, jaw, eyeL, eyeR;
    private final ModelPart armL, handL, armR, handR;
    private final ModelPart legL, shinL, footL, legR, shinR, footR;
    private final ModelPart tail0, tail1, tail2, tail3;
    private final Wing wingL, wingR;

    private static final class Wing {
        final ModelPart shoulder, arm, fore;
        final ModelPart[] sec = new ModelPart[3];
        final ModelPart[] pri = new ModelPart[5];

        Wing(ModelPart shoulder) {
            this.shoulder = shoulder;
            this.arm = shoulder.getChild("arm");
            this.fore = arm.getChild("fore");
            for (int i = 0; i < sec.length; i++) sec[i] = arm.getChild("sec" + i);
            for (int i = 0; i < pri.length; i++) pri[i] = fore.getChild("pri" + i);
        }
    }

    public DragonModel(ModelPart root) {
        this.root = root;
        torso = root.getChild("torso");
        head = torso.getChild("head");
        jaw = head.getChild("jaw");
        eyeL = head.getChild("eye_l");
        eyeR = head.getChild("eye_r");
        armL = torso.getChild("arm_l");
        handL = armL.getChild("hand");
        armR = torso.getChild("arm_r");
        handR = armR.getChild("hand");
        legL = root.getChild("leg_l");
        shinL = legL.getChild("shin");
        footL = shinL.getChild("foot");
        legR = root.getChild("leg_r");
        shinR = legR.getChild("shin");
        footR = shinR.getChild("foot");
        tail0 = torso.getChild("tail0");
        tail1 = tail0.getChild("tail1");
        tail2 = tail1.getChild("tail2");
        tail3 = tail2.getChild("tail3");
        wingL = new Wing(torso.getChild("wing_l"));
        wingR = new Wing(torso.getChild("wing_r"));
    }

    // ------------------------------------------------------------------ Geometrie (generiert)

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition v_torso = root.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(0, 0).mirror(false).addBox(-4F, 0F, -2F, 8F, 12F, 4F)
                .texOffs(64, 0).mirror(false).addBox(-3F, 0.5F, -2.45F, 6F, 11F, 0.55F)
                .texOffs(0, 64).mirror(false).addBox(-0.5F, 1F, 2F, 1F, 2F, 1.6F)
                .texOffs(0, 64).mirror(false).addBox(-0.5F, 5F, 2F, 1F, 2F, 1.6F)
                .texOffs(0, 64).mirror(false).addBox(-0.5F, 9F, 2F, 1F, 2F, 1.6F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition v_torso_head = v_torso.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).mirror(false).addBox(-3.5F, -7F, -3.5F, 7F, 6.5F, 7F)
                .texOffs(0, 0).mirror(false).addBox(-2F, -4.5F, -8.5F, 4F, 3F, 5.5F),
                PartPose.offset(0F, 0F, -0.5F));
        v_torso_head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(0, 0).mirror(false).addBox(-1.8F, 0F, -5F, 3.6F, 1.5F, 5F)
                .texOffs(0, 64).mirror(false).addBox(-1.5F, -0.5F, -4.6F, 3F, 0.6F, 0.6F),
                PartPose.offset(0F, -1.8F, -3F));
        v_torso_head.addOrReplaceChild("eye_l", CubeListBuilder.create()
                .texOffs(64, 64).mirror(false).addBox(2.1F, -5.5F, -3.9F, 1.3F, 1.2F, 0.6F),
                PartPose.offset(0F, 0F, 0F));
        v_torso_head.addOrReplaceChild("eye_r", CubeListBuilder.create()
                .texOffs(64, 64).mirror(true).addBox(-3.4F, -5.5F, -3.9F, 1.3F, 1.2F, 0.6F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition v_torso_head_horn_l = v_torso_head.addOrReplaceChild("horn_l", CubeListBuilder.create()
                .texOffs(0, 64).mirror(false).addBox(-0.75F, -0.75F, 0F, 1.5F, 1.5F, 5F),
                PartPose.offsetAndRotation(2.4F, -6.5F, 0.5F, 0.55F, 0.25F, 0F));
        PartDefinition v_torso_head_horn_r = v_torso_head.addOrReplaceChild("horn_r", CubeListBuilder.create()
                .texOffs(0, 64).mirror(true).addBox(-0.75F, -0.75F, 0F, 1.5F, 1.5F, 5F),
                PartPose.offsetAndRotation(-2.4F, -6.5F, 0.5F, 0.55F, -0.25F, 0F));
        v_torso_head_horn_l.addOrReplaceChild("tip", CubeListBuilder.create()
                .texOffs(0, 64).mirror(false).addBox(-0.55F, -0.55F, 0F, 1.1F, 1.1F, 3.5F),
                PartPose.offsetAndRotation(0F, 0F, 5F, 0.5F, 0F, 0F));
        v_torso_head_horn_r.addOrReplaceChild("tip", CubeListBuilder.create()
                .texOffs(0, 64).mirror(true).addBox(-0.55F, -0.55F, 0F, 1.1F, 1.1F, 3.5F),
                PartPose.offsetAndRotation(0F, 0F, 5F, 0.5F, 0F, 0F));
        PartDefinition v_torso_arm_l = v_torso.addOrReplaceChild("arm_l", CubeListBuilder.create()
                .texOffs(0, 0).mirror(false).addBox(-1.5F, -1.5F, -1.5F, 3F, 10F, 3F),
                PartPose.offset(5.5F, 2.5F, 0F));
        PartDefinition v_torso_arm_r = v_torso.addOrReplaceChild("arm_r", CubeListBuilder.create()
                .texOffs(0, 0).mirror(true).addBox(-1.5F, -1.5F, -1.5F, 3F, 10F, 3F),
                PartPose.offset(-5.5F, 2.5F, 0F));
        v_torso_arm_l.addOrReplaceChild("hand", CubeListBuilder.create()
                .texOffs(0, 0).mirror(false).addBox(-1.6F, 0F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(0, 64).mirror(false).addBox(-1.5F, 2.3F, -1.9F, 0.9F, 1.8F, 0.9F)
                .texOffs(0, 64).mirror(false).addBox(-0.45F, 2.3F, -1.9F, 0.9F, 1.8F, 0.9F)
                .texOffs(0, 64).mirror(false).addBox(0.6F, 2.3F, -1.9F, 0.9F, 1.8F, 0.9F),
                PartPose.offset(0F, 8.5F, 0F));
        v_torso_arm_r.addOrReplaceChild("hand", CubeListBuilder.create()
                .texOffs(0, 0).mirror(true).addBox(-1.6F, 0F, -1.6F, 3.2F, 2.5F, 3.2F)
                .texOffs(0, 64).mirror(true).addBox(0.6F, 2.3F, -1.9F, 0.9F, 1.8F, 0.9F)
                .texOffs(0, 64).mirror(true).addBox(-0.45F, 2.3F, -1.9F, 0.9F, 1.8F, 0.9F)
                .texOffs(0, 64).mirror(true).addBox(-1.5F, 2.3F, -1.9F, 0.9F, 1.8F, 0.9F),
                PartPose.offset(0F, 8.5F, 0F));
        PartDefinition v_leg_l = root.addOrReplaceChild("leg_l", CubeListBuilder.create()
                .texOffs(0, 0).mirror(false).addBox(-1.9F, 0F, -1.9F, 3.8F, 7F, 3.8F),
                PartPose.offset(2.4F, 12F, 0F));
        PartDefinition v_leg_r = root.addOrReplaceChild("leg_r", CubeListBuilder.create()
                .texOffs(0, 0).mirror(true).addBox(-1.9F, 0F, -1.9F, 3.8F, 7F, 3.8F),
                PartPose.offset(-2.4F, 12F, 0F));
        PartDefinition v_leg_l_shin = v_leg_l.addOrReplaceChild("shin", CubeListBuilder.create()
                .texOffs(0, 0).mirror(false).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F),
                PartPose.offset(0F, 7F, 0F));
        PartDefinition v_leg_r_shin = v_leg_r.addOrReplaceChild("shin", CubeListBuilder.create()
                .texOffs(0, 0).mirror(true).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F),
                PartPose.offset(0F, 7F, 0F));
        v_leg_l_shin.addOrReplaceChild("foot", CubeListBuilder.create()
                .texOffs(0, 0).mirror(false).addBox(-1.8F, -1.7F, -5.5F, 3.6F, 2F, 7F)
                .texOffs(0, 64).mirror(false).addBox(-1.6F, -1.5F, -6.4F, 0.9F, 1.3F, 1F)
                .texOffs(0, 64).mirror(false).addBox(-0.45F, -1.5F, -6.4F, 0.9F, 1.3F, 1F)
                .texOffs(0, 64).mirror(false).addBox(0.7F, -1.5F, -6.4F, 0.9F, 1.3F, 1F),
                PartPose.offset(0F, 6F, 0F));
        v_leg_r_shin.addOrReplaceChild("foot", CubeListBuilder.create()
                .texOffs(0, 0).mirror(true).addBox(-1.8F, -1.7F, -5.5F, 3.6F, 2F, 7F)
                .texOffs(0, 64).mirror(true).addBox(0.7F, -1.5F, -6.4F, 0.9F, 1.3F, 1F)
                .texOffs(0, 64).mirror(true).addBox(-0.45F, -1.5F, -6.4F, 0.9F, 1.3F, 1F)
                .texOffs(0, 64).mirror(true).addBox(-1.6F, -1.5F, -6.4F, 0.9F, 1.3F, 1F),
                PartPose.offset(0F, 6F, 0F));
        PartDefinition v_torso_tail0 = v_torso.addOrReplaceChild("tail0", CubeListBuilder.create()
                .texOffs(0, 0).mirror(false).addBox(-2.2F, -2.2F, 0F, 4.4F, 4.4F, 8F)
                .texOffs(0, 64).mirror(false).addBox(-0.4F, -3.2F, 2F, 0.8F, 1.2F, 2.5F),
                PartPose.offset(0F, 10.5F, 2F));
        PartDefinition v_torso_tail0_tail1 = v_torso_tail0.addOrReplaceChild("tail1", CubeListBuilder.create()
                .texOffs(0, 0).mirror(false).addBox(-1.7F, -1.7F, 0F, 3.4F, 3.4F, 8F)
                .texOffs(0, 64).mirror(false).addBox(-0.4F, -2.6F, 2F, 0.8F, 1F, 2.5F),
                PartPose.offset(0F, 0F, 8F));
        PartDefinition v_torso_tail0_tail1_tail2 = v_torso_tail0_tail1.addOrReplaceChild("tail2", CubeListBuilder.create()
                .texOffs(0, 0).mirror(false).addBox(-1.3F, -1.3F, 0F, 2.6F, 2.6F, 8F)
                .texOffs(0, 64).mirror(false).addBox(-0.4F, -2.2F, 2F, 0.8F, 0.9F, 2.5F),
                PartPose.offset(0F, 0F, 8F));
        v_torso_tail0_tail1_tail2.addOrReplaceChild("tail3", CubeListBuilder.create()
                .texOffs(0, 0).mirror(false).addBox(-0.9F, -0.9F, 0F, 1.8F, 1.8F, 7F)
                .texOffs(0, 64).mirror(false).addBox(-0.4F, -0.4F, 6.5F, 0.8F, 0.8F, 3F),
                PartPose.offset(0F, 0F, 8F));
        PartDefinition v_torso_wing_l = v_torso.addOrReplaceChild("wing_l", CubeListBuilder.create()
                .texOffs(0, 0).mirror(false).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(2.8F, 2.2F, 2.2F));
        PartDefinition v_torso_wing_l_arm = v_torso_wing_l.addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(0, 64).mirror(false).addBox(0F, -1.1F, -1.1F, 10F, 2.2F, 2.2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition v_torso_wing_l_arm_fore = v_torso_wing_l_arm.addOrReplaceChild("fore", CubeListBuilder.create()
                .texOffs(0, 64).mirror(false).addBox(0F, -1F, -1F, 10F, 2F, 2F)
                .texOffs(0, 64).mirror(false).addBox(9.5F, -0.6F, -0.6F, 2.2F, 1.2F, 1.2F),
                PartPose.offset(10F, 0F, 0F));
        PartDefinition v_torso_wing_l_arm_sec0 = v_torso_wing_l_arm.addOrReplaceChild("sec0", CubeListBuilder.create()
                .texOffs(64, 32).mirror(false).addBox(-2F, 0F, -0.2F, 4F, 14F, 0.4F),
                PartPose.offset(2F, 0F, 0.8F));
        v_torso_wing_l_arm_sec0.addOrReplaceChild("rib", CubeListBuilder.create()
                .texOffs(0, 64).mirror(false).addBox(-0.4F, 0F, -0.5F, 0.8F, 14F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition v_torso_wing_l_arm_sec1 = v_torso_wing_l_arm.addOrReplaceChild("sec1", CubeListBuilder.create()
                .texOffs(64, 32).mirror(false).addBox(-2F, 0F, -0.2F, 4F, 16F, 0.4F),
                PartPose.offset(5.5F, 0F, 0.92F));
        v_torso_wing_l_arm_sec1.addOrReplaceChild("rib", CubeListBuilder.create()
                .texOffs(0, 64).mirror(false).addBox(-0.4F, 0F, -0.5F, 0.8F, 16F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition v_torso_wing_l_arm_sec2 = v_torso_wing_l_arm.addOrReplaceChild("sec2", CubeListBuilder.create()
                .texOffs(64, 32).mirror(false).addBox(-2F, 0F, -0.2F, 4F, 17F, 0.4F),
                PartPose.offset(9F, 0F, 1.04F));
        v_torso_wing_l_arm_sec2.addOrReplaceChild("rib", CubeListBuilder.create()
                .texOffs(0, 64).mirror(false).addBox(-0.4F, 0F, -0.5F, 0.8F, 17F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition v_torso_wing_l_arm_fore_pri0 = v_torso_wing_l_arm_fore.addOrReplaceChild("pri0", CubeListBuilder.create()
                .texOffs(64, 32).mirror(false).addBox(-2F, 0F, -0.2F, 4F, 19F, 0.4F),
                PartPose.offset(2F, 0F, 0.8F));
        v_torso_wing_l_arm_fore_pri0.addOrReplaceChild("rib", CubeListBuilder.create()
                .texOffs(0, 64).mirror(false).addBox(-0.4F, 0F, -0.5F, 0.8F, 19F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition v_torso_wing_l_arm_fore_pri1 = v_torso_wing_l_arm_fore.addOrReplaceChild("pri1", CubeListBuilder.create()
                .texOffs(64, 32).mirror(false).addBox(-2F, 0F, -0.2F, 4F, 21F, 0.4F),
                PartPose.offset(4.5F, 0F, 0.92F));
        v_torso_wing_l_arm_fore_pri1.addOrReplaceChild("rib", CubeListBuilder.create()
                .texOffs(0, 64).mirror(false).addBox(-0.4F, 0F, -0.5F, 0.8F, 21F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition v_torso_wing_l_arm_fore_pri2 = v_torso_wing_l_arm_fore.addOrReplaceChild("pri2", CubeListBuilder.create()
                .texOffs(64, 32).mirror(false).addBox(-2F, 0F, -0.2F, 4F, 22F, 0.4F),
                PartPose.offset(7F, 0F, 1.04F));
        v_torso_wing_l_arm_fore_pri2.addOrReplaceChild("rib", CubeListBuilder.create()
                .texOffs(0, 64).mirror(false).addBox(-0.4F, 0F, -0.5F, 0.8F, 22F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition v_torso_wing_l_arm_fore_pri3 = v_torso_wing_l_arm_fore.addOrReplaceChild("pri3", CubeListBuilder.create()
                .texOffs(64, 32).mirror(false).addBox(-2F, 0F, -0.2F, 4F, 20F, 0.4F),
                PartPose.offset(9.5F, 0F, 1.16F));
        v_torso_wing_l_arm_fore_pri3.addOrReplaceChild("rib", CubeListBuilder.create()
                .texOffs(0, 64).mirror(false).addBox(-0.4F, 0F, -0.5F, 0.8F, 20F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition v_torso_wing_l_arm_fore_pri4 = v_torso_wing_l_arm_fore.addOrReplaceChild("pri4", CubeListBuilder.create()
                .texOffs(64, 32).mirror(false).addBox(-2F, 0F, -0.2F, 4F, 16F, 0.4F),
                PartPose.offset(12F, 0F, 1.28F));
        v_torso_wing_l_arm_fore_pri4.addOrReplaceChild("rib", CubeListBuilder.create()
                .texOffs(0, 64).mirror(false).addBox(-0.4F, 0F, -0.5F, 0.8F, 16F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition v_torso_wing_r = v_torso.addOrReplaceChild("wing_r", CubeListBuilder.create()
                .texOffs(0, 0).mirror(true).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F),
                PartPose.offset(-2.8F, 2.2F, 2.2F));
        PartDefinition v_torso_wing_r_arm = v_torso_wing_r.addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(0, 64).mirror(true).addBox(-10F, -1.1F, -1.1F, 10F, 2.2F, 2.2F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition v_torso_wing_r_arm_fore = v_torso_wing_r_arm.addOrReplaceChild("fore", CubeListBuilder.create()
                .texOffs(0, 64).mirror(true).addBox(-10F, -1F, -1F, 10F, 2F, 2F)
                .texOffs(0, 64).mirror(true).addBox(-11.7F, -0.6F, -0.6F, 2.2F, 1.2F, 1.2F),
                PartPose.offset(-10F, 0F, 0F));
        PartDefinition v_torso_wing_r_arm_sec0 = v_torso_wing_r_arm.addOrReplaceChild("sec0", CubeListBuilder.create()
                .texOffs(64, 32).mirror(true).addBox(-2F, 0F, -0.2F, 4F, 14F, 0.4F),
                PartPose.offset(-2F, 0F, 0.8F));
        v_torso_wing_r_arm_sec0.addOrReplaceChild("rib", CubeListBuilder.create()
                .texOffs(0, 64).mirror(true).addBox(-0.4F, 0F, -0.5F, 0.8F, 14F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition v_torso_wing_r_arm_sec1 = v_torso_wing_r_arm.addOrReplaceChild("sec1", CubeListBuilder.create()
                .texOffs(64, 32).mirror(true).addBox(-2F, 0F, -0.2F, 4F, 16F, 0.4F),
                PartPose.offset(-5.5F, 0F, 0.92F));
        v_torso_wing_r_arm_sec1.addOrReplaceChild("rib", CubeListBuilder.create()
                .texOffs(0, 64).mirror(true).addBox(-0.4F, 0F, -0.5F, 0.8F, 16F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition v_torso_wing_r_arm_sec2 = v_torso_wing_r_arm.addOrReplaceChild("sec2", CubeListBuilder.create()
                .texOffs(64, 32).mirror(true).addBox(-2F, 0F, -0.2F, 4F, 17F, 0.4F),
                PartPose.offset(-9F, 0F, 1.04F));
        v_torso_wing_r_arm_sec2.addOrReplaceChild("rib", CubeListBuilder.create()
                .texOffs(0, 64).mirror(true).addBox(-0.4F, 0F, -0.5F, 0.8F, 17F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition v_torso_wing_r_arm_fore_pri0 = v_torso_wing_r_arm_fore.addOrReplaceChild("pri0", CubeListBuilder.create()
                .texOffs(64, 32).mirror(true).addBox(-2F, 0F, -0.2F, 4F, 19F, 0.4F),
                PartPose.offset(-2F, 0F, 0.8F));
        v_torso_wing_r_arm_fore_pri0.addOrReplaceChild("rib", CubeListBuilder.create()
                .texOffs(0, 64).mirror(true).addBox(-0.4F, 0F, -0.5F, 0.8F, 19F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition v_torso_wing_r_arm_fore_pri1 = v_torso_wing_r_arm_fore.addOrReplaceChild("pri1", CubeListBuilder.create()
                .texOffs(64, 32).mirror(true).addBox(-2F, 0F, -0.2F, 4F, 21F, 0.4F),
                PartPose.offset(-4.5F, 0F, 0.92F));
        v_torso_wing_r_arm_fore_pri1.addOrReplaceChild("rib", CubeListBuilder.create()
                .texOffs(0, 64).mirror(true).addBox(-0.4F, 0F, -0.5F, 0.8F, 21F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition v_torso_wing_r_arm_fore_pri2 = v_torso_wing_r_arm_fore.addOrReplaceChild("pri2", CubeListBuilder.create()
                .texOffs(64, 32).mirror(true).addBox(-2F, 0F, -0.2F, 4F, 22F, 0.4F),
                PartPose.offset(-7F, 0F, 1.04F));
        v_torso_wing_r_arm_fore_pri2.addOrReplaceChild("rib", CubeListBuilder.create()
                .texOffs(0, 64).mirror(true).addBox(-0.4F, 0F, -0.5F, 0.8F, 22F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition v_torso_wing_r_arm_fore_pri3 = v_torso_wing_r_arm_fore.addOrReplaceChild("pri3", CubeListBuilder.create()
                .texOffs(64, 32).mirror(true).addBox(-2F, 0F, -0.2F, 4F, 20F, 0.4F),
                PartPose.offset(-9.5F, 0F, 1.16F));
        v_torso_wing_r_arm_fore_pri3.addOrReplaceChild("rib", CubeListBuilder.create()
                .texOffs(0, 64).mirror(true).addBox(-0.4F, 0F, -0.5F, 0.8F, 20F, 1F),
                PartPose.offset(0F, 0F, 0F));
        PartDefinition v_torso_wing_r_arm_fore_pri4 = v_torso_wing_r_arm_fore.addOrReplaceChild("pri4", CubeListBuilder.create()
                .texOffs(64, 32).mirror(true).addBox(-2F, 0F, -0.2F, 4F, 16F, 0.4F),
                PartPose.offset(-12F, 0F, 1.28F));
        v_torso_wing_r_arm_fore_pri4.addOrReplaceChild("rib", CubeListBuilder.create()
                .texOffs(0, 64).mirror(true).addBox(-0.4F, 0F, -0.5F, 0.8F, 16F, 1F),
                PartPose.offset(0F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    // ------------------------------------------------------------------ Rendering

    public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay) {
        root.render(poseStack, consumer, packedLight, packedOverlay);
    }

    /** Leuchtende Augen: alles ausser den Augen ueberspringen und mit "eyes"-RenderType zeichnen. */
    public void renderEyeGlow(PoseStack poseStack, VertexConsumer consumer) {
        root.getAllParts().forEach(part -> part.skipDraw = true);
        eyeL.skipDraw = false;
        eyeR.skipDraw = false;
        root.render(poseStack, consumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        root.getAllParts().forEach(part -> part.skipDraw = false);
    }

    /** Wie beim Spielermodell: bis zur Hand transformieren (fuer gehaltene Gegenstaende). */
    public void translateToHand(HumanoidArm arm, PoseStack poseStack) {
        ModelPart a = arm == HumanoidArm.LEFT ? armL : armR;
        ModelPart h = arm == HumanoidArm.LEFT ? handL : handR;
        a.translateAndRotate(poseStack);
        h.translateAndRotate(poseStack);
        poseStack.translate(0.0F, 1.5F / 16.0F, 0.0F);
    }

    // ------------------------------------------------------------------ Animation

    public void animate(Input p) {
        float t = p.time;
        float fl = p.flight;
        float walk = p.limbAmt;
        float ls = p.limbSwing;
        float crouch = p.crouch;

        root.y = crouch * 4.0F;

        torso.xRot = Mth.lerp(fl, 0.12F + 0.025F * Mth.sin(t * 0.08F) + crouch * 0.55F, 0.0F);

        float hp = Mth.clamp(p.headPitch * Mth.DEG_TO_RAD, -0.9F, 0.9F);
        float hy = Mth.clamp(p.headYaw * Mth.DEG_TO_RAD, -1.0F, 1.0F);
        head.xRot = Mth.lerp(fl, hp + 0.03F * Mth.sin(t * 0.08F) - crouch * 0.25F, -1.3F + 0.05F * Mth.sin(t * 0.1F));
        head.yRot = hy * (1.0F - 0.7F * fl) + 0.10F * Mth.sin(t * 0.02F) * (1.0F - walk) * (1.0F - fl);
        jaw.xRot = 0.05F + 0.03F * Mth.sin(t * 0.08F + 1.0F) + p.roar * 0.7F;

        limbs(true, armL, handL, legL, shinL, footL, t, ls, walk, fl, crouch);
        limbs(false, armR, handR, legR, shinR, footR, t, ls, walk, fl, crouch);

        float amp = 0.4F + 0.6F * p.speed01;
        tail0.xRot = Mth.lerp(fl, -0.2F + 0.05F * Mth.sin(t * 0.04F), -1.42F) + fl * 0.15F * Mth.sin(t * 0.18F) * amp;
        tail0.yRot = (0.18F * Mth.sin(t * 0.05F) + 0.12F * Mth.sin(ls * 0.6662F) * walk) * (1.0F - 0.3F * fl)
                + fl * 0.22F * Mth.sin(t * 0.12F) * amp;
        ModelPart[] tail = {tail1, tail2, tail3};
        float[] k = {0.7F, 1.4F, 2.1F};
        for (int i = 0; i < 3; i++) {
            tail[i].xRot = 0.10F + 0.02F * i + fl * 0.2F * Mth.sin(t * 0.18F - 0.8F * (i + 1)) * amp;
            tail[i].yRot = (0.22F + 0.04F * i) * Mth.sin(t * 0.05F - k[i]) * (1.0F + fl * 0.8F);
        }

        wing(wingL, 1.0F, 0.0F, p, t, fl);
        wing(wingR, -1.0F, 0.35F, p, t, fl);
    }

    private void limbs(boolean left, ModelPart arm, ModelPart hand, ModelPart leg, ModelPart shin, ModelPart foot,
                       float t, float ls, float walk, float fl, float crouch) {
        float s = left ? 1.0F : -1.0F;
        float swing = Mth.cos(ls * 0.6662F + (left ? 0.0F : Mth.PI)) * walk;
        arm.xRot = Mth.lerp(fl, swing * 0.8F + 0.06F * Mth.sin(t * 0.09F + s) - crouch * 0.7F, 0.35F);
        arm.zRot = -s * Mth.lerp(fl, 0.12F, 0.30F);
        hand.xRot = Mth.lerp(fl, -0.25F, -0.4F);

        float sw = Mth.cos(ls * 0.6662F + (left ? Mth.PI : 0.0F)) * 0.9F * walk;
        float thSt = -0.5F + sw - crouch * 0.55F;
        float shSt = 0.9F + Math.max(0.0F, -sw) * 0.8F + crouch * 1.1F;
        float ftSt = -(thSt + shSt); // Fuss bleibt am Boden waagerecht
        leg.xRot = Mth.lerp(fl, thSt, 0.15F + 0.08F * Mth.sin(t * 0.11F + s));
        leg.zRot = -s * Mth.lerp(fl, 0.05F, 0.10F);
        shin.xRot = Mth.lerp(fl, shSt, 0.35F);
        foot.xRot = Mth.lerp(fl, ftSt, 0.45F);
    }

    private void wing(Wing w, float s, float ph, Input p, float t, float fl) {
        float lift = p.lift + (s > 0 ? p.bank : -p.bank);
        float sweep = p.sweep;
        float open = p.open;
        float flutter = p.flutter;

        // Stand: "oben" liegt in der Fluegelebene, "hinten" ausserhalb. Flug: umgekehrt (Koerper liegt waagerecht).
        float thetaP = Mth.lerp(fl, -lift, sweep);
        float thetaO = Mth.lerp(fl, sweep, lift);
        w.shoulder.xRot = -0.08F * fl;
        w.shoulder.yRot = -s * thetaO;
        w.shoulder.zRot = s * (thetaP + 0.05F * Mth.sin(t * 0.07F + ph) * (1.0F - fl));

        float fs = 0.30F + 0.25F * flutter;
        w.arm.zRot = s * (0.05F + 0.08F * Mth.sin(t * 0.09F + ph)) * (1.0F - open * 0.6F);
        w.fore.yRot = -s * (0.12F + 0.25F * flutter * Mth.sin(t * fs - 0.5F + ph));
        w.fore.zRot = s * (0.10F * (1.0F - open) + 0.30F * flutter * Mth.sin(t * fs - 0.9F + ph));

        for (int i = 0; i < w.sec.length; i++) {
            float g = Mth.lerp(open, CLOSED, SEC_OPEN[i]);
            w.sec[i].zRot = -s * g;
            w.sec[i].xRot = flutter * 0.16F * Mth.sin(t * fs - 0.6F * i - 1.0F + ph);
        }
        for (int i = 0; i < w.pri.length; i++) {
            float g = Mth.lerp(open, CLOSED, PRI_OPEN[i]);
            w.pri[i].zRot = -s * g;
            w.pri[i].xRot = flutter * 0.22F * Mth.sin(t * fs - 0.6F * i - 1.6F + ph);
        }
    }
}
