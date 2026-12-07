public class FlatDiscount implements PromotionStrategy {
    private final double discountAmount;

    public FlatDiscount(double discountAmount) {
        if (discountAmount < 0) {
            throw new IllegalArgumentException("Discount amount cannot be negative.");
        }
        this.discountAmount = discountAmount;
    }

    @Override
    public double applyPromotion(double total) {
        return Math.max(0, total - discountAmount);
    }

    @Override
    public String getDescription() {
        return String.format("$%.2f off", discountAmount);
    }
}
