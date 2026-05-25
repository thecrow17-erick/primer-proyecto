package com.pos.game;


import com.pos.game.bird.Bird;
import com.pos.game.bird.BirdColor;
import com.pos.game.pipes.Pipe;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class World {
    private Bird bird1;
    private Bird bird2;
    private Bird bird3;
    private boolean isMultiplayer = false;
    private int birdCant;
    private List<Pipe> pipes;
    private GameState state;
    private float spawnTimer;
    private Random random;

    private int maxScore;
    // Configuración de spawn
    private static final float SPAWN_RATE = 2.0f;

    private static final float BASE_SPAWN_RATE = 2.0f;
    private static final float GAP_MIN = -0.45f;
    private static final float GAP_MAX = 0.45f;

    public World() {
        this.bird1 = new Bird(BirdColor.YELLOW);
        this.bird2 = new Bird(BirdColor.GREEN); // Inicializamos el segundo
        this.bird3 = new Bird(BirdColor.BLUE); // Inicializamos el segundo
        this.pipes = new ArrayList<>();
        this.random = new Random();
        this.state = GameState.START;
        reset();
    }

    public void start(int players, int maxScore) {
        if(players > 3) return;
        this.birdCant = players;
        this.isMultiplayer = (players > 1);
        this.state = GameState.PLAYING;
        this.maxScore = maxScore;
        reset(); // Reiniciamos posiciones al empezar
    }

    public void reset() {
        bird1.reset();
        bird1.setX(-0.4f); // Posición inicial
        if (isMultiplayer) {
            bird2.reset();
            bird2.setX(-0.5f); // Un poco atrás para que no se solapen totalmente
            bird3.reset();
            bird3.setX(-0.6f);
        }
        pipes.clear();
        state = state == (GameState.GAME_OVER) ? GameState.START: state;
    }

    public void reset(boolean isEsc) {
        bird1.reset();
        bird1.setX(-0.4f); // Posición inicial
        if (isMultiplayer) {
            bird2.reset();
            bird2.setX(-0.5f); // Un poco atrás para que no se solapen totalmente
            bird3.reset();
            bird3.setX(-0.6f);
        }
        pipes.clear();
        state = GameState.START;
    }

    public void update(float dt) {
        if (state != GameState.PLAYING) return;

        bird1.update(dt);
        if (isMultiplayer) bird2.update(dt);
        if (isMultiplayer && birdCant == 3 ) bird3.update(dt);

        if(bird1.getScore() == this.maxScore){
            bird1.setIsMaxScore(true);
        }

        if(isMultiplayer && bird2.getScore() == this.maxScore){
            bird2.setIsMaxScore(true);
        }

        if(isMultiplayer && birdCant == 3 && bird3.getScore() == this.maxScore){
            bird3.setIsMaxScore(true);
        }

        updatePipes(dt);
        checkBoundaries();

        // CONDICIÓN DE GAME OVER GLOBAL:
        if (isMultiplayer) {
            if (!bird1.getAlive() && !bird2.getAlive() && this.birdCant == 2) {
                state = GameState.GAME_OVER;
            }
            if(!bird1.getAlive() && !bird2.getAlive() && !bird3.getAlive() && this.birdCant == 3){
                state = GameState.GAME_OVER;
            }
        } else {
            if (!bird1.getAlive()) {
                state = GameState.GAME_OVER;
            }
        }
    }

    private void updatePipes(float dt) {
        spawnTimer += dt;
        if (spawnTimer >= getSpawnRate()) {
            spawnPipe();
            spawnTimer = 0;
        }
        float speedMultiplier = getPipeSpeedMultiplier();
        Iterator<Pipe> it = pipes.iterator();
        while (it.hasNext()) {
            Pipe p = it.next();
            p.update(dt * speedMultiplier);

            // 1. Colisiones Individuales
            if (bird1.getAlive() && !bird1.getIsMaxScore() && checkCollision(bird1, p)) {
                bird1.setAlive(false);
            }
            if (isMultiplayer && bird2.getAlive()&& !bird2.getIsMaxScore()  && checkCollision(bird2, p)) {
                bird2.setAlive(false);
            }

            if (isMultiplayer && birdCant == 3 && bird3.getAlive() && !bird3.getIsMaxScore() && checkCollision(bird3, p)) {
                bird3.setAlive(false);
            }

            // 2. Puntaje (Solo suma si el pájaro está vivo al cruzar)
            if (p.getIsTop() && !p.isScored() && p.getX() < bird1.getX()) {
                p.setScored(true); // Marcamos el tubo como superado UNA SOLA VEZ

                // Si el Jugador 1 está vivo, suma a su marcador individual
                if (bird1.getAlive() && !bird1.getIsMaxScore()) { // (o isAlive() según tu método)
                    bird1.setScore(bird1.getScore() + 1);
                }

                // Si es modo multijugador y el Jugador 2 está vivo, suma a su marcador
                if (isMultiplayer  && bird2.getAlive() && !bird2.getIsMaxScore()) {
                    bird2.setScore(bird2.getScore() + 1);
                }
                if (isMultiplayer && birdCant == 3 && bird3.getAlive() && !bird3.getIsMaxScore()) {
                    bird3.setScore(bird3.getScore() + 1);
                }
            }
            // 3. Limpieza
            if (p.getX() < -1.5f) {
                it.remove();
            }
        }
    }

    private void spawnPipe() {
        float gapY = GAP_MIN + random.nextFloat() * (GAP_MAX - GAP_MIN);
        // Creamos la pareja de tuberías
        pipes.add(new Pipe(1.2f, gapY, true));  // Tubo Superior
        pipes.add(new Pipe(1.2f, gapY, false)); // Tubo Inferior
    }

    private boolean checkCollision(Bird bird, Pipe p) {
        // Usamos getWidth() y getHeight() de Bird (0.12f y 0.10f respectivamente)
        float bLeft = bird.getX() - bird.getWidth() / 2;
        float bRight = bird.getX() + bird.getWidth() / 2;
        float bTop = bird.getY() + bird.getHeight() / 2;
        float bBottom = bird.getY() - bird.getHeight() / 2;

        // Supongamos que Pipe.WIDTH es 0.18f (como definimos en buildVisualModel)
        float pLeft = p.getX() - 0.28f / 2;
        float pRight = p.getX() + 0.28f / 2;

        if (bRight > pLeft && bLeft < pRight) {
            // GAP_HEIGHT es el hueco entre tubos superior e inferior
            float gapTop = p.getY() + 0.45f / 2; // Ajustar según tu constante de hueco
            float gapBottom = p.getY() - 0.45f / 2;

            return (bTop > gapTop || bBottom < gapBottom);
        }
        return false;
    }



    private void checkBoundaries() {
        // Si toca el techo o suelo, el pájaro muere pero el juego sigue si el otro está vivo
        if (bird1.getY() > 1.0f || bird1.getY() < -1.0f) bird1.setAlive(false);

        if (isMultiplayer && birdCant == 2 && (bird2.getY() > 1.0f || bird2.getY() < -1.0f)) {
            bird2.setAlive(false);
        }

        if (isMultiplayer && birdCant == 3 && (bird3.getY() > 1.0f || bird3.getY() < -1.0f)) {
            bird3.setAlive(false);
        }
    }
    public int getSpeedLevel() {
        int highestScore = 0;

        if (isMultiplayer) {
            // Evaluamos cuál de los dos pájaros tiene el puntaje más alto
            int highestScore1 = Math.max(bird1.getScore(), bird2.getScore());
            if(birdCant == 2){
                highestScore = Math.max(highestScore1, bird3.getScore());
            }
            else {
                highestScore = highestScore1;
            }
        } else {
            highestScore = bird1.getScore();
        }

        // Fórmula: 0-19 ptos = Lvl 1, 20-39 ptos = Lvl 2, 40-59 ptos = Lvl 3...
        int level = (highestScore / 20) + 1;

        // Limitamos el nivel para que el máximo sea obligatoriamente 5
        return Math.min(level, 5);
    }
    private float getSpawnRate() {
        int level = getSpeedLevel();

        // Nivel 1: 2.0s | Nivel 2: 1.7s | Nivel 3: 1.4s | Nivel 4: 1.1s | Nivel 5: 0.8s
        return BASE_SPAWN_RATE - (level - 1) * 0.3f;
    }

    public float getPipeSpeedMultiplier() {
        int level = getSpeedLevel();

        // Nivel 1: 1.0x | Nivel 2: 1.25x | Nivel 3: 1.5x | Nivel 4: 1.75x | Nivel 5: 2.0x
        return 1.0f + (level - 1) * 0.25f;
    }

    // Getters para el Renderer y el Input
    public Bird getBird1() { return bird1; }
    public Bird getBird2() { return bird2; }
    public Bird getBird3() { return bird3; }
    public List<Pipe> getPipes() { return pipes; }
    public GameState getState() { return state; }
    public void setState(GameState state) { this.state = state; }
    public boolean isMultiplayer() { return isMultiplayer; }
    public int getBirdCant() { return this.birdCant; }
}
