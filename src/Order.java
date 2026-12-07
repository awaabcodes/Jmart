import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** A finished purchase. Immutable: once created it never changes. */
public class Order {
    private final String orderId;
    private final LocalDateTime timeStamp;
    private final String customerIdentity;
    private final double totalAmount;
    private final String summary;

    /** Used at checkout: new id, time = now. */
    public Order(String customerIdentity, double totalAmount, String summary) {
        this(java.util.UUID.randomUUID().toString().substring(0, 8), LocalDateTime.now(),
                customerIdentity, totalAmount, summary);
    }

    /** Used when loading old orders from the file. */
    public Order(String orderId, LocalDateTime timeStamp, String customerIdentity, double totalAmount, String summary) {
        this.orderId = orderId;
        this.timeStamp = timeStamp;
        this.customerIdentity = customerIdentity;
        this.totalAmount = totalAmount;
        this.summary = summary;
    }

    public String getOrderId() { return orderId; }
    public LocalDateTime getTimeStamp() { return timeStamp; }
    public String getCustomerIdentity() { return customerIdentity; }
    public double getTotalAmount() { return totalAmount; }
    public String getSummary() { return summary; }

    public String getFormattedTime() {
        return timeStamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    @Override
    public String toString() {
        return "Order " + orderId + " | " + customerIdentity + " | " + getFormattedTime()
                + " | $" + String.format("%.2f", totalAmount) + " | " + summary;
    }
}
