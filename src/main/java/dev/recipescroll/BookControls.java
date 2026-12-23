package dev.recipescroll;

import com.mojang.blaze3d.platform.InputConstants;
import dev.recipescroll.mixin.AbstractRecipeBookScreenAccessor;
import dev.recipescroll.mixin.ImageButtonAccessor;
import dev.recipescroll.mixin.RecipeBookComponentAccessor;
import dev.recipescroll.mixin.RecipeBookPageAccessor;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;

/** Search and wheel controls for the recipe book of one open screen. */
final class BookControls {
	private final AbstractRecipeBookScreen<?> screen;
	private final RecipeBookComponent<?> book;
	private final RecipeBookComponentAccessor access;
	private final WheelSteps pageWheel = new WheelSteps();
	private final WheelSteps tabWheel = new WheelSteps();

	BookControls(AbstractRecipeBookScreen<?> screen) {
		this.screen = screen;
		this.book = ((AbstractRecipeBookScreenAccessor) screen).recipescroll$getBook();
		this.access = (RecipeBookComponentAccessor) book;
	}

	boolean isSearchFocused() {
		EditBox searchBox = access.recipescroll$getSearchBox();
		return book.isVisible() && searchBox != null && searchBox.isFocused();
	}

	/** Opens the book if needed, focuses the search box and selects its text so typing replaces it. */
	void focusSearch() {
		if (!book.isVisible()) {
			openBook();
		}

		EditBox searchBox = access.recipescroll$getSearchBox();

		if (!book.isVisible() || searchBox == null) {
			return;
		}

		// Focus runs screen -> book -> search box; keys only arrive if the whole chain is set.
		book.closeOverlay();
		book.setFocused(searchBox);
		screen.setFocused(book);
		searchBox.moveCursorToStart(false);
		searchBox.moveCursorToEnd(true);
	}

	/** Presses the game's own book button, so the screen also shifts its layout as usual. */
	private void openBook() {
		for (AbstractWidget widget : Screens.getWidgets(screen)) {
			if (widget instanceof ImageButton button
					&& ((ImageButtonAccessor) button).recipescroll$getSprites() == RecipeBookComponent.RECIPE_BUTTON_SPRITES) {
				button.onPress(keyPress());

				// The inventory ignores the next mouse release after its book button is used. No mouse
				// button was involved here, so use that up now rather than on the player's next click.
				if (screen instanceof InventoryScreen && screen.getMenu().getCarried().isEmpty()) {
					screen.mouseReleased(new MouseButtonEvent(-1, -1, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)));
				}

				return;
			}
		}
	}

	/** Returns whether the scroll was used by the recipe book. */
	boolean scroll(double mouseX, double mouseY, double vertical) {
		if (vertical == 0 || !book.isVisible()) {
			return false;
		}

		TabNavigationBar tabBar = access.recipescroll$getTabBar();

		for (GuiEventListener child : tabBar.children()) {
			if (child instanceof AbstractWidget tab
					&& contains(tab.getX(), tab.getY(), tab.getWidth(), tab.getHeight(), mouseX, mouseY)) {
				turnTab(tabBar, tabWheel.add(vertical));
				return true;
			}
		}

		if (contains(book.getX(), book.getY(),
				RecipeBookComponent.IMAGE_WIDTH, RecipeBookComponent.IMAGE_HEIGHT, mouseX, mouseY)) {
			turnPage(pageWheel.add(vertical));
			return true;
		}

		return false;
	}

	private void turnPage(int step) {
		RecipeBookPageAccessor page = (RecipeBookPageAccessor) access.recipescroll$getPage();

		// The recipe variants popup belongs to an item on the current page, so stay put while it is open.
		if (step == 0 || access.recipescroll$getOverlay().isVisible()) {
			return;
		}

		int target = page.recipescroll$getCurrentPage() + step;

		if (target >= 0 && target < page.recipescroll$getTotalPages()) {
			page.recipescroll$setCurrentPage(target);
			page.recipescroll$refresh();
		}
	}

	/** Tabs without any unlocked recipes are never added to the bar, so every tab in it can be selected. */
	private void turnTab(TabNavigationBar tabBar, int step) {
		TabButton current = tabBar.currentTabButton();
		int selected = current == null ? -1 : tabBar.children().indexOf(current);
		int target = selected + step;

		// The variants popup belongs to an item in the current tab, so stay put while it is open.
		if (step != 0 && selected >= 0 && target >= 0 && target < tabBar.getTabs().size()
				&& !access.recipescroll$getOverlay().isVisible()) {
			tabBar.selectTab(target, false);
		}
	}

	private static KeyEvent keyPress() {
		return new KeyEvent(InputConstants.KEY_RETURN, 0, 0, false);
	}

	private static boolean contains(int left, int top, int width, int height, double x, double y) {
		return x >= left && x < left + width && y >= top && y < top + height;
	}
}
