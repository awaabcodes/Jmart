/** Strategy pattern: any discount type just has to implement these two methods. */
public interface PromotionStrategy {
    double applyPromotion(double total);

    String getDescription();
}
