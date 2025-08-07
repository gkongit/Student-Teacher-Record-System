package student;
import javax.swing.*;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import com.formdev.flatlaf.FlatDarkLaf;

public class MainForm extends JFrame {
    private static final long serialVersionUID = 1L;
    private JTabbedPane tabbedPane;
    private int hoveredTab = -1;

    public MainForm() {
        setTitle("Record Management System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception ex) {
            System.err.println("Dark mode initialization failed.");
        }

        Font uiFont = new Font("SansSerif", Font.PLAIN, 24);
        UIManager.put("Label.font", uiFont);
        UIManager.put("Button.font", uiFont);
        UIManager.put("TextField.font", uiFont);
        UIManager.put("Table.font", uiFont);
        UIManager.put("TableHeader.font", uiFont);

        setLayout(new BorderLayout());

        tabbedPane = new JTabbedPane(JTabbedPane.TOP);

        tabbedPane.addTab("Student Table", new StudentPanel());
        tabbedPane.addTab("Teacher Table", new TeacherPanel());

        tabbedPane.setUI(new BasicTabbedPaneUI() {
            @Override
            protected int calculateTabWidth(int tabPlacement, int tabIndex, FontMetrics metrics) {
                int tabCount = tabbedPane.getTabCount();
                int width = tabbedPane.getWidth();
                return tabCount == 0 ? 0 : width / tabCount;
            }

            @Override
            protected Insets getTabInsets(int tabPlacement, int tabIndex) {
                return new Insets(16, 40, 16, 40);
            }

            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex,
                                              int x, int y, int w, int h, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(60, 63, 65));
                g2.fillRect(x, y, w, h);

                if (isSelected) {
                    g2.setColor(new Color(100, 180, 255, 128));
                    g2.fillRect(x + 2, y + 2, w - 4, h - 4);
                }

                if (isSelected || tabIndex == hoveredTab) {
                    g2.setColor(new Color(32, 141, 255));
                    g2.setStroke(new BasicStroke(3f));
                    g2.drawRect(x + 2, y + 2, w - 5, h - 5);
                }
                g2.dispose();
            }

            @Override
            protected void paintText(Graphics g, int tabPlacement, Font font, FontMetrics metrics,
                                     int tabIndex, String title, Rectangle textRect, boolean isSelected) {
                g.setFont(new Font("SansSerif", Font.PLAIN, 24));
                g.setColor(Color.WHITE);
                int yPos = textRect.y + metrics.getAscent() + 2;
                g.drawString(title, textRect.x + 10, yPos);
            }

            @Override
            protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
                // remove default content border
            }

            @Override
            protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects,
                                               int tabIndex, Rectangle iconRect, Rectangle textRect, boolean isSelected) {
                // empty implementation to remove dotted border
            }
        });

        tabbedPane.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int tab = tabbedPane.indexAtLocation(e.getX(), e.getY());
                if (tab != hoveredTab) {
                    hoveredTab = tab;
                    tabbedPane.repaint();
                }
            }
        });

        tabbedPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                hoveredTab = -1;
                tabbedPane.repaint();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainForm::new);
    }
}
