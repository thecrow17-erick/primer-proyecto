package com.pos.game;

import java.util.ArrayList;
import java.util.List;

import com.pos.game.entity.Shape;
public class GameObject {
    protected float x, y;
    protected List<Shape> shapes = new ArrayList<>();
    public List<Shape> getShapes() { return shapes; }
    public float getX() { return x; }
    public float getY() { return y; }
}
