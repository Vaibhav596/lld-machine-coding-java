import java.util.*;

enum VendingMachineState {
    FREE,
    COLLECTING_PAYMENT,
    PAID
}

class Item {
    final int id;
    final String name;
    final int price;
    int count;

    Item(int id, String name, int price, int count) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.count = count;
    }
}

class Inventory {
    private final Map<Integer, Item> items = new HashMap<>();

    void add(Item item) {
        items.put(item.id, item);
    }

    Item getAvailableItem(int id) {
        Item item = items.get(id);

        if (item == null || item.count <= 0)
            throw new IllegalStateException("Unavailable");

        return item;
    }

    void replenish(int id, int count) {
        items.get(id).count += count;
    }

    void remove(int id) {
        getAvailableItem(id).count--;
    }

    void display() {
        for (Item item : items.values()) {
            System.out.println(item.name + " "
                    + item.price + " " + item.count);
        }
    }
}

class Order {
    final Item item;
    final int totalCost;

    Order(Item item) {
        this.item = item;
        this.totalCost = item.price;
    }
}

// Strategy Pattern
interface Payment {
    void accept(int amount);
    boolean isPaid(int cost);
    void returnChange(int cost);
    void refund();
}

class CashPayment implements Payment {
    private int paidAmount;

    public void accept(int amount) {
        if (amount <= 0)
            throw new IllegalArgumentException();

        paidAmount += amount;
    }

    public boolean isPaid(int cost) {
        return paidAmount >= cost;
    }

    public void returnChange(int cost) {
        returnCash(paidAmount - cost);
        paidAmount = 0;
    }

    public void refund() {
        returnCash(paidAmount);
        paidAmount = 0;
    }

    private void returnCash(int amount) {
        // Simulate cash return through hardware
        System.out.println("Returning: " + amount);
    }
}

class Dispenser {
    void dispense(Item item) {
        // Simulate hardware dispensing
        System.out.println("Dispensing: " + item.name);
    }
}

// Orchestrator
class VendingMachine {
    private final Inventory inventory = new Inventory();
    private final Dispenser dispenser = new Dispenser();
    private final Payment payment;

    private Order order;
    private VendingMachineState state =
            VendingMachineState.FREE;

    VendingMachine(Payment payment) {
        this.payment = payment;
    }

    void displayProducts() {
        inventory.display();
    }

    void selectProduct(int itemId) {
        if (state != VendingMachineState.FREE)
            throw new IllegalStateException();

        Item item = inventory.getAvailableItem(itemId);
        order = new Order(item);

        state = VendingMachineState.COLLECTING_PAYMENT;
    }

    void collectMoney(int amount) {
        if (state != VendingMachineState.COLLECTING_PAYMENT)
            throw new IllegalStateException();

        payment.accept(amount);

        if (payment.isPaid(order.totalCost))
            state = VendingMachineState.PAID;
    }

    void dispenseItem() {
        if (state != VendingMachineState.PAID)
            throw new IllegalStateException();

        dispenser.dispense(order.item);
        inventory.remove(order.item.id);
        payment.returnChange(order.totalCost);

        reset();
    }

    void cancelOrder() {
        if (state == VendingMachineState.FREE)
            throw new IllegalStateException();

        payment.refund();
        reset();
    }

    void addProduct(Item item) {
        inventory.add(item);
    }

    void replenishProduct(int id, int count) {
        inventory.replenish(id, count);
    }

    private void reset() {
        order = null;
        state = VendingMachineState.FREE;
    }
}