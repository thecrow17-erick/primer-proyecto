package com.pos;

import org.lwjgl.glfw.GLFW;

import com.pos.core.Window;
import com.pos.core.Shader;
import com.pos.game.*;
import com.pos.render.GameRender;

/**
 * Hello world!
 *
 */
public class App 
{
    public void run() {
        // 1. Inicializar el Core (Ventana y Shaders)
        Window window = new Window(500, 740, "Flappy Bird");

        // El código de los shaders lo puedes definir aquí como Strings 
        // (los mismos que tenías en el archivo original)
        // Vertex Shader
        String vertexSrc = "#version 330 core\n" +
                "layout (location = 0) in vec3 aPos;\n" +
                "layout (location = 1) in vec2 aTexCoord;\n" +
                "out vec2 vTexCoord;\n" +
                "uniform vec2 uOffset;\n" +
                "uniform vec2 uScale;\n" +
                "uniform float uRotation;\n" + // <--- Nuevo uniform (en radianes)
                "void main() {\n" +
                "    vTexCoord = aTexCoord;\n" +
                "    // Aplicamos escala\n" +
                "    vec2 scaledPos = aPos.xy * uScale;\n" +
                "    // Matemática de rotación 2D\n" +
                "    float cosR = cos(uRotation);\n" +
                "    float sinR = sin(uRotation);\n" +
                "    vec2 rotatedPos;\n" +
                "    rotatedPos.x = scaledPos.x * cosR - scaledPos.y * sinR;\n" +
                "    rotatedPos.y = scaledPos.x * sinR + scaledPos.y * cosR;\n" +
                "    // Finalmente aplicamos la traslación global\n" +
                "    gl_Position = vec4(rotatedPos + uOffset, aPos.z, 1.0);\n" +
                "}";

        String fragmentSrc = "#version 330 core\n" +
                "in vec2 vTexCoord;\n" +
                "out vec4 fragColor;\n" +
                "uniform vec3 uColor;\n" +
                "uniform sampler2D uTexture;\n" +
                "uniform float uUseTexture;\n" + // <--- Cambiado de bool a float
                "void main() {\n" +
                "    if(uUseTexture > 0.5) fragColor = texture(uTexture, vTexCoord);\n" + // <--- Comparación de float
                "    else fragColor = vec4(uColor, 1.0);\n" +
                "}";

        Shader shader = new Shader(vertexSrc, fragmentSrc);

        // 2. Inicializar el Juego y el Renderer
        World world = new World();
        GameRender renderer = new GameRender(shader);

        // Variables para el tiempo (Delta Time)
        float lastTime = (float) GLFW.glfwGetTime();

        // 3. Bucle Principal
        while (!window.shouldClose()) {
            // Calcular Delta Time
            float currentTime = (float) GLFW.glfwGetTime();
            float dt = currentTime - lastTime;
            lastTime = currentTime;
            if (dt > 0.033f) dt = 0.033f; // Limitar dt para evitar saltos locos

            // --- LAS TRES LLAMADAS CLAVE ---
            processInput(window.getHandle(), world); // 1. ¿Qué pulsó el usuario?
            world.update(dt);                        // 2. ¿Cómo se mueve el mundo?
            renderer.render(world);                  // 3. Dibujar el resultado
            // -------------------------------

            window.update(); // Swap buffers y Poll events
        }

        renderer.cleanup();
    }

    // Método para manejar las teclas
    private boolean prevSpace = false;

    private void processInput(long windowHandle, World world) {
        int MaxScore = 5;
        // Teclas de selección en el START
        if (world.getState() == GameState.START) {
            if (GLFW.glfwGetKey(windowHandle, GLFW.GLFW_KEY_1) == GLFW.GLFW_PRESS) {
                world.start(1, MaxScore);
            }
            if (GLFW.glfwGetKey(windowHandle, GLFW.GLFW_KEY_2) == GLFW.GLFW_PRESS) {
                world.start(2, MaxScore);
            }
            if (GLFW.glfwGetKey(windowHandle, GLFW.GLFW_KEY_3) == GLFW.GLFW_PRESS) {
                world.start(3, MaxScore);
            }

            return; // No procesar saltos en el menú
        }

        // Control Jugador 1: Solo salta si el objeto bird1 está vivo
        if (GLFW.glfwGetKey(windowHandle, GLFW.GLFW_KEY_SPACE) == GLFW.GLFW_PRESS) {
            if (world.getBird1().getAlive()) {
                world.getBird1().jump();
            }
        }

        // Control Jugador 2: Solo salta si el objeto bird2 está vivo
        if (world.isMultiplayer() &&  GLFW.glfwGetKey(windowHandle, GLFW.GLFW_KEY_UP) == GLFW.GLFW_PRESS) {
            if (world.getBird2().getAlive()) {
                world.getBird2().jump();
            }
        }

        if (world.isMultiplayer() && world.getBirdCant() == 3 && GLFW.glfwGetKey(windowHandle, GLFW.GLFW_KEY_W) == GLFW.GLFW_PRESS) {
            if (world.getBird3().getAlive()) {
                world.getBird3().jump();
            }
        }

        // Reinicio
        if (world.getState() == GameState.GAME_OVER && GLFW.glfwGetKey(windowHandle, GLFW.GLFW_KEY_ENTER) == GLFW.GLFW_PRESS) {
            world.setState(GameState.START);
            world.reset();
        }

        if (world.getState() != GameState.GAME_OVER && GLFW.glfwGetKey(windowHandle, GLFW.GLFW_KEY_ESCAPE) == GLFW.GLFW_PRESS) {
            world.reset(true);
        }
    }

    public static void main(String[] args) {
        new App().run();
    }
}
