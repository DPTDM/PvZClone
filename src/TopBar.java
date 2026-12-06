import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class TopBar extends JPanel {
    private final GameWindow gameWindow;
    private final JLabel sunLabel;
    private final JPanel shovelBox;
    private final JLabel shovelIcon;
    private final List<SeedSlot> seedSlots = new ArrayList<>();
    private final List<UpgradeSlot> upgradeSlots = new ArrayList<>();
    private int selectedSlotIndex = -1;
    private boolean shovelSelected = false;
    private boolean shovelHovered = false;
    private int sunCount = 50;

    public TopBar(GameWindow gameWindow, int numSlots) {
        this.gameWindow = gameWindow;
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // Background container panel with semi-transparent rounded background
        JPanel seedBankPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(20, 20, 20, 190));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2d.setColor(new Color(90, 80, 70));
                g2d.setStroke(new BasicStroke(2f));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        seedBankPanel.setOpaque(false);
        seedBankPanel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        // Sun Counter Box
        JPanel sunBox = new JPanel(new GridLayout(2, 1));
        sunBox.setPreferredSize(new Dimension(60, 58));
        sunBox.setOpaque(false);

        JLabel sunIconLabel = new JLabel("☀️", SwingConstants.CENTER);
        sunIconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        sunIconLabel.setForeground(new Color(255, 215, 0));

        sunLabel = new JLabel(String.valueOf(sunCount), SwingConstants.CENTER);
        sunLabel.setFont(new Font("Arial", Font.BOLD, 15));
        sunLabel.setForeground(Color.WHITE);

        sunBox.add(sunIconLabel);
        sunBox.add(sunLabel);
        seedBankPanel.add(sunBox);

        // Separator between sun and slots
        JSeparator sep = new JSeparator(SwingConstants.VERTICAL);
        sep.setPreferredSize(new Dimension(2, 50));
        sep.setForeground(new Color(80, 80, 80));
        seedBankPanel.add(sep);

        // Seed Packet Slots
        for (int i = 0; i < numSlots; i++) {
            final int index = i;
            SeedSlot slot = new SeedSlot(index, () -> onSlotClicked(index));
            seedSlots.add(slot);
            seedBankPanel.add(slot);
        }

        // Separator between seed slots and global upgrades
        JSeparator upgradeSep = new JSeparator(SwingConstants.VERTICAL);
        upgradeSep.setPreferredSize(new Dimension(2, 50));
        upgradeSep.setForeground(new Color(80, 80, 80));
        seedBankPanel.add(upgradeSep);

        // Global Upgrade Slots (finite milestones + infinite endgame scaling)
        UpgradeManager upgradeManager = gameWindow.getUpgradeManager();
        for (UpgradeManager.UpgradeType upgradeType : UpgradeManager.UpgradeType.values()) {
            UpgradeSlot upgradeSlot = new UpgradeSlot(upgradeType, upgradeManager,
                    () -> gameWindow.purchaseUpgrade(upgradeType));
            upgradeSlots.add(upgradeSlot);
            seedBankPanel.add(upgradeSlot);
        }

        add(seedBankPanel, BorderLayout.WEST);

        // Right side: Shovel, Restart, Settings & Menu Button
        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightControls.setOpaque(false);

        // Shovel tool button (removes placed plants without refunding sun)
        shovelBox = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (shovelSelected) {
                    g2d.setColor(new Color(95, 45, 25, 230));
                } else if (shovelHovered) {
                    g2d.setColor(new Color(55, 55, 55, 220));
                } else {
                    g2d.setColor(new Color(30, 30, 30, 200));
                }
                g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 8, 8);

                if (shovelSelected) {
                    g2d.setColor(new Color(255, 165, 0));
                    g2d.setStroke(new BasicStroke(2.5f));
                } else if (shovelHovered) {
                    g2d.setColor(new Color(255, 215, 0));
                    g2d.setStroke(new BasicStroke(2f));
                } else {
                    g2d.setColor(new Color(100, 100, 100));
                    g2d.setStroke(new BasicStroke(1.5f));
                }
                g2d.drawRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 8, 8);
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        shovelBox.setLayout(new BorderLayout());
        shovelBox.setPreferredSize(new Dimension(52, 52));
        shovelBox.setOpaque(false);
        shovelBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        shovelBox.setToolTipText("Shovel: click a plant to dig it up (no sun refund)");
        shovelIcon = new JLabel("⛏", SwingConstants.CENTER);
        shovelIcon.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 20));
        shovelIcon.setForeground(Color.LIGHT_GRAY);
        shovelBox.add(shovelIcon, BorderLayout.CENTER);
        shovelBox.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                shovelHovered = true;
                shovelBox.repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                shovelHovered = false;
                shovelBox.repaint();
            }

            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    toggleShovel();
                }
            }
        });
        rightControls.add(shovelBox);

        JButton restartButton = createHudButton("RESTART", 92);
        restartButton.addActionListener(e -> gameWindow.restartGame());
        rightControls.add(restartButton);

        JButton settingsButton = createHudButton("SETTINGS", 98);
        settingsButton.addActionListener(e -> gameWindow.showSettings(gameWindow.getActiveGameCardName()));
        rightControls.add(settingsButton);

        JButton menuButton = createHudButton("MENU", 80);
        menuButton.addActionListener(e -> gameWindow.showMenu());
        rightControls.add(menuButton);

        add(rightControls, BorderLayout.EAST);
    }

    public void assignPlantType(int index, PlantType type, BufferedImage image) {
        if (index >= 0 && index < seedSlots.size()) {
            seedSlots.get(index).setPlantData(type, image);
        }
    }

    public PlantType getPlantType(int index) {
        if (index >= 0 && index < seedSlots.size()) {
            return seedSlots.get(index).getPlantType();
        }
        return null;
    }

    public void updateAffordability() {
        for (SeedSlot slot : seedSlots) {
            PlantType type = slot.getPlantType();
            if (type != null) {
                slot.setAffordable(sunCount >= type.getSunCost());
            }
        }
        for (UpgradeSlot slot : upgradeSlots) {
            slot.refreshState(sunCount);
        }
    }

    public void clearSelection() {
        applySelectionState(-1, false);
        gameWindow.syncTopBarSelection(selectedSlotIndex, shovelSelected, this);
    }

    public boolean isShovelSelected() {
        return shovelSelected;
    }

    public void setShovelSelected(boolean selected) {
        int nextSlot = selected ? -1 : selectedSlotIndex;
        applySelectionState(nextSlot, selected);
        gameWindow.syncTopBarSelection(selectedSlotIndex, shovelSelected, this);
    }

    public void toggleShovel() {
        setShovelSelected(!shovelSelected);
    }

    private void onSlotClicked(int index) {
        SeedSlot slot = seedSlots.get(index);
        if (slot.getPlantType() == null) return;

        int nextSlot = (selectedSlotIndex == index) ? -1 : index;
        applySelectionState(nextSlot, false);
        gameWindow.syncTopBarSelection(selectedSlotIndex, shovelSelected, this);
    }

    /**
     * Applies seed slot and shovel selection without re-broadcasting to other panels.
     */
    public void applySelectionState(int slotIndex, boolean shovelSelected) {
        int validSlot = (slotIndex >= 0 && slotIndex < seedSlots.size()
                && seedSlots.get(slotIndex).getPlantType() != null) ? slotIndex : -1;
        this.selectedSlotIndex = shovelSelected ? -1 : validSlot;
        this.shovelSelected = shovelSelected;

        for (int i = 0; i < seedSlots.size(); i++) {
            seedSlots.get(i).setSelected(i == this.selectedSlotIndex);
        }
        shovelIcon.setForeground(this.shovelSelected ? new Color(255, 215, 0) : Color.LIGHT_GRAY);
        shovelBox.repaint();
    }

    private JButton createHudButton(String text, int width) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(width, 42));
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setFocusable(false); // Prevent Space keybind from triggering focused HUD buttons
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(25, 25, 25, 220));
        button.setBorder(BorderFactory.createLineBorder(new Color(124, 252, 0), 2));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(new Color(50, 50, 50, 240));
                button.setBorder(BorderFactory.createLineBorder(new Color(255, 215, 0), 2));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(new Color(25, 25, 25, 220));
                button.setBorder(BorderFactory.createLineBorder(new Color(124, 252, 0), 2));
            }
        });

        return button;
    }

    public int getSunCount() { return sunCount; }

    public void setSunCount(int sunCount) {
        applySunCount(sunCount);
        gameWindow.syncSunCount(sunCount, this);
    }

    /**
     * Updates displayed sun without re-broadcasting to other panels.
     */
    public void applySunCount(int sunCount) {
        this.sunCount = sunCount;
        sunLabel.setText(String.valueOf(sunCount));
        updateAffordability();
    }

    public int getSelectedSlotIndex() { return selectedSlotIndex; }

    public List<SeedSlot> getSeedSlots() { return seedSlots; }

    public void selectSlot(int index) {
        if (index < 0 || index >= seedSlots.size()) return;
        if (seedSlots.get(index).getPlantType() == null) return;
        onSlotClicked(index);
    }
}
