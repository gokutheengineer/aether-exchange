package exchange.core;

// records are immutable, hashable. Fileds are final and immutable.
// they are a shorthand for a class with a constructor, getters, and equals/hashCode/toString methods
public record Order(long clientOrderId, Side buy, long quantity, long price) {

    public long notional() {
        return quantity * price;
    }

}
