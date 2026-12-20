package ru.kb251.zaytsev.labfx.calc;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class CalculatorApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                CalculatorApp.class.getResource("/ru/kb251/zaytsev/labfx/calculator.fxml")
        );
        Scene scene = new Scene(loader.load(), 360, 480);
        stage.setTitle("Калькулятор — Зайцев С. Л. (КБ-251)");
        stage.setMinWidth(280);
        stage.setMinHeight(360);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
