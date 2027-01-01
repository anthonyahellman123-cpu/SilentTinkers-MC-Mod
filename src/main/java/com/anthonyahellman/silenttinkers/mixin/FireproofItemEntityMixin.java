package com.anthonyahellman.silenttinkers.mixin;

import com.anthonyahellman.silenttinkers.modifier.FireproofModifier;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemEntity.class, remap = false)
public abstract class FireproofItemEntityMixin {
    // Forge 1.20.1 uses the SRG name in production and Mojmap in the dev
    // runtime. This project does not generate a Minecraft mixin refmap.
    @Inject(method = {"hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z",
            "m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"},
            at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void silenttinkers$protectFromFire(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        ItemEntity self = (ItemEntity) (Object) this;
        if (FireproofModifier.protects(self.getItem(), source.is(DamageTypeTags.IS_FIRE))) cir.setReturnValue(false);
    }
}
