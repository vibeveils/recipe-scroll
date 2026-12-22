package dev.recipescroll.mixin;

import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(RecipeBookPage.class)
public interface RecipeBookPageAccessor {
	@Accessor("currentPage")
	int recipescroll$getCurrentPage();

	@Accessor("currentPage")
	void recipescroll$setCurrentPage(int page);

	@Accessor("totalPages")
	int recipescroll$getTotalPages();

	@Accessor("overlay")
	OverlayRecipeComponent recipescroll$getOverlay();

	@Invoker("updateButtonsForPage")
	void recipescroll$refresh();
}
