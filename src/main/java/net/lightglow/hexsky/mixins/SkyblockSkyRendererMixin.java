package net.lightglow.hexsky.mixins;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.botania.client.render.world.SkyblockSkyRenderer;


@Mixin(SkyblockSkyRenderer.class)
public class SkyblockSkyRendererMixin {

    @Inject(method = "renderExtra",
            at = @At("HEAD"),
            remap = false)
    private static void hexsky$pushScaleExtra(PoseStack ms, ClientLevel world, float partialTicks, float insideVoid, CallbackInfo ci) {
        ms.pushPose();
        int renderDist =  Minecraft.getInstance().options.renderDistance().get();
        ms.scale(0.5F * renderDist, 0.5F * renderDist, 0.5F * renderDist);
    }

    @Inject(method = "renderExtra",
            at = @At("TAIL"),
            remap = false)
    private static void hexsky$popScaleExtra(PoseStack ms, ClientLevel world, float partialTicks, float insideVoid, CallbackInfo ci) {
        ms.popPose();
    }

    @Inject(method = "renderStars",
            at = @At("HEAD"),
            remap = false)
    private static void hexsky$pushScaleStar(VertexBuffer starVBO, PoseStack ms, Matrix4f projMat, float partialTicks, Runnable resetFog, CallbackInfo ci) {
        ms.pushPose();
        int renderDist =  Minecraft.getInstance().options.renderDistance().get();
        ms.scale(0.5F * renderDist, 0.5F * renderDist, 0.5F * renderDist);
    }

    @Inject(method = "renderStars",
            at = @At("TAIL"),
            remap = false)
    private static void hexsky$popScaleStar(VertexBuffer starVBO, PoseStack ms, Matrix4f projMat, float partialTicks, Runnable resetFog, CallbackInfo ci) {
        ms.popPose();
    }

    @Inject(method = "renderExtra",
            at = @At(value = "INVOKE",
                target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V",
                ordinal = 2,
                shift = At.Shift.AFTER))
    private static void hexsky$popScaleRainbow(PoseStack ms, ClientLevel world, float partialTicks, float insideVoid, CallbackInfo ci) {
        float renderDist =  (float) Minecraft.getInstance().options.renderDistance().get() / 3;
        ms.scale(renderDist, renderDist, renderDist);
    }
}
