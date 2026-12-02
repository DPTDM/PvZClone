/**
 * Interface for game units that can take damage and be defeated.
 */
public interface Attackable {
    void takeDamage(int amount);

    int getHealth();

    boolean isDead();
}
