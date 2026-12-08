package me.drex.meliuscommands.config.modifier.requirement;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import eu.pb4.predicate.api.MinecraftPredicate;
import eu.pb4.predicate.api.PredicateRegistry;
import me.drex.meliuscommands.util.MeliusRequirement;

import java.util.function.Predicate;

public record ReplaceRequirementModifier(MinecraftPredicate predicate) implements RequirementModifier {
    public static final MapCodec<ReplaceRequirementModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(
            PredicateRegistry.CODEC.fieldOf("predicate").forGetter(ReplaceRequirementModifier::predicate)
        ).apply(instance, ReplaceRequirementModifier::new)
    );


    @Override
    public RequirementModifierType<?> getType() {
        return RequirementModifiers.REQUIREMENT_REPLACE_MODIFIER;
    }

    @Override
    public Predicate<Object> apply(Predicate<Object> previous) {
        return MeliusRequirement.source(predicate);
    }
}
