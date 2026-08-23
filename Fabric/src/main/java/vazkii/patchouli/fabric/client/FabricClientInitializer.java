package vazkii.patchouli.fabric.client;

import com.mojang.serialization.MapCodec;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModels;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.client.telemetry.events.WorldLoadEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import vazkii.patchouli.api.PatchouliAPI;
import vazkii.patchouli.client.base.BookModel;
import vazkii.patchouli.client.base.ClientAdvancements;
import vazkii.patchouli.client.base.ClientTicker;
import vazkii.patchouli.client.base.PersistentData;
import vazkii.patchouli.client.book.BookContentResourceListenerLoader;
import vazkii.patchouli.client.book.ClientBookRegistry;
import vazkii.patchouli.client.handler.BookRightClickHandler;
import vazkii.patchouli.client.handler.MultiblockVisualizationHandler;
import vazkii.patchouli.common.item.ItemModBook;
import vazkii.patchouli.fabric.event.ReceivedRecipeEvent;
import vazkii.patchouli.fabric.network.FabricAskForRecipes;
import vazkii.patchouli.fabric.network.FabricMessageOpenBookGui;
import vazkii.patchouli.fabric.network.FabricMessageReloadBookContents;
import vazkii.patchouli.fabric.network.FabricSendRecipes;
import vazkii.patchouli.network.MessageOpenBookGui;
import vazkii.patchouli.network.MessageReloadBookContents;
import vazkii.patchouli.network.SendRecipes;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class FabricClientInitializer implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientBookRegistry.INSTANCE.init();
		PersistentData.setup();
		ClientTickEvents.END_CLIENT_TICK.register(ClientTicker::endClientTick);
		HudRenderCallback.EVENT.register(BookRightClickHandler::onRenderHUD);
		UseBlockCallback.EVENT.register(BookRightClickHandler::onRightClick);
		UseBlockCallback.EVENT.register(MultiblockVisualizationHandler::onPlayerInteract);
		ClientTickEvents.END_CLIENT_TICK.register(MultiblockVisualizationHandler::onClientTick);
		HudRenderCallback.EVENT.register(MultiblockVisualizationHandler::onRenderHUD);
		ClientPlayNetworking.registerGlobalReceiver(MessageOpenBookGui.TYPE, FabricMessageOpenBookGui::handle);
		ClientPlayNetworking.registerGlobalReceiver(MessageReloadBookContents.TYPE, FabricMessageReloadBookContents::handle);

        ClientPlayNetworking.registerGlobalReceiver(SendRecipes.TYPE, FabricSendRecipes::handle);

        ReceivedRecipeEvent.RECEIVED.register(() -> {
            ClientAdvancements.onClientPacket();
            return InteractionResult.SUCCESS;
        });

//		ModelLoadingPlugin.register(pluginContext -> {
//			for (Book book : BookRegistry.INSTANCE.books.values()) {
//				PatchouliAPI.LOGGER.info("Adding model {}", book.model);
//				pluginContext.addModels(book.model);
//			}
//
//			pluginContext.modifyModelAfterBake().register(
//					(oldModel, ctx) -> {
//						if (PatchouliItems.BOOK_ID.equals(ctx.id()) // checks namespace and path
//								&& ctx().equals("inventory")
//								&& oldModel != null) {
//							return new BookModel(oldModel, (model) -> Minecraft.getInstance().getModelManager().getModel(model));
//						}
//						return oldModel;
//					}
//			);
//		});

        ItemModels.ID_MAPPER.put(BookModel.Unbaked.ID, BookModel.Unbaked.MAP_CODEC);
        record CompletionItemProperty(ItemStack stack) implements RangeSelectItemModelProperty {
            public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(PatchouliAPI.MOD_ID, "completion");
            public static final MapCodec<CompletionItemProperty> MAP_CODEC = MapCodec.unit(new CompletionItemProperty(
                ItemStack.EMPTY
            ));
            @Override
            public float get(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity, int i) {
                return ItemModBook.getCompletion(itemStack);
            }

            @Override
            public @NotNull MapCodec<? extends RangeSelectItemModelProperty> type() {
                return MAP_CODEC;
            }
        }
//		ItemProperties.register(PatchouliItems.BOOK,
//				ResourceLocation.fromNamespaceAndPath(PatchouliAPI.MOD_ID, "completion"),
//				(stack, world, entity, seed) -> ItemModBook.getCompletion(stack));
        RangeSelectItemModelProperties.ID_MAPPER.put(ResourceLocation.fromNamespaceAndPath(PatchouliAPI.MOD_ID, "completion"), CompletionItemProperty.MAP_CODEC);

		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new IdentifiableResourceReloadListener() {
            private static final ResourceLocation id = ResourceLocation.fromNamespaceAndPath(PatchouliAPI.MOD_ID, "resource_pack_books");

			@Override
			public @NotNull CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager manager, Executor backgroundExecutor, Executor gameExecutor) {
				return BookContentResourceListenerLoader.INSTANCE.reload(barrier, manager, backgroundExecutor, gameExecutor);
			}

			@Override
			public ResourceLocation getFabricId() {
				return id;
			}
		});
		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
			private static final ResourceLocation id = ResourceLocation.fromNamespaceAndPath(PatchouliAPI.MOD_ID, "reload_hook");

			@Override
			public ResourceLocation getFabricId() {
				return id;
			}

			@Override
			public void onResourceManagerReload(ResourceManager manager) {
				if (Minecraft.getInstance().level != null) {
					PatchouliAPI.LOGGER.info("Reloading resource pack-based books");
					ClientBookRegistry.INSTANCE.reload();
				} else {
					PatchouliAPI.LOGGER.debug("Not reloading resource pack-based books as client world is missing");
				}
			}
		});
	}
}
