package com.pos.game.pipes;

import com.pos.game.GameObject;
import com.pos.game.entity.Shape;

public class Pipe extends GameObject {
    private boolean isTop;
    private boolean scored = false;
    public static final float WIDTH = 0.18f;
    public static final float GAP_HEIGHT = 0.45f; // Altura del hueco

    public Pipe(float x, float gapCenterY, boolean isTop) {
        this.x = x;
        this.y = gapCenterY;
        this.isTop = isTop;
        buildVisualModel();
    }

    private void buildVisualModel() {
        float[] green = {0.18f, 0.70f, 0.25f};
        float[] darkGreen = {0.10f, 0.45f, 0.15f};
        float[] lightGreen = {0.35f, 0.85f, 0.40f};

        float pipeW = 0.28f;
        float capW = 0.32f;
        float capH = 0.07f;

        float halfGap = GAP_HEIGHT / 2;
        float pipeHeight, pipeCenterOffset, capOffset;

        if (isTop) {
            // La altura es la distancia desde el borde del hueco hasta el techo (1.0)
            // Pero como el objeto ya está en 'y', el techo relativo es (1.0 - y)
            pipeHeight = (1.0f - (y + halfGap));

            // El centro del cuerpo del tubo debe estar a la mitad de esa altura sobrante
            pipeCenterOffset = halfGap + (pipeHeight / 2);

            // La tapa va justo en el borde del hueco
            capOffset = halfGap + (capH / 2);
        } else {
            // La altura es la distancia desde el borde del hueco hasta el suelo (-1.0)
            // Relativo a 'y', el suelo es (-1.0 - y)
            pipeHeight = ((y - halfGap) - (-1.0f));

            // Offset negativo porque va hacia abajo
            pipeCenterOffset = -(halfGap + (pipeHeight / 2));

            // La tapa va justo en el borde superior del tubo inferior
            capOffset = -(halfGap + (capH / 2));
        }

        shapes.add(new Shape(0, pipeCenterOffset, pipeW + 0.01f, pipeHeight, 0, 0, 0));
        shapes.add(new Shape(0, pipeCenterOffset, pipeW, pipeHeight, green[0], green[1], green[2]));

        shapes.add(new Shape(0.06f, pipeCenterOffset, 0.03f, pipeHeight, darkGreen[0], darkGreen[1], darkGreen[2]));

        shapes.add(new Shape(0, capOffset, capW + 0.01f, capH + 0.01f, 0, 0, 0));
        shapes.add(new Shape(0, capOffset, capW, capH, green[0], green[1], green[2]));

        shapes.add(new Shape(-0.07f, capOffset, 0.02f, capH, lightGreen[0], lightGreen[1], lightGreen[2]));
    }

    public void update(float dt) { x -= 0.62f * dt; }
    public boolean isScored() { return scored; }
    public void setScored(boolean s) { this.scored = s; }
    public boolean getIsTop () { return isTop; }
}
