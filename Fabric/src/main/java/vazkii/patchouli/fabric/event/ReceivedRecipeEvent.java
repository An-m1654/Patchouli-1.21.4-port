package vazkii.patchouli.fabric.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.InteractionResult;

public interface ReceivedRecipeEvent {
    Event<ReceivedRecipeEvent> RECEIVED = EventFactory.createArrayBacked(
        ReceivedRecipeEvent.class,
        receivedRecipeEvents -> () -> {
            for (ReceivedRecipeEvent event : receivedRecipeEvents) {
                InteractionResult result = event.interact();

                if (result != InteractionResult.PASS) {
                    return result;
                }
            }

            return InteractionResult.PASS;
        });

    InteractionResult interact();
}
