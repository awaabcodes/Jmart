public class Stationery extends Product{
    public Stationery(String name, double price, int quantity) {
        super(name, price, quantity);
    }

    @Override
    double calculateTax(){
        return getPrice()*0.025;
    }
}
