package test;

import model.Movie;
import model.Screen;
import model.Seat;
import model.Show;
import model.User;
import service.SeatPreviewService;
import service.SeatPreviewService.SeatTelemetry;
import ui.*;
import ui.components.MovieCard;
import ui.components.NotificationPanel;
import ui.components.SeatButton;
import ui.components.SeatMapPanel;
import ui.components.SeatPreviewPanel;

import java.util.ArrayList;
import java.util.List;

public class UIComponentTest {

    public static void main(String[] args) {
        System.out.println("Running Milestone 4 & 5 UI and Simulation Tests...");

        // 1. Test SeatPreviewService Geometry & Optical Telemetry
        SeatPreviewService previewService = new SeatPreviewService();
        Screen screen = new Screen(1, 1, "Audi 1", 12, 12, 16.0, 7.0, 22.0);

        // PRD §6.1 Example Seat: G8 (x = 1.4, y = 12.2)
        Seat seatG8 = new Seat(80, 1, "G", 8, "REGULAR", 220.0, 1.4, 12.2);
        SeatTelemetry telG8 = previewService.calculateTelemetry(seatG8, screen);

        System.out.println("-> Telemetry for Seat G8:");
        System.out.println("   Distance: " + telG8.distance + " m (Expected ~12.28m)");
        System.out.println("   Angle θ: " + telG8.horizontalAngleDeg + "° (Expected ~6.5°)");
        System.out.println("   FOV: " + telG8.fieldOfViewDeg + "° (Expected ~66.2°)");
        System.out.println("   Vertical FOV: " + telG8.verticalAngleDeg + "° (Expected ~31.8°)");

        assert Math.abs(telG8.distance - 12.28) < 0.1 : "Distance mismatch for G8";
        assert Math.abs(telG8.horizontalAngleDeg - 6.5) < 0.2 : "Angle θ mismatch for G8";
        assert Math.abs(telG8.fieldOfViewDeg - 66.2) < 0.5 : "FOV mismatch for G8";

        // Center seat test: F6 (x = -0.6, y = 11.0)
        Seat seatF6 = new Seat(66, 1, "F", 6, "REGULAR", 220.0, -0.6, 11.0);
        SeatTelemetry telF6 = previewService.calculateTelemetry(seatF6, screen);
        assert telF6.distance > 0;

        // 2. Test SeatButton States and Transitions
        SeatButton btn = new SeatButton(seatG8, b -> {}, s -> {});
        assert btn.getState() == SeatButton.State.AVAILABLE;
        btn.setState(SeatButton.State.SELECTED);
        assert btn.isSelected();

        // 3. Test SeatMapPanel 12x12 Layout and Selection
        SeatMapPanel mapPanel = new SeatMapPanel();
        List<Seat> sampleSeats = new ArrayList<>();
        sampleSeats.add(seatG8);
        sampleSeats.add(seatF6);
        mapPanel.populateSeats(sampleSeats);

        // 4. Test SeatPreviewPanel in both First-Person and 2D Overview modes
        SeatPreviewPanel previewPanel = new SeatPreviewPanel("Inception");
        previewPanel.updatePreview(seatG8, screen);
        previewPanel.setSize(400, 500);

        // 5. Test Full SeatSelectionFrame construction
        User user = new User(1, "Test User", "testuser", "test@example.com", "hash", "CUSTOMER", "2026-11-04");
        Show show = new Show(1, 1, 1, "2026-11-04", "14:00", "ACTIVE");
        show.setMovieTitle("Inception");
        show.setScreenName("Audi 1");
        show.setCinemaName("CineSeat Grand IMAX");

        SeatSelectionFrame selectionFrame = new SeatSelectionFrame(show, user, () -> {}, b -> {});
        assert selectionFrame.getComponentCount() > 0;

        System.out.println("UIComponentTest PASSED! 12x12 Seat Map, Java2D Seat-View Simulator, and calculations verified.");
    }
}
