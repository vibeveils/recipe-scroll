package dev.recipescroll;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;

public final class RecipeScrollClient implements ClientModInitializer {
	private KeyMapping searchKey;

	/** True while the key that opened the search is still held, so its letter isn't typed into the box. */
	private boolean holdingShortcut;

	@Override
	public void onInitializeClient() {
		searchKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.recipescroll.search", InputConstants.KEY_R, KeyMapping.Category.INVENTORY));

		ClientTickEvents.END_CLIENT_TICK.register(this::openFromWorld);
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof AbstractRecipeBookScreen<?> bookScreen) {
				attach(bookScreen);
			}
		});
	}

	private void openFromWorld(Minecraft client) {
		boolean pressed = false;

		while (searchKey.consumeClick()) {
			pressed = true;
		}

		// Creative has no recipe book in its inventory, and mounts with a chest open their own screen.
		if (!pressed || client.player == null || client.gui.screen() != null || client.player.isSpectator()
				|| client.player.hasInfiniteMaterials() || client.gameMode.isServerControlledInventory()) {
			return;
		}

		boolean held = searchKey.isDown();
		client.getTutorial().onOpenInventory();
		client.gui.setScreen(new InventoryScreen(client.player));

		if (client.gui.screen() instanceof AbstractRecipeBookScreen<?> screen) {
			holdingShortcut = held;
			new BookControls(screen).focusSearch();
		}
	}

	/** Fabric's per-screen events are reset whenever a screen is (re)initialised, so this never doubles up. */
	private void attach(AbstractRecipeBookScreen<?> bookScreen) {
		BookControls controls = new BookControls(bookScreen);
		holdingShortcut = false;

		ScreenMouseEvents.allowMouseScroll(bookScreen).register(
				(screen, mouseX, mouseY, horizontal, vertical) -> !controls.scroll(mouseX, mouseY, vertical));

		ScreenKeyboardEvents.allowKeyPress(bookScreen).register((screen, event) -> allowKeyPress(controls, event));

		ScreenKeyboardEvents.allowKeyRelease(bookScreen).register((screen, event) -> {
			holdingShortcut = false;
			return true;
		});

		ScreenKeyboardEvents.allowCharType(bookScreen).register((screen, event) -> !holdingShortcut);
	}

	private boolean allowKeyPress(BookControls controls, KeyEvent event) {
		boolean ctrlF = event.key() == InputConstants.KEY_F && event.hasControlDown();
		// While typing, the plain key has to stay an ordinary letter.
		boolean shortcut = ctrlF || searchKey.matches(event) && (holdingShortcut || !controls.isSearchFocused());

		if (!shortcut) {
			holdingShortcut = false;
			return true;
		}

		if (!holdingShortcut) {
			holdingShortcut = true;
			controls.focusSearch();
		}

		return false;
	}
}
