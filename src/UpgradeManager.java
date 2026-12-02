/**
 * Tracks shared midgame and infinite endgame upgrades across both Front Lawn and Backyard.
 */
public class UpgradeManager {
    public enum UpgradeType {
        SHOOTER("Moonflower", "M.FLW"),
        MOONLAMP("Moonlamp", "LAMP"),
        BROCCOLI("Broccoli", "BROC");

        private final String displayName;
        private final String shortTag;

        UpgradeType(String displayName, String shortTag) {
            this.displayName = displayName;
            this.shortTag = shortTag;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getShortTag() {
            return shortTag;
        }
    }

    private static final int[] SHOOTER_BASE_COSTS = {150, 275};
    private static final int[] MOONLAMP_BASE_COSTS = {150, 250};
    private static final int[] BROCCOLI_BASE_COSTS = {125, 225};

    private int shooterLevel = 0;
    private int moonlampLevel = 0;
    private int broccoliLevel = 0;

    public void reset() {
        shooterLevel = 0;
        moonlampLevel = 0;
        broccoliLevel = 0;
    }

    public int getLevel(UpgradeType type) {
        return switch (type) {
            case SHOOTER -> shooterLevel;
            case MOONLAMP -> moonlampLevel;
            case BROCCOLI -> broccoliLevel;
        };
    }

    public boolean isInfiniteTier(UpgradeType type) {
        return getLevel(type) >= 2;
    }

    public int getNextCost(UpgradeType type) {
        int lvl = getLevel(type);
        return switch (type) {
            case SHOOTER -> lvl < SHOOTER_BASE_COSTS.length
                    ? SHOOTER_BASE_COSTS[lvl]
                    : 350 + (lvl - SHOOTER_BASE_COSTS.length) * 150;
            case MOONLAMP -> lvl < MOONLAMP_BASE_COSTS.length
                    ? MOONLAMP_BASE_COSTS[lvl]
                    : 300 + (lvl - MOONLAMP_BASE_COSTS.length) * 150;
            case BROCCOLI -> lvl < BROCCOLI_BASE_COSTS.length
                    ? BROCCOLI_BASE_COSTS[lvl]
                    : 275 + (lvl - BROCCOLI_BASE_COSTS.length) * 125;
        };
    }

    public String getNextUpgradeTitle(UpgradeType type) {
        int lvl = getLevel(type);
        return switch (type) {
            case SHOOTER -> switch (lvl) {
                case 0 -> "PIERCE +1";
                case 1 -> "PIERCE +2";
                default -> "∞ POWER";
            };
            case MOONLAMP -> switch (lvl) {
                case 0 -> "AUTO-PICK";
                case 1 -> "FAST BLOOM";
                default -> "∞ +10 SUN";
            };
            case BROCCOLI -> switch (lvl) {
                case 0 -> "THORNS";
                case 1 -> "GHOST WARD";
                default -> "∞ FORTIFY";
            };
        };
    }

    public String getLevelBadge(UpgradeType type) {
        int lvl = getLevel(type);
        if (lvl < 2) {
            return "LV " + lvl;
        }
        return "∞ " + (lvl - 1);
    }

    public String getTooltip(UpgradeType type) {
        int lvl = getLevel(type);
        return switch (type) {
            case SHOOTER -> switch (lvl) {
                case 0 -> "Moonflower: Orbs pierce +1 extra zombie (2 hits)";
                case 1 -> "Moonflower: Orbs pierce +2 extra zombies (3 hits)";
                default -> "Infinite Overcharge: +10 Orb Damage & 10% faster fire rate";
            };
            case MOONLAMP -> switch (lvl) {
                case 0 -> "Moonlamp: Auto-collects sun shortly after blooming (both yards)";
                case 1 -> "Moonlamp: Cuts bloom charge time from 8.0s to 5.5s";
                default -> "Infinite Sun Surge: +10 sun gained per Moonlamp bloom";
            };
            case BROCCOLI -> switch (lvl) {
                case 0 -> "Broccoli: Thorns deal 12 damage per bite to attacking zombies";
                case 1 -> "Broccoli: Ghost Ward blocks ghosts from phasing +200 Max HP";
                default -> "Infinite Fortify: +200 Max HP (heals existing) & +8 Thorns damage";
            };
        };
    }

    public void purchase(UpgradeType type) {
        switch (type) {
            case SHOOTER -> shooterLevel++;
            case MOONLAMP -> moonlampLevel++;
            case BROCCOLI -> broccoliLevel++;
        }
    }

    // ---- Shooter stats ----

    public int getProjectilePierce() {
        return Math.min(2, shooterLevel);
    }

    public int getProjectileDamage() {
        return Projectile.DEFAULT_DAMAGE + Math.max(0, shooterLevel - 2) * 10;
    }

    public long getShooterIntervalMs() {
        int overcharge = Math.max(0, shooterLevel - 2);
        return Math.max(450L, Math.round(2000L * Math.pow(0.9, overcharge)));
    }

    // ---- Moonlamp stats ----

    public boolean isAutoHarvestEnabled() {
        return moonlampLevel >= 1;
    }

    public long getMoonlampChargeMs() {
        return moonlampLevel >= 2 ? 5500L : SunFlowerPlant.CHARGE_INTERVAL;
    }

    public int getMoonlampSunYield() {
        return SunFlowerPlant.SUN_VALUE + Math.max(0, moonlampLevel - 2) * 10;
    }

    // ---- Broccoli stats ----

    public int getBroccoliThornsDamage() {
        if (broccoliLevel <= 0) {
            return 0;
        }
        return 12 + Math.max(0, broccoliLevel - 2) * 8;
    }

    public boolean isBroccoliAntiPhaseUnlocked() {
        return broccoliLevel >= 2;
    }

    public int getBroccoliMaxHealth() {
        int wardBonus = broccoliLevel >= 2 ? 200 : 0;
        int fortifyBonus = Math.max(0, broccoliLevel - 2) * 200;
        return WallNutPlant.BASE_MAX_HEALTH + wardBonus + fortifyBonus;
    }
}
