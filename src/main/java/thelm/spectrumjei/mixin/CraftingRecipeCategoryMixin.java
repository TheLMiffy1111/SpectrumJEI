package thelm.spectrumjei.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.sugar.Local;

import de.dafuqs.spectrum.recipe.crafting.GatedCraftingRecipe;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import mezz.jei.library.plugins.vanilla.crafting.CraftingRecipeCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import thelm.spectrumjei.recipe.category.GatedCraftingRecipeCategoryExtension;

@Mixin(CraftingRecipeCategory.class)
public abstract class CraftingRecipeCategoryMixin {

	// Cancel the recipe arrow when hidden
	@SuppressWarnings("rawtypes")
	@Inject(method = "createRecipeExtras", at = @At(value = "INVOKE", target = "Lmezz/jei/api/gui/widgets/IRecipeExtrasBuilder;addRecipeArrowWidget()Lmezz/jei/api/gui/widgets/IDrawableWidget;"), cancellable = true, require = 0)
	private void spectrumjei$wrapCreateRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<CraftingRecipe> recipeHolder, IFocusGroup focuses, CallbackInfo ci, @Local ICraftingCategoryExtension<?> recipeExtension) {
		if(recipeExtension instanceof GatedCraftingRecipeCategoryExtension gatedRecipeExtension && !gatedRecipeExtension.isVisible((RecipeHolder)recipeHolder)) {
			ci.cancel();
		}
	}
}
