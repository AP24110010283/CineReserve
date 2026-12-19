package ui.components;

import javafx.geometry.Point3D;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.shape.Cylinder;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;
import model.Seat;

/**
 * High-fidelity 3D physical model of a cinema auditorium seat.
 * Composed of seat cushion, backrest, armrests, and metal stanchions.
 * Supports direct mouse picking, hover feedback, and real-time state coloring.
 */
public class Seat3DModel extends Group {

    private final Seat seat;
    private boolean isSelected = false;

    // Materials
    private static final PhongMaterial MAT_AVAILABLE_PREMIUM = createMaterial(Color.web("#4B947A"), 0.3);
    private static final PhongMaterial MAT_AVAILABLE_REGULAR = createMaterial(Color.web("#367B67"), 0.3);
    private static final PhongMaterial MAT_AVAILABLE_ECONOMY = createMaterial(Color.web("#2E6D5D"), 0.3);
    private static final PhongMaterial MAT_SELECTED = createMaterial(Color.web("#368BFF"), 0.7);
    private static final PhongMaterial MAT_BOOKED = createMaterial(Color.web("#E05252"), 0.2);
    private static final PhongMaterial MAT_DISABLED = createMaterial(Color.web("#555863"), 0.1);
    private static final PhongMaterial MAT_FRAME = createMaterial(Color.web("#1E2026"), 0.5);
    private static final PhongMaterial MAT_HOVER = createMaterial(Color.web("#E5B94B"), 0.8);

    private final Box cushion;
    private final Box backrest;
    private final Box leftArmrest;
    private final Box rightArmrest;
    private final Cylinder stanchion;

    public Seat3DModel(Seat seat, double worldX, double worldY, double worldZ) {
        this.seat = seat;

        // Seat geometry dimensions (in 3D world units: 1 unit ~ 1 meter)
        double seatWidth = 0.56;
        double seatDepth = 0.48;
        double cushionHeight = 0.10;
        double backHeight = 0.62;
        double backThickness = 0.09;
        double armWidth = 0.07;
        double armHeight = 0.14;
        double armDepth = 0.42;

        // 1. Cushion
        cushion = new Box(seatWidth, cushionHeight, seatDepth);
        cushion.setTranslateY(0.42); // Seat height from floor
        cushion.setTranslateZ(0.0);

        // 2. Backrest (tilted slightly back ~8 degrees)
        backrest = new Box(seatWidth, backHeight, backThickness);
        backrest.setTranslateY(cushion.getTranslateY() - (backHeight / 2) + 0.05);
        backrest.setTranslateZ((seatDepth / 2) - 0.02);
        backrest.getTransforms().add(new Rotate(8, Rotate.X_AXIS));

        // 3. Armrests (left and right)
        leftArmrest = new Box(armWidth, armHeight, armDepth);
        leftArmrest.setTranslateX(-(seatWidth / 2) - (armWidth / 2));
        leftArmrest.setTranslateY(cushion.getTranslateY() - 0.08);
        leftArmrest.setTranslateZ(0.0);

        rightArmrest = new Box(armWidth, armHeight, armDepth);
        rightArmrest.setTranslateX((seatWidth / 2) + (armWidth / 2));
        rightArmrest.setTranslateY(cushion.getTranslateY() - 0.08);
        rightArmrest.setTranslateZ(0.0);

        // 4. Metal Stanchion / Pedestal base
        stanchion = new Cylinder(0.05, 0.40);
        stanchion.setTranslateY(0.62);
        stanchion.setTranslateZ(0.0);
        stanchion.setMaterial(MAT_FRAME);

        // Apply dark frame material to armrests & stanchion
        leftArmrest.setMaterial(MAT_FRAME);
        rightArmrest.setMaterial(MAT_FRAME);

        // Apply initial seat status material
        updateMaterial();

        getChildren().addAll(cushion, backrest, leftArmrest, rightArmrest, stanchion);

        // Translate the whole seat to its auditorium 3D world position
        setTranslateX(worldX);
        setTranslateY(worldY);
        setTranslateZ(worldZ);
    }

    public Seat getSeat() {
        return seat;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        this.isSelected = selected;
        updateMaterial();
    }

    public void setHoverHighlight(boolean hover) {
        if (seat.isBooked()) return;
        if (hover) {
            cushion.setMaterial(MAT_HOVER);
            backrest.setMaterial(MAT_HOVER);
        } else {
            updateMaterial();
        }
    }

    public void updateMaterial() {
        PhongMaterial targetMat;
        if (seat.isBooked()) {
            targetMat = MAT_BOOKED;
        } else if (isSelected) {
            targetMat = MAT_SELECTED;
        } else {
            switch (seat.getSeatCategory()) {
                case "PREMIUM":
                    targetMat = MAT_AVAILABLE_PREMIUM;
                    break;
                case "REGULAR":
                    targetMat = MAT_AVAILABLE_REGULAR;
                    break;
                case "ECONOMY":
                default:
                    targetMat = MAT_AVAILABLE_ECONOMY;
                    break;
            }
        }
        cushion.setMaterial(targetMat);
        backrest.setMaterial(targetMat);
    }

    public Point3D getEyePosition() {
        // Human eye level when seated in this chair
        return new Point3D(getTranslateX(), getTranslateY() - 0.55, getTranslateZ() + 0.10);
    }

    private static PhongMaterial createMaterial(Color diffuse, double specularPower) {
        PhongMaterial mat = new PhongMaterial(diffuse);
        mat.setSpecularColor(Color.rgb(255, 255, 255, specularPower));
        return mat;
    }
}

