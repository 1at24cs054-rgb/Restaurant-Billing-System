package model;

public class FoodItem {
    private int id;
    private String itemName;
    private String category;
    private double price;
    private String imagePath;

    public FoodItem() {
    }

    public FoodItem(int id, String itemName, String category, double price) {
        this(id, itemName, category, price, null);
    }

    public FoodItem(int id, String itemName, String category, double price, String imagePath) {
        this.id = id;
        this.itemName = itemName;
        this.category = category;
        this.price = price;
        this.imagePath = imagePath;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}
