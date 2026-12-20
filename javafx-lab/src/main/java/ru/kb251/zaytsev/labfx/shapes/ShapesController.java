package ru.kb251.zaytsev.labfx.shapes;

import javafx.fxml.FXML;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import ru.kb251.zaytsev.labfx.shapes.geometry2d.CircleFigure;
import ru.kb251.zaytsev.labfx.shapes.geometry2d.Figure;
import ru.kb251.zaytsev.labfx.shapes.geometry2d.RectangleFigure;

import java.util.Random;

public class ShapesController {
    @FXML
    private Pane canvas;

    private final Random random = new Random();
    private double dragOffsetX;
    private double dragOffsetY;

    @FXML
    private void onAddRectangle() {
        double w = Math.max(1, canvas.getWidth());
        double h = Math.max(1, canvas.getHeight());
        double width = 40 + random.nextDouble() * 110;
        double height = 35 + random.nextDouble() * 100;
        double x = random.nextDouble() * Math.max(10, w - width);
        double y = random.nextDouble() * Math.max(10, h - height);

        Figure fig = new RectangleFigure(x, y, width, height, randomColor());
        attachFigure(fig);
    }

    @FXML
    private void onAddCircle() {
        double w = Math.max(1, canvas.getWidth());
        double h = Math.max(1, canvas.getHeight());
        double radius = 22 + random.nextDouble() * 60;
        double x = radius + random.nextDouble() * Math.max(10, w - radius * 2);
        double y = radius + random.nextDouble() * Math.max(10, h - radius * 2);

        Figure fig = new CircleFigure(x, y, radius, randomColor());
        attachFigure(fig);
    }

    @FXML
    private void onClear() {
        canvas.getChildren().clear();
    }

    private void attachFigure(Figure figure) {
        Shape node = figure.toJavaFxNode();

        node.setOnMousePressed(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                node.toFront();
                if (node instanceof Rectangle rect) {
                    dragOffsetX = event.getX() - rect.getX();
                    dragOffsetY = event.getY() - rect.getY();
                } else if (node instanceof Circle circle) {
                    dragOffsetX = event.getX() - circle.getCenterX();
                    dragOffsetY = event.getY() - circle.getCenterY();
                }
                event.consume();
            } else if (event.getButton() == MouseButton.SECONDARY) {
                Color newColor = randomColor();
                figure.setColor(newColor);
                node.setFill(newColor);
                event.consume();
            }
        });

        node.setOnMouseDragged(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                double newX = event.getX() - dragOffsetX;
                double newY = event.getY() - dragOffsetY;
                if (node instanceof Rectangle rect) {
                    rect.setX(newX);
                    rect.setY(newY);
                } else if (node instanceof Circle circle) {
                    circle.setCenterX(newX);
                    circle.setCenterY(newY);
                }
                figure.setPosition(newX, newY);
                event.consume();
            }
        });

        canvas.getChildren().add(node);
    }

    private Color randomColor() {
        return Color.color(random.nextDouble(), random.nextDouble(), random.nextDouble(), 0.88);
    }
}
