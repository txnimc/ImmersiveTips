package toni.immersivetips.api;

import toni.immersivemessages.api.ImmersiveMessage;
import toni.immersivetips.foundation.ImmersiveTip;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Called on the client whenever the tips are (re)loaded: add tips from code. Register with {@link #register}.
 */
@FunctionalInterface
public interface CollectTips {
    List<CollectTips> LISTENERS = new CopyOnWriteArrayList<>();

    void onCollectTips(CollectTipsContext tips);

    static void register(CollectTips listener) {
        LISTENERS.add(listener);
    }

    static void fire(CollectTipsContext context) {
        for (CollectTips listener : LISTENERS) listener.onCollectTips(context);
    }

    class CollectTipsContext {
        List<ImmersiveTip> tips;

        public CollectTipsContext(List<ImmersiveTip> tips) {
            this.tips = tips;
        }

        /** A tip with fixed text. Returns its message, to restyle it. */
        public ImmersiveMessage createTip(String title, String literal) {
            return add(new ImmersiveTip(title, literal));
        }

        public ImmersiveMessage createTip(String title, String literal, float duration) {
            return add(new ImmersiveTip(title, literal, duration));
        }

        /** A tip whose text is a translation key. */
        public ImmersiveMessage createTranslatedTip(String title, String translationKey) {
            return add(ImmersiveTip.translated(title, translationKey, 15f));
        }

        public ImmersiveMessage createTranslatedTip(String title, String translationKey, float duration) {
            return add(ImmersiveTip.translated(title, translationKey, duration));
        }

        /** A tip you built yourself (priority, multiplier...). */
        public ImmersiveMessage add(ImmersiveTip tip) {
            tips.add(tip);
            return tip.getMessage();
        }
    }
}
