package vazkii.patchouli.common.item;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import vazkii.patchouli.api.PatchouliAPI;
import vazkii.patchouli.xplat.IXplatAbstractions;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

public class PatchouliItems {

	public static final Holder<Item> BOOK = IXplatAbstractions.INSTANCE.registerItem("guide_book", ItemModBook::new, properties -> properties.stacksTo(1));

    public static void init() {}
}
