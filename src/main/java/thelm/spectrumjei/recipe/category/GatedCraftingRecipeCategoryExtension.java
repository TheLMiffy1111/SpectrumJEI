package thelm.spectrumjei.recipe.category;

import java.util.List;

import de.dafuqs.revelationary.api.advancements.AdvancementHelper;
import de.dafuqs.spectrum.recipe.crafting.GatedCraftingRecipe;
import de.dafuqs.spectrum.recipe.crafting.ShapedGatedCraftingRecipe;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

public class GatedCraftingRecipeCategoryExtension implements ICraftingCategoryExtension<GatedCraftingRecipe> {

	public static final Component HIDDEN_LINE_1 = Component.translatable("container.spectrum.rei.pedestal_crafting.recipe_not_unlocked_line_1");
	public static final Component HIDDEN_LINE_2 = Component.translatable("container.spectrum.rei.pedestal_crafting.recipe_not_unlocked_line_2");
	public static final Component SECRET = Component.translatable("container.spectrum.rei.pedestal_crafting.secret_recipe");
	public static final Component SECRET_HINT = Component.translatable("container.spectrum.rei.pedestal_crafting.secret_recipe.hint");

	public boolean isUnlocked(RecipeHolder<GatedCraftingRecipe> recipeHolder) {
		return hasAdvancement(recipeHolder.value().getRequiredAdvancement().orElse(null));
	}

	public boolean isSecret(RecipeHolder<GatedCraftingRecipe> recipeHolder) {
		return !hasAdvancement(recipeHolder.value().getRevealSecretAdvancement().orElse(null));
	}

	public boolean isVisible(RecipeHolder<GatedCraftingRecipe> recipeHolder) {
		return isUnlocked(recipeHolder) && !isSecret(recipeHolder);
	}

	@Override
	public int getWidth(RecipeHolder<GatedCraftingRecipe> recipeHolder) {
		return recipeHolder.value() instanceof ShapedGatedCraftingRecipe shapedRecipe ? shapedRecipe.getWidth() : 0;
	}

	@Override
	public int getHeight(RecipeHolder<GatedCraftingRecipe> recipeHolder) {
		return recipeHolder.value() instanceof ShapedGatedCraftingRecipe shapedRecipe ? shapedRecipe.getHeight() : 0;
	}

	@Override
	public void setRecipe(RecipeHolder<GatedCraftingRecipe> recipeHolder, IRecipeLayoutBuilder builder, ICraftingGridHelper craftingGridHelper, IFocusGroup focuses) {
		boolean visible = isVisible(recipeHolder);
		GatedCraftingRecipe recipe = recipeHolder.value();
		ItemStack resultItem = recipe.getResultItem(registryAccess());
		if(visible) {
			int width = getWidth(recipeHolder);
			int height = getHeight(recipeHolder);
			craftingGridHelper.createAndSetOutputs(builder, List.of(resultItem));
			craftingGridHelper.createAndSetIngredients(builder, recipe.getIngredients(), width, height);
		}
		else {
			builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT).addItemStack(resultItem);
			IIngredientAcceptor<?> acceptor = builder.addInvisibleIngredients(RecipeIngredientRole.INPUT);
			for(Ingredient ingredient : recipe.getIngredients()) {
				acceptor.addIngredients(ingredient);
			}
		}
		builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT).addItemStacks(recipe.getAdditionalResults());
	}

	@Override
	public void drawInfo(RecipeHolder<GatedCraftingRecipe> recipeHolder, int recipeWidth, int recipeHeight, GuiGraphics guiGraphics, double mouseX, double mouseY) {
		Font font = font();
		if(!isUnlocked(recipeHolder)) {
			guiGraphics.drawString(font, HIDDEN_LINE_1, 116 / 2 - font.width(HIDDEN_LINE_1) / 2, 54 / 2 - 9, 0x3F3F3F, false);
			guiGraphics.drawString(font, HIDDEN_LINE_2, 116 / 2 - font.width(HIDDEN_LINE_2) / 2, 54 / 2 + 1, 0x3F3F3F, false);
		}
		else if(isSecret(recipeHolder)) {
			if(recipeHolder.value().getSecretHintText(recipeHolder.id()) == null) {
				guiGraphics.drawString(font, SECRET, 116 / 2 - font.width(SECRET) / 2, 54 / 2 - 4, 0x3F3F3F, false);
			}
			else {
				Component hintComponent = recipeHolder.value().getSecretHintText(recipeHolder.id());
				guiGraphics.drawString(font, SECRET_HINT, 116 / 2 - font.width(SECRET_HINT) / 2, 54 / 2 - 9, 0x3F3F3F, false);
				guiGraphics.drawString(font, hintComponent, 116 / 2 - font.width(hintComponent) / 2, 54 / 2 + 1, 0x3F3F3F, false);
			}
		}
	}

	public boolean hasAdvancement(ResourceLocation advancement) {
		return advancement == null || AdvancementHelper.hasAdvancementClient(advancement);
	}

	public RegistryAccess registryAccess() {
		return Minecraft.getInstance().level.registryAccess();
	}

	public Font font() {
		return Minecraft.getInstance().font;
	}
}
