public class NoPromotion implements PromotionStrategy {
    @Override
    public double applyPromotion(double total) {
        return total;
    }

    @Override
    public String getDescription() {
        return "None";
    }
}
