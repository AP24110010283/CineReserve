package ui.components;

import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Point3D;
import javafx.scene.AmbientLight;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.PerspectiveCamera;
import javafx.scene.PointLight;
import javafx.scene.Scene;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;
import model.Movie;
import model.Seat;
import util.MovieImageLoader;

import javax.swing.SwingUtilities;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Milestone 3D Auditorium: High-performance interactive 3D cinema hall.
 * Features 144 physical 3D seats, movie backdrop on 3D screen, orbit camera controls,
 * direct 3D seat picking, and true first-person seat-view simulation.
 */
public class Auditorium3DView extends JFXPanel {

    private Movie movie;
    private final List<Seat> allSeats = new ArrayList<>();
    private final List<Seat> selectedSeats = new ArrayList<>();
    private final Map<Integer, Seat3DModel> seatModelMap = new HashMap<>();

    // Swing callbacks
    private Consumer<List<Seat>> onSelectionChanged;
    private Consumer<Seat> onSeatHoverOrFocus;

    // 3D Scene Nodes
    private Group worldRoot;
    private SubScene subScene;
    private PerspectiveCamera camera;
    private Box screenBox;
    private javafx.animation.Timeline cameraAnimation;

    // Camera Transforms for Overview Mode
    private final Rotate cameraYaw = new Rotate(180, Rotate.Y_AXIS);
    private final Rotate cameraPitch = new Rotate(-20, Rotate.X_AXIS);
    private final Translate cameraPosition = new Translate(0, -6.8, 22.5);

    // Camera state tracking
    private boolean isFirstPersonView = false;
    private Seat activeFirstPersonSeat = null;

    // Mouse drag tracking for orbit
    private double mouseAnchorX;
    private double mouseAnchorY;

    // HUD UI Controls
    private Label hudModeBadge;
    private Label hudTelemetrySeat;
    private Label hudTelemetryDistance;
    private Label hudTelemetryFov;
    private Label hudTelemetryAngle;
    private Button btnViewFromSeat;
    private Button btnResetCamera;
    private VBox telemetryCard;
    private VBox controlPad;

    public Auditorium3DView() {
        this(null);
    }

    public Auditorium3DView(Movie movie) {
        this.movie = movie;
        initJavaFXScene();
    }

    public void setInteractionEnabled(boolean enabled) {
        Platform.runLater(() -> { if (getScene() != null) getScene().getRoot().setDisable(!enabled); });
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
        if (movie != null && movie.getBackdropPath() != null) {
            Platform.runLater(() -> {
                Image backdropImage = MovieImageLoader.getJavaFXImage(movie.getBackdropPath());
                if (backdropImage != null && screenBox != null) {
                    PhongMaterial screenMat = new PhongMaterial();
                    screenMat.setDiffuseColor(Color.BLACK);
                    screenMat.setSelfIlluminationMap(backdropImage);
                    screenMat.setSpecularColor(Color.BLACK);
                    screenBox.setMaterial(screenMat);
                }
            });
        }
    }

    public void setOnSelectionChanged(Consumer<List<Seat>> onSelectionChanged) {
        this.onSelectionChanged = onSelectionChanged;
    }

    public void setOnSeatHoverOrFocus(Consumer<Seat> onSeatHoverOrFocus) {
        this.onSeatHoverOrFocus = onSeatHoverOrFocus;
    }

    private void initJavaFXScene() {
        Platform.runLater(() -> {
            StackPane rootPane = new StackPane();
            rootPane.setStyle("-fx-background-color: #101116;");

            // 1. Build 3D World
            worldRoot = new Group();
            subScene = new SubScene(worldRoot, 800, 600, true, SceneAntialiasing.BALANCED);
            subScene.setFill(Color.web("#0D0E12"));

            // 2. Setup Camera
            camera = new PerspectiveCamera(true);
            camera.setNearClip(0.1);
            camera.setFarClip(150.0);
            camera.setFieldOfView(58.0);
            camera.getTransforms().addAll(cameraYaw, cameraPitch);
            camera.setTranslateX(cameraPosition.getX());
            camera.setTranslateY(cameraPosition.getY());
            camera.setTranslateZ(cameraPosition.getZ());
            subScene.setCamera(camera);

            // Bind SubScene size to parent container
            subScene.widthProperty().bind(rootPane.widthProperty());
            subScene.heightProperty().bind(rootPane.heightProperty());

            // 3. Populate 3D Cinema Architecture
            buildCinemaHall();

            // 4. Build 2D HUD Overlay (Telemetry & Camera Controls)
            VBox hudOverlay = buildHudOverlay();

            rootPane.getChildren().addAll(subScene, hudOverlay);
            StackPane.setAlignment(hudOverlay, Pos.TOP_LEFT);
            if (controlPad != null) {
                rootPane.getChildren().add(controlPad);
                StackPane.setAlignment(controlPad, Pos.CENTER_RIGHT);
                StackPane.setMargin(controlPad, new Insets(0, 18, 0, 0));
            }

            Scene scene = new Scene(rootPane);
            setScene(scene);
        });
    }

    /**
     * Builds the auditorium hall: screen, tiered floor, acoustic side walls, and lighting.
     */
    private void buildCinemaHall() {
        // --- 1. Cinema Screen ---
        double screenW = 14.2;
        double screenH = 6.4;
        screenBox = new Box(screenW, screenH, 0.15);
        screenBox.setTranslateX(0);
        screenBox.setTranslateY(-1.2);
        screenBox.setTranslateZ(0.0);

        PhongMaterial screenMat = new PhongMaterial();
        Image backdropImage = null;
        if (movie != null && movie.getBackdropPath() != null) {
            backdropImage = MovieImageLoader.getJavaFXImage(movie.getBackdropPath());
        }
        if (backdropImage != null) {
            screenMat.setDiffuseColor(Color.BLACK);
                    screenMat.setSelfIlluminationMap(backdropImage);
        } else {
            screenMat.setDiffuseColor(Color.BLACK);
            screenMat.setSelfIlluminationMap(javafx.embed.swing.SwingFXUtils.toFXImage(
                MovieImageLoader.createFallbackBackdrop("CINERESERVE", 960, 440), null));
        }
        screenMat.setSpecularColor(Color.BLACK);
        screenBox.setMaterial(screenMat);

        // Screen bezel frame
        Box screenFrame = new Box(screenW + 0.4, screenH + 0.4, 0.1);
        screenFrame.setTranslateX(0);
        screenFrame.setTranslateY(-1.2);
        screenFrame.setTranslateZ(-0.18);
        screenFrame.setMaterial(new PhongMaterial(Color.web("#050508")));

        // --- 2. Auditorium Stepped Floor Risers ---
        Group floorGroup = new Group();
        for (int r = 0; r < 12; r++) {
            double tierDepth = 1.35;
            double tierWidth = 14.5;
            double tierHeight = 0.35 * (r + 1);
            double tierZ = 4.0 + (r * tierDepth) + (tierDepth / 2.0);
            double tierY = (tierHeight / 2.0) - (r * 0.35) + 0.5;

            Box tierBox = new Box(tierWidth, tierHeight, tierDepth);
            tierBox.setTranslateX(0);
            tierBox.setTranslateY(tierY);
            tierBox.setTranslateZ(tierZ);

            PhongMaterial carpetMat = new PhongMaterial(r % 2 == 0 ? Color.web("#242837") : Color.web("#2B3040"));
            tierBox.setMaterial(carpetMat);
            floorGroup.getChildren().add(tierBox);
        }

        javafx.scene.image.WritableImage warmPixel = new javafx.scene.image.WritableImage(1, 1);
        warmPixel.getPixelWriter().setColor(0, 0, Color.web("#B78B52"));
        PhongMaterial aisleLight = new PhongMaterial(Color.BLACK);
        aisleLight.setSelfIlluminationMap(warmPixel);
        for (int row = 0; row < 12; row++) {
            for (double x : new double[]{-0.42, 0.42, -6.4, 6.4}) {
                Box strip = new Box(0.035, 0.025, 1.16);
                strip.setTranslateX(x);
                strip.setTranslateY(0.48 - row * 0.35);
                strip.setTranslateZ(4.67 + row * 1.35);
                strip.setMaterial(aisleLight);
                floorGroup.getChildren().add(strip);
            }
        }

        // --- 3. Cinema Side Walls & Ceiling ---
        double hallLength = 24.0;
        Box leftWall = new Box(0.3, 10.0, hallLength);
        leftWall.setTranslateX(-7.5);
        leftWall.setTranslateY(-3.0);
        leftWall.setTranslateZ(hallLength / 2.0);
        leftWall.setMaterial(new PhongMaterial(Color.web("#202330")));

        Box rightWall = new Box(0.3, 10.0, hallLength);
        rightWall.setTranslateX(7.5);
        rightWall.setTranslateY(-3.0);
        rightWall.setTranslateZ(hallLength / 2.0);
        rightWall.setMaterial(new PhongMaterial(Color.web("#202330")));

        // Acoustic wall panels give depth without covering the screen or aisle.
        for (double x : new double[]{-7.30, 7.30}) {
            for (int n = 0; n < 7; n++) {
                Box panel = new Box(0.12, 5.8, 1.9);
                panel.setTranslateX(x); panel.setTranslateY(-3.5); panel.setTranslateZ(2.5 + n * 3);
                panel.setMaterial(new PhongMaterial(Color.web("#171D2C")));
                worldRoot.getChildren().add(panel);
            }
        }

        // Rear Wall
        Box rearWall = new Box(15.0, 10.0, 0.3);
        rearWall.setTranslateX(0);
        rearWall.setTranslateY(-3.0);
        rearWall.setTranslateZ(hallLength);
        rearWall.setMaterial(new PhongMaterial(Color.web("#0A0B0E")));

        // --- 4. Lighting ---
        AmbientLight ambientLight = new AmbientLight(Color.rgb(125, 132, 150));

        // Screen projector emission glow
        PointLight screenGlow = new PointLight(Color.rgb(65, 75, 95));
        screenGlow.setTranslateX(0);
        screenGlow.setTranslateY(-1.2);
        screenGlow.setTranslateZ(2.5);

        // Wall sconces (warm gold cinema illumination)
        PointLight leftSconce = new PointLight(Color.rgb(45, 35, 22));
        leftSconce.setTranslateX(-7.0);
        leftSconce.setTranslateY(-2.5);
        leftSconce.setTranslateZ(11.0);

        PointLight rightSconce = new PointLight(Color.rgb(45, 35, 22));
        rightSconce.setTranslateX(7.0);
        rightSconce.setTranslateY(-2.5);
        rightSconce.setTranslateZ(11.0);

        worldRoot.getChildren().addAll(screenFrame, screenBox, floorGroup, leftWall, rightWall, rearWall,
                ambientLight, screenGlow, leftSconce, rightSconce);
    }

    /**
     * Populates the 144 physical 3D seats based on the database show inventory.
     */
    public void populateSeats(List<Seat> seats) {
        this.allSeats.clear();
        this.allSeats.addAll(seats);

        Platform.runLater(() -> {
            // Remove previous seat models
            for (Seat3DModel model : seatModelMap.values()) {
                worldRoot.getChildren().remove(model);
            }
            seatModelMap.clear();
            selectedSeats.clear();

            for (Seat s : seats) {
                // Calculate 3D coordinates:
                // Row index 0 (Row A) to 11 (Row L)
                int rowIndex = s.getRowLabel().charAt(0) - 'A';
                int col = s.getSeatNumber(); // 1 to 12

                // Depth Z: Row A at 4.6m, Row L at 19.5m
                double worldZ = 4.6 + (rowIndex * 1.35);

                // Elevation Y: stepped upward toward the back (-Y is UP in JavaFX)
                double worldY = -(rowIndex * 0.35);

                // Lateral X: Central aisle gap between seat 6 and 7
                double spacing = 0.72;
                double aisleGap = 0.90;
                double worldX;
                if (col <= 6) {
                    worldX = -((6 - col) * spacing + (aisleGap / 2.0) + (spacing / 2.0));
                } else {
                    worldX = ((col - 7) * spacing + (aisleGap / 2.0) + (spacing / 2.0));
                }

                Seat3DModel seatModel = new Seat3DModel(s, worldX, worldY, worldZ);
                attachSeatListeners(seatModel);

                seatModelMap.put(s.getSeatId(), seatModel);
                worldRoot.getChildren().add(seatModel);
            }

            // Reset camera to overview mode
            resetCameraToOverview();
        });
    }

    private void attachSeatListeners(Seat3DModel seatModel) {
        seatModel.setOnMouseEntered(e -> {
            seatModel.setHoverHighlight(true);
            if (onSeatHoverOrFocus != null) {
                SwingUtilities.invokeLater(() -> onSeatHoverOrFocus.accept(seatModel.getSeat()));
            }
            // Hover affects only highlight; telemetry represents the active selected seat.
        });

        seatModel.setOnMouseExited(e -> {
            seatModel.setHoverHighlight(false);
        });

        seatModel.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 1) {
                toggleSeatSelection(seatModel);
            }
        });
    }

    private void toggleSeatSelection(Seat3DModel seatModel) {
        Seat s = seatModel.getSeat();
        if (s.isBooked()) return;

        boolean newSelected = !seatModel.isSelected();
        seatModel.setSelected(newSelected);

        if (newSelected) {
            if (!selectedSeats.contains(s)) selectedSeats.add(s);
            activeFirstPersonSeat = s;
        } else {
            selectedSeats.remove(s);
            if (activeFirstPersonSeat == s) {
                activeFirstPersonSeat = selectedSeats.isEmpty() ? null : selectedSeats.get(selectedSeats.size() - 1);
            }
        }

        updateControlsState();

        if (newSelected) {
            viewFromSeat(s);
        } else if (selectedSeats.isEmpty()) {
            resetCameraToOverview();
        } else if (activeFirstPersonSeat != null) {
            viewFromSeat(activeFirstPersonSeat);
        }

        if (onSelectionChanged != null) {
            List<Seat> copy = new ArrayList<>(selectedSeats);
            SwingUtilities.invokeLater(() -> onSelectionChanged.accept(copy));
        }
    }

    /**
     * Clears all selected seats in 3D.
     */
    public void clearSelection() {
        Platform.runLater(() -> {
            for (Seat s : selectedSeats) {
                Seat3DModel model = seatModelMap.get(s.getSeatId());
                if (model != null) {
                    model.setSelected(false);
                }
            }
            selectedSeats.clear();
            activeFirstPersonSeat = null;
            updateControlsState();

            if (isFirstPersonView) {
                resetCameraToOverview();
            }

            if (onSelectionChanged != null) {
                SwingUtilities.invokeLater(() -> onSelectionChanged.accept(new ArrayList<>()));
            }
        });
    }

    /**
     * Synchronizes selection from external 2D panel into 3D models.
     */
    public void setExternalSelection(List<Seat> selected) {
        final List<Seat> externalSelected = selected == null ? List.of() : List.copyOf(selected);
        Platform.runLater(() -> {
            for (Seat3DModel model : seatModelMap.values()) {
                model.setSelected(false);
            }
            selectedSeats.clear();
            activeFirstPersonSeat = null;
            if (externalSelected != null) {
                for (Seat s : externalSelected) {
                    Seat3DModel model = seatModelMap.get(s.getSeatId());
                    if (model != null) {
                        model.setSelected(true);
                        selectedSeats.add(s);
                    }
                }
                if (!selectedSeats.isEmpty()) {
                    activeFirstPersonSeat = selectedSeats.get(selectedSeats.size() - 1);
                }
            }
            updateControlsState();
            if (!selectedSeats.isEmpty()) {
                viewFromSeat(activeFirstPersonSeat);
            } else if (isFirstPersonView) {
                resetCameraToOverview();
            }
        });
    }

    /**
     * Signature feature: Switches perspective camera to the selected seat's physical 3D eye level,
     * looking directly toward the center of the 3D cinema screen!
     */
    public void viewFromSeat(Seat seat) {
        if (seat == null) return;
        Platform.runLater(() -> {
            Seat3DModel model = seatModelMap.get(seat.getSeatId());
            if (model == null) return;
            isFirstPersonView = true;
            activeFirstPersonSeat = seat;

            // Compute seated eye position
            Point3D eye = model.getEyePosition();

            // Screen target is (0, -1.2, 0)
            double targetX = 0.0;
            double targetY = -1.2;
            double targetZ = 0.0;

            double dx = targetX - eye.getX();
            double dy = targetY - eye.getY();
            double dz = targetZ - eye.getZ();

            // Calculate yaw angle (around Y axis)
            double yawAngle = Math.toDegrees(Math.atan2(dx, dz));
            if (yawAngle < 0) yawAngle += 360;

            // Calculate pitch angle (around X axis)
            double groundDist = Math.sqrt(dx * dx + dz * dz);
            double pitchAngle = -Math.toDegrees(Math.atan2(dy, groundDist));

            // Apply to camera
            cameraPosition.setX(eye.getX());
            cameraPosition.setY(eye.getY());
            cameraPosition.setZ(eye.getZ());

            animateCamera(eye.getX(), eye.getY(), eye.getZ(), yawAngle, pitchAngle);

            // Update HUD
            hudModeBadge.setText("SEAT PREVIEW");
            hudModeBadge.setStyle("-fx-background-color: #368BFF; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 4 10 4 10; -fx-background-radius: 6;");
            btnViewFromSeat.setText("Overview");
            telemetryCard.setVisible(true);
            telemetryCard.setManaged(true);

            updateSeatTelemetry(seat, groundDist);
        });
    }

    /**
     * Restores overview turntable camera.
     */
    public void resetCameraToOverview() {
        Platform.runLater(() -> {
            isFirstPersonView = false;
            cameraPosition.setX(0.0);
            cameraPosition.setY(-7.2);
            cameraPosition.setZ(23.0);

            animateCamera(0, -7.2, 23, 180, -22);

            hudModeBadge.setText("AUDITORIUM");
            hudModeBadge.setStyle("-fx-background-color: #222530; -fx-text-fill: #E5B94B; -fx-font-weight: bold; -fx-padding: 4 10 4 10; -fx-background-radius: 6; -fx-border-color: #E5B94B; -fx-border-radius: 6;");
            btnViewFromSeat.setText("View from seat");
            telemetryCard.setVisible(false);
            telemetryCard.setManaged(false);
            updateControlsState();
        });
    }

    private void animateCamera(double x, double y, double z, double yaw, double pitch) {
        if (cameraAnimation != null) cameraAnimation.stop();
        cameraAnimation = new javafx.animation.Timeline(new javafx.animation.KeyFrame(
                javafx.util.Duration.millis(420),
                new javafx.animation.KeyValue(camera.translateXProperty(), x, javafx.animation.Interpolator.EASE_BOTH),
                new javafx.animation.KeyValue(camera.translateYProperty(), y, javafx.animation.Interpolator.EASE_BOTH),
                new javafx.animation.KeyValue(camera.translateZProperty(), z, javafx.animation.Interpolator.EASE_BOTH),
                new javafx.animation.KeyValue(cameraYaw.angleProperty(), yaw, javafx.animation.Interpolator.EASE_BOTH),
                new javafx.animation.KeyValue(cameraPitch.angleProperty(), pitch, javafx.animation.Interpolator.EASE_BOTH)));
        cameraAnimation.play();
    }

    private void applyCameraPosition() {
        // Camera translations must stay outside rotation transforms. Otherwise a
        // 180-degree view rotation moves the eye behind the screen / auditorium.
        camera.setTranslateX(cameraPosition.getX());
        camera.setTranslateY(cameraPosition.getY());
        camera.setTranslateZ(cameraPosition.getZ());
    }

    private void rotateCamera(double deltaYaw) {
        Platform.runLater(() -> {
            if (cameraAnimation != null) cameraAnimation.stop();
            double minYaw = 110;
            double maxYaw = 250;
            cameraYaw.setAngle(Math.max(minYaw, Math.min(maxYaw, cameraYaw.getAngle() + deltaYaw)));
        });
    }

    private void tiltCamera(double deltaPitch) {
        Platform.runLater(() -> {
            if (cameraAnimation != null) cameraAnimation.stop();
            double minPitch = isFirstPersonView ? -35 : -65;
            double maxPitch = isFirstPersonView ? 35 : -5;
            cameraPitch.setAngle(Math.max(minPitch, Math.min(maxPitch, cameraPitch.getAngle() + deltaPitch)));
        });
    }

    private void zoomCamera(double deltaZ) {
        Platform.runLater(() -> {
            if (isFirstPersonView) {
                return;
            }
            if (cameraAnimation != null) cameraAnimation.stop();
            double newZ = Math.max(8.0, Math.min(23.0, cameraPosition.getZ() + deltaZ));
            cameraPosition.setZ(newZ);
            applyCameraPosition();
        });
    }

    private void updateSeatTelemetry(Seat seat, double distance) {
        hudTelemetrySeat.setText(seat.getSeatCode() + " • " + seat.getSeatCategory() + " (₹" + (int) seat.getPrice() + ")");
        hudTelemetryDistance.setText(String.format("Distance to Screen: %.1fm", distance));

        // Horizontal visual subtense FOV = 2 * arctan(W / (2 * D))
        double fovRad = 2.0 * Math.atan(14.2 / (2.0 * distance));
        double fovDeg = Math.toDegrees(fovRad);
        String thxRating = "approximate";
        hudTelemetryFov.setText(String.format("Screen view: %.1f° (%s)", fovDeg, thxRating));

        // Elevation angle
        double angleDeg = Math.toDegrees(Math.atan2(Math.abs(-1.2 - (-(seat.getRowLabel().charAt(0) - 'A') * 0.35 - 0.55)), distance));
        hudTelemetryAngle.setText(String.format("Viewing angle: %.1f° (approx.)", angleDeg));
    }

    private void updateHoverHUD(Seat seat) {
        if (!isFirstPersonView && seat != null) {
            hudTelemetrySeat.setText(seat.getSeatCode() + " • " + seat.getSeatCategory() + " • " + (seat.isBooked() ? "BOOKED" : "AVAILABLE"));
        }
    }

    private void updateControlsState() {
        boolean hasSelected = !selectedSeats.isEmpty() || activeFirstPersonSeat != null;
        btnViewFromSeat.setDisable(!hasSelected && !isFirstPersonView);
    }

    private void setupCameraInteraction(SubScene scene) {
        // Mouse drag / scroll controls intentionally disabled in V2 UX refresh.
        // Camera movement is handled through the on-screen control pad.
    }

    private VBox buildHudOverlay() {
        VBox overlay = new VBox(10);
        overlay.setPadding(new Insets(14, 18, 14, 18));
        overlay.setPickOnBounds(false); // Let clicks fall through to 3D subscene

        // Top Toolbar
        javafx.scene.layout.FlowPane topToolbar = new javafx.scene.layout.FlowPane(8, 8);
        topToolbar.setAlignment(Pos.CENTER_LEFT);
        topToolbar.setPickOnBounds(false);

        hudModeBadge = new Label("AUDITORIUM");
        hudModeBadge.setStyle("-fx-background-color: #222530; -fx-text-fill: #E5B94B; -fx-font-weight: bold; -fx-padding: 4 10 4 10; -fx-background-radius: 6; -fx-border-color: #E5B94B; -fx-border-radius: 6;");

        btnViewFromSeat = new Button("View from seat");
        btnViewFromSeat.setStyle("-fx-background-color: #E5B94B; -fx-text-fill: #101116; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 6 12 6 12;");
        btnViewFromSeat.setDisable(true);
        btnViewFromSeat.setOnAction(e -> {
            if (isFirstPersonView) {
                resetCameraToOverview();
            } else {
                Seat target = activeFirstPersonSeat != null ? activeFirstPersonSeat : (selectedSeats.isEmpty() ? null : selectedSeats.get(0));
                if (target != null) {
                    viewFromSeat(target);
                }
            }
        });

        btnResetCamera = new Button("Reset view");
        btnResetCamera.setStyle("-fx-background-color: #191B24; -fx-text-fill: white; -fx-border-color: #383B46; -fx-background-radius: 6; -fx-border-radius: 6; -fx-cursor: hand; -fx-padding: 6 12 6 12;");
        btnResetCamera.setOnAction(e -> resetCameraToOverview());

        Label hintLabel = new Label("Select a seat to see its view  •  Camera controls on the right");
        hintLabel.setStyle("-fx-text-fill: #A5A7B0; -fx-font-size: 11px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topToolbar.getChildren().addAll(hudModeBadge, btnViewFromSeat, btnResetCamera);

        // Telemetry Floating Card
        telemetryCard = new VBox(6);
        telemetryCard.setStyle("-fx-background-color: rgba(16, 17, 22, 0.88); -fx-background-radius: 10; -fx-border-color: #368BFF; -fx-border-radius: 10; -fx-padding: 12 16 12 16;");
        telemetryCard.setMaxWidth(300);
        telemetryCard.setVisible(false);
            telemetryCard.setManaged(false);

        Label teleHeader = new Label("YOUR SEAT VIEW");
        teleHeader.setStyle("-fx-text-fill: #368BFF; -fx-font-size: 11px; -fx-font-weight: bold;");

        hudTelemetrySeat = new Label("Row F - Seat 7 (Regular)");
        hudTelemetrySeat.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");

        hudTelemetryDistance = new Label("Distance to Screen: 11.0m");
        hudTelemetryDistance.setStyle("-fx-text-fill: #A5A7B0; -fx-font-size: 12px;");

        hudTelemetryFov = new Label("Screen view: 48.2° (THX Reference)");
        hudTelemetryFov.setStyle("-fx-text-fill: #38B56A; -fx-font-size: 12px;");

        hudTelemetryAngle = new Label("Viewing angle: 12.5° (approx.)");
        hudTelemetryAngle.setStyle("-fx-text-fill: #E5B94B; -fx-font-size: 12px;");

        telemetryCard.getChildren().addAll(teleHeader, hudTelemetrySeat, hudTelemetryDistance, hudTelemetryFov, hudTelemetryAngle);

        controlPad = buildControlPad();

        overlay.getChildren().addAll(topToolbar, telemetryCard);
        return overlay;
    }

    private VBox buildControlPad() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(12));
        panel.setAlignment(Pos.CENTER);
        panel.setStyle("-fx-background-color: rgba(25, 27, 36, 0.92); -fx-background-radius: 14; -fx-border-color: #383B46; -fx-border-radius: 14;");
        panel.setPickOnBounds(false);
        panel.setMinSize(174, 282);
        panel.setPrefSize(174, 282);
        panel.setMaxSize(174, 282);

        Label title = new Label("CAMERA");
        title.setStyle("-fx-text-fill: #E5B94B; -fx-font-size: 11px; -fx-font-weight: bold;");

        Button up = smallControlButton("▲", () -> tiltCamera(5));
        Button left = smallControlButton("◀", () -> rotateCamera(-6));
        Button center = smallControlButton("R", this::resetCameraToOverview);
        Button right = smallControlButton("▶", () -> rotateCamera(6));
        Button down = smallControlButton("▼", () -> tiltCamera(-5));
        Button zoomIn = smallControlButton("＋", () -> zoomCamera(-1.8));
        Button zoomOut = smallControlButton("－", () -> zoomCamera(1.8));
        Button seatView = smallControlButton("V", () -> {
            Seat target = activeFirstPersonSeat != null ? activeFirstPersonSeat : (selectedSeats.isEmpty() ? null : selectedSeats.get(selectedSeats.size() - 1));
            if (target != null) viewFromSeat(target);
        });

        HBox mid = new HBox(8, left, center, right);
        mid.setAlignment(Pos.CENTER);
        HBox zoom = new HBox(8, zoomIn, seatView, zoomOut);
        zoom.setAlignment(Pos.CENTER);

        Label subtitle = new Label("Rotate / tilt / zoom");
        subtitle.setStyle("-fx-text-fill: #A5A7B0; -fx-font-size: 10px;");
        up.setTooltip(new javafx.scene.control.Tooltip("Look up"));
        down.setTooltip(new javafx.scene.control.Tooltip("Look down"));
        left.setTooltip(new javafx.scene.control.Tooltip("Turn left"));
        right.setTooltip(new javafx.scene.control.Tooltip("Turn right"));
        center.setTooltip(new javafx.scene.control.Tooltip("Reset overview"));
        zoomIn.setTooltip(new javafx.scene.control.Tooltip("Zoom in (overview)"));
        zoomOut.setTooltip(new javafx.scene.control.Tooltip("Zoom out (overview)"));
        seatView.setTooltip(new javafx.scene.control.Tooltip("View from selected seat"));
        panel.getChildren().addAll(title, subtitle, up, mid, down, zoom);
        return panel;
    }

    private Button smallControlButton(String text, Runnable action) {
        Button b = new Button(text);
        b.setMinSize(40, 40);
        b.setPrefSize(40, 40);
        b.setMaxSize(40, 40);
        b.setStyle("-fx-background-color: #222530; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 20; -fx-border-color: #4B5060; -fx-border-radius: 20; -fx-cursor: hand;");
        b.setOnAction(e -> action.run());
        return b;
    }
}
