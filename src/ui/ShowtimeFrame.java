package ui;

import model.Movie;
import model.Show;
import service.MovieService;
import util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.function.Consumer;

/**
 * Screen 3.1 & 3.2: Cinema & Showtime Selection.
 * Supports date picker, cinema location display, screen format details,
 * and slot selection before transitioning to seat picking.
 */
public class ShowtimeFrame extends JPanel {

    private final Movie movie;
    private final MovieService movieService;
    private final Runnable onBack;
    private final Consumer<Show> onProceedToSeats;

    private String selectedDate = "2026-11-04";
    private Show selectedShow;
    private final JPanel datesPanel;
    private final JPanel slotsPanel;
    private final JLabel selectedShowLabel;
    private final JButton proceedButton;

    public ShowtimeFrame(Movie movie, Runnable onBack, Consumer<Show> onProceedToSeats) {
        this.movie = movie;
        this.movieService = new MovieService();
        this.onBack = onBack;
        this.onProceedToSeats = onProceedToSeats;

        setLayout(new BorderLayout(0, 20));
        setBackground(UITheme.COLOR_BG_MAIN);
        setBorder(new EmptyBorder(24, 30, 24, 30));

        // 1. Top Navigation & Movie Header
        JPanel topHeader = new JPanel(new BorderLayout(0, 12));
        topHeader.setOpaque(false);

        JPanel navRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        navRow.setOpaque(false);
        JButton backBtn = UITheme.createSecondaryButton("← Back to Movie Details");
        backBtn.addActionListener(e -> {
            if (onBack != null) onBack.run();
        });
        navRow.add(backBtn);

        JPanel movieTitleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 6));
        movieTitleRow.setOpaque(false);
        JLabel titleLabel = new JLabel("Select Showtime: " + movie.getTitle());
        titleLabel.setFont(UITheme.FONT_HEADER_LARGE);
        titleLabel.setForeground(UITheme.COLOR_TEXT_PRIMARY);
        movieTitleRow.add(titleLabel);

        topHeader.add(navRow, BorderLayout.NORTH);
        topHeader.add(movieTitleRow, BorderLayout.SOUTH);

        // 2. Center Configuration Form
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);

        // Cinema Card
        JPanel cinemaCard = UITheme.createCardPanel();
        cinemaCard.setLayout(new BorderLayout(14, 0));
        cinemaCard.setBorder(new EmptyBorder(16, 20, 16, 20));
        cinemaCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JLabel cinemaIcon = new JLabel("");
        cinemaIcon.setFont(new Font("SansSerif", Font.PLAIN, 32));

        JPanel cinemaInfo = new JPanel(new GridLayout(2, 1, 0, 4));
        cinemaInfo.setOpaque(false);
        JLabel cinemaNameLabel = new JLabel("CineSeat Grand IMAX");
        cinemaNameLabel.setFont(UITheme.FONT_HEADER_SMALL);
        cinemaNameLabel.setForeground(UITheme.COLOR_ACCENT);

        JLabel cinemaLocLabel = new JLabel("Downtown Plaza, Central Avenue, Metro City • Screen 1 (IMAX Laser)");
        cinemaLocLabel.setFont(UITheme.FONT_BODY);
        cinemaLocLabel.setForeground(UITheme.COLOR_TEXT_SECONDARY);

        cinemaInfo.add(cinemaNameLabel);
        cinemaInfo.add(cinemaLocLabel);

        cinemaCard.add(cinemaIcon, BorderLayout.WEST);
        cinemaCard.add(cinemaInfo, BorderLayout.CENTER);

        // Date Selection Section
        JPanel dateSection = new JPanel(new BorderLayout(0, 8));
        dateSection.setOpaque(false);
        dateSection.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JLabel dateHeader = new JLabel("1. Select Date");
        dateHeader.setFont(UITheme.FONT_HEADER_SMALL);
        dateHeader.setForeground(UITheme.COLOR_TEXT_PRIMARY);

        datesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        datesPanel.setOpaque(false);

        dateSection.add(dateHeader, BorderLayout.NORTH);
        dateSection.add(datesPanel, BorderLayout.CENTER);

        // Showtime Slot Section
        JPanel slotSection = UITheme.createCardPanel();
        slotSection.setLayout(new BorderLayout(0, 12));
        slotSection.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel slotHeader = new JLabel("2. Available Showtime Slots (Screen 1 - 144 Seats)");
        slotHeader.setFont(UITheme.FONT_HEADER_SMALL);
        slotHeader.setForeground(UITheme.COLOR_TEXT_PRIMARY);

        slotsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        slotsPanel.setOpaque(false);

        slotSection.add(slotHeader, BorderLayout.NORTH);
        slotSection.add(slotsPanel, BorderLayout.CENTER);

        centerPanel.add(cinemaCard);
        centerPanel.add(Box.createVerticalStrut(18));
        centerPanel.add(dateSection);
        centerPanel.add(Box.createVerticalStrut(18));
        centerPanel.add(slotSection);

        // 3. Bottom Summary & Proceed Action
        JPanel bottomBar = UITheme.createCardPanel();
        bottomBar.setLayout(new BorderLayout(14, 0));
        bottomBar.setBorder(new EmptyBorder(14, 20, 14, 20));

        selectedShowLabel = new JLabel("Please choose an available showtime slot above.");
        selectedShowLabel.setFont(UITheme.FONT_BODY_BOLD);
        selectedShowLabel.setForeground(UITheme.COLOR_TEXT_SECONDARY);

        proceedButton = UITheme.createAccentButton("Proceed to Seat Selection →");
        proceedButton.setEnabled(false);
        proceedButton.addActionListener(e -> {
            if (selectedShow != null && onProceedToSeats != null) {
                onProceedToSeats.accept(selectedShow);
            }
        });

        bottomBar.add(selectedShowLabel, BorderLayout.CENTER);
        bottomBar.add(proceedButton, BorderLayout.EAST);

        add(topHeader, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomBar, BorderLayout.SOUTH);

        // Load dynamic dates and shows from SQLite
        loadDatesAndShows();
    }

    private void loadDatesAndShows() {
        SwingWorker<List<String>, Void> dateWorker = new SwingWorker<>() {
            @Override
            protected List<String> doInBackground() throws Exception {
                return movieService.getAvailableDatesForMovie(movie.getMovieId());
            }

            @Override
            protected void done() {
                try {
                    List<String> dates = get();
                    datesPanel.removeAll();
                    if (dates.isEmpty()) {
                        datesPanel.add(createDateButton("2026-11-04", true));
                    } else {
                        for (int i = 0; i < dates.size(); i++) {
                            String d = dates.get(i);
                            datesPanel.add(createDateButton(d, i == 0));
                        }
                        selectedDate = dates.get(0);
                    }
                    datesPanel.revalidate();
                    datesPanel.repaint();
                    loadShowsForDate(selectedDate);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        dateWorker.execute();
    }

    private JButton createDateButton(String dateStr, boolean isSelected) {
        JButton btn = UITheme.createSecondaryButton(" " + dateStr);
        if (isSelected) {
            btn.setBackground(UITheme.COLOR_ACCENT);
            btn.setForeground(new Color(0x10, 0x11, 0x16));
        }
        btn.addActionListener(e -> {
            selectedDate = dateStr;
            for (Component c : datesPanel.getComponents()) {
                if (c instanceof JButton b) {
                    b.setBackground(UITheme.COLOR_CARD);
                    b.setForeground(UITheme.COLOR_TEXT_PRIMARY);
                }
            }
            btn.setBackground(UITheme.COLOR_ACCENT);
            btn.setForeground(new Color(0x10, 0x11, 0x16));
            loadShowsForDate(dateStr);
        });
        return btn;
    }

    private void loadShowsForDate(String dateStr) {
        slotsPanel.removeAll();
        selectedShow = null;
        proceedButton.setEnabled(false);
        selectedShowLabel.setText("Please select a showtime slot for " + dateStr);

        SwingWorker<List<Show>, Void> showWorker = new SwingWorker<>() {
            @Override
            protected List<Show> doInBackground() throws Exception {
                return movieService.getShowsForMovie(movie.getMovieId(), dateStr);
            }

            @Override
            protected void done() {
                try {
                    List<Show> shows = get();
                    if (!dateStr.equals(selectedDate)) return;
                    slotsPanel.removeAll();
                    if (shows.isEmpty()) {
                        JLabel noShow = new JLabel("No scheduled shows on this date.");
                        noShow.setFont(UITheme.FONT_BODY);
                        noShow.setForeground(UITheme.COLOR_TEXT_MUTED);
                        slotsPanel.add(noShow);
                    } else {
                        for (Show s : shows) {
                            JButton slotBtn = UITheme.createSecondaryButton(" " + s.getStartTime() + " (" + s.getScreenName() + ")");
                            slotBtn.addActionListener(e -> {
                                selectedShow = s;
                                for (Component c : slotsPanel.getComponents()) {
                                    if (c instanceof JButton b) {
                                        b.setBackground(UITheme.COLOR_CARD);
                                        b.setForeground(UITheme.COLOR_TEXT_PRIMARY);
                                    }
                                }
                                slotBtn.setBackground(UITheme.COLOR_ACCENT);
                                slotBtn.setForeground(new Color(0x10, 0x11, 0x16));

                                selectedShowLabel.setText("Selected: " + movie.getTitle() + " on " + s.getShowDate() +
                                                          " at " + s.getStartTime() + " in " + s.getScreenName());
                                proceedButton.setEnabled(true);
                            });
                            slotsPanel.add(slotBtn);
                        }
                    }
                    slotsPanel.revalidate();
                    slotsPanel.repaint();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        showWorker.execute();
    }
}

