package exchange;

import exchange.core.Order;
import exchange.core.OrderStore;
import exchange.core.Side;

/**
 * Phase 0 - proves the toolchain compiles and runs a program end to end.
 */
public class Hello {

    public static void main(String[] args) {
        System.out.println("Hello world again!");

        Order order = new Order(0, Side.SELL, 10, 1);
        System.out.println(order.notional());
        System.out.println(order.toString());

        OrderStore orderStore = new OrderStore();
        orderStore.place(order);
        System.out.println(orderStore.count());
        System.out.println(orderStore.get(0));
        System.out.println(orderStore.cancel(0));
        System.out.println(orderStore.count());

    }
}
