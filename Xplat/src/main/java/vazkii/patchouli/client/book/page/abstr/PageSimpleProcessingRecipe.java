package vazkii.patchouli.client.book.page.abstr;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;

import vazkii.patchouli.client.book.gui.GuiBook;

public abstract class PageSimpleProcessingRecipe<T extends Recipe<?>, D extends RecipeDisplay> extends PageDoubleRecipeRegistry<T, D> {

	public PageSimpleProcessingRecipe(RecipeType<T> recipeType, Class<D> displayClass) {
		super(recipeType, displayClass);
	}

	@Override
	protected void drawRecipe(GuiGraphics graphics, D recipe, ContextMap context, int recipeX, int recipeY, int mouseX, int mouseY, boolean second) {
		Level level = Minecraft.getInstance().level;
		if (level == null) {
			return;
		}

		RenderSystem.enableBlend();
		graphics.blit(
            RenderType::guiTextured,
            book.craftingTexture,
            recipeX, recipeY,
            11, 71,
            96, 24,
            128, 256
        );
		parent.drawCenteredStringNoShadow(graphics, getTitle(second).getVisualOrderText(), GuiBook.PAGE_WIDTH / 2, recipeY - 10, book.headerColor);

		parent.renderItemStack(graphics, recipeX + 4, recipeY + 4, mouseX, mouseY, getIngredient(recipe).resolveForFirstStack(context));
		parent.renderItemStack(graphics, recipeX + 40, recipeY + 4, mouseX, mouseY, recipe.craftingStation().resolveForFirstStack(context));
		parent.renderItemStack(graphics, recipeX + 76, recipeY + 4, mouseX, mouseY, recipe.result().resolveForFirstStack(context));
	}

//	@Override
//	protected ItemStack getRecipeOutput(Level level, T recipe) {
//		if (recipe == null || level == null) {
//			return ItemStack.EMPTY;
//		}
//
//		return recipe.getResultItem(level.registryAccess());
//	}

	@Override
	protected int getRecipeHeight() {
		return 45;
	}

    protected abstract SlotDisplay getIngredient(D display);
}
