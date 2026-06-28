package hotel;

import java.io.Serializable;

public class Room implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Category { STANDARD, DELUXE, SUITE }

    private int roomNumber;
    private Category category;
    private double pricePerNight;
    private boolean available;
    private String description;

    public Room(int roomNumber, Category category, double pricePerNight, String description) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.pricePerNight = pricePerNight;
        this.available = true;
        this.description = description;
    }

    public int getRoomNumber() { return roomNumber; }
    public Category getCategory() { return category; }
    public double getPricePerNight() { return pricePerNight; }
    public boolean isAvailable() { return available; }
    public String getDescription() { return description; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return "Room " + roomNumber + " [" + category + "] - ₹" + pricePerNight + "/night - " + (available ? "Available" : "Booked");
    }
}
