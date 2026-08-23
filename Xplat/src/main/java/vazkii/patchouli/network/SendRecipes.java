package vazkii.patchouli.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import vazkii.patchouli.api.PatchouliAPI;

import java.util.ArrayList;
import java.util.Collection;

public record SendRecipes(Collection<RecipeHolder<?>> recipes) implements CustomPacketPayload {
    public static final ResourceLocation SEND_RECIPES_PAYLOAD_ID = ResourceLocation.fromNamespaceAndPath(PatchouliAPI.MOD_ID, "send_recipes");
    public static final Type<SendRecipes> TYPE = new Type<>(SEND_RECIPES_PAYLOAD_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, SendRecipes> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.collection(
            ArrayList::new,
            RecipeHolder.STREAM_CODEC
        ),
        SendRecipes::recipes,
        SendRecipes::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
