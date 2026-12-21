package ru.kemsu.chat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private static final Logger logger = LoggerFactory.getLogger(ClientHandler.class);

    private final Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private String nickname;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);

            // Первая строка от клиента — его никнейм
            String name = reader.readLine();
            if (name == null || name.isBlank()) {
                logger.warn("Клиент попытался подключиться с пустым никнеймом");
                writer.println("ERROR: Никнейм не может быть пустым.");
                return;
            }

            name = name.trim();
            if (!Server.addClient(name, this)) {
                logger.warn("Попытка подключения с уже занятым никнеймом: {}", name);
                writer.println("ERROR: Никнейм '" + name + "' уже занят.");
                return;
            }

            this.nickname = name;
            writer.println("OK: Добро пожаловать в чат, " + nickname + "!");

            // Основной цикл чтения команд от клиента
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.equals("/exit")) {
                    break;
                } else if (line.equals("/list")) {
                    writer.println("USERS: " + Server.getUsersList());
                } else if (line.startsWith("/all ")) {
                    String text = line.substring(5);
                    if (!text.isBlank()) {
                        Server.broadcast(nickname, text);
                    } else {
                        logger.warn("Пустое широковещательное сообщение от '{}'", nickname);
                    }
                } else if (line.startsWith("/pm ")) {
                    // Формат: /pm получатель текст сообщения
                    String rest = line.substring(4);
                    int spaceIndex = rest.indexOf(' ');
                    if (spaceIndex == -1) {
                        logger.warn("Некорректный формат личного сообщения от '{}': {}", nickname, line);
                        writer.println("ERROR: Некорректный формат личного сообщения.");
                    } else {
                        String recipient = rest.substring(0, spaceIndex);
                        String text = rest.substring(spaceIndex + 1);
                        boolean sent = Server.sendPrivate(nickname, recipient, text);
                        if (!sent) {
                            writer.println("ERROR: Пользователь '" + recipient + "' не найден.");
                        }
                    }
                } else {
                    logger.warn("Неизвестная команда от '{}': {}", nickname, line);
                    writer.println("ERROR: Неизвестная команда.");
                }
            }
        } catch (IOException e) {
            logger.warn("Потеряно соединение с пользователем '{}': {}", nickname, e.getMessage());
        } finally {
            closeConnection();
        }
    }

    public void sendMessage(String message) {
        if (writer != null) {
            writer.println(message);
        }
    }

    private void closeConnection() {
        Server.removeClient(nickname);
        try {
            if (reader != null) reader.close();
            if (writer != null) writer.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            logger.error("Ошибка при закрытии ресурсов клиента '{}'", nickname, e);
        }
    }
}
