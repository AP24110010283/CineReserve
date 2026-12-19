package model;

public class Screen {
    private int screenId;
    private int cinemaId;
    private String screenName;
    private int totalRows;
    private int seatsPerRow;
    private double screenWidth;
    private double screenHeight;
    private double screenDepth;

    public Screen() {}

    public Screen(int screenId, int cinemaId, String screenName, int totalRows, int seatsPerRow,
                  double screenWidth, double screenHeight, double screenDepth) {
        this.screenId = screenId;
        this.cinemaId = cinemaId;
        this.screenName = screenName;
        this.totalRows = totalRows;
        this.seatsPerRow = seatsPerRow;
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.screenDepth = screenDepth;
    }

    public int getScreenId() { return screenId; }
    public void setScreenId(int screenId) { this.screenId = screenId; }

    public int getCinemaId() { return cinemaId; }
    public void setCinemaId(int cinemaId) { this.cinemaId = cinemaId; }

    public String getScreenName() { return screenName; }
    public void setScreenName(String screenName) { this.screenName = screenName; }

    public int getTotalRows() { return totalRows; }
    public void setTotalRows(int totalRows) { this.totalRows = totalRows; }

    public int getSeatsPerRow() { return seatsPerRow; }
    public void setSeatsPerRow(int seatsPerRow) { this.seatsPerRow = seatsPerRow; }

    public double getScreenWidth() { return screenWidth; }
    public void setScreenWidth(double screenWidth) { this.screenWidth = screenWidth; }

    public double getScreenHeight() { return screenHeight; }
    public void setScreenHeight(double screenHeight) { this.screenHeight = screenHeight; }

    public double getScreenDepth() { return screenDepth; }
    public void setScreenDepth(double screenDepth) { this.screenDepth = screenDepth; }

    public int getTotalSeats() {
        return totalRows * seatsPerRow;
    }

    @Override
    public String toString() {
        return screenName + " (" + totalRows + "x" + seatsPerRow + " - " + getTotalSeats() + " seats)";
    }
}

