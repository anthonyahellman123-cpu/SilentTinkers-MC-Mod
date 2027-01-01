package com.anthonyahellman.silenttinkers.compat.tconstruct;

import net.minecraft.nbt.CompoundTag;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;

import javax.annotation.Nullable;
import java.lang.reflect.Method;
import java.util.function.Predicate;

/** Narrow bridges for public API changes between the stock ATM9 and newer Tinkers releases. */
public final class TinkersCompatibility {
    private static final Predicate<Object> PROJECTILE_CHECK = projectileCheck(ToolAttackContext.class);

    private TinkersCompatibility() {}

    /**
     * In 3.10.2.92 ToolAttackContext contains only melee context (projectile hooks
     * are separate). 3.11.2.166 introduced thrown-tool projectile contexts and
     * isProjectile(). Keep that exclusion without a new mandatory API.
     */
    public static boolean isProjectile(ToolAttackContext context) {
        return PROJECTILE_CHECK.test(context);
    }

    static Predicate<Object> projectileCheck(Class<?> contextType) {
        final Method method;
        try {
            method = contextType.getMethod("isProjectile");
        } catch (NoSuchMethodException absentOnBaseline) {
            return ignored -> false;
        } catch (RuntimeException | LinkageError unavailable) {
            return ignored -> true; // fail closed for uncertain melee-only effects
        }
        if (method.getReturnType() != boolean.class) return ignored -> true;
        return context -> {
            try {
                return Boolean.TRUE.equals(method.invoke(context));
            } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
                return true;
            }
        };
    }

    /**
     * Both releases store standard material items under the public MATERIAL_TAG.
     * The newer setMaterialForced() writes exactly this same key. Avoid the
     * older withMaterial(stack, id) merge order, which can restore the old ID,
     * and preserve all unrelated input state. Callers validate the candidate
     * through IMaterialItem.getMaterial before updating the actual stack.
     */
    public static CompoundTag withMaterialTag(@Nullable CompoundTag original, MaterialVariantId material) {
        CompoundTag rewritten = original == null ? new CompoundTag() : original.copy();
        rewritten.putString(IMaterialItem.MATERIAL_TAG, material.toString());
        return rewritten;
    }
}
