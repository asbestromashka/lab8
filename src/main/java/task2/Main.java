package task2;

import java.util.Random;

public class Main {
    public static void main(String[] args) {
        int totalOrders = 15; // кратно 5
        int consumerCount = totalOrders / 5; // 3 потребителя по 5 заказов
        ShoeWarehouse warehouse = new ShoeWarehouse(5);

        Thread producer = new Thread(() -> {
            Random random = new Random();
            for (int i = 1; i <= totalOrders; i++) {
                String shoeType = ShoeWarehouse.PRODUCT_TYPES.get(
                        random.nextInt(ShoeWarehouse.PRODUCT_TYPES.size())
                );
                int quantity = random.nextInt(5) + 1;
                Order order = new Order(i, shoeType, quantity);
                warehouse.receiveOrder(order);
            }
        }, "Producer");

        Thread[] consumers = new Thread[consumerCount];
        for (int i = 0; i < consumerCount; i++) {
            consumers[i] = new Thread(() -> {
                for (int j = 0; j < 5; j++) {
                    warehouse.fulfillOrder();
                }
            }, "Consumer-" + (i + 1));
        }

        producer.start();
        for (Thread consumer : consumers) {
            consumer.start();
        }

        try {
            producer.join();
            for (Thread consumer : consumers) {
                consumer.join();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Все заказы обработаны.");
    }
}
