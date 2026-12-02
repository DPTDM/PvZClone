/**
 * Represents the player managing sun, upgrades, and plants across Front Lawn and Backyard.
 */
public class Player {
    private final String name;
    private final UpgradeManager upgradeManager = new UpgradeManager();
    private int sun;
    private int plantsPlaced = 0;
    private int upgradesPurchased = 0;

    public Player() {
        this("Gardener", 50);
    }

    public Player(String name, int startingSun) {
        this.name = (name != null && !name.isBlank()) ? name : "Gardener";
        this.sun = Math.max(0, startingSun);
    }

    public String getName() {
        return name;
    }

    public int getSun() {
        return sun;
    }

    public void setSun(int sun) {
        this.sun = Math.max(0, sun);
    }

    public void addSun(int amount) {
        if (amount > 0) {
            sun += amount;
        }
    }

    public boolean canAfford(int cost) {
        return sun >= cost;
    }

    public boolean spendSun(int cost) {
        if (cost < 0 || !canAfford(cost)) {
            return false;
        }
        sun -= cost;
        return true;
    }

    public UpgradeManager getUpgradeManager() {
        return upgradeManager;
    }

    public int getPlantsPlaced() {
        return plantsPlaced;
    }

    public int getUpgradesPurchased() {
        return upgradesPurchased;
    }

    /**
     * Records a newly planted defender (demonstrating polymorphism with Plant/Attackable).
     */
    public void recordPlantPlaced(Attackable unit) {
        if (unit != null && !unit.isDead()) {
            plantsPlaced++;
        }
    }

    /**
     * Triggers an activatable plant's ability directly.
     */
    public void triggerAbility(Activatable unit, GamePanel game) {
        if (unit != null && game != null) {
            unit.activate(game);
        }
    }

    /**
     * Attempts to spend sun to purchase a global upgrade.
     */
    public boolean purchaseUpgrade(UpgradeManager.UpgradeType type) {
        if (type == null) {
            return false;
        }
        int cost = upgradeManager.getNextCost(type);
        if (!spendSun(cost)) {
            return false;
        }
        upgradeManager.purchase(type);
        upgradesPurchased++;
        return true;
    }

    public void reset(int startingSun) {
        this.sun = Math.max(0, startingSun);
        this.plantsPlaced = 0;
        this.upgradesPurchased = 0;
        this.upgradeManager.reset();
    }
}
