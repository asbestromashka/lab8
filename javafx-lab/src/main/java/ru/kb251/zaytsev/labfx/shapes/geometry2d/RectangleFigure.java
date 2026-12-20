package ru.kb251.zaytsev.labfx.shapes.geometry2d;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;

public class RectangleFigure extends Figure {
    private final double width;
    private final double height;

    public RectangleFigure(double x, double y, double width, double height, Color color) {
        super(x, y, color);
        this.width = width;
        this.height = height;
    }

    @Override
    public Shape toJavaFxNode() {
        Rectangle rect = new Rectangle(x, y, width, height);
        rect.setFill(color);
        rect.setStroke(Color.BLACK.deriveColor(0, 1, 1, 0.35));
        return rect;
    }
}
