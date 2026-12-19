package ui.components;
import model.Movie;
import util.MovieImageLoader;
import util.UITheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

/** Java2D artwork with native, keyboard-accessible Swing controls. */
public class FeaturedMoviePanel extends JPanel {
    private final BufferedImage artwork;
    public FeaturedMoviePanel(Movie movie, Consumer<Movie> select) {
        artwork = MovieImageLoader.loadRawImage(movie.getBackdropPath());
        setLayout(new BorderLayout()); setOpaque(false); setBorder(new EmptyBorder(28,34,28,34));
        setPreferredSize(new Dimension(800,310)); setMaximumSize(new Dimension(Integer.MAX_VALUE,310));
        JPanel copy=new JPanel(); copy.setOpaque(false); copy.setLayout(new BoxLayout(copy,BoxLayout.Y_AXIS));
        copy.add(label("THE BIG SCREEN IS CALLING",11,UITheme.COLOR_ACCENT));
        copy.add(Box.createVerticalStrut(12)); copy.add(label(movie.getTitle(),36,UITheme.COLOR_TEXT_PRIMARY));
        copy.add(Box.createVerticalStrut(8));
        copy.add(label(movie.getGenre()+"   /   "+movie.getLanguage()+"   /   "+movie.getDuration()+" min",13,UITheme.COLOR_TEXT_SECONDARY));
        String summary = movie.getDescription();
        if (summary.length() > 140) summary = summary.substring(0, summary.lastIndexOf(' ', 140)) + "…";
        JTextArea description=new JTextArea(summary);
        description.setLineWrap(true); description.setWrapStyleWord(true); description.setEditable(false);
        description.setFocusable(false); description.setOpaque(false); description.setFont(UITheme.FONT_BODY);
        description.setForeground(UITheme.COLOR_TEXT_SECONDARY); description.setMaximumSize(new Dimension(490,54));
        description.setAlignmentX(LEFT_ALIGNMENT); copy.add(Box.createVerticalStrut(14)); copy.add(description);
        JButton book=UITheme.createAccentButton("Explore showtimes  →"); book.setAlignmentX(LEFT_ALIGNMENT);
        book.addActionListener(e->select.accept(movie)); copy.add(Box.createVerticalStrut(18)); copy.add(book);
        add(copy,BorderLayout.CENTER);
    }
    private static JLabel label(String text,int size,Color color) {
        JLabel l=new JLabel(text); l.setFont(new Font("Segoe UI",size>=30||size==11?Font.BOLD:Font.PLAIN,size));
        l.setForeground(color); l.setAlignmentX(LEFT_ALIGNMENT); return l;
    }
    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics); Graphics2D g=(Graphics2D)graphics.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        int w=getWidth(),h=getHeight(); g.setClip(new java.awt.geom.RoundRectangle2D.Float(0,0,w,h,24,24));
        g.setColor(UITheme.COLOR_CARD); g.fillRect(0,0,w,h);
        if(artwork!=null) {
            double scale=Math.max((double)w/artwork.getWidth(),(double)h/artwork.getHeight());
            int iw=(int)(artwork.getWidth()*scale),ih=(int)(artwork.getHeight()*scale);
            g.drawImage(artwork,(w-iw)/2,(h-ih)/2,iw,ih,null);
        }
        g.setPaint(new GradientPaint(0,0,new Color(13,16,23,250),w,0,new Color(13,16,23,40)));
        g.fillRect(0,0,w,h); g.dispose();
    }
}
