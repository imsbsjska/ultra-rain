package fun.cataclysm.rain.gl;

import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import java.util.Arrays;

/** Draws rain particles into the main framebuffer with depth test and no depth write. */
public final class ParticleRenderer implements AutoCloseable {
    private static final QuadBuffer BUFFER = new QuadBuffer();
    private static GlShader shader;
    private static int fbo, vao, vbo;
    private static boolean failed;

    private final GlStateSnapshot snapshot;

    private ParticleRenderer(GlStateSnapshot snapshot) {
        this.snapshot = snapshot;
    }

    public static ParticleRenderer begin(Minecraft mc, Matrix4fc view, Matrix4f projection) {
        if (failed) return null;
        MainTarget target = MainTarget.get(mc);
        if (target == null) return null;
        GlStateSnapshot snapshot = GlStateSnapshot.capture();
        try {
            init();
            GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, fbo);
            GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D, target.color(), 0);
            GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL11.GL_TEXTURE_2D, target.depth(), 0);
            if (GL30.glCheckFramebufferStatus(GL30.GL_FRAMEBUFFER) != GL30.GL_FRAMEBUFFER_COMPLETE) {
                snapshot.restore();
                return null;
            }
            GL11.glViewport(0, 0, target.width(), target.height());
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthFunc(MainTarget.reversedZ(projection) ? GL11.GL_GEQUAL : GL11.GL_LEQUAL);
            GL11.glDepthMask(false);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
            GL11.glDisable(GL30.GL_FRAMEBUFFER_SRGB);
            GL11.glColorMask(true, true, true, true);
            shader.bind();
            shader.setUniformMatrix4f("u_View", view);
            shader.setUniformMatrix4f("u_Projection", projection);
            GL30.glBindVertexArray(vao);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo);
            return new ParticleRenderer(snapshot);
        } catch (Throwable t) {
            failed = true;
            snapshot.restore();
            System.err.println("[Rain] particle renderer disabled: " + t.getMessage());
            return null;
        }
    }

    private static void init() {
        if (shader != null) return;
        shader = new GlShader("particle", "particle");
        fbo = GL30.glGenFramebuffers();
        vao = GL30.glGenVertexArrays();
        vbo = GL15.glGenBuffers();
        GL30.glBindVertexArray(vao);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo);
        GL20.glEnableVertexAttribArray(0);
        GL20.glVertexAttribPointer(0, 3, GL11.GL_FLOAT, false, 28, 0L);
        GL20.glEnableVertexAttribArray(1);
        GL20.glVertexAttribPointer(1, 4, GL11.GL_FLOAT, false, 28, 12L);
    }

    public void blend(boolean additive) {
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, additive ? GL11.GL_ONE : GL11.GL_ONE_MINUS_SRC_ALPHA);
    }

    public static QuadBuffer buffer() {
        BUFFER.clear();
        return BUFFER;
    }

    public static void draw(QuadBuffer buffer) {
        if (buffer.size == 0) return;
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, Arrays.copyOf(buffer.data, buffer.size), GL15.GL_STREAM_DRAW);
        GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, buffer.size / 7);
    }

    @Override
    public void close() {
        // Detach the game's textures so a window resize can free them.
        GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D, 0, 0);
        GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL11.GL_TEXTURE_2D, 0, 0);
        snapshot.restore();
    }
}
