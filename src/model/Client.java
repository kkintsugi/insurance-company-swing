package model;

public class Client extends Person {
    public Client(String id, String fullName, String phoneNumber) {
        super(id, fullName, phoneNumber);
    }

    @Override
    public String toString() {
        return "Клієнт " + super.toString();
    }
}
