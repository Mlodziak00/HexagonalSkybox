package net.lightglow.hexsky;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.opengl.GL11;

@Mod.EventBusSubscriber(modid = HexSky.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT
)
public class SkyboxRenderer {
    private static final ResourceLocation SKYBOX =
            new ResourceLocation(HexSky.MODID, "textures/enviornment/hexsky.png");
    private static final ResourceLocation SKYBOX2 =
            new ResourceLocation(HexSky.MODID, "textures/enviornment/hexsky2.png");

    public static void renderInsideSky(PoseStack ms, ClientLevel level, float partialTicks) {
        RenderSystem.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
        );

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, SKYBOX);

        RenderSystem.disableCull();
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);

        renderLayer(ms, level, partialTicks, 0.01F, 0.6F, 45, 0, true);

        RenderSystem.setShaderTexture(0, SKYBOX2);

        renderLayer(ms, level, partialTicks, 0.01F, 0.25F, 0, 60, false);

        renderLayer(ms, level, partialTicks, 0.01F, 0.15F, 45, 0, true);

        RenderSystem.enableCull();

        RenderSystem.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
        );
    }


    private static void renderLayer(PoseStack ms, ClientLevel level, float time, float speed, float colorStrength, int offset, float yOffset, boolean clockwise) {

        ms.pushPose();

        float rotation = (level.getDayTime() + time) * speed;

        if (!clockwise) {
            rotation = -rotation;
        }

        ms.mulPose(Vector3f.YP.rotationDegrees(rotation + offset));
        ms.mulPose(Vector3f.ZP.rotationDegrees(yOffset));

        Vec3 fog = level.getSkyColor(
                Minecraft.getInstance().gameRenderer.getMainCamera().getPosition(),
                time
        );

        float r = (float) fog.x;
        float g = (float) fog.y;
        float b = (float) fog.z;


        RenderSystem.setShaderColor(r, g, b, colorStrength);

        Tesselator tess = Tesselator.getInstance();
        BufferBuilder buffer = tess.getBuilder();
        Matrix4f mat = ms.last().pose();

        float size = 33 * Minecraft.getInstance().options.renderDistance().get();

        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        drawCube(buffer, mat, size);
        tess.end();

        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        ms.popPose();
    }


    private static void drawCube(BufferBuilder buffer, Matrix4f mat, float s) {

        float uUnit = 1F / 4F;
        float vUnit = 1F / 3F;

        // FRONT
        quad(buffer, mat, -s,-s, s,  s,-s, s,  s, s, s, -s, s, s, 1,1,uUnit,vUnit);
        // BACK
        quad(buffer, mat,  s,-s,-s, -s,-s,-s, -s, s,-s,  s, s,-s, 3,1,uUnit,vUnit);
        // LEFT
        quad(buffer, mat, -s,-s,-s, -s,-s, s, -s, s, s, -s, s,-s, 0,1,uUnit,vUnit);
        // RIGHT
        quad(buffer, mat,  s,-s, s,  s,-s,-s,  s, s,-s,  s, s, s, 2,1,uUnit,vUnit);
        // UP
        quad(buffer, mat, -s, s, s,  s, s, s,  s, s,-s, -s, s,-s, 1,0,uUnit,vUnit);
        // DOWN
        quad(buffer, mat, -s,-s,-s,  s,-s,-s,  s,-s, s, -s,-s, s, 1,2,uUnit,vUnit);
    }

    private static void quad(BufferBuilder buffer, Matrix4f mat, float x1,float y1,float z1, float x2,float y2,float z2, float x3,float y3,float z3, float x4,float y4,float z4, int col,int row, float uUnit,float vUnit) {
        float u0 = col * uUnit;
        float v0 = row * vUnit;
        float u1 = u0 + uUnit;
        float v1 = v0 + vUnit;

        buffer.vertex(mat, x1,y1,z1).uv(u0,v1).endVertex();
        buffer.vertex(mat, x2,y2,z2).uv(u1,v1).endVertex();
        buffer.vertex(mat, x3,y3,z3).uv(u1,v0).endVertex();
        buffer.vertex(mat, x4,y4,z4).uv(u0,v0).endVertex();
    }
}
