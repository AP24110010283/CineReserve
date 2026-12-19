package ui;

import model.Movie;
import model.Show;
import service.MovieService;
import util.MovieImageLoader;
import util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.function.Consumer;

/**
 * Screen 2.2: Premium Movie Details view featuring cinematic backdrop banner,
 * high-res poster, rating badges, cast list, synopsis, and live showtimes.
 */
public class MovieDetailsFrame extends JPanel {

    private final Movie movie;
    private final MovieService movieService;
    private final Runnable onBackToCatalogue;
    private final Consumer<Show> onSelectShow;
    private BufferedImage backdropImg;
    private BufferedImage posterImg;

    public MovieDetailsFrame(Movie movie, Runnable onBackToCatalogue, Consumer<Show> onSelectShow) {
        this.movie = movie;
        this.movieService = new MovieService();
        this.onBackToCatalogue = onBackToCatalogue;
        this.onSelectShow = onSelectShow;

        setLayout(new BorderLayout());
        setBackground(UITheme.COLOR_BG_MAIN);

        // Preload artwork
        posterImg = MovieImageLoader.loadRawImage(movie.getPosterPath());
        if (posterImg == null) {
            posterImg = MovieImageLoader.createFallbackPoster(movie.getTitle(), 280, 410);
        }
        backdropImg = MovieImageLoader.loadRawImage(movie.getBackdropPath());

        // Top Navigation Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(16, 28, 12, 28));

        JButton backBtn = UITheme.createSecondaryButton("← Back to Movies");
        backBtn.addActionListener(e -> {
            if (onBackToCatalogue != null) onBackToCatalogue.run();
        });
        topBar.add(backBtn, BorderLayout.WEST);

        JLabel breadcrumb = new JLabel("CineSeat Grand IMAX  /  " + movie.getTitle());
        breadcrumb.setFont(UITheme.FONT_BODY);
        breadcrumb.setForeground(UITheme.COLOR_TEXT_SECONDARY);
        topBar.add(breadcrumb, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // Scrollable Main Hero & Info container
        JPanel scrollContent = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

                int w = getWidth();
                int backdropH = Math.min(380, getHeight());
                g2.clipRect(0, 0, w, backdropH);

                if (backdropImg != null) {
                    double scale = Math.max((double)w/backdropImg.getWidth(), (double)backdropH/backdropImg.getHeight());
                    int iw=(int)(backdropImg.getWidth()*scale), ih=(int)(backdropImg.getHeight()*scale);
                    g2.drawImage(backdropImg, (w-iw)/2, (backdropH-ih)/2, iw, ih, null);
                } else {
                    BufferedImage fb = MovieImageLoader.createFallbackBackdrop(movie.getTitle(), w, backdropH);
                    g2.drawImage(fb, 0, 0, w, backdropH, null);
                }

                // Smooth cinematic dark fade gradient over backdrop
                GradientPaint darkFade = new GradientPaint(
                        0, 0, new Color(16, 17, 22, 110),
                        0, backdropH, new Color(16, 17, 22, 255)
                );
                g2.setPaint(darkFade);
                g2.fillRect(0, 0, w, backdropH + 1);

                g2.dispose();
            }
        };
        scrollContent.setLayout(new BorderLayout(24, 20));
        scrollContent.setBorder(new EmptyBorder(20, 36, 36, 36));
        scrollContent.setOpaque(true);
        scrollContent.setBackground(UITheme.COLOR_BG_MAIN);

        // Content split: Left Poster, Right Details & Showtimes
        JPanel splitPanel = new JPanel(new GridBagLayout());
        splitPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.insets = new Insets(0, 0, 0, 24);

        // 1. Left Poster Panel
        JPanel posterPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

                int w = getWidth();
                int h = getHeight();

                g2.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, w, h, 16, 16));
                if (posterImg != null) {
                    g2.drawImage(posterImg, 0, 0, w, h, null);
                }

                // Inner glow & border
                g2.setClip(null);
                g2.setColor(new Color(255, 255, 255, 30));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);

                g2.dispose();
            }
        };
        posterPanel.setPreferredSize(new Dimension(240, 360));
        posterPanel.setMinimumSize(new Dimension(240, 350));
        posterPanel.setOpaque(false);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.32;
        gbc.weighty = 0.0;
        splitPanel.add(posterPanel, gbc);

        // 2. Right Details Panel
        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
        detailsPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(movie.getTitle());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(UITheme.COLOR_TEXT_PRIMARY);

        // Metadata Pills Row
        JPanel pillsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pillsRow.setOpaque(false);

        String rateStr = String.format("★ %.1f / 10", movie.getRating() > 0 ? movie.getRating() : 8.5);
        pillsRow.add(createPill(rateStr, UITheme.COLOR_ACCENT));
        pillsRow.add(createPill(String.valueOf(movie.getReleaseYear() > 0 ? movie.getReleaseYear() : 2024), UITheme.COLOR_TEXT_PRIMARY));
        pillsRow.add(createPill(movie.getGenre(), UITheme.COLOR_ACCENT));
        pillsRow.add(createPill(movie.getLanguage(), UITheme.COLOR_TEXT_PRIMARY));
        pillsRow.add(createPill("" + movie.getDuration() + " min", UITheme.COLOR_TEXT_SECONDARY));
        pillsRow.add(createPill("Seat-view preview", UITheme.COLOR_SEAT_SELECTED));

        // Cast & Crew pill / banner
        String castStr = movie.getCastMembers() != null && !movie.getCastMembers().isEmpty()
                ? movie.getCastMembers()
                : "Acclaimed Ensemble Cast";
        JLabel castLabel = new JLabel("Starring: " + castStr);
        castLabel.setFont(UITheme.FONT_BODY_BOLD);
        castLabel.setForeground(UITheme.COLOR_TEXT_PRIMARY);

        // Synopsis Card
        JPanel synopsisCard = UITheme.createCardPanel();
        synopsisCard.setLayout(new BorderLayout());
        synopsisCard.setBorder(new EmptyBorder(16, 18, 16, 18));
        synopsisCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        JLabel synHeader = new JLabel("Synopsis");
        synHeader.setFont(UITheme.FONT_HEADER_SMALL);
        synHeader.setForeground(UITheme.COLOR_TEXT_PRIMARY);

        JTextArea descArea = new JTextArea(movie.getDescription());
        descArea.setFont(UITheme.FONT_BODY);
        descArea.setForeground(UITheme.COLOR_TEXT_SECONDARY);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setEditable(false);
        descArea.setOpaque(false);
        descArea.setBorder(new EmptyBorder(8, 0, 0, 0));

        synopsisCard.add(synHeader, BorderLayout.NORTH);
        synopsisCard.add(descArea, BorderLayout.CENTER);

        // Available Shows Quick Section
        JPanel showSection = UITheme.createCardPanel();
        showSection.setLayout(new BorderLayout(0, 10));
        showSection.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel showHeader = new JLabel("Plan your visit");
        showHeader.setFont(UITheme.FONT_HEADER_SMALL);
        showHeader.setForeground(UITheme.COLOR_ACCENT);

        JPanel showButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        showButtonsPanel.setOpaque(false);

        loadShowsForMovie(showButtonsPanel);

        showSection.add(showHeader, BorderLayout.NORTH);
        showSection.add(showButtonsPanel, BorderLayout.CENTER);

        detailsPanel.add(titleLabel);
        detailsPanel.add(Box.createVerticalStrut(8));
        detailsPanel.add(pillsRow);
        detailsPanel.add(Box.createVerticalStrut(10));
        detailsPanel.add(castLabel);
        detailsPanel.add(Box.createVerticalStrut(14));
        detailsPanel.add(synopsisCard);
        detailsPanel.add(Box.createVerticalStrut(14));
        detailsPanel.add(showSection);

        for (Component component : detailsPanel.getComponents()) {
            if (component instanceof JComponent jc) jc.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.68;
        gbc.weighty = 0.0;
        splitPanel.add(detailsPanel, gbc);

        scrollContent.add(splitPanel, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(scrollContent);
        UITheme.styleScrollPane(scrollPane);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadShowsForMovie(JPanel targetPanel) {
        SwingWorker<List<Show>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Show> doInBackground() throws Exception {
                List<String> dates = movieService.getAvailableDatesForMovie(movie.getMovieId());
                List<Show> shows = dates.isEmpty() ? List.of() : movieService.getShowsForMovie(movie.getMovieId(), dates.get(0));
                return shows;
            }

            @Override
            protected void done() {
                try {
                    List<Show> shows = get();
                    targetPanel.removeAll();
                    if (shows.isEmpty()) {
                        JLabel empty = new JLabel("Showtimes will be announced soon.");
                        empty.setForeground(UITheme.COLOR_TEXT_SECONDARY);
                        targetPanel.add(empty);
                    } else {
                        JButton choose = UITheme.createAccentButton("Choose a showtime  →");
                        choose.addActionListener(e -> onSelectShow.accept(shows.get(0)));
                        targetPanel.add(choose);
                    }
                    targetPanel.revalidate();
                    targetPanel.repaint();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private JLabel createPill(String text, Color fgColor) {
        JLabel pill = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.COLOR_BG_SECONDARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(UITheme.COLOR_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pill.setFont(UITheme.FONT_SMALL_BOLD);
        pill.setForeground(fgColor);
        pill.setBorder(new EmptyBorder(5, 12, 5, 12));
        pill.setOpaque(false);
        return pill;
    }
}
