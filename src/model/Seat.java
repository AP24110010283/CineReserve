package model;

import java.util.Objects;

/**
 * Model representing a physical cinema auditorium seat and its coordinates.
 */
public class Seat {
    private int seatId;
    private int screenId;
    private String rowLabel;
    private int seatNumber;
    private String seatCategory; // 'PREMIUM', 'REGULAR', 'ECONOMY'
    private double price;
    private double xCoordinate;  // Lateral offset from screen center (meters)
    private double yCoordinate;  // Distance from screen (meters)

    // Dynamic state (for show-specific booking or simulation)
    private volatile boolean available = true;

    public Seat() {}

    public Seat(int seatId, int screenId, String rowLabel, int seatNumber,
                String seatCategory, double price, double xCoordinate, double yCoordinate) {
        this.seatId = seatId;
        this.screenId = screenId;
        this.rowLabel = rowLabel;
        this.seatNumber = seatNumber;
        this.seatCategory = seatCategory;
        this.price = price;
        this.xCoordinate = xCoordinate;
        this.yCoordinate = yCoordinate;
        this.available = true;
    }

    public int getSeatId() { return seatId; }
    public void setSeatId(int seatId) { this.seatId = seatId; }

    public int getScreenId() { return screenId; }
    public void setScreenId(int screenId) { this.screenId = screenId; }

    public String getRowLabel() { return rowLabel; }
    public void setRowLabel(String rowLabel) { this.rowLabel = rowLabel; }

    public int getSeatNumber() { return seatNumber; }
    public void setSeatNumber(int seatNumber) { this.seatNumber = seatNumber; }

    public String getSeatCategory() { return seatCategory; }
    public void setSeatCategory(String seatCategory) { this.seatCategory = seatCategory; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getXCoordinate() { return xCoordinate; }
    public void setXCoordinate(double xCoordinate) { this.xCoordinate = xCoordinate; }

    public double getYCoordinate() { return yCoordinate; }
    public void setYCoordinate(double yCoordinate) { this.yCoordinate = yCoordinate; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public boolean isBooked() { return !available; }
    public void setBooked(boolean booked) { this.available = !booked; }

    public String getSeatCode() {
        return rowLabel + seatNumber;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Seat seat = (Seat) o;
        return seatId == seat.seatId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(seatId);
    }

    @Override
    public String toString() {
        return getSeatCode() + " (" + seatCategory + " - ₹" + price + ")";
    }
}

