package model;

public class Agent extends Person {
    public Agent(String id, String fullName, String phoneNumber) {
        super(id, fullName, phoneNumber);
    }

    @Override
    public String toString() {
        return "Агент " + super.toString();
    }
}