import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Moonlamp sun-generating plant.
 * Starts in idle form while charging, switches to bloom form when sun is ready,
 * and waits until clicked before granting sun and restarting its charge cycle.
 */
public class SunFlowerPlant extends Plant implements Defendable, SpecialAbility {
    public static final long CHARGE_INTERVAL = 8000; // 8 seconds to bloom
    public static final long AUTO_HARVEST_DELAY_MS = 750;
    public static final int SUN_VALUE = 25;

    private final BufferedImage bloomImage;
    private long chargeTimer = 0;
    private long bloomedTimer = 0;
    private boolean bloomed = false;
    private double pulsePhase = 0;

    public SunFlowerPlant(int row, int col, BufferedImage idleImage) {
        this(row, col, idleImage, idleImage);
    }

    public SunFlowerPlant(int row, int col, BufferedImage idleImage, BufferedImage bloomImage) {
        super(row, col, idleImage);
        this.bloomImage = bloomImage;
    }

    @Override
    public void update(GamePanel game, long deltaMs) {
        performAction(game, deltaMs);
    }

    @Override
    public void performAction(GamePanel game, long deltaMs) {
        UpgradeManager upgrades = game.getUpgradeManager();
        if (bloomed) {
            pulsePhase += deltaMs / 300.0;
            if (upgrades.isAutoHarvestEnabled()) {
                bloomedTimer += deltaMs;
                if (bloomedTimer >= AUTO_HARVEST_DELAY_MS) {
                    int gained = collectSun(upgrades.getMoonlampSunYield());
                    if (gained > 0) {
                        game.addCollectedSun(gained);
                    }
                }
            }
            return; // Stays bloomed until clicked or auto-harvested
        }

        long chargeTarget = upgrades.getMoonlampChargeMs();
        chargeTimer += deltaMs;
        if (chargeTimer >= chargeTarget) {
            chargeTimer = chargeTarget;
            bloomed = true;
            bloomedTimer = 0;
            pulsePhase = 0;
        }
    }

    @Override
    public String getActionStatus() {
        return bloomed ? "Sun Ready" : "Charging";
    }

    @Override
    public void triggerSpecial(GamePanel game) {
        bloomed = true;
        chargeTimer = CHARGE_INTERVAL;
        bloomedTimer = 0;
        pulsePhase = 0;
        announceAbility("Moonlamp");
    }

    public boolean isBloomed() {
        return bloomed;
    }

    /**
     * Harvests ready sun from this moonlamp and returns it to normal charging form.
     *
     * @return amount of sun collected (0 if not bloomed)
     */
    public int collectSun() {
        return collectSun(SUN_VALUE);
    }

    public int collectSun(int yieldAmount) {
        if (!bloomed) {
            return 0;
        }
        bloomed = false;
        chargeTimer = 0;
        bloomedTimer = 0;
        return yieldAmount;
    }

    @Override
    public void draw(Graphics2D g, int x, int y, int cellW, int cellH, boolean mirrored) {
        if (bloomed) {
            int glowAlpha = (int) (35 + 20 * Math.sin(pulsePhase));
            int glowPad = 6;
            g.setColor(new Color(80, 210, 255, glowAlpha));
            g.fillOval(x + glowPad, y + glowPad, cellW - glowPad * 2, cellH - glowPad * 2);
        }

        BufferedImage activeImage = (bloomed && bloomImage != null) ? bloomImage : image;
        if (activeImage != null) {
            drawCellImage(g, activeImage, x, y, cellW, cellH, mirrored);
        } else {
            g.setColor(bloomed ? new Color(80, 200, 255, 200) : new Color(30, 80, 100, 200));
            g.fillRoundRect(x + 6, y + 6, cellW - 12, cellH - 12, 8, 8);
        }
    }
}
