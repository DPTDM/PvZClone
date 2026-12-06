import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;

public class MainMenuPanel extends JPanel {
    private final GameWindow gameWindow;
    private BufferedImage backgroundImage;

    public MainMenuPanel(GameWindow gameWindow) {
        this.gameWindow = gameWindow;
        loadBackgroundImage();
        setLayout(new GridBagLayout());
        setBackground(Color.BLACK);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        // Stylized "PLANTS v.s. NIGHTMARES" title matching the photo font
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                // Transparent container
            }
        };
        titlePanel.setOpaque(false);

        JLabel plantsLabel = createShadowedTitleLabel("PLANTS", 50);
        JLabel vsLabel = createShadowedTitleLabel("v.s.", 28);
        vsLabel.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        JLabel nightmaresLabel = createShadowedTitleLabel("NIGHTMARES", 50);

        titlePanel.add(plantsLabel);
        titlePanel.add(vsLabel);
        titlePanel.add(nightmaresLabel);

        JLabel subtitleLabel = new JLabel("Defend your Front Lawn & Backyard", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int tx = (getWidth() - fm.stringWidth(getText())) / 2;
                int ty = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2d.setColor(new Color(0, 0, 0, 170));
                g2d.drawString(getText(), tx + 1, ty + 2);
                g2d.setColor(getForeground());
                g2d.drawString(getText(), tx, ty);
                g2d.dispose();
            }
        };
        subtitleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        subtitleLabel.setForeground(new Color(242, 245, 250));
        subtitleLabel.setPreferredSize(new Dimension(460, 26));

        // Pill Buttons
        JButton playButton = createMenuButton("PLAY");
        JButton settingsButton = createMenuButton("SETTINGS");
        JButton quitButton = createMenuButton("QUIT");

        playButton.addActionListener(e -> gameWindow.showGame());
        settingsButton.addActionListener(e -> gameWindow.showSettings(GameWindow.MENU_SCREEN));
        quitButton.addActionListener(e -> System.exit(0));

        gbc.gridy = 0;
        gbc.insets = new Insets(55, 10, 8, 10);
        add(titlePanel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 10, 28, 10);
        add(subtitleLabel, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(8, 10, 8, 10);
        add(playButton, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(8, 10, 8, 10);
        add(settingsButton, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(8, 10, 20, 10);
        add(quitButton, gbc);
    }

    private JLabel createShadowedTitleLabel(String text, int fontSize) {
        JLabel label = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = 2;
                int y = fm.getAscent();
                g2d.setColor(new Color(0, 0, 0, 190));
                g2d.drawString(getText(), x + 3, y + 3);
                g2d.setColor(getForeground());
                g2d.drawString(getText(), x, y);
                g2d.dispose();
            }
        };
        label.setFont(new Font("Comic Sans MS", Font.BOLD | Font.ITALIC, fontSize));
        label.setForeground(new Color(118, 255, 0));
        FontMetrics fm = label.getFontMetrics(label.getFont());
        label.setPreferredSize(new Dimension(fm.stringWidth(text) + 14, fm.getHeight() + 6));
        return label;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (backgroundImage != null) {
            g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }

        g2d.dispose();
    }

    private void loadBackgroundImage() {
        try {
            try (InputStream is = getClass().getResourceAsStream("/assets/main_menu.png")) {
                if (is != null) {
                    backgroundImage = ImageIO.read(is);
                    return;
                }
            }
            File file = new File("assets/main_menu.png");
            if (file.exists()) {
                backgroundImage = ImageIO.read(file);
                return;
            }
            file = new File("src/assets/main_menu.png");
            if (file.exists()) {
                backgroundImage = ImageIO.read(file);
            }
        } catch (Exception e) {
            System.err.println("Failed to load main menu art: " + e.getMessage());
        }
    }

    private JButton createMenuButton(String text) {
        JButton button = new JButton(text) {
            private boolean hovered = false;
            private boolean pressed = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        pressed = false;
                        repaint();
                    }

                    @Override
                    public void mousePressed(MouseEvent e) {
                        pressed = true;
                        repaint();
                    }

                    @Override
                    public void mouseReleased(MouseEvent e) {
                        pressed = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                int arc = h - 4;
                Shape pill = new RoundRectangle2D.Float(1.5f, 1.5f, w - 3f, h - 3f, arc, arc);

                Color fillColor = pressed
                        ? new Color(68, 70, 78, 230)
                        : (hovered ? new Color(102, 104, 114, 220) : new Color(82, 82, 90, 200));
                g2d.setColor(fillColor);
                g2d.fill(pill);

                g2d.setColor(hovered ? new Color(150, 255, 60) : new Color(124, 252, 0, 210));
                g2d.setStroke(new BasicStroke(hovered ? 2.5f : 2f));
                g2d.draw(pill);

                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int tx = (w - fm.stringWidth(getText())) / 2;
                int ty = ((h - fm.getHeight()) / 2) + fm.getAscent();
                g2d.setColor(getForeground());
                g2d.drawString(getText(), tx, ty);

                g2d.dispose();
            }
        };
        button.setPreferredSize(new Dimension(460, 52));
        button.setFont(new Font("Arial", Font.BOLD, 19));
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setFocusable(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }
}
