package dev.recipescroll.mixin;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RecipeBookComponent.class)
public interface RecipeBookComponentAccessor {
	@Accessor("recipeBookPage")
	RecipeBookPage recipescroll$getPage();

	@Accessor("searchBox")
	EditBox recipescroll$getSearchBox();

	@Accessor("tabBar")
	TabNavigationBar recipescroll$getTabBar();

	@Accessor("overlay")
	OverlayRecipeComponent recipescroll$getOverlay();
}
