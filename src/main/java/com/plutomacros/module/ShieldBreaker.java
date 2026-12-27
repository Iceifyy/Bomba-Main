package com.plutomacros.module;

import com.plutomacros.config.PlutoConfig;
import com.plutomacros.util.Weapons;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Auto Shield Breaker.
 *
 * <p>When you click a player who is blocking with a shield while holding something that is not an axe, the
 * click is swapped for an axe hit: the axe is selected, the hit is sent, and the old slot comes back (at
 * once, or after a few ticks). Which items start it is set on its page. Spears do not go through the attack
 * call in 1.21.11 (a spear click is a jab), so they cannot start this.
 */
public final class ShieldBreaker {
	private static boolean running;
	private static int ticksLeft = -1;
	private static int originalSlot;

	private ShieldBreaker() {
	}

	/** Called from the Fabric attack callback (client side), after Auto Mace has had its turn. */
	public static InteractionResult onAttack(Player player, InteractionHand hand, Entity entity) {
		PlutoConfig cfg = PlutoConfig.get();
		Minecraft mc = Minecraft.getInstance();
		if (running || !cfg.shieldEnabled || hand != InteractionHand.MAIN_HAND) {
			return InteractionResult.PASS;
		}
		if (mc.player == null || player != mc.player || mc.gameMode == null || AutoMace.busy() || ticksLeft >= 0) {
			return InteractionResult.PASS;
		}
		if (!(entity instanceof Player victim) || !victim.isAlive() || !victim.isBlocking()) {
			return InteractionResult.PASS;
		}
		if (cfg.protectTeam && Friends.isTeammate(entity)) {
			return InteractionResult.PASS;
		}

		ItemStack held = player.getMainHandItem();
		if (Weapons.isAxe(held) || !triggers(held, cfg)) {
			return InteractionResult.PASS;
		}
		// A mace smash from a fall is Auto Mace's job, do not turn it into an axe hit.
		if (Weapons.isMace(held) && player.fallDistance > 1.5) {
			return InteractionResult.PASS;
		}

		Inventory inventory = player.getInventory();
		int axeSlot = Weapons.findHotbar(inventory, Weapons::isAxe);
		if (axeSlot < 0) {
			return InteractionResult.PASS;
		}

		originalSlot = inventory.getSelectedSlot();
		running = true;
		try {
			inventory.setSelectedSlot(axeSlot);
			mc.gameMode.attack(player, victim);
		} finally {
			running = false;
		}
		player.swing(InteractionHand.MAIN_HAND);

		if (cfg.shieldSwapBack) {
			if (cfg.shieldDelay <= 0) {
				inventory.setSelectedSlot(originalSlot);
			} else {
				ticksLeft = cfg.shieldDelay;
			}
		}
		return InteractionResult.FAIL;
	}

	/** End of a client tick: puts the old slot back after the configured delay. */
	public static void endTick(Minecraft mc) {
		if (ticksLeft < 0) {
			return;
		}
		if (mc.player == null) {
			ticksLeft = -1;
			return;
		}
		if (--ticksLeft <= 0) {
			mc.player.getInventory().setSelectedSlot(originalSlot);
			ticksLeft = -1;
		}
	}

	private static boolean triggers(ItemStack held, PlutoConfig cfg) {
		if (Weapons.isSword(held)) {
			return cfg.shieldSword;
		}
		if (Weapons.isMace(held)) {
			return cfg.shieldMace;
		}
		return cfg.shieldAny;
	}
}
