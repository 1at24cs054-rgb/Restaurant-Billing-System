package model;

public class Payment {
    private String method;
    private double discountPercent;

    public Payment(String method, double discountPercent) {
        this.method = method;
        this.discountPercent = discountPercent;
    }

    public String getMethod() {
        return method;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }
}
