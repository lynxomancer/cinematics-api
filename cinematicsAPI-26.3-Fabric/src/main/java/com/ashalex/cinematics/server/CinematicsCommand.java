package com.ashalex.cinematics.server;

import com.ashalex.cinematics.api.CinematicHandle;
import com.ashalex.cinematics.api.Cinematics;
import com.ashalex.cinematics.api.EffectBuilder;
import com.ashalex.cinematics.api.Sequence;
import com.ashalex.cinematics.api.Target;
import com.ashalex.cinematics.data.CinematicLibrary;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public final class CinematicsCommand {

    @FunctionalInterface
    private interface EffectReader {
        EffectBuilder<?> read(CommandContext<CommandSourceStack> context) throws CommandSyntaxException;
    }

    private static final DynamicCommandExceptionType UNKNOWN =
            new DynamicCommandExceptionType(id -> Component.literal("There is no cinematic called " + id));

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("cinematics")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(playCommand())
                .then(amountCommand("shake", "strength", FloatArgumentType.floatArg(0f, 100f), Cinematics::shake))
                .then(amountCommand("zoom", "amount", FloatArgumentType.floatArg(0.1f, 20f), Cinematics::zoom))
                .then(amountCommand("roll", "degrees", FloatArgumentType.floatArg(-3600f, 3600f), Cinematics::roll))
                .then(targetCommand("focus", Cinematics::focus))
                .then(targetCommand("soft_focus", target -> Cinematics.softFocus(target, 1f)))
                .then(targetCommand("orbit", Cinematics::orbit))
                .then(textCommand("dialogue", Cinematics::dialogue))
                .then(textCommand("chat", Cinematics::chat))
                .then(controlCommand("stop", "Stopped", CinematicHandle::cancel))
                .then(controlCommand("release", "Released", CinematicHandle::release)));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> playCommand() {
        return Commands.literal("play").then(Commands.argument("id", IdentifierArgument.id())
                .suggests((context, builder) -> SharedSuggestionProvider.suggestResource(CinematicLibrary.INSTANCE.ids(), builder))
                .then(Commands.argument("players", EntityArgument.players())
                        .executes(context -> playFile(context, context.getSource().getEntity()))
                        .then(Commands.argument("source", EntityArgument.entity())
                                .executes(context -> playFile(context, EntityArgument.getEntity(context, "source"))))));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> targetCommand(String name, Function<Target, EffectBuilder<?>> effect) {
        return Commands.literal(name).then(Commands.argument("players", EntityArgument.players())
                .then(Commands.literal("entity").then(withHold(Commands.argument("target", EntityArgument.entity()),
                        context -> effect.apply(Target.of(EntityArgument.getEntity(context, "target"))))))
                .then(Commands.literal("at").then(withHold(Commands.argument("pos", Vec3Argument.vec3()),
                        context -> effect.apply(Target.of(Vec3Argument.getVec3(context, "pos")))))));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> amountCommand(String name, String amount, FloatArgumentType range,
                                                                        Function<Float, EffectBuilder<?>> effect) {
        return Commands.literal(name).then(Commands.argument("players", EntityArgument.players())
                .then(withHold(Commands.argument(amount, range),
                        context -> effect.apply(FloatArgumentType.getFloat(context, amount)))));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> textCommand(String name, Function<String, EffectBuilder<?>> effect) {
        return Commands.literal(name).then(Commands.argument("players", EntityArgument.players())
                .then(Commands.argument("text", StringArgumentType.greedyString()).executes(context ->
                        play(context, effect.apply(StringArgumentType.getString(context, "text")).asSequence()))));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> withHold(ArgumentBuilder<CommandSourceStack, ?> argument, EffectReader reader) {
        return argument
                .executes(context -> play(context, reader.read(context).asSequence()))
                .then(Commands.argument("hold", FloatArgumentType.floatArg(0f)).executes(context ->
                        play(context, reader.read(context).hold(FloatArgumentType.getFloat(context, "hold")).asSequence())));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> controlCommand(String name, String done, Consumer<CinematicHandle> action) {
        return Commands.literal(name).executes(context -> {
            List<ServerSession> sessions = ServerCinematics.sessions();
            sessions.forEach(action);
            context.getSource().sendSuccess(() -> Component.literal(done + " " + sessions.size() + " cinematic(s)"), false);
            return sessions.size();
        });
    }

    private static int playFile(CommandContext<CommandSourceStack> context, Entity source) throws CommandSyntaxException {
        Identifier id = IdentifierArgument.getId(context, "id");
        if (CinematicLibrary.INSTANCE.find(id).isEmpty()) throw UNKNOWN.create(id);
        Sequence sequence = Cinematics.get(id);
        if (source != null) sequence.source(source);
        return play(context, sequence);
    }

    private static int play(CommandContext<CommandSourceStack> context, Sequence sequence) throws CommandSyntaxException {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, "players");
        sequence.play(players);
        context.getSource().sendSuccess(() -> Component.literal("Playing for " + players.size() + " player(s)"), false);
        return players.size();
    }

    private CinematicsCommand() {}
}
