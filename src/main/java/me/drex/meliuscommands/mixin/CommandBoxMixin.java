package me.drex.meliuscommands.mixin;

import com.mojang.brigadier.tree.CommandNode;
import me.drex.meliuscommands.util.MeliusRequirement;
import net.minecraft.commands.CommandBox;
import net.minecraft.server.permissions.PermissionSetSupplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@Mixin(CommandBox.class)
public abstract class CommandBoxMixin {

    @Inject(method = "canNodeRun", at = @At(value = "INVOKE", target = "Ljava/lang/UnsupportedOperationException;<init>(Ljava/lang/String;)V"), cancellable = true)
    private static void melius_commands$canRunMeliusRequirement(CommandNode<? extends PermissionSetSupplier> node, PermissionSetSupplier context, CallbackInfoReturnable<Boolean> cir) {
        if (node.getRequirement() instanceof MeliusRequirement<?> requirement) {
            cir.setReturnValue(requirement.cast().test(context));
        }
    }

    @Inject(method = "convertNodePermissionCheck", at = @At(value = "INVOKE", target = "Ljava/lang/UnsupportedOperationException;<init>(Ljava/lang/String;)V"), cancellable = true)
    private static void melius_commands$convertMeliusRequirement(Predicate<? extends PermissionSetSupplier> original, CallbackInfoReturnable<Predicate<PermissionSetSupplier>> cir) {
        if (original instanceof MeliusRequirement<?> requirement) {
            cir.setReturnValue(requirement.cast());
        }
    }
}
