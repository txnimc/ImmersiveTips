package toni.immersivetips.foundation;

import com.google.gson.JsonObject;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import toni.immersivemessages.api.ImmersiveMessage;
import toni.immersivemessages.api.TextAnchor;
import toni.immersivetips.api.ModifyTip;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * One tip. In a resource pack (assets/immersivetips/tips/*.json, lists named immediate / high / medium / low):
 * {"title": "...", "literal": "...", "translate": "a.translation.key", "duration": 15, "multiplier": 5}
 */
public class ImmersiveTip {
    private ImmersiveMessage cachedMessage;

    public String title;
    public String literal = "";
    /** A translation key; when set it wins over {@link #literal}, which is the fallback. */
    public String translate;

    public Priority priority = Priority.LOW;
    /** Seconds on screen. */
    public float duration = 15f;
    /** How many times the tip is shown before it is retired for good; -1 for always. */
    public int multiplier = -1;
    /** Read from the files and kept, not evaluated yet. */
    public String condition = "";

    public ImmersiveTip(String title, String literal) {
        this.title = title;
        this.literal = literal;
    }

    public ImmersiveTip(String title, String literal, float duration) {
        this.title = title;
        this.literal = literal;
        this.duration = duration;
    }

    public static ImmersiveTip translated(String title, String translationKey, float duration) {
        var tip = new ImmersiveTip(title, "", duration);
        tip.translate = translationKey;
        return tip;
    }

    /** From a tip file. Throws on values of the wrong type; the caller reports the file. */
    public static ImmersiveTip fromJson(JsonObject json) {
        var tip = new ImmersiveTip(json.has("title") ? json.get("title").getAsString() : "Tip",
            json.has("literal") ? json.get("literal").getAsString() : "");
        if (json.has("condition")) tip.condition = json.get("condition").getAsString();
        if (json.has("translate")) tip.translate = translationKey(json.get("translate").getAsString());
        if (json.has("duration")) tip.duration = json.get("duration").getAsFloat();
        if (json.has("multiplier")) tip.multiplier = json.get("multiplier").getAsInt();
        tip.priority = json.has("priority") ? Priority.byName(json.get("priority").getAsString()) : Priority.MEDIUM;
        return tip;
    }

    /** The 1.x versions read the key as a resource location and used its path: "minecraft:a.b" means "a.b". */
    public static String translationKey(String value) {
        int colon = value.indexOf(':');
        return colon < 0 ? value : value.substring(colon + 1);
    }

    public ImmersiveMessage getMessage() {
        if (cachedMessage != null)
            return cachedMessage;

        this.cachedMessage = ImmersiveMessage.builder(duration, title)
            .anchor(TextAnchor.BOTTOM_LEFT)
            .wrap()
            .y(0f)
            .size(1f)
            .slideLeft(0.3f)
            .slideOutRight(0.3f)
            .fadeIn(0.5f)
            .fadeOut(0.5f)
            .color(ChatFormatting.GOLD)
            .style(style -> style.withUnderlined(true))
            .subtext(0f, getText(), 11f, (subtext) -> subtext
                .anchor(TextAnchor.BOTTOM_LEFT)
                .wrap()
                .size(1f)
                .slideLeft(0.3f)
                .slideOutRight(0.3f)
                .fadeIn(0.5f)
                .fadeOut(0.5f)
            );

        ModifyTip.fire(this.cachedMessage);

        return cachedMessage;
    }

    /** Also what immersivetips.json remembers a retired tip by. */
    @Override
    public int hashCode() {
        return ((translate != null ? translate : "") + literal).hashCode();
    }

    @Override
    public boolean equals(Object other) {
        return this == other;
    }

    public String getText() {
        return translate == null ? literal : toni.immersivetips.legacy.LegacyText.translatable(translate, literal).getString();
    }

    public enum Priority {
        LOW("low"),
        MEDIUM("medium"),
        HIGH("high"),
        IMMEDIATE("immediate");

        public static final List<Priority> VALUES = Arrays.stream(Priority.values()).toList();

        private final String name;

        Priority(String name) {
            this.name = name;
        }

        public String getSerializedName() {
            return name;
        }

        /** "low", "LOW"...; throws IllegalArgumentException for anything else. */
        public static Priority byName(String name) {
            return valueOf(name.trim().toUpperCase(Locale.ROOT));
        }
    }
}
