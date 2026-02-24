package model;

public class TransportFactory {

    public static Transport create(String type, String destination, double price) {
        return switch (type.toLowerCase()) {
            case "bus" -> new Bus(destination, price);
            case "train" -> new Train(destination, price);
            case "airplane" -> new Airplane(destination, price);
            default -> null;
        };
    }
}
