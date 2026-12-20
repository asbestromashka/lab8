package ru.kb251.zaytsev.labfx.shapes.geometry2d;

import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;

public abstract class Figure {
    protected double x;
    protected double y;
    protected Color color;

    protected Figure(double x, double y, Color color) {
        this.x = x;
        this.y = y;
        this.color = color;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public Color getColor() { return color; }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public abstract Shape toJavaFxNode();
}
