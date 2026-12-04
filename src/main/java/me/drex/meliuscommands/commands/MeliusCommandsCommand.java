package me.drex.meliuscommands.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import me.drex.meliuscommands.util.PathCache;
import me.lucko.fabric.api.permissions.v0.Permissions;
//? >= 26.2 {
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
//? }
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.Identifier;

import java.util.List;

public class MeliusCommandsCommand {
    public static boolean DEBUG_COMMAND_EXCEPTIONS = false;

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("melius-commands")
                .requires(Permissions.require("melius-commands.command.root", 2))
                .then(
                    Commands.literal("path")
                        .requires(Permissions.require("melius-commands.command.path", 2))
                        .then(
                            Commands.argument("command", StringArgumentType.greedyString())
                                .executes(context -> sendCommandPath(dispatcher, context))
                        )
                ).then(
                    Commands.literal("debug-command-exceptions")
                        .requires(Permissions.require("melius-commands.command.debug-command-exceptions", 2))
                        .executes(context -> {
                            DEBUG_COMMAND_EXCEPTIONS = !DEBUG_COMMAND_EXCEPTIONS;
                            context.getSource().sendSuccess(() -> Component.literal((DEBUG_COMMAND_EXCEPTIONS ? "Enabled" : "Disabled") + " command exception debugging."), false);
                            return 1;
                        })
                ).then(
                    Commands.literal("test-fabric-permissions-api-v0")
                        .requires(Permissions.require("melius-commands.command.testv0"))
                        .executes(context -> {
                            context.getSource().sendSuccess(() -> Component.literal("v0 command executed successfully!"), false);
                            return 1;
                        })
                )
                //? if >= 26.2 {
                .then(
                    Commands.literal("test-fabric-permissions-api-v1")
                        .requires(PermissionPredicates.require(Identifier.fromNamespaceAndPath("melius-commands", "command.testv1")))
                        .executes(context -> {
                            context.getSource().sendSuccess(() -> Component.literal("v1 command executed successfully!"), false);
                            return 1;
                        })
                )
            //? }
        );
    }

    public static int sendCommandPath(CommandDispatcher<CommandSourceStack> dispatcher, CommandContext<CommandSourceStack> context) {
        String command = StringArgumentType.getString(context, "command");
        if (command.startsWith("/")) {
            command = command.substring(1);
        }
        ParseResults<CommandSourceStack> parseResults = dispatcher.parse(command, context.getSource());
        if (parseResults.getReader().canRead()) {
            context.getSource().sendFailure(Component.literal("not a valid command"));
        } else {
            CommandContextBuilder<CommandSourceStack> lastChild = parseResults.getContext().getLastChild();
            List<ParsedCommandNode<CommandSourceStack>> nodes = lastChild.getNodes();
            assert !nodes.isEmpty();
            CommandNode<CommandSourceStack> node = nodes.get(nodes.size() - 1).getNode();
            String path = PathCache.getPath(dispatcher, node);
            context.getSource().sendSuccess(() -> Component.literal(path).withStyle(style ->
                style.withClickEvent(new ClickEvent/*? if >= 1.21.5 {*/ .CopyToClipboard( /*?} else {*//*(ClickEvent.Action.COPY_TO_CLIPBOARD, *//*?}*/path))
                    .withHoverEvent(new HoverEvent/*? if >= 1.21.5 {*/ .ShowText( /*?} else {*//*(HoverEvent.Action.SHOW_TEXT, *//*?}*/Component.literal("Click to copy to clipboard!")))
                ), false);
        }
        return 1;
    }

}
