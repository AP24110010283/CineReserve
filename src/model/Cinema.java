package model;

public class Cinema {
    private int cinemaId;
    private String cinemaName;
    private String location;

    public Cinema() {}

    public Cinema(int cinemaId, String cinemaName, String location) {
        this.cinemaId = cinemaId;
        this.cinemaName = cinemaName;
        this.location = location;
    }

    public int getCinemaId() { return cinemaId; }
    public void setCinemaId(int cinemaId) { this.cinemaId = cinemaId; }

    public String getCinemaName() { return cinemaName; }
    public void setCinemaName(String cinemaName) { this.cinemaName = cinemaName; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    @Override
    public String toString() {
        return cinemaName + " (" + location + ")";
    }
}

