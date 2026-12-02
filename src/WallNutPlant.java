import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Defensive Wall-nut plant (broccoli) with 5 health-based visual stages.
 */
public class WallNutPlant extends Plant {
    public static final int MAX_HEALTH = 400;

    private final BufferedImage[] stageImages;

    public WallNutPlant(int row, int col, BufferedImage[] stageImages) {
        super(row, col, (stageImages != null && stageImages.length > 0) ? stageImages[0] : null);
        this.health = MAX_HEALTH;
        this.stageImages = stageImages;
    }

    @Override
    public void update(GamePanel game, long deltaMs) {
        // Passive defensive plant
    }

    private BufferedImage getActiveImage() {
        if (stageImages == null || stageImages.length == 0) {
            return image;
        }
        double ratio = (double) health / MAX_HEALTH;
        int index;
        if (ratio > 0.80) {
            index = 0;
        } else if (ratio > 0.60) {
            index = 1;
        } else if (ratio > 0.40) {
            index = 2;
        } else if (ratio > 0.20) {
            index = 3;
        } else {
            index = 4;
        }
        if (index < stageImages.length && stageImages[index] != null) {
            return stageImages[index];
        }
        return image;
    }

    @Override
    public void draw(Graphics2D g, int x, int y, int cellW, int cellH, boolean mirrored) {
        BufferedImage active = getActiveImage();
        if (active != null) {
            drawCellImage(g, active, x, y, cellW, cellH, mirrored);
        } else {
            g.setColor(new Color(139, 90, 43, 200));
            g.fillRoundRect(x + 6, y + 6, cellW - 12, cellH - 12, 12, 12);
        }
    }
}
