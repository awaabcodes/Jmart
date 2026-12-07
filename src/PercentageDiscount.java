public class PercentageDiscount implements PromotionStrategy {
    private final double discountPercentage;

    public PercentageDiscount(double discountPercentage) {
        if (discountPercentage < 0 || discountPercentage > 100) {
            throw new IllegalArgumentException("Percentage must be between 0 and 100.");
        }
        this.discountPercentage = discountPercentage;
    }

    @Override
    public double applyPromotion(double total) {
        return total * (1 - discountPercentage / 100);
    }

    @Override
    public String getDescription() {
        return String.format("%.1f%% off", discountPercentage);
    }
}
