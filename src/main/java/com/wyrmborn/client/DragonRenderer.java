package com.wyrmborn.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.wyrmborn.DragonData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

/**
 * Eigener Renderer fuer Spieler in Drachenform. Ersetzt das Spielermodell komplett
 * (RenderPlayerEvent.Pre wird abgebrochen und hier gezeichnet).
 */
public final class DragonRenderer {
    private static DragonModel model;

    public static void reset() {
        model = null;
    }

    private static DragonModel model() {
        if (model == null) {
            model = new DragonModel(Minecraft.getInstance().getEntityModels().bakeLayer(DragonModel.LAYER));
        }
        return model;
    }

    public static void render(AbstractClientPlayer p, DragonData data, float pt, PoseStack ps,
                              MultiBufferSource buffer, int light) {
        Minecraft mc = Minecraft.getInstance();
        DragonModel m = model();
        DragonAnimState st = DragonAnimState.getOrCreate(p);

        float bodyYaw = Mth.rotLerp(pt, p.yBodyRotO, p.yBodyRot);
        float headYaw = Mth.rotLerp(pt, p.yHeadRotO, p.yHeadRot);
        float pitch = Mth.lerp(pt, p.xRotO, p.getXRot());
        float fl = st.flight(pt);

        m.animate(buildInput(p, st, pt, Mth.wrapDegrees(headYaw - bodyYaw), pitch));

        ps.pushPose();
        float scale = p.getScale();
        ps.scale(scale, scale, scale);
        ps.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        if (p.deathTime > 0) {
            float f = Mth.sqrt(Mth.clamp((p.deathTime + pt - 1.0F) / 20.0F * 1.6F, 0.0F, 1.0F));
            ps.mulPose(Axis.ZP.rotationDegrees(f * 90.0F));
        }
        if (fl > 0.001F) {
            // Flugpose: Koerper kippt um die Koerpermitte in Blickrichtung (wie bei Vanilla-Schwimmen/Elytra),
            // in Kurven rollt er leicht um die Laengsachse
            ps.translate(0.0F, 1.0F, 0.0F);
            ps.mulPose(Axis.XP.rotationDegrees(fl * (-90.0F - pitch)));
            ps.mulPose(Axis.YP.rotationDegrees(st.bank(pt) * 50.0F * fl));
            ps.translate(0.0F, -1.0F, 0.0F);
        }
        ps.scale(-1.0F, -1.0F, 1.0F);
        ps.translate(0.0F, -1.501F, 0.0F);

        ResourceLocation texture = DragonTextures.get(data);
        int overlay = LivingEntityRenderer.getOverlayCoords(p, 0.0F);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
        m.render(ps, consumer, light, overlay);
        m.renderEyeGlow(ps, buffer.getBuffer(RenderType.eyes(texture)));

        renderHand(p, p.getMainHandItem(), p.getMainArm(), m, ps, buffer, light);
        renderHand(p, p.getOffhandItem(), p.getMainArm().getOpposite(), m, ps, buffer, light);
        ps.popPose();

        renderNameTag(p, ps, buffer, light, mc);
    }

    // ------------------------------------------------------------------ Animationswerte

    private static DragonModel.Input buildInput(AbstractClientPlayer p, DragonAnimState st, float pt,
                                                float netHeadYaw, float pitch) {
        DragonModel.Input in = new DragonModel.Input();
        float fl = st.flight(pt);
        float sp = st.speed01(pt);
        float u = st.takeoffU(pt);

        in.time = p.tickCount + pt;
        in.limbSwing = p.walkAnimation.position(pt);
        in.limbAmt = Math.min(p.walkAnimation.speed(pt), 1.0F) * (1.0F - fl);
        in.headYaw = netHeadYaw;
        in.headPitch = pitch;
        in.flight = fl;
        in.speed01 = sp;
        in.bank = st.bank(pt);

        // Fluegel am Boden: angehoben, leichtes Atmen, gelegentliches Aufplustern (Idle)
        float walk = in.limbAmt;
        float ruffleT = in.time % 220.0F;
        float ruffle = ruffleT < 16.0F ? Mth.sin(ruffleT / 16.0F * Mth.PI) : 0.0F;
        float openSt = Mth.lerp(walk, 0.18F, 0.30F);
        float liftSt = Mth.lerp(walk, 0.9F, 0.8F) + 0.10F * ruffle * Mth.sin(in.time * 1.2F);
        float sweepSt = 0.3F;
        float flutterSt = 0.1F + ruffle * 0.6F;

        // Fluegel im Flug: Schlagzyklus (Abschlag schneller als Aufschlag); schwebend kraeftig, im Reiseflug sparsamer
        float phase = st.wingPhase(pt);
        float wave = Mth.sin(phase) + 0.25F * Mth.sin(2.0F * phase - 0.6F);
        float amp = Mth.lerp(sp, 0.75F, 0.4F);
        float liftFl = 0.12F + amp * wave;
        float sweepFl = 0.15F + 0.4F * sp;
        float flutterFl = 0.3F;
        if (pitch > 35.0F && sp > 0.6F) { // Sturzflug: Fluegel anlegen
            float dive = Mth.clamp((pitch - 35.0F) / 40.0F, 0.0F, 1.0F);
            liftFl -= 0.25F * dive;
            sweepFl += 0.4F * dive;
            flutterFl *= 1.0F - 0.6F * dive;
        }

        in.open = Mth.lerp(fl, openSt, 1.0F);
        in.lift = Mth.lerp(fl, liftSt, liftFl);
        in.sweep = Mth.lerp(fl, sweepSt, sweepFl);
        in.flutter = Mth.lerp(fl, flutterSt, flutterFl);

        // Start-Animation uebersteuert die normale Pose (Kauern -> Absprung -> Aufwaertsschlaege)
        if (u >= 0.0F) {
            float w = DragonAnimState.takeoffWeight(u);
            in.crouch = DragonAnimState.crouch(u);
            in.roar = DragonAnimState.roar(u);
            in.open = Mth.lerp(w, in.open, DragonAnimState.wingOpen(u));
            in.lift = Mth.lerp(w, in.lift, DragonAnimState.wingLift(u));
            in.sweep = Mth.lerp(w, in.sweep, 0.2F);
            in.flutter = Mth.lerp(w, in.flutter, 0.4F);
        }
        return in;
    }

    // ------------------------------------------------------------------ Zubehoer

    private static void renderHand(AbstractClientPlayer p, ItemStack stack, HumanoidArm arm, DragonModel m,
                                   PoseStack ps, MultiBufferSource buffer, int light) {
        if (stack.isEmpty()) {
            return;
        }
        boolean left = arm == HumanoidArm.LEFT;
        ps.pushPose();
        m.translateToHand(arm, ps);
        ps.mulPose(Axis.XP.rotationDegrees(-90.0F));
        ps.mulPose(Axis.YP.rotationDegrees(180.0F));
        ps.translate((left ? -1 : 1) / 16.0F, 0.125F, -0.625F);
        ItemDisplayContext ctx = left ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
        Minecraft.getInstance().getItemRenderer().renderStatic(p, stack, ctx, left, ps, buffer, p.level(), light,
                OverlayTexture.NO_OVERLAY, p.getId() + ctx.ordinal());
        ps.popPose();
    }

    /** Namensschild ueber dem Kopf (wie bei Vanilla, nur nicht fuer die eigene Figur). */
    private static void renderNameTag(AbstractClientPlayer p, PoseStack ps, MultiBufferSource buffer, int light, Minecraft mc) {
        if (p == mc.player || p.isInvisible() || p.isDiscrete() || !Minecraft.renderNames()) {
            return;
        }
        if (mc.getEntityRenderDispatcher().distanceToSqr(p) > 4096.0D) {
            return;
        }
        Component name = p.getDisplayName();
        Font font = mc.font;
        ps.pushPose();
        ps.translate(0.0F, p.getBbHeight() + 0.5F, 0.0F);
        ps.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        ps.scale(-0.025F, -0.025F, 0.025F);
        Matrix4f matrix = ps.last().pose();
        float x = -font.width(name) / 2.0F;
        int bg = (int) (mc.options.getBackgroundOpacity(0.25F) * 255.0F) << 24;
        font.drawInBatch(name, x, 0.0F, 0x20FFFFFF, false, matrix, buffer, Font.DisplayMode.SEE_THROUGH, bg, light);
        font.drawInBatch(name, x, 0.0F, 0xFFFFFFFF, false, matrix, buffer, Font.DisplayMode.NORMAL, 0, light);
        ps.popPose();
    }

    private DragonRenderer() {}
}
