package com.pos.game.bird;

import com.pos.game.entity.Shape;

import java.util.ArrayList;
import java.util.List;

public class BirdBody {
    public List<Shape> getShapes(float P, float R, float G, float B) {
        List<Shape> shapes = new ArrayList<>();

        // "Dibujamos" el cuerpo con caracteres (16 de ancho x 12 de alto)
        String[] map = {
                "    KKKKKK     ",
                "  KKYYYYYYK    ",
                " KYYYYYYYYYK   ",
                "KYYYYYYYYYYK   ",
                "KYYYYYYYYYYK   ",
                "KYYYYYYYYYYK   ",
                "KYYYYYYYYYYK   ",
                "KYYYYYYYYYYK   ",
                "KNNNNNNNNNNK   ",
                "KNNNNNNNNNKK   ",
                " KKNNNNNKK     ",
                "   KKKKK       ",

        };

        // Recorremos la matriz para crear los shapes
        for (int row = 0; row < map.length; row++) {
            for (int col = 0; col < map[row].length(); col++) {
                char pixel = map[row].charAt(col);

                // Calculamos la posición:
                // El centro de la matriz es (0,0), así que restamos la mitad del tamaño
                float offsetX = (col - map[row].length() / 2f) * P;
                float offsetY = (map.length / 2f - row) * P;

                if (pixel == 'K') shapes.add(new Shape(offsetX, offsetY, P, P, 0,0,0));
                if (pixel == 'Y') shapes.add(new Shape(offsetX, offsetY, P, P, R, G, B));
                if (pixel == 'N') shapes.add(new Shape(offsetX, offsetY, P, P, 1, 0.7f, 0));
            }
        }
        return shapes;
    }
}
