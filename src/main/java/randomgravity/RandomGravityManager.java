package randomgravity;

import gravity_changer.api.GravityChangerAPI;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Random;

/**
 * Drives one <em>objective</em> gravity direction shared by every player.
 *
 * <p>When running, every {@code intervalTicks} the gravity flips to a random cardinal
 * direction (the same direction for everyone) and is pushed to all online players via
 * {@link GravityChangerAPI#setBaseGravityDirection}. The engine then handles the view,
 * controls, collision and rendering reorientation client-side.
 *
 * <p>Single instance per game process, which covers both an integrated (single-player /
 * LAN) server and a dedicated server.
 */
public final class RandomGravityManager {
    public static final RandomGravityManager INSTANCE = new RandomGravityManager();

    /** Direction.values() is exactly the six cardinal directions: down, up, north, south, west, east. */
    private static final Direction[] DIRECTIONS = Direction.values();

    private static final int DEFAULT_INTERVAL_SECONDS = 30;

    private boolean running = false;
    private int intervalTicks = DEFAULT_INTERVAL_SECONDS * 20;
    private int ticksUntilFlip = 0;
    private Direction currentDirection = Direction.DOWN;
    private final Random random = new Random();

    private RandomGravityManager() {}

    public boolean isRunning() {
        return running;
    }

    public int getIntervalSeconds() {
        return intervalTicks / 20;
    }

    public Direction getCurrentDirection() {
        return currentDirection;
    }

    /** Start the randomizer with an interval given in seconds. */
    public void start(MinecraftServer server, int intervalSeconds) {
        startTicks(server, Math.max(1, intervalSeconds) * 20);
    }

    /** Start the randomizer with an interval given in ticks (20 ticks = 1 second). */
    public void startTicks(MinecraftServer server, int intervalTicks) {
        this.intervalTicks = Math.max(1, intervalTicks);
        this.running = true;
        this.ticksUntilFlip = this.intervalTicks;
        flip(server);
    }

    /** Stop the randomizer and reset everyone to normal (downward) gravity. */
    public void stop(MinecraftServer server) {
        this.running = false;
        this.currentDirection = Direction.DOWN;
        applyToAll(server, Direction.DOWN);
        broadcast(server, "Random gravity stopped — gravity reset to normal.", ChatFormatting.GRAY);
    }

    /** Reset all transient state (called on server shutdown). */
    public void reset() {
        this.running = false;
        this.currentDirection = Direction.DOWN;
        this.ticksUntilFlip = 0;
    }

    public void onEndTick(MinecraftServer server) {
        if (!running) {
            return;
        }
        ticksUntilFlip--;
        if (ticksUntilFlip <= 0) {
            ticksUntilFlip = intervalTicks;
            flip(server);
        }
    }

    /** Keep joining players in sync with the current objective gravity. */
    public void onPlayerJoin(ServerPlayer player) {
        if (running) {
            GravityChangerAPI.setBaseGravityDirection(player, currentDirection);
        }
    }

    /** Manually set the objective gravity for everyone (used by the /gravity command). */
    public void setDirectionForAll(MinecraftServer server, Direction dir) {
        this.currentDirection = dir;
        applyToAll(server, dir);
    }

    private void flip(MinecraftServer server) {
        Direction next = randomDirectionDifferentFrom(currentDirection);
        currentDirection = next;
        applyToAll(server, next);
        broadcast(server, "Gravity now points " + next.getName().toUpperCase() + "!", ChatFormatting.AQUA);
    }

    private void applyToAll(MinecraftServer server, Direction dir) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            GravityChangerAPI.setBaseGravityDirection(player, dir);
        }
    }

    private Direction randomDirectionDifferentFrom(Direction current) {
        if (DIRECTIONS.length <= 1) {
            return current;
        }
        Direction d;
        do {
            d = DIRECTIONS[random.nextInt(DIRECTIONS.length)];
        } while (d == current);
        return d;
    }

    private void broadcast(MinecraftServer server, String msg, ChatFormatting color) {
        server.getPlayerList().broadcastSystemMessage(
            Component.literal("[Random Gravity] ").withStyle(ChatFormatting.GOLD)
                .append(Component.literal(msg).withStyle(color)),
            false
        );
    }
}
