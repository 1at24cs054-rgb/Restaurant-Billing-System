package model;

public class Customer extends Person {
    public Customer(String name) {
        super(name);
    }

    public Customer(String name, String username, String password) {
        super(name, username, password);
    }
}
