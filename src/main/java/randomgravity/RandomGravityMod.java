package randomgravity;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;

/**
 * The actual game feature: a shared, objective gravity that flips to a random cardinal
 * direction on a timer for every player at once.
 *
 * <p>Commands (all require permission level 2 / op):
 * <ul>
 *     <li>{@code /start random gravity [seconds]} — begin randomizing (default 30s interval)</li>
 *     <li>{@code /stop random gravity} — stop and reset everyone to normal gravity</li>
 *     <li>{@code /gravity <up|down|north|south|east|west>} — manually set gravity for everyone</li>
 * </ul>
 */
public class RandomGravityMod implements ModInitializer {
    private static final int DEFAULT_INTERVAL_SECONDS = 30;

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(server ->
            RandomGravityManager.INSTANCE.onEndTick(server));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
            RandomGravityManager.INSTANCE.onPlayerJoin(handler.player));

        ServerLifecycleEvents.SERVER_STOPPED.register(server ->
            RandomGravityManager.INSTANCE.reset());

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            registerCommands(dispatcher));
    }

    private void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        // /start random gravity [seconds]
        dispatcher.register(
            Commands.literal("start").requires(s -> s.hasPermission(2))
                .then(Commands.literal("random")
                    .then(Commands.literal("gravity")
                        .executes(ctx -> start(ctx, DEFAULT_INTERVAL_SECONDS))
                        .then(Commands.argument("seconds", IntegerArgumentType.integer(1))
                            .executes(ctx -> start(ctx, IntegerArgumentType.getInteger(ctx, "seconds"))))))
        );

        // /stop random gravity
        dispatcher.register(
            Commands.literal("stop").requires(s -> s.hasPermission(2))
                .then(Commands.literal("random")
                    .then(Commands.literal("gravity")
                        .executes(this::stop)))
        );

        // /gravity ...
        LiteralArgumentBuilder<CommandSourceStack> gravity =
            Commands.literal("gravity").requires(s -> s.hasPermission(2));
        // /gravity <direction> — manual override, useful for testing
        for (Direction dir : Direction.values()) {
            gravity.then(Commands.literal(dir.getName()).executes(ctx -> setDir(ctx, dir)));
        }
        // /gravity random <ticks> — randomly switch gravity every <ticks> ticks
        gravity.then(Commands.literal("random")
            .then(Commands.argument("ticks", IntegerArgumentType.integer(1))
                .executes(ctx -> startRandomTicks(ctx, IntegerArgumentType.getInteger(ctx, "ticks")))));
        // /gravity stop — stop the random timer and normalize gravity
        gravity.then(Commands.literal("stop").executes(this::stop));
        dispatcher.register(gravity);
    }

    private int startRandomTicks(CommandContext<CommandSourceStack> ctx, int ticks) {
        RandomGravityManager.INSTANCE.startTicks(ctx.getSource().getServer(), ticks);
        ctx.getSource().sendSuccess(
            () -> Component.literal("Random gravity started — flipping every " + ticks
                + (ticks == 1 ? " tick" : " ticks") + " for all players."),
            true
        );
        return 1;
    }

    private int start(CommandContext<CommandSourceStack> ctx, int seconds) {
        RandomGravityManager.INSTANCE.start(ctx.getSource().getServer(), seconds);
        ctx.getSource().sendSuccess(
            () -> Component.literal("Random gravity started — flipping every " + seconds + "s for all players."),
            true
        );
        return 1;
    }

    private int stop(CommandContext<CommandSourceStack> ctx) {
        RandomGravityManager.INSTANCE.stop(ctx.getSource().getServer());
        ctx.getSource().sendSuccess(() -> Component.literal("Random gravity stopped."), true);
        return 1;
    }

    private int setDir(CommandContext<CommandSourceStack> ctx, Direction dir) {
        RandomGravityManager.INSTANCE.setDirectionForAll(ctx.getSource().getServer(), dir);
        ctx.getSource().sendSuccess(
            () -> Component.literal("Gravity set to " + dir.getName() + " for all players."),
            true
        );
        return 1;
    }
}
