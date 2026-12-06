import java.awt.*;
import java.awt.image.BufferedImage;

public class ShooterPlant extends Plant implements Defendable, SpecialAbility {
    private static final long DEFAULT_SHOOT_INTERVAL = 2000L; // 2 seconds
    private static final long ATTACK_ANIM_DURATION_MS = 500L;

    private final long shootIntervalMs;
    private final int damage;
    private final int projectileSize;
    private final BufferedImage attackImage;
    private final BufferedImage projectileImage;
    private long shootTimer = 0;
    private long attackAnimTimer = 0;

    public ShooterPlant(int row, int col, BufferedImage idleImage) {
        this(row, col, 100, DEFAULT_SHOOT_INTERVAL, Projectile.DEFAULT_DAMAGE,
                Projectile.SIZE, idleImage, idleImage, idleImage);
    }

    public ShooterPlant(int row, int col, BufferedImage idleImage,
                        BufferedImage attackImage, BufferedImage projectileImage) {
        this(row, col, 100, DEFAULT_SHOOT_INTERVAL, Projectile.DEFAULT_DAMAGE,
                Projectile.SIZE, idleImage, attackImage, projectileImage);
    }

    public ShooterPlant(int row, int col, int maxHealth, long shootIntervalMs,
                        int damage, int projectileSize, BufferedImage idleImage,
                        BufferedImage attackImage, BufferedImage projectileImage) {
        super(row, col, idleImage);
        this.health = maxHealth;
        this.shootIntervalMs = shootIntervalMs;
        this.damage = damage;
        this.projectileSize = projectileSize;
        this.attackImage = attackImage;
        this.projectileImage = projectileImage;
    }

    public long getShootIntervalMs() { return shootIntervalMs; }
    public int getDamage() { return damage; }

    @Override
    public void update(GamePanel game, long deltaMs) {
        performAction(game, deltaMs);
    }

    @Override
    public void performAction(GamePanel game, long deltaMs) {
        if (attackAnimTimer > 0) {
            attackAnimTimer = Math.max(0, attackAnimTimer - deltaMs);
        }

        UpgradeManager upgrades = game.getUpgradeManager();
        long effectiveInterval = upgrades != null ? upgrades.getShooterIntervalMs() : shootIntervalMs;
        int effectiveDamage = upgrades != null ? upgrades.getProjectileDamage() : damage;
        int pierceCount = upgrades != null ? upgrades.getProjectilePierce() : 0;

        boolean zombieAhead = game.hasZombieAhead(row, col);
        if (!zombieAhead) {
            shootTimer = Math.min(shootTimer + deltaMs, effectiveInterval);
            return;
        }

        shootTimer += deltaMs;
        if (shootTimer >= effectiveInterval) {
            shootTimer -= effectiveInterval;
            attackAnimTimer = ATTACK_ANIM_DURATION_MS;

            int dir = game.getLawnSide().getProjectileDirection();
            int[] pos = game.getCellPosition(row, col);
            int cellW = game.getCellWidth();
            int cellH = game.getCellHeight();
            double projX = pos[0] + (cellW - projectileSize) / 2.0;
            double startY = pos[1] + cellH * 0.15 - projectileSize / 2.0;
            double apexY = startY - Projectile.DEFAULT_RISE_DISTANCE;
            Zombie target = game.getNearestZombieAhead(row, col);
            game.addProjectile(new Projectile(
                    projX, startY, apexY, row, dir, effectiveDamage, projectileSize,
                    projectileImage, target, pierceCount));
        }
    }

    @Override
    public String getActionStatus() {
        return attackAnimTimer > 0 ? "Attacking" : "Idle";
    }

    @Override
    public void triggerSpecial(GamePanel game) {
        shootTimer = shootIntervalMs;
        attackAnimTimer = ATTACK_ANIM_DURATION_MS;
        announceAbility("Moonflower");
    }

    @Override
    public void draw(Graphics2D g, int x, int y, int cellW, int cellH, boolean mirrored) {
        BufferedImage activeImage = (attackAnimTimer > 0 && attackImage != null) ? attackImage : image;
        if (activeImage != null) {
            drawCellImage(g, activeImage, x, y, cellW, cellH, mirrored);
        } else {
            g.setColor(new Color(0, 200, 0, 180));
            g.fillRoundRect(x + 6, y + 6, cellW - 12, cellH - 12, 8, 8);
        }
    }
}
