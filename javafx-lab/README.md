# Лабораторная работа: Графический интерфейс JavaFX (FXML, события мыши и клавиатуры)

**Автор:** Зайцев Семён Леонидович  
**Группа:** КБ-251  
**JDK:** 25 LTS, **JavaFX:** 25, **Сборка:** Maven

## Состав проекта
- Задание №1 (`CalculatorApp`) — калькулятор с последовательными вычислениями для положительных и отрицательных вещественных чисел, защитой от некорректного ввода, обработкой деления на 0 и поддержкой клавиатуры/кнопок.
- Задание №2 (`ShapesApp`) — холст с кнопками создания фигур из пакета `geometry2d` (прямоугольник, круг) случайного размера, положения и цвета; перетаскивание ЛКМ с выводом на передний план, смена цвета ПКМ.

## Требования
- JDK 25 LTS (`JAVA_HOME` настроен).
- Maven 3.9+ (либо установленный JavaFX 25 SDK для ручного запуска).

## Сборка и запуск

### Через Maven (`javafx-maven-plugin`)
```bash
mvn clean compile

# Задание №1: Калькулятор
mvn javafx:run -Djavafx.mainClass=ru.kb251.zaytsev.labfx.calc.CalculatorApp

# Задание №2: Геометрические фигуры
mvn javafx:run -Djavafx.mainClass=ru.kb251.zaytsev.labfx.shapes.ShapesApp
```

### Ручной запуск с JavaFX 25 SDK
```bash
mvn clean compile
PATH_TO_FX=/path/to/javafx-sdk-25/lib

java --module-path "$PATH_TO_FX" --add-modules javafx.controls,javafx.fxml \
  -cp target/classes ru.kb251.zaytsev.labfx.calc.CalculatorApp

java --module-path "$PATH_TO_FX" --add-modules javafx.controls,javafx.fxml \
  -cp target/classes ru.kb251.zaytsev.labfx.shapes.ShapesApp
```

### Настройка в IDE (IntelliJ IDEA)
1. Открыть проект как Maven-проект и выбрать SDK **25**.
2. В Run Configuration указать нужный Main class (`CalculatorApp` или `ShapesApp`).
3. Если используется внешний JavaFX SDK, добавить в VM options: `--module-path <путь_к_lib> --add-modules javafx.controls,javafx.fxml`.
