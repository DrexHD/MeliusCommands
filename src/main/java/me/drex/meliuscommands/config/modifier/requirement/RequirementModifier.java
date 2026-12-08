package me.drex.meliuscommands.config.modifier.requirement;


import java.util.function.Predicate;

public interface RequirementModifier {
    RequirementModifierType<?> getType();

    Predicate<Object> apply(Predicate<Object> previous);
}
