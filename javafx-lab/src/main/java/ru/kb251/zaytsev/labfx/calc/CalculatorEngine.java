package ru.kb251.zaytsev.labfx.calc;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class CalculatorEngine {
    private Double accumulator = null;
    private String pendingOperator = null;
    private StringBuilder currentInput = new StringBuilder("0");
    private boolean startNewNumber = true;
    private String errorMessage = null;

    private static final DecimalFormat FORMAT = new DecimalFormat(
            "0.##########",
            DecimalFormatSymbols.getInstance(Locale.US)
    );

    public String getDisplayText() {
        if (errorMessage != null) {
            return errorMessage;
        }
        return currentInput.toString();
    }

    public boolean hasError() {
        return errorMessage != null;
    }

    public void clearAll() {
        accumulator = null;
        pendingOperator = null;
        currentInput = new StringBuilder("0");
        startNewNumber = true;
        errorMessage = null;
    }

    public void backspace() {
        if (errorMessage != null) {
            clearAll();
            return;
        }
        if (startNewNumber) {
            return;
        }
        if (currentInput.length() > 1) {
            currentInput.deleteCharAt(currentInput.length() - 1);
            if (currentInput.toString().equals("-")) {
                currentInput = new StringBuilder("0");
                startNewNumber = true;
            }
        } else {
            currentInput = new StringBuilder("0");
            startNewNumber = true;
        }
    }

    public void appendDigit(char digit) {
        if (errorMessage != null) {
            clearAll();
        }
        if (startNewNumber) {
            currentInput = new StringBuilder(String.valueOf(digit));
            startNewNumber = false;
            return;
        }
        if (currentInput.toString().equals("0")) {
            currentInput = new StringBuilder(String.valueOf(digit));
        } else if (currentInput.toString().equals("-0")) {
            currentInput = new StringBuilder("-" + digit);
        } else {
            currentInput.append(digit);
        }
    }

    public void appendDecimalPoint() {
        if (errorMessage != null) {
            clearAll();
        }
        if (startNewNumber) {
            currentInput = new StringBuilder("0.");
            startNewNumber = false;
            return;
        }
        if (currentInput.indexOf(".") == -1) {
            currentInput.append('.');
        }
    }

    public void toggleSign() {
        if (errorMessage != null) {
            clearAll();
            return;
        }
        String text = currentInput.toString();
        if (text.equals("0") || text.equals("0.")) {
            return;
        }
        if (text.startsWith("-")) {
            currentInput.deleteCharAt(0);
        } else {
            currentInput.insert(0, '-');
        }
    }

    public void applyOperator(String op) {
        if (errorMessage != null && !op.equals("C")) {
            return;
        }
        double value = parseCurrent();

        if (accumulator == null) {
            accumulator = value;
        } else if (pendingOperator != null && !startNewNumber) {
            if (!compute(accumulator, value, pendingOperator)) {
                return;
            }
        }
        pendingOperator = op;
        startNewNumber = true;
    }

    public void evaluate() {
        if (errorMessage != null || pendingOperator == null || accumulator == null) {
            return;
        }
        double value = parseCurrent();
        if (!compute(accumulator, value, pendingOperator)) {
            return;
        }
        pendingOperator = null;
        startNewNumber = true;
    }

    private boolean compute(double left, double right, String op) {
        double result;
        switch (op) {
            case "+" -> result = left + right;
            case "-" -> result = left - right;
            case "*" -> result = left * right;
            case "/" -> {
                if (right == 0.0) {
                    errorMessage = "Ошибка: деление на 0";
                    accumulator = null;
                    pendingOperator = null;
                    startNewNumber = true;
                    return false;
                }
                result = left / right;
            }
            default -> {
                return false;
            }
        }
        if (Double.isNaN(result) || Double.isInfinite(result)) {
            errorMessage = "Ошибка вычисления";
            accumulator = null;
            pendingOperator = null;
            startNewNumber = true;
            return false;
        }
        accumulator = result;
        currentInput = new StringBuilder(FORMAT.format(result));
        return true;
    }

    private double parseCurrent() {
        String s = currentInput.toString();
        if (s.equals("-") || s.equals(".")) {
            return 0.0;
        }
        return Double.parseDouble(s);
    }
}
