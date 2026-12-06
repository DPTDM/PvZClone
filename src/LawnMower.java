import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Last-line-of-defense lawn mower for a single row.
 * Displays Mower1 while idle, switches to Mower2 on activation,
 * and animates aMower1 / aMower2 while sweeping across the lane.
 */
public class LawnMower {
    public enum State {
        IDLE,
        ACTIVATING,
        MOVING,
        DONE
    }

    private static final long ACTIVATION_DELAY_MS = 160L;
    private static final long MOVE_FRAME_INTERVAL_MS = 90L;
    private static final double SPEED = 380.0; // pixels per second

    private final int row;
    private final int direction; // +1 right (normal), -1 left (mirrored)
    private final int width;
    private final int height;
    private final double startX;
    private final double y;
    private double x;

    private final BufferedImage idleImage;      // Mower1
    private final BufferedImage activatedImage; // Mower2
    private final BufferedImage[] moveFrames;   // aMower1, aMower2

    private State state = State.IDLE;
    private long stateTimerMs = 0;
    private long animTimerMs = 0;
    private int animFrame = 0;

    public LawnMower(int row, double startX, double y, int width, int height, int direction,
                     BufferedImage idleImage, BufferedImage activatedImage, BufferedImage[] moveFrames) {
        this.row = row;
        this.startX = startX;
        this.x = startX;
        this.y = y;
        this.width = width;
        this.height = height;
        this.direction = direction >= 0 ? 1 : -1;
        this.idleImage = idleImage;
        this.activatedImage = activatedImage;
        this.moveFrames = moveFrames;
    }

    public void reset() {
        this.x = startX;
        this.state = State.IDLE;
        this.stateTimerMs = 0;
        this.animTimerMs = 0;
        this.animFrame = 0;
    }

    public void activate() {
        if (state == State.IDLE) {
            state = State.ACTIVATING;
            stateTimerMs = 0;
            animTimerMs = 0;
            animFrame = 0;
        }
    }

    public void update(long deltaMs, int panelWidth) {
        if (state == State.IDLE || state == State.DONE) {
            return;
        }

        if (state == State.ACTIVATING) {
            stateTimerMs += deltaMs;
            if (stateTimerMs >= ACTIVATION_DELAY_MS) {
                state = State.MOVING;
                animTimerMs = 0;
                animFrame = 0;
            }
            return;
        }

        // MOVING
        x += direction * SPEED * deltaMs / 1000.0;
        animTimerMs += deltaMs;
        if (animTimerMs >= MOVE_FRAME_INTERVAL_MS) {
            animTimerMs %= MOVE_FRAME_INTERVAL_MS;
            animFrame = (animFrame + 1) % 2;
        }

        if (direction >= 0 ? (x > panelWidth + 20) : (x + width < -20)) {
            state = State.DONE;
        }
    }

    public void draw(Graphics2D g) {
        if (state == State.DONE) {
            return;
        }

        BufferedImage sprite = getActiveSprite();
        int drawX = (int) x;
        int drawY = (int) y;

        if (sprite != null) {
            if (direction >= 0) {
                g.drawImage(sprite, drawX, drawY, width, height, null);
            } else {
                g.drawImage(sprite, drawX + width, drawY, drawX, drawY + height,
                        0, 0, sprite.getWidth(), sprite.getHeight(), null);
            }
        } else {
            g.setColor(state == State.IDLE ? new Color(180, 40, 40) : new Color(230, 80, 30));
            g.fillRoundRect(drawX, drawY + 8, width, height - 16, 10, 10);
        }
    }

    private BufferedImage getActiveSprite() {
        if (state == State.IDLE) {
            return idleImage;
        }
        if (state == State.ACTIVATING) {
            return activatedImage != null ? activatedImage : idleImage;
        }
        if (moveFrames != null && moveFrames.length > 0) {
            BufferedImage frame = moveFrames[animFrame % moveFrames.length];
            if (frame != null) {
                return frame;
            }
        }
        return activatedImage != null ? activatedImage : idleImage;
    }

    public int getRow() { return row; }
    public double getX() { return x; }
    public int getWidth() { return width; }
    public boolean isIdle() { return state == State.IDLE; }
    public boolean isMoving() { return state == State.MOVING; }
    public boolean isActive() { return state == State.ACTIVATING || state == State.MOVING; }
    public boolean isDone() { return state == State.DONE; }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, width, height);
    }
}
