package me.drex.meliuscommands.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import me.drex.meliuscommands.mixin.CommandBoxAccessor;
import me.drex.meliuscommands.mixin.ParseBoxResultAccessor;
import me.drex.meliuscommands.util.PathCache;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ParseBox;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.PermissionLevel;

import java.util.List;

public class MeliusCommandsCommand {
    public static boolean DEBUG_COMMAND_EXCEPTIONS = false;

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("melius-commands")
                .requires(PermissionPredicates.require(Identifier.fromNamespaceAndPath("melius-commands", "command/root"), PermissionLevel.GAMEMASTERS))
                .then(
                    Commands.literal("path")
                        .requires(PermissionPredicates.require(Identifier.fromNamespaceAndPath("melius-commands", "command/path"), PermissionLevel.GAMEMASTERS))
                        .then(
                            Commands.argument("command", StringArgument.greedyString())
                                .executes(MeliusCommandsCommand::sendCommandPath)
                        )
                ).then(
                    Commands.literal("debug-command-exceptions")
                        .requires(PermissionPredicates.require(Identifier.fromNamespaceAndPath("melius-commands", "command/debug-command-exceptions"), PermissionLevel.GAMEMASTERS))
                        .executes(context -> {
                            DEBUG_COMMAND_EXCEPTIONS = !DEBUG_COMMAND_EXCEPTIONS;
                            context.getSource().sendSuccess(() -> Component.literal((DEBUG_COMMAND_EXCEPTIONS ? "Enabled" : "Disabled") + " command exception debugging."), false);
                            return 1;
                        })
                ).then(
                    Commands.literal("test-fabric-permissions-api-v1")
                        .requires(PermissionPredicates.require(Identifier.fromNamespaceAndPath("melius-commands", "command.testv1")))
                        .executes(context -> {
                            context.getSource().sendSuccess(() -> Component.literal("v1 command executed successfully!"), false);
                            return 1;
                        })
                )
        );
    }

    public static int sendCommandPath(CommandContext<CommandSourceStack> context) {
        String command = StringArgument.getString(context, "command");
        if (command.startsWith("/")) {
            command = command.substring(1);
        }
        // 26.4: the parse box holds its own cloned node tree, so paths must be resolved against its dispatcher
        ParseBox parseBox = context.getSource().getServer().getCommands().parseBox();
        CommandDispatcher<ParseContext> parseDispatcher = ((CommandBoxAccessor<ParseContext>) parseBox).getDispatcher();
        ParseResults<ParseContext> parseResults = ((ParseBoxResultAccessor) parseBox.parse(command, ParseContext.of(context.getSource()))).getParseResults();
        if (parseResults.getReader().canRead()) {
            context.getSource().sendFailure(Component.literal("not a valid command"));
        } else {
            CommandContextBuilder<ParseContext> lastChild = parseResults.getContext().getLastChild();
            List<ParsedCommandNode<ParseContext>> nodes = lastChild.getNodes();
            assert !nodes.isEmpty();
            CommandNode<ParseContext> node = nodes.get(nodes.size() - 1).getNode();
            String path = PathCache.getPath(parseDispatcher, node);
            context.getSource().sendSuccess(() -> Component.literal(path).withStyle(style ->
                style.withClickEvent(new ClickEvent.CopyToClipboard(path))
                    .withHoverEvent(new HoverEvent.ShowText(Component.literal("Click to copy to clipboard!")))
                ), false);
        }
        return 1;
    }

}
