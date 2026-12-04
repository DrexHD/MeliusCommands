package me.drex.meliuscommands.util;

import me.drex.meliuscommands.mixin.CommandSourceStackAccessor;
import me.lucko.fabric.api.permissions.v0.PermissionCheckEvent;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
//? if > 1.21.10 {
import net.minecraft.resources.Identifier;
//? }
//? if >= 26.2 {
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.fabricmc.fabric.api.permission.v1.PermissionEvents;
import net.fabricmc.fabric.api.permission.v1.PermissionNode;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
//? }

public record ConsoleMarker(CommandSource parent) implements CommandSource {

    public static boolean isConsole(CommandSourceStack source) {
        return ((CommandSourceStackAccessor) source).getSource() instanceof ConsoleMarker;
    }

    @SuppressWarnings("UnstableApiUsage")
    public static void init() {
        // fabric-permissions-api (v0)
        //? if > 1.21.10 {
        var phase = Identifier.fromNamespaceAndPath("melius-commands", "console");
        //? } else {
        /*var phase = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("melius-commands", "console");
        *///? }
        PermissionCheckEvent.EVENT.register(phase, (source, permission) ->
            source instanceof CommandSourceStack stack && isConsole(stack) ? TriState.TRUE : TriState.DEFAULT
        );
        PermissionCheckEvent.EVENT.addPhaseOrdering(phase, Event.DEFAULT_PHASE);

        // Fabric API permission api (v1)
        //? if >= 26.2 {
        PermissionEvents.ON_REQUEST.register(phase, new PermissionEvents.OnRequest() {
            @Override
            public @Nullable <T> T handlePermissionRequest(@NonNull PermissionContext context, @NonNull PermissionNode<T> permission) {
                if (permission.codec() != Codec.BOOL) return null;
                CommandSourceStack source = context.get(PermissionContext.COMMAND_SOURCE_STACK);
                return source != null && isConsole(source) ? permission.cast(true) : null;
            }
        });
        PermissionEvents.ON_REQUEST.addPhaseOrdering(phase, Event.DEFAULT_PHASE);
        //? }
    }

    @Override
    public void sendSystemMessage(Component message) {
        parent.sendSystemMessage(message);
    }

    @Override
    public boolean acceptsSuccess() {
        return parent.acceptsSuccess();
    }

    @Override
    public boolean acceptsFailure() {
        return parent.acceptsFailure();
    }

    @Override
    public boolean shouldInformAdmins() {
        return parent.shouldInformAdmins();
    }
}
