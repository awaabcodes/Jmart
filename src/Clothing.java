public class Clothing extends Product{
    public Clothing(String name, double price, int quantity) {
        super(name, price, quantity);
    }

    @Override
    double calculateTax(){
        return getPrice()*0.05;
    }
}
