package ui;
import model.Movie;
import service.MovieService;
import ui.components.FeaturedMoviePanel;
import ui.components.MovieCard;
import util.MovieImageLoader;
import util.UITheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.function.Consumer;

/** One asynchronous database load, immediate filters and a responsive poster grid. */
public class MovieFrame extends JPanel {
    private List<Movie> movies=List.of();
    private final Consumer<Movie> onSelectMovie;
    private final JTextField search=UITheme.createTextField(16);
    private final JComboBox<String> genre=new JComboBox<>(new String[]{"All genres"});
    private final JComboBox<String> language=new JComboBox<>(new String[]{"All languages"});
    private final JPanel grid=new JPanel(new GridLayout(0,4,18,18));
    private final JPanel hero=new JPanel(new BorderLayout());
    private final JLabel count=new JLabel("Loading movies...");
    private final JPanel tabs=new JPanel(new FlowLayout(FlowLayout.LEFT,6,0));
    private final JPanel body;
    private String status="ALL";
    private boolean ready;
    public MovieFrame(Consumer<Movie> select) {
        onSelectMovie=select; setLayout(new BorderLayout()); setBackground(UITheme.COLOR_BG_MAIN);
        body=new JPanel(){
            @Override public Dimension getPreferredSize(){
                Dimension d=super.getPreferredSize();
                if(getParent() instanceof JViewport v) d.width=v.getWidth();
                return d;
            }
        };
        body.setLayout(new BoxLayout(body,BoxLayout.Y_AXIS)); body.setBackground(UITheme.COLOR_BG_MAIN);
        body.setBorder(new EmptyBorder(24,32,32,32));
        hero.setOpaque(false); hero.setAlignmentX(LEFT_ALIGNMENT); hero.setMaximumSize(new Dimension(Integer.MAX_VALUE,310));
        body.add(hero); body.add(Box.createVerticalStrut(28));
        JPanel heading=new JPanel(new BorderLayout()); heading.setOpaque(false);
        JLabel title=new JLabel("Find your next story"); title.setFont(UITheme.FONT_HEADER_LARGE); title.setForeground(UITheme.COLOR_TEXT_PRIMARY);
        count.setForeground(UITheme.COLOR_TEXT_SECONDARY); count.setFont(UITheme.FONT_BODY);
        heading.add(title,BorderLayout.WEST); heading.add(count,BorderLayout.EAST);
        heading.setAlignmentX(LEFT_ALIGNMENT); heading.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));
        body.add(heading); body.add(Box.createVerticalStrut(14));
        JPanel filters=new JPanel(new FlowLayout(FlowLayout.LEFT,10,8)); filters.setOpaque(false);
        filters.setAlignmentX(LEFT_ALIGNMENT); filters.setMaximumSize(new Dimension(Integer.MAX_VALUE,58));
        search.setToolTipText("Search movies"); search.getAccessibleContext().setAccessibleName("Search movies");
        JLabel searchLabel=new JLabel("Search"); searchLabel.setForeground(UITheme.COLOR_TEXT_SECONDARY); filters.add(searchLabel); filters.add(search);
        for(JComboBox<String> combo:List.of(genre,language)) {
            combo.setFont(UITheme.FONT_BODY); combo.setBackground(UITheme.COLOR_CARD); combo.setForeground(UITheme.COLOR_TEXT_PRIMARY);
            filters.add(combo); combo.addActionListener(e->applyFilters());
        }
        genre.getAccessibleContext().setAccessibleName("Genre"); language.getAccessibleContext().setAccessibleName("Language");
        JButton reset=UITheme.createSecondaryButton("Reset");
        reset.addActionListener(e->{ search.setText(""); genre.setSelectedIndex(0); language.setSelectedIndex(0); status="ALL"; applyFilters(); });
        filters.add(reset); body.add(filters);
        tabs.setOpaque(false); tabs.setAlignmentX(LEFT_ALIGNMENT); tabs.setMaximumSize(new Dimension(Integer.MAX_VALUE,46));
        String[] names={"All movies","Now showing","Coming soon"},states={"ALL","NOW_SHOWING","UPCOMING"};
        for(int i=0;i<names.length;i++) {
            String value=states[i]; JButton tab=UITheme.createSecondaryButton(names[i]); tab.setActionCommand(value);
            tab.addActionListener(e->{status=value; applyFilters();}); tabs.add(tab);
        }
        body.add(tabs); body.add(Box.createVerticalStrut(16)); grid.setOpaque(false); grid.setAlignmentX(LEFT_ALIGNMENT); body.add(grid);
        JScrollPane scroll=new JScrollPane(body,ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        UITheme.styleScrollPane(scroll); scroll.getVerticalScrollBar().setUnitIncrement(24);
        scroll.getViewport().addComponentListener(new ComponentAdapter(){public void componentResized(ComponentEvent e){resizeGrid();}});
        add(scroll,BorderLayout.CENTER);
        search.getDocument().addDocumentListener(new DocumentListener(){
            public void insertUpdate(DocumentEvent e){applyFilters();} public void removeUpdate(DocumentEvent e){applyFilters();}
            public void changedUpdate(DocumentEvent e){applyFilters();}
        });
        reloadMovies();
    }
    public void retryIfFailed() { if (!ready) reloadMovies(); }

    public void reloadMovies(){
        new SwingWorker<List<Movie>,Void>(){
            protected List<Movie> doInBackground() throws Exception {
                List<Movie> loaded=new MovieService().getAllMovies();
                for(Movie m:loaded){MovieImageLoader.loadRawImage(m.getPosterPath()); MovieImageLoader.loadRawImage(m.getBackdropPath());}
                return loaded;
            }
            protected void done(){
                try{
                    ready=false; movies=get(); genre.removeAllItems(); language.removeAllItems(); genre.addItem("All genres"); language.addItem("All languages");
                    movies.stream().map(Movie::getGenre).distinct().sorted().forEach(genre::addItem);
                    movies.stream().map(Movie::getLanguage).distinct().sorted().forEach(language::addItem);
                    hero.removeAll(); movies.stream().filter(Movie::isNowShowing).findFirst().ifPresent(m->hero.add(new FeaturedMoviePanel(m,onSelectMovie)));
                    ready=true; applyFilters();
                }catch(Exception e){count.setText("Couldn't load movies. Reopen Movies to retry.");}
            }
        }.execute();
    }
    private void applyFilters(){
        if(!ready)return;
        String q=search.getText().trim().toLowerCase(java.util.Locale.ROOT); grid.removeAll();
        for(Movie m:movies){
            if(!m.getTitle().toLowerCase(java.util.Locale.ROOT).contains(q))continue;
            if(genre.getSelectedIndex()>0&&!m.getGenre().equals(genre.getSelectedItem()))continue;
            if(language.getSelectedIndex()>0&&!m.getLanguage().equals(language.getSelectedItem()))continue;
            if(!status.equals("ALL")&&!status.equals(m.getStatus()))continue;
            grid.add(new MovieCard(m,onSelectMovie));
        }
        int n=grid.getComponentCount(); count.setText(n==0?"No matches. Try another search.":n+" movies to explore");
        hero.setVisible(q.isEmpty()&&genre.getSelectedIndex()==0&&language.getSelectedIndex()==0&&status.equals("ALL"));
        for(Component c:tabs.getComponents())if(c instanceof JButton b){
            boolean active=b.getActionCommand().equals(status); b.setBackground(active?UITheme.COLOR_ACCENT:UITheme.COLOR_CARD);
            b.setForeground(active?UITheme.COLOR_BG_MAIN:UITheme.COLOR_TEXT_SECONDARY);
        }
        resizeGrid(); body.revalidate(); body.repaint();
    }
    private void resizeGrid(){
        int width=Math.max(1,getWidth()-80),columns=Math.max(1,width/230),n=grid.getComponentCount();
        ((GridLayout)grid.getLayout()).setColumns(columns); int rows=(n+columns-1)/columns;
        Dimension size=new Dimension(width,rows==0?60:rows*378+(rows-1)*18);
        grid.setPreferredSize(size); grid.setMaximumSize(size); grid.revalidate(); body.revalidate();
    }
}
