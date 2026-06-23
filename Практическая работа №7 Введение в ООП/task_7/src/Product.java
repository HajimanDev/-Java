import java.io.Serializable;

public class Product implements Serializable {
    private static int productCounter = 1000;
    private String id;
    private String name;
    private String category;
    private double price;
    private int quantity;

    public Product(String name, String category, double price, int quantity) {
        this.id = "PROD-" + (++productCounter);
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
    }

    public Product(String id, String name, String category, double price, int quantity) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        int num = Integer.parseInt(id.substring(5));
        if (num > productCounter) {
            productCounter = num;
        }
    }

    public String getId() {
        return id;
    }
    public String getName() {

        return name;
    }


    public String getCategory() {
        return category;
    }
    public double getPrice() {
        return price;
    }


    public int getQuantity() {
        return quantity;

    }

    public void setName(String name) {
        this.name = name;


    }

    public void setCategory(String category) {

        this.category = category;

    }
    public void setPrice(double price) {

        this.price = price;


    }



    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public boolean reduceQuantity(int amount) {
        if (quantity >= amount) {
            quantity -= amount;
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | Цена: %.2f руб | В наличии: %d шт",
                id, name, category, price, quantity);
    }

    public String toFileString() {
        return String.join(";", id, name, category,
                String.valueOf(price), String.valueOf(quantity));
    }

    public static Product fromFileString(String line) {
        String[] parts = line.split(";");
        return new Product(parts[0], parts[1], parts[2],
                Double.parseDouble(parts[3]), Integer.parseInt(parts[4]));
    }
}