import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Set;

public class Projectile {
    public static final int DEFAULT_DAMAGE = 25;
    public static final int SIZE = 30;
    public static final double DEFAULT_RISE_DISTANCE = 52.0;

    private enum Phase {
        RISING,
        DIVING
    }

    private double x, y;
    private final double apexY;
    private double vx, vy;
    private Phase phase;
    private Zombie target;
    private int remainingHits;
    private final Set<Zombie> hitZombies = new HashSet<>();
    private final int row; // which lane this projectile is in
    private final int direction; // +1 right, -1 left
    private final int damage;
    private final int size;
    private final BufferedImage image;
    private static final double RISE_SPEED = 240.0; // pixels per second straight up
    private static final double DIVE_SPEED = 420.0; // pixels per second diagonally toward zombie

    public Projectile(double x, double y, BufferedImage image) {
        this(x, y, y, -1, 1, DEFAULT_DAMAGE, SIZE, image, null, 0);
    }

    public Projectile(double x, double y, int row, BufferedImage image) {
        this(x, y, y, row, 1, DEFAULT_DAMAGE, SIZE, image, null, 0);
    }

    public Projectile(double x, double y, int row, int direction, BufferedImage image) {
        this(x, y, y, row, direction, DEFAULT_DAMAGE, SIZE, image, null, 0);
    }

    public Projectile(double x, double y, int row, int direction, int damage, int size, BufferedImage image) {
        this(x, y, y, row, direction, damage, size, image, null, 0);
    }

    public Projectile(double x, double y, double apexY, int row, int direction, int damage, int size, BufferedImage image) {
        this(x, y, apexY, row, direction, damage, size, image, null, 0);
    }

    public Projectile(double x, double y, double apexY, int row, int direction, int damage, int size, BufferedImage image, Zombie target) {
        this(x, y, apexY, row, direction, damage, size, image, target, 0);
    }

    public Projectile(double x, double y, double apexY, int row, int direction, int damage, int size,
                      BufferedImage image, Zombie target, int pierceCount) {
        this.x = x;
        this.y = y;
        this.apexY = apexY;
        this.row = row;
        this.direction = direction >= 0 ? 1 : -1;
        this.damage = damage;
        this.size = size;
        this.image = image;
        this.target = target;
        this.remainingHits = 1 + Math.max(0, pierceCount);
        if (apexY < y) {
            this.phase = Phase.RISING;
            this.vx = 0;
            this.vy = -RISE_SPEED;
        } else {
            this.phase = Phase.DIVING;
            this.vx = this.direction * DIVE_SPEED;
            this.vy = 0;
        }
    }

    public void update(long deltaMs) {
        update(null, deltaMs);
    }

    public void update(GamePanel game, long deltaMs) {
        double dt = deltaMs / 1000.0;
        if (phase == Phase.RISING) {
            y -= RISE_SPEED * dt;
            if (y <= apexY) {
                y = apexY;
                phase = Phase.DIVING;
                vx = direction * DIVE_SPEED;
                vy = 0;
                aimAtTarget(game);
            }
            return;
        }

        aimAtTarget(game);
        x += vx * dt;
        y += vy * dt;
    }

    /**
     * Aims the diving velocity vector directly toward the target zombie's center,
     * falling back to the nearest living unhit zombie ahead if the current target died.
     */
    private void aimAtTarget(GamePanel game) {
        if (game != null && (target == null || target.isDead() || hitZombies.contains(target))) {
            double edgeX = direction >= 0 ? x : (x + size);
            target = game.getNearestZombieAheadNotHit(row, edgeX, direction, hitZombies);
        }
        if (target != null && !target.isDead()) {
            int cellH = game != null ? game.getCellHeight() : GamePanel.GRID_CELL_H;
            double zSize = cellH * 0.9;
            double targetCenterX = target.getX() + zSize / 2.0;
            double targetCenterY = target.getY() + cellH / 2.0;
            double centerX = x + size / 2.0;
            double centerY = y + size / 2.0;
            double dx = targetCenterX - centerX;
            double dy = targetCenterY - centerY;
            double dist = Math.hypot(dx, dy);
            if (dist > 1e-3) {
                vx = (dx / dist) * DIVE_SPEED;
                vy = (dy / dist) * DIVE_SPEED;
            }
        }
    }

    public boolean canHit() {
        return phase == Phase.DIVING && remainingHits > 0;
    }

    public boolean hasAlreadyHit(Zombie z) {
        return hitZombies.contains(z);
    }

    /**
     * Records a hit on a zombie and chains or levels out if pierce hits remain.
     */
    public void onHitZombie(GamePanel game, Zombie z) {
        hitZombies.add(z);
        remainingHits--;
        if (remainingHits > 0 && game != null) {
            double edgeX = direction >= 0 ? x : (x + size);
            target = game.getNearestZombieAheadNotHit(row, edgeX, direction, hitZombies);
            if (target != null) {
                aimAtTarget(game);
            } else {
                vx = direction * DIVE_SPEED;
                vy = 0;
            }
        }
    }

    public boolean isExhausted() {
        return remainingHits <= 0;
    }

    public void draw(Graphics2D g) {
        if (image != null) {
            if (direction >= 0) {
                g.drawImage(image, (int) x, (int) y, size, size, null);
            } else {
                int drawX = (int) x;
                int drawY = (int) y;
                g.drawImage(image, drawX + size, drawY, drawX, drawY + size,
                        0, 0, image.getWidth(), image.getHeight(), null);
            }
        } else {
            g.setColor(Color.YELLOW);
            g.fillOval((int) x, (int) y, size, size);
        }
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public int getRow() { return row; }
    public int getDirection() { return direction; }
    public int getDamage() { return damage; }
    public int getSize() { return size; }

    public boolean isOffScreen(int screenWidth) {
        return direction >= 0 ? x > screenWidth : x + size < 0;
    }

    public boolean isOffScreen(int screenWidth, int screenHeight) {
        return isOffScreen(screenWidth) || y > screenHeight || y + size < 0;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, size, size);
    }
}
