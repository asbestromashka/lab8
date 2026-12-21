package ru.kemsu.chat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Server {
    private static final Logger logger = LoggerFactory.getLogger(Server.class);
    public static final int PORT = 8080;

    // Храним всех подключенных клиентов: никнейм -> обработчик
    private static final Map<String, ClientHandler> clients = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        logger.info("Запуск сервера на порту {}...", PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            logger.info("Сервер успешно запущен и ждет подключений.");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            logger.error("Ошибка в работе сервера", e);
        }
    }

    // Регистрация нового клиента
    public static boolean addClient(String nickname, ClientHandler handler) {
        if (clients.containsKey(nickname)) {
            return false;
        }
        clients.put(nickname, handler);
        logger.info("Пользователь подключился: {}", nickname);
        return true;
    }

    // Удаление клиента при отключении
    public static void removeClient(String nickname) {
        if (nickname != null && clients.remove(nickname) != null) {
            logger.info("Пользователь отключился: {}", nickname);
        }
    }

    // Получение списка имен всех пользователей через запятую
    public static String getUsersList() {
        return String.join(", ", clients.keySet());
    }

    // Отправка сообщения всем клиентам
    public static void broadcast(String sender, String text) {
        String formatted = "[" + sender + " -> ALL]: " + text;
        logger.info("Входящее сообщение от '{}' для 'ALL': {}", sender, text);

        for (ClientHandler client : clients.values()) {
            client.sendMessage(formatted);
        }
    }

    // Отправка личного сообщения конкретному пользователю
    public static boolean sendPrivate(String sender, String recipient, String text) {
        logger.info("Входящее сообщение от '{}' для '{}': {}", sender, recipient, text);

        ClientHandler target = clients.get(recipient);
        if (target == null) {
            logger.warn("Не удалось отправить личное сообщение от '{}': пользователь '{}' не найден", sender, recipient);
            return false;
        }

        String formatted = "[" + sender + " -> " + recipient + "]: " + text;
        target.sendMessage(formatted);

        // Отправляем копию и самому отправителю, чтобы он видел свое сообщение
        ClientHandler senderHandler = clients.get(sender);
        if (senderHandler != null && senderHandler != target) {
            senderHandler.sendMessage(formatted);
        }
        return true;
    }
}
