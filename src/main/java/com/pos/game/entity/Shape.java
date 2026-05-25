package com.pos.game.entity;

public class Shape {
    public float offsetX, offsetY; // Posición relativa al centro del objeto
    public float width, height;
    public float r, g, b;

    public Shape(float offsetX, float offsetY, float width, float height, float r, float g, float b) {
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.width = width;
        this.height = height;
        this.r = r;
        this.g = g;
        this.b = b;
    }

}
