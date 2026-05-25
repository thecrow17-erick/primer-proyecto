package com.pos.game.bird;

import com.pos.game.entity.Shape;

import java.util.ArrayList;
import java.util.List;

public class BirdBeak {
    public List<Shape> getShapes(float P) {
        List<Shape> shapes = new ArrayList<>();

        // Mapa del ojo (5x5 para que sea definido)
        // K = Negro, W = Blanco, ' ' = Transparente
        String[] map = {
                "   KKKKKK   ",
                "  KRRRRRRK  ",
                " KRKKKKKK   ",
                "  KRRRRRK   ",
                "   KKKKK    ",
        };

        // --- AJUSTES DE POSICIÓN ---
        // Aumenta este valor para mover el ojo más a la derecha (hacia el pico)
        float desplazamientoDerecha = 3.5f;
        // Aumenta este valor para subir el ojo más hacia la coronilla
        float desplazamientoArriba = -2.5f;

        for (int row = 0; row < map.length; row++) {
            for (int col = 0; col < map[row].length(); col++) {
                char pixel = map[row].charAt(col);
                if (pixel == ' ') continue;

                // Aplicamos los desplazamientos en la fórmula
                float offsetX = (col - (map[row].length() / 2f) + desplazamientoDerecha) * P;
                float offsetY = ((map.length / 2f - row) + desplazamientoArriba) * P;

                if (pixel == 'K') shapes.add(new Shape(offsetX, offsetY, P, P, 0, 0, 0));
                if (pixel == 'R') shapes.add(new Shape(offsetX, offsetY, P, P, 1, 0, 0));
            }
        }
        return shapes;
    }
}
