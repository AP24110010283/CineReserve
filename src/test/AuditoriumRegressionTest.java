package test;

import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.layout.Region;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import ui.components.Auditorium3DView;
import javax.swing.SwingUtilities;
import java.lang.reflect.Field;
import java.util.concurrent.*;

/** Checks real scene geometry and overlay sizing on the JavaFX thread. */
public class AuditoriumRegressionTest {
    static Object field(Object owner, String name) throws Exception {
        Field f = owner.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(owner);
    }
    public static void main(String[] args) throws Exception {
        Auditorium3DView[] holder = new Auditorium3DView[1];
        SwingUtilities.invokeAndWait(() -> holder[0] = new Auditorium3DView());
        FutureTask<Void> check = new FutureTask<>(() -> {
            Auditorium3DView view = holder[0];
            Box screen = (Box) field(view, "screenBox");
            Group world = (Group) field(view, "worldRoot");
            for (var node : world.getChildren()) {
                if (node instanceof Box b && b != screen && b.getWidth() >= screen.getWidth()
                        && Math.abs(b.getTranslateY() - screen.getTranslateY()) < 0.01
                        && b.getHeight() >= screen.getHeight()
                        && b.getTranslateZ() + b.getDepth()/2 > screen.getTranslateZ() + screen.getDepth()/2)
                    throw new AssertionError("Solid frame occludes the screen from the seating area");
            }
            System.out.println("PASS: screen is in front of its backing frame");
            Region pad = (Region) field(view, "controlPad");
            if (pad.getMaxWidth() > 230 || pad.getMaxHeight() > 360)
                throw new AssertionError("Camera controls can stretch across the auditorium");
            System.out.println("PASS: camera panel has compact size limits");
            if (((PhongMaterial)screen.getMaterial()).getSelfIlluminationMap() == null)
                throw new AssertionError("Screen needs an illuminated fallback without movie artwork");
            System.out.println("PASS: screen remains illuminated without an image file");
            return null;
        });
        Platform.runLater(check);
        try { check.get(20, TimeUnit.SECONDS); }
        catch (Exception e) { e.printStackTrace(); System.exit(1); }
        Platform.exit();
        System.exit(0);
    }
}
