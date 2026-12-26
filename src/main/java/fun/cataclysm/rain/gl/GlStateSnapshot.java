package fun.cataclysm.rain.gl;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;

/** Saves the GL state we touch, so the game's own state cache stays correct. */
final class GlStateSnapshot {
    private static final int[] CAPS = {GL11.GL_BLEND, GL11.GL_DEPTH_TEST, GL11.GL_CULL_FACE,
            GL11.GL_SCISSOR_TEST, GL30.GL_FRAMEBUFFER_SRGB};

    private final boolean[] caps = new boolean[CAPS.length];
    private final int[] viewport = new int[4];
    private final int[] colorMask = new int[4];
    private final int[] textures = new int[2];
    private final int[] samplers = new int[2];
    private int program, vao, vbo, readFbo, drawFbo, activeTexture, depthFunc;
    private int srcRgb, dstRgb, srcAlpha, dstAlpha;
    private boolean depthMask;

    static GlStateSnapshot capture() {
        GlStateSnapshot s = new GlStateSnapshot();
        for (int i = 0; i < CAPS.length; i++) s.caps[i] = GL11.glIsEnabled(CAPS[i]);
        GL11.glGetIntegerv(GL11.GL_VIEWPORT, s.viewport);
        GL11.glGetIntegerv(GL11.GL_COLOR_WRITEMASK, s.colorMask);
        s.program = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        s.vao = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
        s.vbo = GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
        s.readFbo = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        s.drawFbo = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        s.depthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
        s.depthMask = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        s.srcRgb = GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB);
        s.dstRgb = GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
        s.srcAlpha = GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA);
        s.dstAlpha = GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
        s.activeTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        for (int i = 0; i < 2; i++) {
            GL13.glActiveTexture(GL13.GL_TEXTURE0 + i);
            s.textures[i] = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
            s.samplers[i] = GL11.glGetInteger(GL33.GL_SAMPLER_BINDING);
        }
        GL13.glActiveTexture(s.activeTexture);
        return s;
    }

    void restore() {
        for (int i = 0; i < CAPS.length; i++) {
            if (caps[i]) GL11.glEnable(CAPS[i]); else GL11.glDisable(CAPS[i]);
        }
        GL11.glViewport(viewport[0], viewport[1], viewport[2], viewport[3]);
        GL11.glColorMask(colorMask[0] != 0, colorMask[1] != 0, colorMask[2] != 0, colorMask[3] != 0);
        GL20.glUseProgram(program);
        GL30.glBindVertexArray(vao);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo);
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, readFbo);
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, drawFbo);
        GL11.glDepthFunc(depthFunc);
        GL11.glDepthMask(depthMask);
        GL14.glBlendFuncSeparate(srcRgb, dstRgb, srcAlpha, dstAlpha);
        for (int i = 0; i < 2; i++) {
            GL13.glActiveTexture(GL13.GL_TEXTURE0 + i);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, textures[i]);
            GL33.glBindSampler(i, samplers[i]);
        }
        GL13.glActiveTexture(activeTexture);
    }
}
