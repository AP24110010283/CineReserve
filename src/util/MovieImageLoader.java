package util;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * High-performance, thread-safe utility for loading, caching, scaling,
 * and generating cinematic movie posters and backdrops for both Swing and JavaFX.
 */
public class MovieImageLoader {

    private static final Map<String, BufferedImage> RAW_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, ImageIcon> SCALED_ICON_CACHE = new ConcurrentHashMap<>();

    private MovieImageLoader() {}

    /**
     * Resolves a file path across relative, absolute, and asset directories.
     */
    public static File resolveImageFile(String path) {
        if (path == null || path.trim().isEmpty()) {
            return null;
        }
        File direct = new File(path);
        if (direct.exists()) {
            return direct;
        }
        // Try relative to workspace
        File inAssets = new File("assets", path);
        if (inAssets.exists()) {
            return inAssets;
        }
        File inResources = new File("resources", path);
        if (inResources.exists()) {
            return inResources;
        }
        return direct;
    }

    /**
     * Loads raw BufferedImage from disk or cache.
     */
    public static BufferedImage loadRawImage(String path) {
        if (path == null || path.trim().isEmpty()) {
            return null;
        }
        return RAW_CACHE.computeIfAbsent(path, p -> {
            File file = resolveImageFile(p);
            if (file != null && file.exists()) {
                try {
                    return ImageIO.read(file);
                } catch (Exception e) {
                    System.err.println("Failed to read image at " + file.getAbsolutePath() + ": " + e.getMessage());
                }
            }
            return null;
        });
    }

    /**
     * Returns a scaled Swing ImageIcon preserving aspect ratio or fitting requested dimensions.
     */
    public static ImageIcon getPosterIcon(String path, String fallbackTitle, int width, int height) {
        String cacheKey = (path != null ? path : "fallback:" + fallbackTitle) + "@" + width + "x" + height;
        return SCALED_ICON_CACHE.computeIfAbsent(cacheKey, k -> {
            BufferedImage raw = loadRawImage(path);
            if (raw == null) {
                raw = createFallbackPoster(fallbackTitle != null ? fallbackTitle : "CineSeat", width, height);
            }
            BufferedImage scaled = scaleImageToFit(raw, width, height, true);
            return new ImageIcon(scaled);
        });
    }

    /**
     * Returns a scaled backdrop image for cinematic headers.
     */
    public static BufferedImage getBackdropImage(String path, String fallbackTitle, int width, int height) {
        BufferedImage raw = loadRawImage(path);
        if (raw == null) {
            return createFallbackBackdrop(fallbackTitle != null ? fallbackTitle : "CineSeat IMAX", width, height);
        }
        return scaleImageToFit(raw, width, height, false);
    }

    /**
     * Returns a JavaFX Image object for 3D textures or JavaFX UI.
     */
    public static javafx.scene.image.Image getJavaFXImage(String path) {
        if (path == null || path.trim().isEmpty()) {
            return null;
        }
        File file = resolveImageFile(path);
        if (file != null && file.exists()) {
            try {
                return new javafx.scene.image.Image(file.toURI().toString());
            } catch (Exception e) {
                System.err.println("Could not load JavaFX image: " + e.getMessage());
            }
        }
        return null;
    }

    /**
     * Scales an image to target dimensions with high-quality bicubic interpolation.
     */
    public static BufferedImage scaleImageToFit(BufferedImage src, int targetW, int targetH, boolean preserveAspect) {
        if (src == null) return null;
        if (targetW <= 0) targetW = 100;
        if (targetH <= 0) targetH = 150;

        int finalW = targetW;
        int finalH = targetH;

        if (preserveAspect) {
            double srcAspect = (double) src.getWidth() / src.getHeight();
            double targetAspect = (double) targetW / targetH;
            if (srcAspect > targetAspect) {
                finalH = (int) (targetW / srcAspect);
            } else {
                finalW = (int) (targetH * srcAspect);
            }
        }

        BufferedImage output = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = output.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int offsetX = (targetW - finalW) / 2;
        int offsetY = (targetH - finalH) / 2;

        g2.drawImage(src, offsetX, offsetY, finalW, finalH, null);
        g2.dispose();
        return output;
    }

    /**
     * Procedurally generates a stylish dark cinematic fallback poster.
     */
    public static BufferedImage createFallbackPoster(String title, int width, int height) {
        if (width <= 0) width = 200;
        if (height <= 0) height = 300;

        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

        // Dark gradient background
        GradientPaint gp = new GradientPaint(
                0, 0, new Color(0x19, 0x1B, 0x24),
                width, height, new Color(0x10, 0x11, 0x16)
        );
        g.setPaint(gp);
        g.fillRect(0, 0, width, height);

        // Cinema frame accent
        g.setColor(new Color(0xE5, 0xB9, 0x4B, 80));
        g.drawRect(8, 8, width - 16, height - 16);

        // Film icon / reel symbol
        g.setColor(new Color(0xE5, 0xB9, 0x4B, 180));
        int cx = width / 2;
        int cy = height / 3;
        int radius = Math.min(width, height) / 6;
        g.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);
        g.fillOval(cx - 4, cy - 4, 8, 8);

        // Title text wrapped
        g.setColor(Color.WHITE);
        g.setFont(new Font("Segoe UI", Font.BOLD, Math.max(12, width / 14)));
        FontMetrics fm = g.getFontMetrics();

        String[] words = (title != null ? title : "CINESEAT").split(" ");
        int textY = height / 2 + 20;
        StringBuilder currentLine = new StringBuilder();
        for (String word : words) {
            if (fm.stringWidth(currentLine + " " + word) > width - 30) {
                int lineX = (width - fm.stringWidth(currentLine.toString())) / 2;
                g.drawString(currentLine.toString(), lineX, textY);
                textY += fm.getHeight();
                currentLine = new StringBuilder(word);
            } else {
                if (currentLine.length() > 0) currentLine.append(" ");
                currentLine.append(word);
            }
        }
        if (currentLine.length() > 0) {
            int lineX = (width - fm.stringWidth(currentLine.toString())) / 2;
            g.drawString(currentLine.toString(), lineX, textY);
        }

        // Subtitle badge
        g.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g.setColor(new Color(0xA5, 0xA7, 0xB0));
        String sub = "CINEMA EXPERIENCE";
        FontMetrics subFm = g.getFontMetrics();
        g.drawString(sub, (width - subFm.stringWidth(sub)) / 2, height - 25);

        g.dispose();
        return img;
    }

    /**
     * Procedurally generates a stylish dark cinematic fallback backdrop.
     */
    public static BufferedImage createFallbackBackdrop(String title, int width, int height) {
        if (width <= 0) width = 800;
        if (height <= 0) height = 400;

        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        GradientPaint gp = new GradientPaint(
                0, 0, new Color(0x19, 0x1B, 0x28),
                width, height, new Color(0x0C, 0x0D, 0x12)
        );
        g.setPaint(gp);
        g.fillRect(0, 0, width, height);

        // Screen glow effect
        g.setColor(new Color(0x36, 0x8B, 0xFF, 40));
        g.fillOval(width / 4, -height / 4, width / 2, height);

        g.setColor(new Color(0xE5, 0xB9, 0x4B, 120));
        g.setFont(new Font("Segoe UI", Font.BOLD, Math.max(18, height / 12)));
        FontMetrics fm = g.getFontMetrics();
        String display = title != null ? title : "CINESEAT GRAND IMAX";
        g.drawString(display, 40, height - 40);

        g.dispose();
        return img;
    }
}

