package ru.kb251.zaytsev.labfx.shapes.geometry2d;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Shape;

public class CircleFigure extends Figure {
    private final double radius;

    public CircleFigure(double x, double y, double radius, Color color) {
        super(x, y, color);
        this.radius = radius;
    }

    @Override
    public Shape toJavaFxNode() {
        Circle circle = new Circle(x, y, radius);
        circle.setFill(color);
        circle.setStroke(Color.BLACK.deriveColor(0, 1, 1, 0.35));
        return circle;
    }
}
