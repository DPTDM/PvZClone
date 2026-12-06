/**
 * Represents the player/gardener using the PvZClone game.
 */
public class Player {
    private String name;
    private int sunBalance;
    private int plantsPlaced;
    private int zombiesDefeated;

    public Player(String name, int startingSun) {
        this.name = (name != null && !name.isBlank()) ? name : "Gardener";
        this.sunBalance = Math.max(0, startingSun);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name != null && !name.isBlank()) {
            this.name = name;
        }
    }

    public int getSunBalance() {
        return sunBalance;
    }

    public void setSunBalance(int sunBalance) {
        this.sunBalance = Math.max(0, sunBalance);
    }

    public void addSun(int amount) {
        if (amount > 0) {
            sunBalance += amount;
        }
    }

    public boolean canAfford(int cost) {
        return sunBalance >= cost;
    }

    public boolean spendSun(int cost) {
        if (cost < 0 || sunBalance < cost) {
            return false;
        }
        sunBalance -= cost;
        return true;
    }

    public void recordPlantPlaced() {
        plantsPlaced++;
    }

    public int getPlantsPlaced() {
        return plantsPlaced;
    }

    public void recordZombieDefeated() {
        zombiesDefeated++;
    }

    public int getZombiesDefeated() {
        return zombiesDefeated;
    }

    public void reset(int startingSun) {
        this.sunBalance = Math.max(0, startingSun);
        this.plantsPlaced = 0;
        this.zombiesDefeated = 0;
    }

    /**
     * Polymorphically activates a plant's special ability if it supports SpecialAbility.
     */
    public boolean useSpecialAbility(Plant plant, GamePanel game) {
        if (plant instanceof SpecialAbility special) {
            special.triggerSpecial(game);
            return true;
        }
        return false;
    }
}
