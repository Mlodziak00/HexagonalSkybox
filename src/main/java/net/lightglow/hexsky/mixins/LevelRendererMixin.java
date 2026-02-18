package net.lightglow.hexsky.mixins;

import com.mojang.blaze3d.vertex.PoseStack;

import com.mojang.math.Matrix4f;
import net.lightglow.hexsky.SkyboxRenderer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    @Shadow @Nullable private ClientLevel level;

    @Inject(method = "renderSky",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/ClientLevel;getRainLevel(F)F",
                    shift = At.Shift.AFTER
            ),
            require = 0)
    private void hexsky$afterSky(PoseStack poseStack, Matrix4f pProjectionMatrix, float partialTick, Camera pCamera, boolean p_202428_, Runnable pSkyFogSetup, CallbackInfo ci) {

        if (Minecraft.getInstance().level != null) {
            SkyboxRenderer.renderInsideSky(
                    poseStack,
                    Minecraft.getInstance().level,
                    partialTick
            );
        }
    }
}
