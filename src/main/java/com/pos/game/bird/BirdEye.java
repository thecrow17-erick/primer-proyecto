package com.pos.game.bird;

import com.pos.game.entity.Shape;

import java.util.ArrayList;
import java.util.List;

public class BirdEye {
    public List<Shape> getShapes(float P) {
        List<Shape> shapes = new ArrayList<>();

        // Mapa del ojo (5x5 para que sea definido)
        // K = Negro, W = Blanco, ' ' = Transparente
        String[] map = {
                "   KKK   ",
                "  KWWWK  ",
                " KWWWWK  ",
                " KWWWKWK ", // Pupila mirando hacia abajo/adelante
                " KWWWKWK ", // Pupila mirando hacia abajo/adelante
                "  KWWWWK ",
                "   KKKK  "
        };

        // --- AJUSTES DE POSICIÓN ---
        // Aumenta este valor para mover el ojo más a la derecha (hacia el pico)
        float desplazamientoDerecha = 2.0f;
        // Aumenta este valor para subir el ojo más hacia la coronilla
        float desplazamientoArriba = 2.5f;

        for (int row = 0; row < map.length; row++) {
            for (int col = 0; col < map[row].length(); col++) {
                char pixel = map[row].charAt(col);
                if (pixel == ' ') continue;

                // Aplicamos los desplazamientos en la fórmula
                float offsetX = (col - (map[row].length() / 2f) + desplazamientoDerecha) * P;
                float offsetY = ((map.length / 2f - row) + desplazamientoArriba) * P;

                if (pixel == 'K') shapes.add(new Shape(offsetX, offsetY, P, P, 0, 0, 0));
                if (pixel == 'W') shapes.add(new Shape(offsetX, offsetY, P, P, 1, 1, 1));
            }
        }
        return shapes;
    }
}
