package vazkii.patchouli.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import vazkii.patchouli.api.PatchouliAPI;

public record AskForRecipes() implements CustomPacketPayload {
    public static final ResourceLocation ASK_FOR_RECIPES_PAYLOAD_ID = ResourceLocation.fromNamespaceAndPath(PatchouliAPI.MOD_ID, "ask_for_recipes");
    public static final Type<AskForRecipes> TYPE = new Type<>(ASK_FOR_RECIPES_PAYLOAD_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, AskForRecipes> STREAM_CODEC = StreamCodec.unit(new AskForRecipes());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
