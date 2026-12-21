package ru.kemsu.chat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class Client {
    private static final String HOST = "localhost";
    private static final int PORT = 8080;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Введите ваш никнейм: ");
        String nickname = scanner.nextLine().trim();
        if (nickname.isEmpty()) {
            System.out.println("Никнейм не может быть пустым. Завершение работы.");
            return;
        }

        try (Socket socket = new Socket(HOST, PORT);
             BufferedReader serverReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter serverWriter = new PrintWriter(socket.getOutputStream(), true)) {

            // Отправляем никнейм серверу сразу после подключения
            serverWriter.println(nickname);

            String firstResponse = serverReader.readLine();
            System.out.println(firstResponse);
            if (firstResponse == null || firstResponse.startsWith("ERROR:")) {
                return;
            }

            // Отдельный поток для постоянного чтения сообщений от сервера
            Thread readerThread = new Thread(() -> {
                try {
                    String msg;
                    while ((msg = serverReader.readLine()) != null) {
                        System.out.println(msg);
                    }
                } catch (IOException e) {
                    System.out.println("Соединение с сервером закрыто.");
                }
            });
            readerThread.setDaemon(true);
            readerThread.start();

            // Главное меню отправки сообщений
            while (true) {
                System.out.println("\nВыберите действие:");
                System.out.println("1 - Отправить личное сообщение");
                System.out.println("2 - Отправить широковещательное сообщение (всем)");
                System.out.println("3 - Выйти из чата");
                System.out.print("Ваш выбор: ");

                String choice = scanner.nextLine().trim();

                if (choice.equals("1")) {
                    // Запрашиваем список пользователей у сервера
                    serverWriter.println("/list");
                    // Небольшая пауза, чтобы ответ успел напечататься перед вводом адресата
                    try {
                        Thread.sleep(150);
                    } catch (InterruptedException ignored) {
                    }

                    System.out.print("Введите никнейм получателя: ");
                    String recipient = scanner.nextLine().trim();
                    System.out.print("Введите текст сообщения: ");
                    String text = scanner.nextLine();

                    serverWriter.println("/pm " + recipient + " " + text);

                } else if (choice.equals("2")) {
                    System.out.print("Введите текст сообщения для всех: ");
                    String text = scanner.nextLine();
                    serverWriter.println("/all " + text);

                } else if (choice.equals("3")) {
                    serverWriter.println("/exit");
                    System.out.println("Вы вышли из чата.");
                    break;

                } else {
                    System.out.println("Неверный выбор, введите 1, 2 или 3.");
                }
            }

        } catch (IOException e) {
            System.out.println("Ошибка подключения к серверу: " + e.getMessage());
        }
    }
}
