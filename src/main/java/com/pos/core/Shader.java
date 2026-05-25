package com.pos.core;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL11;
public class Shader {
    private int programID;

    public Shader(String vertexSrc, String fragmentSrc) {
        int vertexID = compileShader(vertexSrc, GL20.GL_VERTEX_SHADER);
        int fragmentID = compileShader(fragmentSrc, GL20.GL_FRAGMENT_SHADER);

        programID = GL20.glCreateProgram();
        GL20.glAttachShader(programID, vertexID);
        GL20.glAttachShader(programID, fragmentID);
        GL20.glLinkProgram(programID);

        if (GL20.glGetProgrami(programID, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
            throw new RuntimeException("Error en Linker: " + GL20.glGetProgramInfoLog(programID));
        }
    }

    private int compileShader(String src, int type) {
        int id = GL20.glCreateShader(type);
        GL20.glShaderSource(id, src);
        GL20.glCompileShader(id);
        if (GL20.glGetShaderi(id, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
            throw new RuntimeException("Error en Shader: " + GL20.glGetShaderInfoLog(id));
        }
        return id;
    }

    public void use() { GL20.glUseProgram(programID); }
    public void detach() { GL20.glUseProgram(0); }

    public void setUniform(String name, float value) {
        int location = org.lwjgl.opengl.GL20.glGetUniformLocation(this.programID, name);
        org.lwjgl.opengl.GL20.glUniform1f(location, value);
    }
    public void setUniform(String name, float x, float y) {
        int loc = GL20.glGetUniformLocation(programID, name);
        GL20.glUniform2f(loc, x, y);
    }
    public void setUniform(String name, float r, float g, float b) {
        int loc = GL20.glGetUniformLocation(programID, name);
        GL20.glUniform3f(loc, r, g, b);
    }

}
