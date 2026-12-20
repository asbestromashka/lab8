package task2;

import java.util.LinkedList;
import java.util.List;

public class ShoeWarehouse {
    public static final List<String> PRODUCT_TYPES = List.of(
            "Nike", "Adidas", "Puma", "Reebok", "New Balance"
    );

    private final List<Order> orders = new LinkedList<>();
    private final int maxCapacity;

    public ShoeWarehouse(int maxCapacity) {
        this.maxCapacity = maxCapacity;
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
        System.out.println("Выполнен заказ: " + order + " (осталось в очереди: " + orders.size() + ")");
        notifyAll();
        return order;
    }
}
