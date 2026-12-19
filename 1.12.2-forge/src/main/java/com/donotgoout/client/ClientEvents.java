package com.donotgoout.client;

import com.donotgoout.DngoConfig;
import com.donotgoout.GloomClock;
import com.donotgoout.LightEvaluator;
import com.donotgoout.LightRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Client-only presentation: the pitch-black overlay and the stretched view
 * that comes with the gloom. The gloom clock here is cosmetic - the server
 * clock in GloomManager is the one that spawns the Soul.
 */
@SideOnly(Side.CLIENT)
public final class ClientEvents {
    private GloomClock gloom;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        DngoConfig.Values cfg = DngoConfig.get();
        if (mc.player == null || mc.world == null) {
            if (gloom != null) {
                gloom.reset();
            }
            return;
        }
        if (gloom == null) {
            gloom = new GloomClock(cfg.gloom_voices_seconds * 20, cfg.gloom_view_seconds * 20,
                    cfg.gloom_manifest_seconds * 20);
        }
        int light = LightEvaluator.safeLightCached(mc.world, mc.player).level;
        gloom.advance(light <= cfg.gloom_max_light, light >= cfg.safe_light);
    }

    /**
     * Draws the blackout in the HELMET slot: that Pre event always fires right
     * after the 2D overlay projection is set up and before any HUD element,
     * so the HUD stays readable on top of the darkness.
     */
    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.HELMET) {
            return;
        }
        DngoConfig.Values cfg = DngoConfig.get();
        if (!cfg.enabled || !cfg.true_darkness) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null) {
            return;
        }
        BlockPos eyes = new BlockPos(mc.player.getPositionEyes(1.0F));
        int light = LightEvaluator.visualLight(mc.world, eyes);
        float alpha = LightRules.darknessAlpha(light, cfg.max_darkness_alpha);
        if (alpha < 0.01F) {
            return;
        }
        drawBlackout(event.getResolution(), alpha);
    }

    private void drawBlackout(ScaledResolution resolution, float alpha) {
        int width = resolution.getScaledWidth();
        int height = resolution.getScaledHeight();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO);
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        buffer.begin(7, DefaultVertexFormats.POSITION_COLOR);
        buffer.pos(0.0D, height, 0.0D).color(0.0F, 0.0F, 0.0F, alpha).endVertex();
        buffer.pos(width, height, 0.0D).color(0.0F, 0.0F, 0.0F, alpha).endVertex();
        buffer.pos(width, 0.0D, 0.0D).color(0.0F, 0.0F, 0.0F, alpha).endVertex();
        buffer.pos(0.0D, 0.0D, 0.0D).color(0.0F, 0.0F, 0.0F, alpha).endVertex();
        tessellator.draw();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /** "Your view will be extended": the FOV slowly widens during the ritual. */
    @SubscribeEvent
    public void onFov(EntityViewRenderEvent.FOVModifier event) {
        if (gloom == null) {
            return;
        }
        int ticks = gloom.ticks();
        if (ticks < gloom.viewAt()) {
            return;
        }
        float progress = Math.min(1.0F, (ticks - gloom.viewAt()) / 400.0F);
        event.setFOV(event.getFOV() * (1.0F + 0.12F * progress));
    }
}
