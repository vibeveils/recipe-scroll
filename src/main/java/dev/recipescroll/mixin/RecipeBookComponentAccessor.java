package dev.recipescroll.mixin;

import java.util.List;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import net.minecraft.client.gui.screens.recipebook.RecipeBookTabButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(RecipeBookComponent.class)
public interface RecipeBookComponentAccessor {
	@Accessor("recipeBookPage")
	RecipeBookPage recipescroll$getPage();

	@Accessor("searchBox")
	EditBox recipescroll$getSearchBox();

	@Accessor("tabButtons")
	List<RecipeBookTabButton> recipescroll$getTabs();

	@Accessor("selectedTab")
	RecipeBookTabButton recipescroll$getSelectedTab();

	@Invoker("getXOrigin")
	int recipescroll$getLeft();

	@Invoker("getYOrigin")
	int recipescroll$getTop();
}
