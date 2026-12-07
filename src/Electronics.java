public class Electronics extends Product {

    public Electronics(String name, double price, int quantity) {
        super(name, price, quantity);
    }

    @Override
    double calculateTax(){
        return getPrice() * 0.15;
    }
}
