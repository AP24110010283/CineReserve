package ui.components;

import model.Movie;
import util.MovieImageLoader;
import util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

/**
 * Modern cinematic movie poster card with real poster rendering,
 * rating badge, release year, metadata tags, and booking trigger.
 */
public class MovieCard extends JPanel {

    private final Movie movie;
    private final Consumer<Movie> onSelectMovie;
    private boolean isHovered = false;
    private BufferedImage posterImage;

    public MovieCard(Movie movie, Consumer<Movie> onSelectMovie) {
        this.movie = movie;
        this.onSelectMovie = onSelectMovie;

        setLayout(new BorderLayout(0, 8));
        setPreferredSize(new Dimension(230, 390));
        setMaximumSize(new Dimension(250, 410));
        setOpaque(false);
        setBorder(new EmptyBorder(10, 10, 12, 10));
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        loadPosterImage();

        // 1. Poster Artwork Panel
        JPanel posterPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

                int w = getWidth();
                int h = getHeight();

                if (posterImage != null) {
                    g2.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, w, h, 12, 12));
                    double scale = Math.max((double)w/posterImage.getWidth(), (double)h/posterImage.getHeight());
                    int iw=(int)(posterImage.getWidth()*scale), ih=(int)(posterImage.getHeight()*scale);
                    g2.drawImage(posterImage,(w-iw)/2,(h-ih)/2,iw,ih,null);
                } else {
                    drawPlaceholderPoster(g2, w, h);
                }

                // Overlay rating badge in top-right
                g2.setClip(null);
                g2.setColor(new Color(0, 0, 0, 180));
                g2.fillRoundRect(w - 65, 8, 57, 24, 8, 8);
                g2.setColor(UITheme.COLOR_ACCENT);
                g2.drawRoundRect(w - 65, 8, 57, 24, 8, 8);
                g2.setFont(UITheme.FONT_SMALL_BOLD);
                String rateText = String.format("★ %.1f", movie.getRating() > 0 ? movie.getRating() : 8.5);
                g2.drawString(rateText, w - 60, 24);

                // Subtle inner border
                g2.setColor(new Color(255, 255, 255, isHovered ? 50 : 20));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);

                g2.dispose();
            }
        };
        posterPanel.setPreferredSize(new Dimension(210, 240));
        posterPanel.setOpaque(false);

        // 2. Info & Action Panel
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(movie.getTitle());
        titleLabel.setFont(UITheme.FONT_HEADER_SMALL);
        titleLabel.setToolTipText(movie.getTitle());
        titleLabel.setForeground(UITheme.COLOR_TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String yearStr = movie.getReleaseYear() > 0 ? String.valueOf(movie.getReleaseYear()) : "2024";
        JLabel metaLabel = new JLabel(yearStr + " • " + movie.getGenre() + " • " + movie.getLanguage());
        metaLabel.setFont(UITheme.FONT_SMALL);
        metaLabel.setForeground(UITheme.COLOR_TEXT_SECONDARY);
        metaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel durationLabel = new JLabel("" + movie.getDuration() + " min");
        durationLabel.setFont(UITheme.FONT_SMALL);
        durationLabel.setForeground(UITheme.COLOR_ACCENT);
        durationLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton actionBtn;
        if (movie.isNowShowing()) {
            actionBtn = UITheme.createAccentButton("Book Tickets");
        } else {
            actionBtn = UITheme.createSecondaryButton("Coming Soon");
            actionBtn.setText("View details");
        }
        actionBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        actionBtn.addActionListener(e -> {
            if (onSelectMovie != null) {
                onSelectMovie.accept(movie);
            }
        });

        infoPanel.add(titleLabel);
        infoPanel.add(Box.createVerticalStrut(4));
        infoPanel.add(metaLabel);
        infoPanel.add(Box.createVerticalStrut(2));
        infoPanel.add(durationLabel);
        infoPanel.add(Box.createVerticalStrut(8));
        infoPanel.add(actionBtn);

        add(posterPanel, BorderLayout.CENTER);
        add(infoPanel, BorderLayout.SOUTH);

        // Hover & click listeners
        MouseAdapter mouseListener = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (onSelectMovie != null) {
                    onSelectMovie.accept(movie);
                }
            }
        };

        addMouseListener(mouseListener);
        posterPanel.addMouseListener(mouseListener);
    }

    private void loadPosterImage() {
        posterImage = MovieImageLoader.loadRawImage(movie.getPosterPath());
        if (posterImage == null) {
            posterImage = MovieImageLoader.createFallbackPoster(movie.getTitle(), 210, 240);
        }
    }

    private void drawPlaceholderPoster(Graphics2D g2, int w, int h) {
        BufferedImage fallback = MovieImageLoader.createFallbackPoster(movie.getTitle(), w, h);
        g2.drawImage(fallback, 0, 0, w, h, null);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Card background
        g2.setColor(isHovered ? UITheme.COLOR_CARD_HOVER : UITheme.COLOR_CARD);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);

        // Border highlight
        g2.setColor(isHovered ? UITheme.COLOR_ACCENT : UITheme.COLOR_BORDER);
        g2.setStroke(new BasicStroke(isHovered ? 1.5f : 1.0f));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);

        g2.dispose();
        super.paintComponent(g);
    }
}
