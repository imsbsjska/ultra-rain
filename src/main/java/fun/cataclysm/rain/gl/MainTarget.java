package fun.cataclysm.rain.gl;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.textures.GpuTexture;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL45;

/** OpenGL ids of the game's main framebuffer. */
record MainTarget(int color, int depth, int width, int height) {
    private static boolean warned;

    static MainTarget get(Minecraft mc) {
        RenderTarget target = mc.gameRenderer.mainRenderTarget();
        if (target == null || target.getColorTextureView() == null || target.getDepthTextureView() == null) return null;
        GpuTexture color = target.getColorTextureView().texture();
        GpuTexture depth = target.getDepthTextureView().texture();
        if (color instanceof GlTexture c && depth instanceof GlTexture d) {
            return new MainTarget(c.glId(), d.glId(), color.getWidth(0), color.getHeight(0));
        }
        if (!warned) {
            warned = true;
            System.err.println("[Rain] Нужен графический API OpenGL (сейчас Vulkan). Дождь отключён.");
        }
        return null;
    }

    static boolean zeroToOne() {
        return GL.getCapabilities().glClipControl != 0L
                && GL11.glGetInteger(GL45.GL_CLIP_DEPTH_MODE) == GL45.GL_ZERO_TO_ONE;
    }

    /** True when nearer points get a larger depth value. */
    static boolean reversedZ(Matrix4f projection) {
        Vector4f near = projection.transform(new Vector4f(0, 0, -1, 1));
        Vector4f far = projection.transform(new Vector4f(0, 0, -100, 1));
        return near.z / near.w > far.z / far.w;
    }
}
