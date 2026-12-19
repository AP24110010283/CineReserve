package test;

import javafx.embed.swing.JFXPanel;
import javafx.scene.Group;
import javafx.scene.PerspectiveCamera;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;

public class JavaFX3DTest {
    public static void main(String[] args) {
        System.out.println("Testing JavaFX 3D Initialization...");
        try {
            // Initialize JavaFX toolkit via JFXPanel
            JFXPanel panel = new JFXPanel();
            System.out.println("JFXPanel initialized.");

            // 3D Nodes
            Box box = new Box(10, 10, 10);
            PerspectiveCamera camera = new PerspectiveCamera(true);
            PhongMaterial mat = new PhongMaterial(Color.GREEN);
            box.setMaterial(mat);

            Group root3D = new Group(box);
            SubScene subScene = new SubScene(root3D, 800, 600, true, SceneAntialiasing.BALANCED);
            subScene.setCamera(camera);

            System.out.println("JavaFX 3D SubScene, PerspectiveCamera, and PhongMaterial initialized successfully!");
        } catch (Throwable t) {
            t.printStackTrace();
            System.exit(1);
        }
    }
}

