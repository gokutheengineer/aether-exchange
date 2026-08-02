package exchange.core;

import org.junit.jupiter.api.Test;
// static import: lets you write `assertTrue(...)` instead of `Assertions.assertTrue(...)`
import static org.junit.jupiter.api.Assertions.*;

// In JUnit 5, test classes and methods do NOT need to be `public`.
class OrderStoreTest {

    // ILLUSTRATION - one complete test so you have the JUnit 5 shape to copy.
    // A test method: annotate with @Test, build a scenario, then assert what must be true.
    @Test
    void placingANewOrderSucceedsAndIncrementsCount() {
        OrderStore store = new OrderStore();
        Order order = new Order(1, Side.BUY, 5, 100);

        assertTrue(store.place(order));   // a brand-new id is accepted
        assertEquals(1, store.count());   // assertEquals(expected, actual)
    }

    @Test
    void placingADuplicateClientOrderIdIsRejected() {
        OrderStore store = new OrderStore();
        assertTrue(store.place(new Order(1, Side.BUY, 5, 100)));
        // same clientOrderId (1) again - must be rejected, count unchanged
        assertFalse(store.place(new Order(1, Side.SELL, 9, 200)));
        assertEquals(1, store.count());
    }

    @Test
    void getReturnsStoredOrderOrNull() {
        OrderStore store = new OrderStore();
        Order order = new Order(1, Side.BUY, 5, 100);
        store.place(order);
        assertEquals(order, store.get(1));   // record value-equality makes this work
        assertNull(store.get(999));
    }

    @Test
    void cancelRemovesAndReportsWhetherItExisted() {
        OrderStore store = new OrderStore();
        store.place(new Order(1, Side.BUY, 5, 100));
        assertTrue(store.cancel(1));    // it was there
        assertFalse(store.cancel(1));   // already gone
        assertEquals(0, store.count());
    }
}
