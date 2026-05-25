package com.pos.game.bird;

import com.pos.game.GameObject;
import com.pos.game.entity.Shape;
import org.lwjgl.system.NonnullDefault;

import java.util.*;

public class Bird extends GameObject {
    private float velocity;
    private int score = 0;
    private boolean alive = true;
    private boolean isMaxScore = false;
    private float currentRotation;
    // Dimensiones para colisiones (las mismas que ya tenías)
    private final float logicalWidth = 0.12f;
    private final float logicalHeight = 0.10f;

    // Constantes físicas
    private static final float GRAVITY = -1.9f;
    private static final float JUMP_IMPULSE = 0.85f;
    private static final float MAX_FALL_SPEED = -1.8f;


    // Instancias de las partes del cuerpo
    private BirdBody bodyPart;
    private BirdWing wingPart;
    private BirdBeak beakPart;
    private BirdEye eyePart;
    private float[] color;
    private static final Map<BirdColor, float[]> colorMap = new HashMap<>();

    static {
        colorMap.put(BirdColor.YELLOW, new float[]{1f, 1f, 0f});
        colorMap.put(BirdColor.GREEN,  new float[]{0f, 1f, 0f});
        colorMap.put(BirdColor.BLUE,  new float[]{0f, 0f, 1f});
    }
    public Bird(BirdColor color) {
        this.shapes = new ArrayList<>();
        this.x = -0.45f;
        this.color = colorMap.getOrDefault(color, new float[]{1f, 1f, 0f}); // amarillo por defecto
        // Inicializamos las partes
        this.bodyPart = new BirdBody();
        this.wingPart = new BirdWing();
        this.beakPart = new BirdBeak();
        this.eyePart = new BirdEye();

        reset();
        assembleBird();
    }

    private void assembleBird() {
        shapes.clear();
        float P = 0.01f; // Escala de los "píxeles"
        // ¡El orden importa! Lo primero se dibuja al fondo, lo último encima.
        // 1. Cuerpo
        shapes.addAll(bodyPart.getShapes(P, this.color[0], this.color[1], this.color[2]));
        //shapes.addAll(this.getShapes(P)); // Agregamos el cuerpo pixelado
        // 2. Ala
        shapes.addAll(wingPart.getShapes(P, this.color[0], this.color[1], this.color[2]));

        // 3. Ojo
        shapes.addAll(eyePart.getShapes(P));
        // 4. Pico
        shapes.addAll(beakPart.getShapes(P));
    }
    public void reset() {
        this.y = 0.0f;
        this.velocity = 0.0f;
        this.score = 0;
        this.currentRotation = 0.0f;
        this.alive = true;
        this.isMaxScore = false;
    }

    public void update(float dt) {
        if (isMaxScore) {
            // Comportamiento de celebración: Volar hacia la parte superior
            float targetY = 0.8f;  // La altura máxima deseada (cerca del techo)
            float speed = 2.5f;    // Qué tan rápido va a subir

            if (this.y < targetY) {
                this.y += speed * dt;
                if (this.y > targetY) this.y = targetY; // Limitar al objetivo
            }

            // Rotación fija apuntando un poco hacia arriba de felicidad
            this.currentRotation = (float) Math.toRadians(30);
            return; // Retornamos temprano para ignorar la gravedad y física normal
        }
        if (!alive) return;
        velocity += GRAVITY * dt;
        if (velocity < MAX_FALL_SPEED) velocity = MAX_FALL_SPEED;
        this.y += velocity * dt;

        // --- CÁLCULO DE ANIMACIÓN DE ROTACIÓN ---
        // Usamos la velocidad para determinar el ángulo.
        // 0.2f es un factor para hacer el giro más rápido o lento.
        double desiredRotation = Math.atan2(velocity, 0.2f);

        // Limitar los ángulos (en radianes).
        double maxUp = Math.toRadians(90);  // Mirar totalmente arriba al saltar
        double maxDown = Math.toRadians(-60); // Girar un poco hacia abajo en caída

        // Suavizar la transición de rotación (Interpolación Lineal - LERP)
        // Esto hace que el giro no sea instantáneo, 15f es la velocidad de giro.
        currentRotation += (desiredRotation - currentRotation) * 15f * dt;

        // Aplicar límites
        if (currentRotation > maxUp) currentRotation = (float)maxUp;
        if (currentRotation < maxDown) currentRotation = (float)maxDown;
    }

    public void jump() {
        if (alive) { // Solo salta si está vivo
            velocity = JUMP_IMPULSE;
        }
    }

    public float getWidth() { return logicalWidth; }
    public float getHeight() { return logicalHeight; }
    public float getRotation() { return currentRotation; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public void setX(float x) { this.x = x; }
    public boolean getAlive() { return alive; }
    public void setAlive(boolean alive) { this.alive = alive; }
    public void setIsMaxScore(boolean isMaxScore) { this.isMaxScore = isMaxScore; }
    public boolean getIsMaxScore() {return this.isMaxScore; }
}
