package toni.immersivetips.foundation;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.server.packs.resources.ResourceManager;
import toni.immersivetips.ImmersiveTips;
import toni.immersivetips.api.CollectTips;
import toni.immersivetips.foundation.config.AllConfigs;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * Loads the tips from the resource packs: assets/immersivetips/tips/*.json (lists by priority) and the Tips mod's
 * format, assets/tipsmod/tips/*.json. Runs after every resource reload, right after the languages are loaded
 * (mixin/client/LanguageManagerMixin), because a tip's text can be a translation.
 */
public class TipsResourceReloadListener {

    public static void onResourceManagerReload(ResourceManager manager) {
        var tips = new ArrayList<ImmersiveTip>();
        ImmersiveTips.LocalTips.clear();
        CollectTips.fire(new CollectTips.CollectTipsContext(tips));
        ImmersiveTips.LocalTips.addAll(tips);

        boolean legacy = AllConfigs.client() == null || AllConfigs.client().enableLegacyTips.get();
        for (var entry : manager.listResources("tips", path -> path.getPath().endsWith(".json")).entrySet()) {
            var id = entry.getKey();
            boolean own = id.getNamespace().equals("immersivetips");
            if (!own && !(legacy && id.getNamespace().equals("tipsmod"))) continue;

            try (var reader = new InputStreamReader(entry.getValue().open(), StandardCharsets.UTF_8)) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                if (own) loadImmersiveTipList(id.toString(), json);
                else loadLegacyTip(id.toString(), json);
            } catch (Exception e) {
                ImmersiveTips.LOGGER.error("Error occurred while loading resource tip {}", id, e);
            }
        }

        loadEnabledTips();
        ImmersiveTips.LOGGER.info("Loaded {} tips from resource packs", ImmersiveTips.LocalTips.size());
    }

    public static void loadEnabledTips() {
        ImmersiveTips.EnabledTips.clear();
        ImmersiveTip.Priority.VALUES.forEach(priority -> ImmersiveTips.EnabledTips.put(priority, new ArrayList<>()));
        var seen = ImmersiveTips.persistentData == null ? new ArrayList<Integer>() : ImmersiveTips.persistentData.seenTips;

        for (ImmersiveTip tip : ImmersiveTips.LocalTips) {
            if (!seen.contains(tip.hashCode())) ImmersiveTips.EnabledTips.get(tip.priority).add(tip);
        }

        for (ImmersiveTip tip : ImmersiveTips.RemoteTips) {
            if (!seen.contains(tip.hashCode())) ImmersiveTips.EnabledTips.get(tip.priority).add(tip);
        }
    }

    private static void loadImmersiveTipList(String id, JsonObject json) {
        for (ImmersiveTip.Priority priority : ImmersiveTip.Priority.VALUES) {
            JsonElement tipList = json.get(priority.getSerializedName());
            if (tipList == null)
                continue;

            if (!tipList.isJsonArray()) {
                ImmersiveTips.LOGGER.error("Error! JSON data for list '{}' in {} is not an array!", priority.getSerializedName(), id);
                continue;
            }

            for (JsonElement element : tipList.getAsJsonArray()) {
                try {
                    ImmersiveTip tip = ImmersiveTip.fromJson(element.getAsJsonObject());
                    tip.priority = priority;

                    // make sure that immediate prio messages are not set to show indefinitely
                    if (tip.priority == ImmersiveTip.Priority.IMMEDIATE)
                        tip.multiplier = Math.max(tip.multiplier, 1);

                    ImmersiveTips.LocalTips.add(tip);
                } catch (Exception e) {
                    ImmersiveTips.LOGGER.error("Failed to decode ImmersiveTip in {}: {}", id, e.toString());
                }
            }
        }
    }

    // {"tip": {"translate": "tipsmod.tip.barrel"}}
    private static void loadLegacyTip(String id, JsonObject json) {
        JsonElement tipElement = json.get("tip");
        if (tipElement == null || !tipElement.isJsonObject() || !tipElement.getAsJsonObject().has("translate")) {
            ImmersiveTips.LOGGER.error("Failed to find 'tip' element in the JSON data for {}", id);
            return;
        }

        String key = ImmersiveTip.translationKey(tipElement.getAsJsonObject().get("translate").getAsString());
        ImmersiveTips.LocalTips.add(ImmersiveTip.translated("Tip", key, 15f));
    }
}
