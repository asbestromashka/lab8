package ru.kb251.zaytsev.labfx.calc;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;

public class CalculatorController {
    @FXML
    private VBox root;
    @FXML
    private TextField displayField;

    private final CalculatorEngine engine = new CalculatorEngine();

    @FXML
    public void initialize() {
        root.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyPressed);
        refresh();
    }

    private void handleKeyPressed(KeyEvent event) {
        String text = event.getText();
        if (text != null && text.length() == 1 && Character.isDigit(text.charAt(0))) {
            engine.appendDigit(text.charAt(0));
            refresh();
            event.consume();
            return;
        }
        if (".".equals(text) || ",".equals(text) || event.getCode() == KeyCode.DECIMAL) {
            engine.appendDecimalPoint();
            refresh();
            event.consume();
            return;
        }
        switch (event.getCode()) {
            case ADD -> { engine.applyOperator("+"); refresh(); event.consume(); }
            case SUBTRACT -> { engine.applyOperator("-"); refresh(); event.consume(); }
            case MULTIPLY -> { engine.applyOperator("*"); refresh(); event.consume(); }
            case DIVIDE, SLASH -> { engine.applyOperator("/"); refresh(); event.consume(); }
            case ENTER -> { engine.evaluate(); refresh(); event.consume(); }
            case BACK_SPACE -> { engine.backspace(); refresh(); event.consume(); }
            case ESCAPE, DELETE -> { engine.clearAll(); refresh(); event.consume(); }
            default -> {
                if ("+".equals(text) || "-".equals(text) || "*".equals(text) || "/".equals(text)) {
                    engine.applyOperator(text);
                    refresh();
                    event.consume();
                } else if ("=".equals(text)) {
                    engine.evaluate();
                    refresh();
                    event.consume();
                }
            }
        }
    }

    @FXML
    private void onDigit(ActionEvent event) {
        Button btn = (Button) event.getSource();
        engine.appendDigit(btn.getText().charAt(0));
        refresh();
    }

    @FXML
    private void onDecimal() {
        engine.appendDecimalPoint();
        refresh();
    }

    @FXML
    private void onToggleSign() {
        engine.toggleSign();
        refresh();
    }

    @FXML
    private void onOperator(ActionEvent event) {
        Button btn = (Button) event.getSource();
        engine.applyOperator(btn.getText());
        refresh();
    }

    @FXML
    private void onEquals() {
        engine.evaluate();
        refresh();
    }

    @FXML
    private void onBackspace() {
        engine.backspace();
        refresh();
    }

    @FXML
    private void onClear() {
        engine.clearAll();
        refresh();
    }

    private void refresh() {
        displayField.setText(engine.getDisplayText());
    }
}
