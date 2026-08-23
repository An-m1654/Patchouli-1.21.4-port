package vazkii.patchouli.client.book.template.variable;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.JsonOps;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.Ingredient;

import vazkii.patchouli.api.IVariableSerializer;
import vazkii.patchouli.common.util.ItemStackUtil;

import java.util.List;

public class IngredientVariableSerializer implements IVariableSerializer<Ingredient> {
    private JsonArray listToJsonArray(List<? extends JsonElement> list) {
        JsonArray array = new JsonArray();
        for (JsonElement element : list) {
            array.add(element);
        }
        return array;
    }

	@Override
	public Ingredient fromJson(JsonElement json, HolderLookup.Provider registries) {
        if (json.isJsonObject() && json.getAsJsonObject().has("tag")) {
            JsonElement tag = json.getAsJsonObject().get("tag");
            json = tag.isJsonArray() ? listToJsonArray(tag.getAsJsonArray().asList().stream().map(jsonElement -> new JsonPrimitive(("#" + jsonElement.getAsString()))).toList()) : new JsonPrimitive("#" + tag.getAsJsonPrimitive().getAsString());
        }
//		return (json.isJsonPrimitive()) ? ItemStackUtil.loadIngredientFromString(json.getAsString(), registries) : Ingredient.CODEC.parse(registries.createSerializationContext(JsonOps.INSTANCE), json).result().orElseThrow();
        return Ingredient.CODEC.parse(registries.createSerializationContext(JsonOps.INSTANCE), json).result().orElseThrow();
	}

	@Override
	public JsonElement toJson(Ingredient stack, HolderLookup.Provider registries) {
		return Ingredient.CODEC.encodeStart(registries.createSerializationContext(JsonOps.INSTANCE), stack).result().orElseThrow();
	}
}
