package toni.immersivetips;

import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import toni.immersivetips.foundation.ImmersiveTip;
import toni.immersivetips.foundation.TipsPersistentData;
import toni.immersivetips.platform.Platform;
import toni.immersivetips.playtest.PlaytestBoot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Common entry point, and where the loaded tips live. Every loader's entry class (platform/<loader>) calls
 * {@link #init} first. The mod only does something on the client ({@link ImmersiveTipsClient}).
 */
public final class ImmersiveTips {
    public static final String MOD_ID = "immersivetips";
    public static final String NAME = "Immersive Tips";
    public static final Logger LOG = LoggerFactory.getLogger(NAME);
    /** The names the 1.x versions of this mod used. */
    public static final String ID = MOD_ID;
    public static final String MODNAME = NAME;
    public static final Logger LOGGER = LOG;

    private static final Random random = new Random();

    public static TipsPersistentData persistentData;

    /** Tips from resource packs and from {@link toni.immersivetips.api.CollectTips} listeners. */
    public static List<ImmersiveTip> LocalTips = new ArrayList<>();
    /** Tips from the list on GitHub. */
    public static List<ImmersiveTip> RemoteTips = new ArrayList<>();

    public static Map<ImmersiveTip.Priority, List<ImmersiveTip>> EnabledTips = new HashMap<>();
    public static List<ImmersiveTip> DisabledTips = new ArrayList<>();
    /** Extra tooltip lines by item id ("minecraft:oak_planks"). */
    public static Map<String, List<Component>> ItemTooltips = new HashMap<>();

    private ImmersiveTips() {
    }

    public static void init(Platform platform) {
        Platform.set(platform);
        PlaytestBoot.init();
        LOG.info("{} loaded on {}", NAME, platform.loader());
    }

    public static ImmersiveTip getNextTip() {
        List<ImmersiveTip> list;
        double weight = Math.random();

        var immediate = EnabledTips.get(ImmersiveTip.Priority.IMMEDIATE);
        var high = EnabledTips.get(ImmersiveTip.Priority.HIGH);
        var medium = EnabledTips.get(ImmersiveTip.Priority.MEDIUM);
        var low = EnabledTips.get(ImmersiveTip.Priority.LOW);

        var highSize = high != null ? high.size() : 0;
        var mediumSize = medium != null ? medium.size() : 0;

        var highWeight = (1f - Math.max(0.3f, Math.min(0.4f, highSize * 0.02f)));
        var mediumWeight = (highWeight - Math.max(0.3f, Math.min(0.3f, mediumSize * 0.02f)));

        if (immediate != null && !immediate.isEmpty()) {
            list = immediate;
        }
        else if (high != null && !high.isEmpty() && weight > highWeight) {
            list = high;
        }
        else if (medium != null && !medium.isEmpty() && weight > mediumWeight) {
            list = medium;
        }
        else {
            list = low;
        }

        // nothing in the list the dice picked: the first list that has a tip
        if (list == null || list.isEmpty()) {
            list = null;
            for (var candidate : Arrays.asList(high, medium, low)) {
                if (candidate != null && !candidate.isEmpty()) {
                    list = candidate;
                    break;
                }
            }
            if (list == null) return null;
        }

        ImmersiveTip tip = list.get(random.nextInt(list.size()));

        // a tip with a multiplier is shown that many times, then never again
        if (tip.multiplier > -1) {
            tip.multiplier -= 1;
            if (tip.multiplier <= 0) {
                list.remove(tip);
                DisabledTips.add(tip);
                if (persistentData != null) {
                    persistentData.seenTips.add(tip.hashCode());
                    persistentData.save();
                }
            }
        }

        return tip;
    }

    public static boolean isDedicatedServer() {
        return !Platform.get().isClient();
    }
}
