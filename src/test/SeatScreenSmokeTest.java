package test;
import database.*;
import ui.SeatSelectionFrame;
import javax.swing.*;
import java.nio.file.Files;
import java.util.concurrent.*;

public class SeatScreenSmokeTest {
    public static void main(String[] args) throws Exception {
        var db=Files.createTempFile("cinereserve-seat-ui-", ".db");
        System.setProperty("cineseat.db.path",db.toString());
        DBConnection.initializeDatabase();
        var user=new UserDAO().authenticate("john_doe","password123");
        var show=new ShowDAO().getShowById(1);
        CountDownLatch done=new CountDownLatch(1);
        SwingUtilities.invokeLater(()->{
            JFrame frame=new JFrame("Seat screen integration test");
            frame.setSize(1100,720); frame.setVisible(true);
            SwingUtilities.invokeLater(()->{
                frame.setContentPane(new SeatSelectionFrame(show,user,()->{},b->{}));
                frame.validate();
                javafx.application.Platform.runLater(() -> {
                    try {
                        var f = SeatSelectionFrame.class.getDeclaredField("auditorium3DView");
                        f.setAccessible(true);
                        var view = (ui.components.Auditorium3DView) f.get(frame.getContentPane());
                        new javafx.animation.Timeline(new javafx.animation.KeyFrame(javafx.util.Duration.seconds(2), e -> {
                            try {
                                if (view.getScene() == null) throw new AssertionError("JavaFX scene did not initialize");
                                var image = view.getScene().snapshot(null);
                                var folder=java.nio.file.Path.of(System.getProperty("cineseat.test.output", "test-results"));
                                Files.createDirectories(folder);
                                javax.imageio.ImageIO.write(javafx.embed.swing.SwingFXUtils.fromFXImage(image,null), "png", folder.resolve("auditorium-overview.png").toFile());
                                System.out.println("PASS: JavaFX scene rendered after Swing integration");
                                done.countDown();
                            } catch (Throwable ex) { ex.printStackTrace(); System.exit(1); }
                        })).play();
                    } catch (Throwable ex) { ex.printStackTrace(); System.exit(1); }
                });
            });
        });
        if(!done.await(15,TimeUnit.SECONDS)) {
            Thread.getAllStackTraces().forEach((t,stack)->{
                if(t.getName().contains("AWT")||t.getName().contains("JavaFX")) {
                    System.err.println(t.getName()+" "+t.getState());
                    for(var line:stack)System.err.println("  "+line);
                }
            });
            System.exit(1);
        }
        System.out.println("PASS: seat screen constructed after an existing Swing window is visible");
        SwingUtilities.invokeAndWait(() -> { for(var window:java.awt.Window.getWindows()) window.dispose(); });
        javafx.application.Platform.exit();
        Files.deleteIfExists(db);
        System.exit(0);
    }
}
