package exchange.core;

import java.util.Map;
import java.util.HashMap;

public class OrderStore {
    private final Map<Long, Order> ordersById = new HashMap<>();

    // returns false if an order with this clientOrderId already exists (idempotent
    // reject);
    // otherwise stores it and returns true
    public boolean place(Order order) {
        return ordersById.putIfAbsent(order.clientOrderId(), order) == null;
    }

    // the stored order, or null if none
    public Order get(long clientOrderId) {
        return ordersById.get(clientOrderId);
    }

    // removes it; returns true if it was actually there
    public boolean cancel(long clientOrderId) {
        return ordersById.remove(clientOrderId) != null;
    }

    // how many orders are currently stored
    public int count() {
        return ordersById.size();
    }

}
