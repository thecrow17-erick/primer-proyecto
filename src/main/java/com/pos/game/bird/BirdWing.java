package com.pos.game.bird;

import com.pos.game.entity.Shape;

import java.util.ArrayList;
import java.util.List;

public class BirdWing {
    public List<Shape> getShapes(float P, float R, float G, float B) {
        List<Shape> shapes = new ArrayList<>();

        // Mapa del ala (8 de ancho x 6 de alto)
        // K = Negro, W = Blanco, G = Gris (Sombra), ' ' = Transparente
        String[] map = {
                "   KKKK    ",
                "  KWWWWK   ",
                "  KWWWWWK  ",
                "  KYWWWYK  ",
                "   KYYYK   ",
                "    KKK    "
        };

        for (int row = 0; row < map.length; row++) {
            for (int col = 0; col < map[row].length(); col++) {
                char pixel = map[row].charAt(col);
                if (pixel == ' ') continue;

                // Calculamos la posición relativa al centro del ala
                float desplazamientoIzquierda = 6f;
                float desplazamientoArriba = 0f;
                float offsetX = (col - (map[row].length() / 2f) - desplazamientoIzquierda) * P;
                float offsetY = ((map.length / 2f - row) + desplazamientoArriba) * P;

                // Añadimos el color correspondiente
                switch (pixel) {
                    case 'K': shapes.add(new Shape(offsetX, offsetY, P, P, 0, 0, 0)); break;
                    case 'W': shapes.add(new Shape(offsetX, offsetY, P, P, 1, 1, 1)); break;
                    case 'Y': shapes.add(new Shape(offsetX, offsetY, P, P, R, G, B)); break;
                }
            }
        }
        return shapes;
    }
}
