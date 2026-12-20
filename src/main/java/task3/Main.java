package task3;

import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) {
        int totalOrders = 15;
        ShoeWarehouse warehouse = new ShoeWarehouse(5, 3);
        ExecutorService orderExecutor = Executors.newFixedThreadPool(3);
        Random random = new Random();

        for (int i = 1; i <= totalOrders; i++) {
            int orderId = i;
            orderExecutor.submit(() -> {
                String shoeType = ShoeWarehouse.PRODUCT_TYPES.get(
                        random.nextInt(ShoeWarehouse.PRODUCT_TYPES.size())
                );
                int quantity = random.nextInt(5) + 1;
                Order order = new Order(orderId, shoeType, quantity);
                warehouse.receiveOrder(order);
            });
        }

        orderExecutor.shutdown();
        try {
            if (!orderExecutor.awaitTermination(30, TimeUnit.SECONDS)) {
                orderExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            orderExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        warehouse.shutdown();
        System.out.println("Работа пулов завершена. Все заказы обработаны.");
    }
}
