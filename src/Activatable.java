/**
 * Interface for plants with an active ability (shooting, sun harvesting),
 * providing a default method to log ability activation.
 */
public interface Activatable {
    void activate(GamePanel game);

    default void printActivationMessage(String unitName, String action) {
        System.out.println("[" + unitName + "] " + action);
    }
}
