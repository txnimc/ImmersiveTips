package toni.immersivetips.api;

import toni.immersivemessages.api.ImmersiveMessage;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Called on the client when a tip's message is first built: restyle it. Register with {@link #register}. */
@FunctionalInterface
public interface ModifyTip {
    List<ModifyTip> LISTENERS = new CopyOnWriteArrayList<>();

    void onTipCreate(ImmersiveMessage tip);

    static void register(ModifyTip listener) {
        LISTENERS.add(listener);
    }

    static void fire(ImmersiveMessage tip) {
        for (ModifyTip listener : LISTENERS) listener.onTipCreate(tip);
    }
}
