package ru.kb251.zaytsev.labfx.shapes;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ShapesApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                ShapesApp.class.getResource("/ru/kb251/zaytsev/labfx/shapes.fxml")
        );
        Scene scene = new Scene(loader.load(), 820, 560);
        stage.setTitle("Геометрические фигуры — Зайцев С. Л. (КБ-251)");
        stage.setMinWidth(420);
        stage.setMinHeight(300);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
