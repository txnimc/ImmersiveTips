package toni.immersivetips.foundation.data;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import toni.immersivetips.ImmersiveTips;
import toni.immersivetips.foundation.ImmersiveTip;
import toni.immersivetips.foundation.TipsResourceReloadListener;
import toni.immersivetips.foundation.config.AllConfigs;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * One entry of tooltips.json on GitHub: with a priority it is a tip for the screens, without one extra tooltip
 * lines for an item.
 */
public class RemoteTipConfig {
    String id;
    List<String> tooltipLines;

    String modId;
    String itemName;
    List<String> tags;

    String title;
    String condition;
    String priority;

    /** Off the main thread: downloads the list, then loads it on the main thread. Never throws. */
    public static void fetchAndParseJson(String url) {
        try {
            String jsonResponse = fetchJson(url);
            if (jsonResponse == null) return;

            List<RemoteTipConfig> remoteTipConfigs = parse(jsonResponse);
            if (remoteTipConfigs == null) return;
            Minecraft.getInstance().execute(() -> loadTips(remoteTipConfigs));
        } catch (Exception e) {
            ImmersiveTips.LOGGER.warn("Could not load the remote tips: {}", e.toString());
        }
    }

    public static List<RemoteTipConfig> parse(String json) {
        return new Gson().fromJson(json, new TypeToken<List<RemoteTipConfig>>() {}.getType());
    }

    private static String fetchJson(String url) throws Exception {
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .timeout(Duration.ofSeconds(20))
            .GET()
            .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            ImmersiveTips.LOGGER.warn("Could not load the remote tips: HTTP {}", response.statusCode());
            return null;
        }

        return response.body();
    }

    public static void loadTips(List<RemoteTipConfig> list) {
        var count = 0;
        var errors = 0;
        var config = AllConfigs.client();

        for (RemoteTipConfig tip : list) {
            try {
                if (tip.priority != null) {
                    if (!config.enableRemoteLoadingTips.get())
                        continue;

                    var remote = new ImmersiveTip(tip.title == null ? "Tip" : tip.title, String.join("\n", tip.tooltipLines), 15f);
                    remote.condition = tip.condition == null ? "" : tip.condition;
                    remote.priority = ImmersiveTip.Priority.byName(tip.priority);
                    ImmersiveTips.RemoteTips.add(remote);
                } else {
                    if (!config.enableRemoteItemTips.get())
                        continue;

                    ImmersiveTips.ItemTooltips
                        .computeIfAbsent(tip.modId + ":" + tip.itemName, k -> new ArrayList<>())
                        .addAll(tip.tooltipLines.stream().map(RemoteTipConfig::translateWithStyle).toList());
                }

                count++;
            }
            catch (Exception e) {
                ImmersiveTips.LOGGER.error("Bad remote tip {}: {}", tip == null ? null : tip.id, e.toString());
                errors++;
            }
        }

        TipsResourceReloadListener.loadEnabledTips();
        ImmersiveTips.LOGGER.info("Loaded " + count + " tips (" + errors + " errors)");
    }

    /** Text with section-sign formatting codes as a component: a color code starts a new style, the others add to it. */
    public static Component translateWithStyle(String text) {
        MutableComponent rootComponent = Component.literal("");
        Style currentStyle = Style.EMPTY;
        StringBuilder content = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c != '§' || i + 1 >= text.length()) {
                content.append(c);
                continue;
            }

            if (content.length() > 0) {
                rootComponent.append(Component.literal(content.toString()).setStyle(currentStyle));
                content.setLength(0);
            }

            ChatFormatting format = ChatFormatting.getByCode(text.charAt(++i));
            if (format == null) continue;
            currentStyle = switch (format) {
                case RESET -> Style.EMPTY;
                case BOLD, ITALIC, UNDERLINE, STRIKETHROUGH, OBFUSCATED -> currentStyle.applyFormat(format);
                default -> Style.EMPTY.applyFormat(format);
            };
        }

        if (content.length() > 0) rootComponent.append(Component.literal(content.toString()).setStyle(currentStyle));
        return rootComponent;
    }
}
