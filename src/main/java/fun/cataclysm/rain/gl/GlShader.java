package fun.cataclysm.rain.gl;

import org.joml.Matrix4fc;
import org.lwjgl.opengl.GL20;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

final class GlShader {
    private final int program;

    GlShader(String vertex, String fragment) {
        int v = compile(GL20.GL_VERTEX_SHADER, vertex + ".vsh");
        int f = compile(GL20.GL_FRAGMENT_SHADER, fragment + ".fsh");
        program = GL20.glCreateProgram();
        GL20.glAttachShader(program, v);
        GL20.glAttachShader(program, f);
        GL20.glLinkProgram(program);
        GL20.glDeleteShader(v);
        GL20.glDeleteShader(f);
        if (GL20.glGetProgrami(program, GL20.GL_LINK_STATUS) == 0) {
            throw new IllegalStateException(GL20.glGetProgramInfoLog(program));
        }
    }

    private static int compile(int type, String name) {
        try (InputStream in = GlShader.class.getResourceAsStream("/assets/rainmod/shaders/" + name)) {
            if (in == null) throw new IllegalStateException("Missing shader " + name);
            int id = GL20.glCreateShader(type);
            GL20.glShaderSource(id, new String(in.readAllBytes(), StandardCharsets.UTF_8));
            GL20.glCompileShader(id);
            if (GL20.glGetShaderi(id, GL20.GL_COMPILE_STATUS) == 0) {
                throw new IllegalStateException(name + ": " + GL20.glGetShaderInfoLog(id));
            }
            return id;
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    void bind() { GL20.glUseProgram(program); }
    void delete() { GL20.glDeleteProgram(program); }
    private int at(String name) { return GL20.glGetUniformLocation(program, name); }
    void setUniform1i(String name, int value) { GL20.glUniform1i(at(name), value); }
    void setUniform1f(String name, float value) { GL20.glUniform1f(at(name), value); }
    void setUniform2f(String name, float x, float y) { GL20.glUniform2f(at(name), x, y); }
    void setUniformMatrix4f(String name, Matrix4fc m) { GL20.glUniformMatrix4fv(at(name), false, m.get(new float[16])); }
}
