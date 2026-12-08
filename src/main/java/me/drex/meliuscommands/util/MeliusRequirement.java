package me.drex.meliuscommands.util;

import eu.pb4.predicate.api.MinecraftPredicate;
import eu.pb4.predicate.api.PredicateContext;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.fabricmc.fabric.api.permission.v1.PermissionContextOwner;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ServerPlayerSuggestionContext;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

import java.util.function.Predicate;

public record MeliusRequirement<T>(Predicate<Object> predicate) implements Predicate<T> {

    @Override
    public boolean test(T context) {
        return predicate.test(context);
    }

    @SuppressWarnings("unchecked")
    public <S> MeliusRequirement<S> cast() {
        return (MeliusRequirement<S>) this;
    }

    public static <T> MeliusRequirement<T> of(Predicate<Object> predicate) {
        return new MeliusRequirement<>(predicate);
    }

    @SuppressWarnings("unchecked")
    public static Predicate<Object> loosen(Predicate<?> requirement) {
        return (Predicate<Object>) requirement;
    }

    public static Predicate<Object> source(Predicate<CommandSourceStack> predicate) {
        return context -> {
            CommandSourceStack source = resolveSource(context);
            return source != null && predicate.test(source);
        };
    }

    public static Predicate<Object> source(MinecraftPredicate predicate) {
        return source(source -> predicate.test(PredicateContext.of(source)).success());
    }

    public static @Nullable CommandSourceStack resolveSource(Object context) {
        if (context instanceof CommandSourceStack source) {
            return source;
        }

        if (context instanceof PermissionContextOwner owner) {
            return owner.getPermissionContext().get(PermissionContext.COMMAND_SOURCE_STACK);
        }
        return null;
    }
}
