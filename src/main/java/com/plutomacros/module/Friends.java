package com.plutomacros.module;

import com.plutomacros.config.PlutoConfig;
import com.plutomacros.gui.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Friends: mark players as a teammate or an enemy.
 *
 * <p>Teammates get a glowing outline in the colour you pick, enemies a very dark red one. This is only
 * drawn on your own screen. Players are remembered by name, so the marks stay between servers and sessions.
 */
public final class Friends {
	public static final int NONE = 0;
	public static final int TEAM = 1;
	public static final int ENEMY = 2;

	/** Very dark red, used for enemies. */
	public static final int ENEMY_COLOR = 0x7A0000;

	private Friends() {
	}

	public static int status(String name) {
		Integer v = PlutoConfig.get().friends.get(name.toLowerCase(Locale.ROOT));
		return v == null ? NONE : v;
	}

	public static void set(String name, int status) {
		PlutoConfig cfg = PlutoConfig.get();
		if (status == NONE) {
			cfg.friends.remove(name.toLowerCase(Locale.ROOT));
		} else {
			cfg.friends.put(name.toLowerCase(Locale.ROOT), status);
		}
		PlutoConfig.save();
	}

	/** The mark on this entity (always NONE for anything that is not another player). */
	public static int statusOf(Entity entity) {
		if (!(entity instanceof Player player) || !PlutoConfig.get().friendsEnabled) {
			return NONE;
		}
		if (player == Minecraft.getInstance().player) {
			return NONE;
		}
		return status(player.getName().getString());
	}

	public static boolean isTeammate(Entity entity) {
		return statusOf(entity) == TEAM;
	}

	/** RGB glow colour for this entity, or -1 when it should not glow. */
	public static int glowColor(Entity entity) {
		int s = statusOf(entity);
		PlutoConfig cfg = PlutoConfig.get();
		if (s == TEAM && cfg.glowTeam) {
			return Theme.accentAt(cfg.friendColor) & 0xFFFFFF;
		}
		if (s == ENEMY && cfg.glowEnemy) {
			return ENEMY_COLOR;
		}
		return -1;
	}

	/** Names of everyone in the server's player list (not only people near you), without yourself. */
	public static List<String> onlineNames() {
		List<String> out = new ArrayList<>();
		Minecraft mc = Minecraft.getInstance();
		ClientPacketListener connection = mc.getConnection();
		if (connection == null) {
			return out;
		}
		String self = mc.player == null ? "" : mc.player.getName().getString();
		for (PlayerInfo info : connection.getOnlinePlayers()) {
			String name = info.getProfile().name();
			if (name != null && !name.isEmpty() && !name.equals(self)) {
				out.add(name);
			}
		}
		out.sort(String.CASE_INSENSITIVE_ORDER);
		return out;
	}
}
