package com.plutomacros.module;

import com.plutomacros.config.PlutoConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Extras: Auto Sprint, Fullbright and Step. All three only change your own game.
 *
 * <ul>
 *   <li><b>Auto Sprint</b>: sprints whenever you walk forward, no double-tap or key needed.</li>
 *   <li><b>Fullbright</b>: a client-side night vision effect, so dark places are bright. Turning it off removes it.</li>
 *   <li><b>Step</b>: raises how high you can walk up without jumping (0.6 blocks is normal). A server checks
 *       movement itself, so big steps can be rubber-banded back or flagged by anti-cheat.</li>
 * </ul>
 */
public final class Extras {
	private static final Identifier STEP_ID = Identifier.fromNamespaceAndPath("plutomacros", "step_height");
	private static final double VANILLA_STEP = 0.6;
	/** True while the night vision on the player is ours, so we only remove our own. */
	private static boolean addedNightVision;

	private Extras() {
	}

	/** End of a client tick. */
	public static void endTick(Minecraft mc) {
		LocalPlayer player = mc.player;
		if (player == null) {
			addedNightVision = false;
			return;
		}
		PlutoConfig cfg = PlutoConfig.get();

		// Auto Sprint
		if (cfg.sprintEnabled && mc.options.keyUp.isDown() && !player.isUsingItem() && !player.horizontalCollision
				&& !player.isShiftKeyDown() && player.getFoodData().getFoodLevel() > 6) {
			player.setSprinting(true);
		}

		// Fullbright
		if (cfg.fullbrightEnabled) {
			MobEffectInstance current = player.getEffect(MobEffects.NIGHT_VISION);
			if (current == null || current.getDuration() < 300) {
				player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1200, 0, false, false, false));
				addedNightVision = true;
			}
		} else if (addedNightVision) {
			addedNightVision = false;
			player.removeEffect(MobEffects.NIGHT_VISION);
		}

		// Step
		AttributeInstance step = player.getAttribute(Attributes.STEP_HEIGHT);
		if (step != null) {
			double extra = cfg.stepEnabled ? cfg.stepHeight - VANILLA_STEP : 0.0;
			AttributeModifier existing = step.getModifier(STEP_ID);
			if (extra <= 0.001) {
				if (existing != null) {
					step.removeModifier(STEP_ID);
				}
			} else if (existing == null || Math.abs(existing.amount() - extra) > 0.001) {
				step.addOrUpdateTransientModifier(new AttributeModifier(STEP_ID, extra, AttributeModifier.Operation.ADD_VALUE));
			}
		}
	}
}
