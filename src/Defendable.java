/**
 * Represents the main lawn-defense action capability of a plant.
 */
public interface Defendable {
    void performAction(GamePanel game, long deltaMs);

    String getActionStatus();
}
