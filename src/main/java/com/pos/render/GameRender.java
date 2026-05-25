package com.pos.render;

import com.pos.core.Shader;
import com.pos.game.GameObject;
import com.pos.game.bird.Bird;
import com.pos.game.GameState;
import com.pos.game.bird.BirdColor;
import com.pos.game.entity.Shape;
import com.pos.game.pipes.Pipe;
import com.pos.game.World;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import java.nio.FloatBuffer;

public class GameRender {
    private Shader shader;
    private int vao, vbo;

    // Agregamos la variable para almacenar la textura
    private Texture bgTexture;

    public GameRender(Shader shader) {
        this.shader = shader;
        setupMesh();

        // Inicializamos la textura. Asegúrate de que la ruta sea correcta
        // Si está en src/main/resources, solo pon "flappybirdbg.png"
        this.bgTexture = new Texture("src/main/resources/flappybirdbg.png");
    }

    private void setupMesh() {
        float[] vertices = {
                // Posición (X, Y, Z)    // UV (U, V)
                -0.5f, -0.5f, 0.0f,      0.0f, 0.0f,
                0.5f, -0.5f, 0.0f,      1.0f, 0.0f,
                0.5f,  0.5f, 0.0f,      1.0f, 1.0f,
                -0.5f, -0.5f, 0.0f,      0.0f, 0.0f,
                0.5f,  0.5f, 0.0f,      1.0f, 1.0f,
                -0.5f,  0.5f, 0.0f,      0.0f, 1.0f
        };

        // 1. PRIMERO creamos y activamos el VAO y VBO
        vao = GL30.glGenVertexArrays();
        vbo = GL15.glGenBuffers();

        GL30.glBindVertexArray(vao);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo);

        // 2. Metemos los datos al buffer
        FloatBuffer buffer = BufferUtils.createFloatBuffer(vertices.length);
        buffer.put(vertices).flip();
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, buffer, GL15.GL_STATIC_DRAW);

        // 3. Puntero de Posición (Location 0)
        // Stride: Ahora es 5 * 4 bytes (X, Y, Z, U, V)
        GL20.glVertexAttribPointer(0, 3, GL11.GL_FLOAT, false, 5 * Float.BYTES, 0);
        GL20.glEnableVertexAttribArray(0);

        // 4. Puntero de UVs (Location 1)
        // Offset: Empieza después de 3 floats (X, Y, Z), es decir 3 * 4 bytes
        GL20.glVertexAttribPointer(1, 2, GL11.GL_FLOAT, false, 5 * Float.BYTES, 3 * Float.BYTES);
        GL20.glEnableVertexAttribArray(1);

        // Desvinculamos por seguridad
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
        GL30.glBindVertexArray(0);
    }

    private void drawTexture(Texture tex, float x, float y, float w, float h) {
        // 1.0f activa la textura, 0.0f usa color sólido
        shader.setUniform("uUseTexture", 1.0f);

        tex.bind();

        // Llamamos a drawRect. El color (1,1,1) no se usará porque uUseTexture es > 0.5
        drawRect(x, y, w, h, 1.0f, 1.0f, 1.0f);

        // IMPORTANTE: Apagarlo para que el pájaro y los tubos no intenten usar la imagen del fondo
        shader.setUniform("uUseTexture", 0.0f);
    }

    public void render(World world) {
        // El color del cielo ahora no se verá tanto si el fondo ocupa toda la pantalla,
        // pero lo dejamos por si hay bordes vacíos.
        GL11.glClearColor(0.52f, 0.80f, 0.92f, 1.0f);
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);

        shader.use();
        GL30.glBindVertexArray(vao);

        // 0. Renderizar Fondo (SIEMPRE PRIMERO para que quede atrás)
        // Tamaño 2.0f, 2.0f para que cubra la pantalla de -1.0 a 1.0
        if (bgTexture != null) {
            drawTexture(bgTexture, 0.0f, 0.0f, 2.0f, 2.0f);
        }
        if(world.getState() == GameState.GAME_OVER){
            gameOverDraw(world);
            return;
        }
        // 1. Renderizar Tuberías
        if (world.getState() != GameState.START) {
            for (Pipe p : world.getPipes()) {
                renderPipe(p);
                // O renderGameObject(p); si prefieres el genérico
            }
            int level = world.getSpeedLevel();
            String speedStr = "VEL " + level;

            // Ajustamos la posición X para que quede centrado en el medio superior de la pantalla.
            float textX = 0.0f - ((speedStr.length() * 0.07f) / 2.0f);
            float textY = 0.9f;

            drawLetters(speedStr, textX, textY,0.8f );

            // Luego dibujamos los pájaros (Jugador 1 siempre, Jugador 2 si aplica)
            if(world.getBird1().getAlive()){
               renderGameObject(world.getBird1()); // O renderGameObject(world.getBird1()) según tu código
            }

            // Jugador 2: Solo se dibuja si es multijugador y está vivo
            if (world.isMultiplayer() && world.getBird2().getAlive()) {
                renderGameObject(world.getBird2());
            }
            if (world.isMultiplayer() && world.getBirdCant() == 3  && world.getBird3().getAlive()) {
                renderGameObject(world.getBird3());
            }

            // Finalmente la interfaz de usuario por encima de todo
            if (world.getState() == GameState.PLAYING || world.getState() == GameState.GAME_OVER) {
                drawPlayerUI(world.getBird1(), -0.85f, 0.65f);
                if (world.isMultiplayer()) {
                    drawPlayerUI(world.getBird2(), -0.85f, 0.40f);
                }

                if (world.isMultiplayer() && world.getBirdCant() == 3) {
                    drawPlayerUI(world.getBird3(), -0.85f, 0.20f);
                }
            }

        } else {
            // Si está en START, dibujamos el menú de selección que definimos antes
            drawStartMenu();
        }

        GL30.glBindVertexArray(0);
        shader.detach();

    }
    private void gameOverDraw(World world){
        // Dibujamos un fondo oscuro para que el texto resalte
        drawRect(0, 0, 2.0f, 2.0f, 0.3f, 0.3f, 0.3f); // Ajusta si tienes alpha o usa colores oscuros

        // Título principal
        drawLetters("GAME OVER", -0.4f, 0.4f, 1.8f);

        // Puntajes de los jugadores
        drawPlayerUI1(world.getBird1(), -0.2f, 0.0f);
        //drawLetters("P1", -0.6f, 0.1f, 1.0f);
        drawScore(world.getBird1().getScore(), 0f, 0.0f);

        if (world.isMultiplayer()) {
            drawPlayerUI1(world.getBird2(), -0.2f, -0.2f);
            //drawLetters("P2", 0.4f, 0.1f, 1.0f);
            drawScore(world.getBird2().getScore(), 0f, -0.2f);
        }
        if (world.isMultiplayer() && world.getBirdCant() == 3) {
            drawPlayerUI1(world.getBird3(), -0.2f, -0.4f);
            //drawLetters("P2", 0.4f, 0.1f, 1.0f);
            drawScore(world.getBird3().getScore(), 0f, -0.4f);
        }

        // Instrucciones
        drawLetters("ENTER PARA REINICIAR", -0.7f, -0.6f, 0.8f);
    }

    private void renderPipe(Pipe p) {
        // Las tuberías no rotan, así que aseguramos que la rotación sea 0
        shader.setUniform("uRotation", 0.0f);

        for (Shape s : p.getShapes()) {
            drawRect(
                    p.getX() + s.offsetX,
                    p.getY() + s.offsetY,
                    s.width, s.height,
                    s.r, s.g, s.b
            );
        }
    }
    private void drawStartMenu() {
        // Recuadro central para el menú
        drawRect(0.0f, -0.1f, 0.8f, 0.6f, 0.2f, 0.2f, 0.2f);

        // Texto o indicadores simples (usando tu método drawDigit o similar)
        // "1P: [Icono Amarillo] - Press 1"
        drawPlayerUI1(new Bird(BirdColor.YELLOW), -0.2f, 0.1f);
        //drawRect(-0.2f, 0.1f, 0.05f, 0.05f, 1f, 1f, 0f); // Cuadrado amarillo
        drawScore(1, -0.1f, 0.1f); // Indicador

        // "2P: [Icono Verde] - Press 2"
        drawPlayerUI1(new Bird(BirdColor.GREEN), -0.2f, -0.1f);
        //drawRect(-0.2f, -0.1f, 0.05f, 0.05f, 0f, 1f, 0f); // Cuadrado verde
        drawScore(2, -0.1f, -0.1f);

        drawPlayerUI1(new Bird(BirdColor.BLUE), -0.2f, -0.3f);
        //drawRect(-0.2f, -0.1f, 0.05f, 0.05f, 0f, 1f, 0f); // Cuadrado verde
        drawScore(3, -0.1f, -0.3f);
    }
    private void renderGameObject(GameObject obj) {
        float rotation = 0.0f; // Por defecto no rotan (tuberías, etc.)

        // Si el objeto es el pájaro, obtenemos su ángulo
        if (obj instanceof Bird) {
            rotation = ((Bird) obj).getRotation();
        }

        // Pasamos la rotación al Shader
        shader.setUniform("uRotation", rotation);

        // Pre-calculamos cos y sin para no hacerlo dentro del loop
        float cosR = (float) Math.cos(rotation);
        float sinR = (float) Math.sin(rotation);

        for (Shape s : obj.getShapes()) {
            // --- Cálculo de rotación local de cada Shape ---
            // Rotamos el offset local (offsetX, offsetY) alrededor del centro (0,0) del pájaro
            float rotatedLocalX = s.offsetX * cosR - s.offsetY * sinR;
            float rotatedLocalY = s.offsetX * sinR + s.offsetY * cosR;

            // --- Dibujado ---
            drawRect(
                    obj.getX() + rotatedLocalX, // Posición global + offset rotado
                    obj.getY() + rotatedLocalY,
                    s.width, s.height,
                    s.r, s.g, s.b
            );
        }

        // Reseteamos rotación para el siguiente objeto (muy importante)
        shader.setUniform("uRotation", 0.0f);
    }

    private void drawRect(float x, float y, float w, float h, float r, float g, float b) {
        shader.setUniform("uOffset", x, y);
        shader.setUniform("uScale", w, h);
        shader.setUniform("uColor", r, g, b);

        GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, 6);
    }

    private void drawPlayerUI(Bird bird, float x, float y) {

        // Dibujar el icono estático del pájaro (forzando rotación 0)
        shader.setUniform("uRotation", 0.0f);
        for (Shape s : bird.getShapes()) {
            drawRect(x + s.offsetX, y + s.offsetY, s.width, s.height, s.r, s.g, s.b);
        }

        // Puntaje a la par
        drawScore(bird.getScore(), x + 0.15f, y);
    }

    private void drawPlayerUI1(Bird bird, float x, float y) {
        // Dibujar el icono estático del pájaro (forzando rotación 0)
        shader.setUniform("uRotation", 0.0f);
        for (Shape s : bird.getShapes()) {
            drawRect(x + s.offsetX, y + s.offsetY, s.width, s.height, s.r, s.g, s.b);
        }

    }

    private void drawScore(int score, float x, float y) {
        // Formatear a 3 dígitos (ej: 005) si quieres, o dejarlo dinámico
        String s = String.valueOf(score);
        float spacing = 0.07f;
        for (int i = 0; i < s.length(); i++) {
            drawDigit(s.charAt(i), x + (i * spacing), y + 0.02f);
        }
    }

    private void drawDigit(char digit, float x, float y) {
        float p = 0.015f;
        // Completamos la matriz de números del 0 al 9
        String[] num = switch (digit) {
            case '0' -> new String[]{"KKK","K K","K K","K K","KKK"};
            case '1' -> new String[]{"  K","  K","  K","  K","  K"};
            case '2' -> new String[]{"KKK","  K","KKK","K  ","KKK"};
            case '3' -> new String[]{"KKK","  K","KKK","  K","KKK"};
            case '4' -> new String[]{"K K","K K","KKK","  K","  K"};
            case '5' -> new String[]{"KKK","K  ","KKK","  K","KKK"};
            case '6' -> new String[]{"KKK","K  ","KKK","K K","KKK"};
            case '7' -> new String[]{"KKK","  K","  K","  K","  K"};
            case '8' -> new String[]{"KKK","K K","KKK","K K","KKK"};
            case '9' -> new String[]{"KKK","K K","KKK","  K","KKK"};
            default -> new String[]{"   ","   ","   ","   ","   "};
        };

        for (int i = 0; i < num.length; i++) {
            for (int j = 0; j < num[i].length(); j++) {
                if (num[i].charAt(j) == 'K') {
                    drawRect(x + (j * p), y - (i * p), p, p, 0f, 0f, 0f);
                }
            }
        }
    }
    public void drawLetters(String text, float x, float y, float scale) {
        String s = text.toUpperCase();
        float charWidth = 0.05f * scale; // Ancho de cada letra
        float spacing = 0.02f * scale;   // Espacio entre letras

        for (int i = 0; i < s.length(); i++) {
            // Calculamos la posición X de cada letra basándonos en el índice
            drawLetter(s.charAt(i), x + (i * (charWidth + spacing)), y, scale);
        }
    }

    private void drawLetter(char letter, float x, float y, float scale) {
        float p = 0.012f * scale; // Tamaño de cada "punto" o pixel de la letra

        // Matriz de diseño para cada letra (3 columnas x 5 filas)
        String[] pattern = switch (letter) {
            case 'A' -> new String[]{"KKK","K K","KKK","K K","K K"};
            case 'B' -> new String[]{"KK ","K K","KK ","K K","KK "};
            case 'C' -> new String[]{"KKK","K  ","K  ","K  ","KKK"};
            case 'D' -> new String[]{"KK ","K K","K K","K K","KK "};
            case 'E' -> new String[]{"KKK","K  ","KKK","K  ","KKK"};
            case 'F' -> new String[]{"KKK","K  ","KK ","K  ","K  "};
            case 'G' -> new String[]{"KKK","K  ","K K","K K","KKK"};
            case 'H' -> new String[]{"K K","K K","KKK","K K","K K"};
            case 'I' -> new String[]{"KKK"," K "," K "," K ","KKK"};
            case 'J' -> new String[]{"  K","  K","  K","K K","KKK"};
            case 'K' -> new String[]{"K K","K K","KK ","K K","K K"};
            case 'L' -> new String[]{"K  ","K  ","K  ","K  ","KKK"};
            case 'M' -> new String[]{"K K","KKK","K K","K K","K K"};
            case 'N' -> new String[]{"KKK","K K","K K","K K","K K"};
            case 'O' -> new String[]{"KKK","K K","K K","K K","KKK"};
            case 'P' -> new String[]{"KKK","K K","KKK","K  ","K  "};
            case 'Q' -> new String[]{"KKK","K K","KKK","  K","  K"};
            case 'R' -> new String[]{"KK ","K K","KK ","K K","K K"};
            case 'S' -> new String[]{"KKK","K  ","KKK","  K","KKK"};
            case 'T' -> new String[]{"KKK"," K "," K "," K "," K "};
            case 'U' -> new String[]{"K K","K K","K K","K K","KKK"};
            case 'V' -> new String[]{"K K","K K","K K"," K "," K "};
            case 'W' -> new String[]{"K K","K K","K K","KKK","K K"};
            case 'X' -> new String[]{"K K"," K "," K "," K ","K K"};
            case 'Y' -> new String[]{"K K","K K"," K "," K "," K "};
            case 'Z' -> new String[]{"KKK","  K"," K ","K  ","KKK"};
            case '0' -> new String[]{"KKK","K K","K K","K K","KKK"};
            case '1' -> new String[]{"  K","  K","  K","  K","  K"};
            case '2' -> new String[]{"KKK","  K","KKK","K  ","KKK"};
            case '3' -> new String[]{"KKK","  K","KKK","  K","KKK"};
            case '4' -> new String[]{"K K","K K","KKK","  K","  K"};
            case '5' -> new String[]{"KKK","K  ","KKK","  K","KKK"};
            case '6' -> new String[]{"KKK","K  ","KKK","K K","KKK"};
            case '7' -> new String[]{"KKK","  K","  K","  K","  K"};
            case '8' -> new String[]{"KKK","K K","KKK","K K","KKK"};
            case '9' -> new String[]{"KKK","K K","KKK","  K","KKK"};
            case ' ' -> new String[]{"   ","   ","   ","   ","   "};
            default  -> new String[]{" K "," K "," K ","   "," K "}; // Signo de exclamación para otros
        };

        // Dibujamos la matriz de la letra
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 3; col++) {
                if (pattern[row].charAt(col) == 'K') {
                    // Usamos el drawRect que ya tienes definido
                    drawRect(
                            x + (col * p),
                            y - (row * p),
                            p, p,
                            1.0f, 1.0f, 1.0f // Color Blanco
                    );
                }
            }
        }
    }
    public void cleanup() {
        GL30.glDeleteVertexArrays(vao);
        GL15.glDeleteBuffers(vbo);
    }
}