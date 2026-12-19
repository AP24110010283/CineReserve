package model;

public class BookingSeat {
    private int bookingSeatId;
    private int bookingId;
    private int showId;
    private int seatId;
    private double seatPrice;
    private String status; // 'CONFIRMED', 'CANCELLED'

    // Joined descriptive fields for UI display
    private String rowLabel;
    private int seatNumber;
    private String seatCategory;

    public BookingSeat() {}

    public BookingSeat(int bookingSeatId, int bookingId, int showId, int seatId, double seatPrice, String status) {
        this.bookingSeatId = bookingSeatId;
        this.bookingId = bookingId;
        this.showId = showId;
        this.seatId = seatId;
        this.seatPrice = seatPrice;
        this.status = status;
    }

    public int getBookingSeatId() { return bookingSeatId; }
    public void setBookingSeatId(int bookingSeatId) { this.bookingSeatId = bookingSeatId; }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public int getShowId() { return showId; }
    public void setShowId(int showId) { this.showId = showId; }

    public int getSeatId() { return seatId; }
    public void setSeatId(int seatId) { this.seatId = seatId; }

    public double getSeatPrice() { return seatPrice; }
    public void setSeatPrice(double seatPrice) { this.seatPrice = seatPrice; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRowLabel() { return rowLabel; }
    public void setRowLabel(String rowLabel) { this.rowLabel = rowLabel; }

    public int getSeatNumber() { return seatNumber; }
    public void setSeatNumber(int seatNumber) { this.seatNumber = seatNumber; }

    public String getSeatCategory() { return seatCategory; }
    public void setSeatCategory(String seatCategory) { this.seatCategory = seatCategory; }

    public String getSeatCode() {
        if (rowLabel != null) {
            return rowLabel + seatNumber;
        }
        return "Seat #" + seatId;
    }

    @Override
    public String toString() {
        return getSeatCode() + " (" + seatCategory + " - ₹" + seatPrice + ")";
    }
}

