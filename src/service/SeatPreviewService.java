package service;

import model.Screen;
import model.Seat;

/**
 * Mathematical perspective and optical geometry engine for CineSeat.
 * Implements PRD Section 6.3 geometry and camera calculations.
 */
public class SeatPreviewService {

    public static class SeatTelemetry {
        public final String seatCode;
        public final String category;
        public final double distance;            // meters
        public final double horizontalAngleDeg;   // degrees relative to screen center
        public final double fieldOfViewDeg;       // degrees subtended by screen width
        public final double verticalAngleDeg;     // degrees subtended by screen height
        public final double xCoord;
        public final double yCoord;

        public SeatTelemetry(String seatCode, String category, double distance,
                             double horizontalAngleDeg, double fieldOfViewDeg,
                             double verticalAngleDeg, double xCoord, double yCoord) {
            this.seatCode = seatCode;
            this.category = category;
            this.distance = distance;
            this.horizontalAngleDeg = horizontalAngleDeg;
            this.fieldOfViewDeg = fieldOfViewDeg;
            this.verticalAngleDeg = verticalAngleDeg;
            this.xCoord = xCoord;
            this.yCoord = yCoord;
        }
    }

    /**
     * Calculates optical telemetry according to PRD §6.3:
     * theta = atan2(horizontalOffset, distance)
     * distance = sqrt(horizontalOffset^2 + depthOffset^2)
     * viewAngle = 2 * atan((screenWidth / 2) / distance)
     */
    public SeatTelemetry calculateTelemetry(Seat seat, Screen screen) {
        if (seat == null) {
            return null;
        }

        double screenWidth = (screen != null && screen.getScreenWidth() > 0) ? screen.getScreenWidth() : 16.0;
        double screenHeight = (screen != null && screen.getScreenHeight() > 0) ? screen.getScreenHeight() : 7.0;

        double x = seat.getXCoordinate();
        double y = seat.getYCoordinate();

        // 1. Distance from screen plane to seat (PRD §6.3)
        double distance = Math.sqrt(x * x + y * y);

        // 2. Horizontal viewing angle theta relative to screen center
        double thetaRad = Math.atan2(x, y);
        double thetaDeg = Math.toDegrees(thetaRad);

        // 3. Apparent horizontal field of view angle subtended by screen
        double fovRad = 2.0 * Math.atan((screenWidth / 2.0) / distance);
        double fovDeg = Math.toDegrees(fovRad);

        // 4. Vertical viewing angle
        double vertRad = 2.0 * Math.atan((screenHeight / 2.0) / distance);
        double vertDeg = Math.toDegrees(vertRad);

        return new SeatTelemetry(
                seat.getSeatCode(),
                seat.getSeatCategory(),
                round(distance, 2),
                round(thetaDeg, 1),
                round(fovDeg, 1),
                round(vertDeg, 1),
                x,
                y
        );
    }

    private double round(double value, int places) {
        double scale = Math.pow(10, places);
        return Math.round(value * scale) / scale;
    }
}

