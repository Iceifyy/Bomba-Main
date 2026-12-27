package com.plutomacros.mixin;

import com.plutomacros.module.Friends;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes marked players glow (client side only) and sets the outline colour.
 *
 * <p>Optional like the other mixins: if a game version changes these methods, players just do not glow.
 */
@Mixin(Entity.class)
public abstract class EntityGlowMixin {

	@Inject(method = "isCurrentlyGlowing", at = @At("RETURN"), cancellable = true, require = 0)
	private void plutomacros$glow(CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValueZ() && Friends.glowColor((Entity) (Object) this) >= 0) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "getTeamColor", at = @At("RETURN"), cancellable = true, require = 0)
	private void plutomacros$color(CallbackInfoReturnable<Integer> cir) {
		int color = Friends.glowColor((Entity) (Object) this);
		if (color >= 0) {
			cir.setReturnValue(color);
		}
	}
}
