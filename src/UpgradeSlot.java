import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Compact TopBar card for purchasing global midgame and infinite endgame upgrades with sun.
 */
public class UpgradeSlot extends JPanel {
    private final UpgradeManager.UpgradeType upgradeType;
    private final UpgradeManager upgradeManager;
    private boolean hovered = false;
    private boolean affordable = false;

    public UpgradeSlot(UpgradeManager.UpgradeType upgradeType,
                       UpgradeManager upgradeManager,
                       Runnable onPurchase) {
        this.upgradeType = upgradeType;
        this.upgradeManager = upgradeManager;
        setPreferredSize(new Dimension(88, 62));
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        refreshState(0);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && onPurchase != null) {
                    onPurchase.run();
                }
            }
        });
    }

    public void refreshState(int sunCount) {
        this.affordable = sunCount >= upgradeManager.getNextCost(upgradeType);
        setToolTipText(upgradeManager.getTooltip(upgradeType));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        boolean infinite = upgradeManager.isInfiniteTier(upgradeType);

        if (!affordable) {
            g2d.setColor(new Color(45, 25, 32, 215));
        } else if (infinite) {
            g2d.setColor(hovered ? new Color(48, 52, 95, 235) : new Color(34, 38, 72, 220));
        } else {
            g2d.setColor(hovered ? new Color(45, 72, 48, 235) : new Color(28, 45, 34, 215));
        }
        g2d.fillRoundRect(2, 2, w - 4, h - 4, 8, 8);

        if (hovered && affordable) {
            g2d.setColor(infinite ? new Color(130, 215, 255) : new Color(255, 215, 0));
            g2d.setStroke(new BasicStroke(2f));
        } else if (affordable) {
            g2d.setColor(infinite ? new Color(95, 165, 240) : new Color(124, 252, 0));
            g2d.setStroke(new BasicStroke(1.5f));
        } else {
            g2d.setColor(new Color(95, 95, 95));
            g2d.setStroke(new BasicStroke(1.5f));
        }
        g2d.drawRoundRect(2, 2, w - 4, h - 4, 8, 8);

        // Top line: Plant name + current tier badge
        g2d.setFont(new Font("Arial", Font.BOLD, 10));
        g2d.setColor(new Color(200, 215, 230));
        String header = upgradeType.getShortTag() + " " + upgradeManager.getLevelBadge(upgradeType);
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(header, (w - fm.stringWidth(header)) / 2, 16);

        // Middle line: Next upgrade name
        g2d.setFont(new Font("Arial", Font.BOLD, 11));
        g2d.setColor(affordable ? Color.WHITE : new Color(175, 175, 175));
        String title = upgradeManager.getNextUpgradeTitle(upgradeType);
        fm = g2d.getFontMetrics();
        g2d.drawString(title, (w - fm.stringWidth(title)) / 2, 35);

        // Bottom line: Sun cost
        g2d.setFont(new Font("Arial", Font.BOLD, 11));
        g2d.setColor(affordable ? new Color(255, 215, 0) : new Color(205, 90, 90));
        String cost = upgradeManager.getNextCost(upgradeType) + " SUN";
        fm = g2d.getFontMetrics();
        g2d.drawString(cost, (w - fm.stringWidth(cost)) / 2, h - 7);

        g2d.dispose();
    }
}
