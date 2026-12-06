/**
 * Optional special-ability capability for plants that can trigger a boost or burst.
 */
public interface SpecialAbility {
    void triggerSpecial(GamePanel game);

    default void announceAbility(String plantName) {
        System.out.println("[SpecialAbility] " + plantName + " activated its special ability!");
    }
}
