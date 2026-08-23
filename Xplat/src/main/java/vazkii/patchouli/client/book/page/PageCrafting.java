package vazkii.patchouli.client.book.page;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.recipebook.PlaceRecipeHelper;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.display.*;
import net.minecraft.world.level.Level;

import vazkii.patchouli.client.book.gui.GuiBook;
import vazkii.patchouli.client.book.page.abstr.PageDoubleRecipeRegistry;

import java.util.List;

public class PageCrafting extends PageDoubleRecipeRegistry<Recipe<?>, RecipeDisplay> {

	public PageCrafting() {
		super(RecipeType.CRAFTING, RecipeDisplay.class);
	}

	@Override
	protected void drawRecipe(GuiGraphics graphics, RecipeDisplay recipe, ContextMap context, int recipeX, int recipeY, int mouseX, int mouseY, boolean second) {
		Level level = Minecraft.getInstance().level;
		if (level == null) {
			return;
		}

		RenderSystem.enableBlend();
		graphics.blit(
            RenderType::guiTextured,
            book.craftingTexture,
            recipeX - 2, recipeY - 2,
            0, 0,
            100, 62,
            128, 256
        );

		boolean shaped = recipe instanceof ShapedRecipe;
		if (!shaped) {
			int iconX = recipeX + 62;
			int iconY = recipeY + 2;
			graphics.blit(RenderType::guiTextured,
                book.craftingTexture,
                iconX, iconY,
                0, 64,
                11, 11,
                128, 256);
			if (parent.isMouseInRelativeRange(mouseX, mouseY, iconX, iconY, 11, 11)) {
				parent.setTooltip(Component.translatable("patchouli.gui.lexicon.shapeless"));
			}
		}

		parent.drawCenteredStringNoShadow(graphics, getTitle(second).getVisualOrderText(), GuiBook.PAGE_WIDTH / 2, recipeY - 10, book.headerColor);

        int width;
        int height;
        SlotDisplay result;
        List<SlotDisplay> ingredients;
        SlotDisplay craftingStation;
        switch (recipe) {
            case ShapedCraftingRecipeDisplay shapedDisplay -> {
                ingredients = shapedDisplay.ingredients();
                result = shapedDisplay.result();
                craftingStation = shapedDisplay.craftingStation();
                width = shapedDisplay.width();
                height = shapedDisplay.height();
            }
            case ShapelessCraftingRecipeDisplay shapelessDisplay -> {
                ingredients = shapelessDisplay.ingredients();
                result = shapelessDisplay.result();
                craftingStation = shapelessDisplay.craftingStation();
                width = height = 3;
            }
            case null, default -> {
                return;
            }
        }

        PlaceRecipeHelper.placeRecipe(3, 3, width, height, ingredients, (item, slot, x, y) -> {
            parent.renderItemStack(graphics, recipeX + x * 19 + 3, recipeY + y * 19 + 3, mouseX, mouseY, item.resolveForFirstStack(context));
        });

		parent.renderItemStack(graphics, recipeX + 79, recipeY + 22, mouseX, mouseY, result.resolveForFirstStack(context));

//		NonNullList<Ingredient> ingredients = recipe.getIngredients();
//		int wrap = 3;
//		if (shaped) {
//			wrap = ((ShapedRecipe) recipe).getWidth();
//		}
//
//		for (int i = 0; i < ingredients.size(); i++) {
//			parent.renderIngredient(graphics, recipeX + (i % wrap) * 19 + 3, recipeY + (i / wrap) * 19 + 3, mouseX, mouseY, ingredients.get(i));
//		}

		parent.renderItemStack(graphics, recipeX + 79, recipeY + 41, mouseX, mouseY, craftingStation.resolveForFirstStack(context));
	}

	@Override
	protected int getRecipeHeight() {
		return 78;
	}

//	@Override
//	protected ItemStack getRecipeOutput(Level level, RecipeDisplay recipe) {
//		if (recipe == null || level == null) {
//			return ItemStack.EMPTY;
//		}
//		return recipe.getResultItem(level.registryAccess());
//	}

}
