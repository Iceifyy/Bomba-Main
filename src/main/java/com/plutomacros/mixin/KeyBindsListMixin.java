package com.plutomacros.mixin;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import org.apache.commons.lang3.ArrayUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.ArrayList;
import java.util.List;

/**
 * Keeps this mod's keys out of the list on the Options > Controls > Key Binds screen, so that screen stays
 * tidy. The keys still work, are still saved, and are changed in the Bomba Client menu.
 *
 * <p>Optional like the other mixins: if a game version changes that screen, the keys simply show up there.
 */
@Mixin(KeyBindsList.class)
public abstract class KeyBindsListMixin {

	@Redirect(
			method = "<init>",
			at = @At(value = "INVOKE", target = "Lorg/apache/commons/lang3/ArrayUtils;clone([Ljava/lang/Object;)[Ljava/lang/Object;"),
			require = 0
	)
	private Object[] plutomacros$hideOwnKeys(Object[] mappings) {
		Object[] copy = ArrayUtils.clone(mappings);
		if (!(copy instanceof KeyMapping[] keys)) {
			return copy;
		}
		List<KeyMapping> kept = new ArrayList<>(keys.length);
		for (KeyMapping key : keys) {
			if (!key.getName().startsWith("key.plutomacros.")) {
				kept.add(key);
			}
		}
		return kept.toArray(new KeyMapping[0]);
	}
}
