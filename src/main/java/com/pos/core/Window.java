package com.pos.core;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
public class Window {
    private long handle;
    private int width, height;

    public Window(int width, int height, String title) {
        if (!GLFW.glfwInit()) throw new IllegalStateException("No se pudo iniciar GLFW");

        // Configuración básica (Igual a la que ya tienes)
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR, 3);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR, 3);

        handle = GLFW.glfwCreateWindow(width, height, title, 0, 0);
        GLFW.glfwMakeContextCurrent(handle);
        GL.createCapabilities();
        GLFW.glfwSwapInterval(1); // V-Sync
    }

    public boolean shouldClose() { return GLFW.glfwWindowShouldClose(handle); }
    public void update() {
        GLFW.glfwSwapBuffers(handle);
        GLFW.glfwPollEvents();
    }
    public long getHandle() { return handle; }
}
