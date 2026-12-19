package model;

import java.util.ArrayList;
import java.util.List;

public class Booking {
    private int bookingId;
    private String bookingReference;
    private int userId;
    private int showId;
    private double totalAmount;
    private String bookingTime;
    private String status; // 'CONFIRMED', 'CANCELLED'

    // Joined descriptive fields for UI display
    private String customerName;
    private String movieTitle;
    private String showDate;
    private String startTime;
    private String screenName;
    private String cinemaName;
    private List<BookingSeat> bookedSeats = new ArrayList<>();

    public Booking() {}

    public Booking(int bookingId, String bookingReference, int userId, int showId,
                   double totalAmount, String bookingTime, String status) {
        this.bookingId = bookingId;
        this.bookingReference = bookingReference;
        this.userId = userId;
        this.showId = showId;
        this.totalAmount = totalAmount;
        this.bookingTime = bookingTime;
        this.status = status;
    }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public String getBookingReference() { return bookingReference; }
    public void setBookingReference(String bookingReference) { this.bookingReference = bookingReference; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getShowId() { return showId; }
    public void setShowId(int showId) { this.showId = showId; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getBookingTime() { return bookingTime; }
    public void setBookingTime(String bookingTime) { this.bookingTime = bookingTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getMovieTitle() { return movieTitle; }
    public void setMovieTitle(String movieTitle) { this.movieTitle = movieTitle; }

    public String getShowDate() { return showDate; }
    public void setShowDate(String showDate) { this.showDate = showDate; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getScreenName() { return screenName; }
    public void setScreenName(String screenName) { this.screenName = screenName; }

    public String getCinemaName() { return cinemaName; }
    public void setCinemaName(String cinemaName) { this.cinemaName = cinemaName; }

    public List<BookingSeat> getBookedSeats() { return bookedSeats; }
    public void setBookedSeats(List<BookingSeat> bookedSeats) { this.bookedSeats = bookedSeats; }

    public boolean isConfirmed() {
        return "CONFIRMED".equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        return "Booking " + bookingReference + " (" + status + " - ₹" + totalAmount + ")";
    }
}

