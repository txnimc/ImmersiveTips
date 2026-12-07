package toni.immersivetips.foundation.config;

import toni.lib.config.ConfigBase;

import java.util.ArrayList;

public class CClient extends ConfigBase {
    public final ConfigStringList whitelistedScreens = list(new ArrayList<>(), "Whitelisted Screens", "Sets screens to manually enable tips on.");
    public final ConfigStringList blacklistedScreens = list(new ArrayList<>(), "Blacklisted Screens", "Sets screens to manually disable tips on.");

    public final ConfigBool enableLegacyTips = b(true, "Enable Legacy Tips", "Loads included default tips from the legacy format.");
    public final ConfigBool enableRemoteLoadingTips = b(true, "Enable Remote Loading Screen Tips", "Loads remote tips from GitHub for the loading screen.");
    public final ConfigBool enableRemoteItemTips = b(true, "Enable Remote Item Tips", "Loads remote item tooltips from GitHub.");
    public final ConfigBool enableOnLoadingScreens = b(true, "Enable On Loading Screens", "If disabled, will only show on the pause and death screens.");
    public final ConfigBool enableOnPauseScreen = b(true, "Enable On Pause Screen", "If disabled, will only show on the loading and death screens.");
    public final ConfigBool enableOnDeathScreen = b(true, "Enable On Death Screen", "If disabled, will only show on the pause and loading screens.");

    @Override
    public String getName() {
        return "client";
    }
}
