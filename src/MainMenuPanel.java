import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
        gbc.insets = new Insets(15, 10, 15, 10);
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title Label
        JLabel titleLabel = new JLabel("PLANTS vs. ZOMBIES", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 46));
        titleLabel.setForeground(new Color(124, 252, 0)); // Lawn Green

        JLabel subtitleLabel = new JLabel("Front Lawn & Backyard Defense", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        subtitleLabel.setForeground(new Color(230, 235, 245));

        // Buttons
        JButton playButton = createMenuButton("PLAY");
        JButton settingsButton = createMenuButton("SETTINGS");
        JButton quitButton = createMenuButton("QUIT");

        // Action listeners
        playButton.addActionListener(e -> gameWindow.showGame());
        settingsButton.addActionListener(e -> gameWindow.showSettings(GameWindow.MENU_SCREEN));
        quitButton.addActionListener(e -> System.exit(0));

        // Add components to layout
        gbc.gridy = 0;
        gbc.insets = new Insets(20, 10, 5, 10);
        add(titleLabel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 10, 36, 10);
        add(subtitleLabel, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(10, 10, 10, 10);
        add(playButton, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(10, 10, 10, 10);
        add(settingsButton, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(10, 10, 20, 10);
        add(quitButton, gbc);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        if (backgroundImage != null) {
            g2d.drawImage(backgroundImage, 0, 0, w, h, this);
            // Subtle dark center backdrop so title and buttons remain crisp over the art
            g2d.setColor(new Color(8, 12, 24, 155));
            int cardW = Math.min(480, w - 80);
            int cardH = Math.min(395, h - 60);
            g2d.fillRoundRect((w - cardW) / 2, (h - cardH) / 2, cardW, cardH, 24, 24);
            g2d.setColor(new Color(124, 252, 0, 80));
            g2d.setStroke(new BasicStroke(2f));
            g2d.drawRoundRect((w - cardW) / 2, (h - cardH) / 2, cardW, cardH, 24, 24);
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
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(220, 50));
        button.setFont(new Font("Arial", Font.BOLD, 20));
        button.setFocusPainted(false);
        button.setFocusable(false);
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(28, 34, 48));
        button.setBorder(BorderFactory.createLineBorder(new Color(95, 110, 140), 2));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(45, 58, 80));
                button.setBorder(BorderFactory.createLineBorder(new Color(124, 252, 0), 2));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(28, 34, 48));
                button.setBorder(BorderFactory.createLineBorder(new Color(95, 110, 140), 2));
            }
        });

        return button;
    }
}
