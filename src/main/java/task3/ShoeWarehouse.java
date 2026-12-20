package task3;

import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ShoeWarehouse {
    public static final List<String> PRODUCT_TYPES = List.of(
            "Nike", "Adidas", "Puma", "Reebok", "New Balance"
    );

    private final List<Order> orders = new LinkedList<>();
    private final int maxCapacity;
    private final ExecutorService fulfillmentExecutor;

    public ShoeWarehouse(int maxCapacity, int workerThreads) {
        this.maxCapacity = maxCapacity;
        this.fulfillmentExecutor = Executors.newFixedThreadPool(workerThreads);
    }

    public synchronized void receiveOrder(Order order) {
        while (orders.size() >= maxCapacity) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        orders.add(order);
        System.out.println("Принят заказ: " + order + " (в очереди: " + orders.size() + ")");
        notifyAll();

        // Сразу отправляем задачу на обработку в пул потоков склада
        fulfillmentExecutor.submit(this::fulfillOrder);
    }

    public synchronized Order fulfillOrder() {
        while (orders.isEmpty()) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
        Order order = orders.removeFirst();
        System.out.println("Выполнен заказ (" + Thread.currentThread().getName() + "): " + order);
        notifyAll();
        return order;
    }

    public void shutdown() {
        fulfillmentExecutor.shutdown();
        try {
            if (!fulfillmentExecutor.awaitTermination(30, TimeUnit.SECONDS)) {
                fulfillmentExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            fulfillmentExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
