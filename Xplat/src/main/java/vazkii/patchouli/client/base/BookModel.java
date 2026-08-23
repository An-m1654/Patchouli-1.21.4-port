package vazkii.patchouli.client.base;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemModels;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.*;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4fc;
import vazkii.patchouli.api.PatchouliAPI;
import vazkii.patchouli.common.book.Book;
import vazkii.patchouli.common.item.ItemModBook;

import java.util.List;
import java.util.function.Function;

public class BookModel implements ItemModel {
	private final ItemModel original;

	public BookModel(ItemModel original/*, Function<ResourceLocation, BakedModel> modelGetter*/) {
		this.original = original;

//		this.itemHandler = new ItemOverrides(DummyModelBaker.INSTANCE, null, Collections.emptyList()) {
//			@Override
//			public BakedModel resolve(@NotNull BakedModel original, @NotNull ItemStack stack,
//					@Nullable ClientLevel world, @Nullable LivingEntity entity, int seed) {
//				Book book = ItemModBook.getBook(stack);
//				if (book != null) {
//					return modelGetter.apply(book.model);
//				}
//				return original;
//			}
//		};
	}

    @Override
    public void update(ItemStackRenderState itemStackRenderState, ItemStack itemStack, ItemModelResolver itemModelResolver, ItemDisplayContext itemDisplayContext, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity, int i) {
        Book book = ItemModBook.getBook(itemStack);
        ItemModel model;
        if (book == null) {
            model = original;
        } else {
            model = Minecraft.getInstance().getModelManager().getItemModel(book.model);
        }
        model.update(itemStackRenderState, itemStack, itemModelResolver, itemDisplayContext, clientLevel, livingEntity, i);
    }

//	@NotNull
//	@Override
//	public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource rand) {
//		return original.getQuads(state, side, rand);
//	}
//
//	@Override
//	public boolean useAmbientOcclusion() {
//		return original.useAmbientOcclusion();
//	}
//
//	@Override
//	public boolean isGui3d() {
//		return original.isGui3d();
//	}
//
//	@Override
//	public boolean usesBlockLight() {
//		return original.usesBlockLight();
//	}
//
//	@NotNull
//	@Override
//	public TextureAtlasSprite getParticleIcon() {
//		return original.getParticleIcon();
//	}
//
//	@Override
//	public ItemTransforms getTransforms() {
//		return original.getTransforms();
//	}

    public record Unbaked(ItemModel.Unbaked base) implements ItemModel.Unbaked {
        public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(PatchouliAPI.MOD_ID, "book");
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            ItemModels.CODEC.fieldOf("base").forGetter(Unbaked::base)
        ).apply(inst, Unbaked::new));

        @Override
        public MapCodec<? extends ItemModel.Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext bakingContext) {
            return new BookModel(base().bake(bakingContext));
        }

        @Override
        public void resolveDependencies(Resolver resolver) {
            base().resolveDependencies(resolver);
        }
    }

//	private static class DummyModelBaker implements ModelBaker {
//		static ModelBaker INSTANCE = new DummyModelBaker();
//
//		// soft implement IModelBakerExtension
//		public Function<Material, TextureAtlasSprite> getModelTextureGetter() {
//			return null;
//		}
//
//		// soft implement IModelBakerExtension
//		public BakedModel bake(ResourceLocation location, ModelState state, Function<Material, TextureAtlasSprite> sprites) {
//			return null;
//		}
//
//		// soft implement IModelBakerExtension
//		public BakedModel bakeUncached(UnbakedModel model, ModelState state, Function<Material, TextureAtlasSprite> sprites) {
//			return null;
//		}
//
//		// soft implement IModelBakerExtension
//		public UnbakedModel getTopLevelModel(ModelResourceLocation location) {
//			return null;
//		}
//
//		@Nullable
//		@Override
//		public BakedModel bake(ResourceLocation resourceLocation, ModelState modelState) {
//			return null;
//		}
//	}
}
