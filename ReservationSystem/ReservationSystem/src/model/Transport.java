package model;

public abstract class Transport {
    protected String type;
    protected String destination;
    protected double price;

    public Transport(String type, String destination, double price) {
        this.type = type;
        this.destination = destination;
        this.price = price;
    }

    public String getType() { return type; }
    public String getDestination() { return destination; }
    public double getPrice() { return price; }

    public String display() {
        return String.format("%s to %s - $%.2f", type, destination, price);
    }

    @Override
    public String toString() {
        return display();
    }
}
