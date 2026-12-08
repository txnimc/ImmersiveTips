package toni.immersivetips;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import toni.immersivetips.foundation.TipsPersistentData;
import toni.immersivetips.foundation.config.AllConfigs;
import toni.immersivetips.foundation.data.RemoteTipConfig;
import toni.immersivetips.platform.Platform;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/** Client-only setup, called by each loader's client entry after {@link ImmersiveTips#init}. Never runs on a dedicated server. */
public final class ImmersiveTipsClient {
    public static final String REMOTE_TIPS = "https://raw.githubusercontent.com/txnimc/ImmersiveTips/refs/heads/main/tooltips.json";

    /** The screens tips are drawn on; more by class name in the config. */
    public static Set<Class<? extends Screen>> EnabledScreens = new HashSet<>();

    private ImmersiveTipsClient() {
    }

    public static void init() {
        AllConfigs.register();
        ImmersiveTips.persistentData = TipsPersistentData.load();
        var config = AllConfigs.client();

        if (config.enableOnLoadingScreens.get()) {
            addEnabledScreen(LevelLoadingScreen.class);
            addEnabledScreen(ProgressScreen.class);
            addEnabledScreen(ConnectScreen.class);
            addEnabledScreen(DisconnectedScreen.class);
            //? if >=1.21 {
            addEnabledScreen(net.minecraft.client.gui.screens.GenericMessageScreen.class);
            //?}
        }

        if (config.enableOnDeathScreen.get())
            addEnabledScreen(DeathScreen.class);

        if (config.enableOnPauseScreen.get())
            addEnabledScreen(PauseScreen.class);

        registerChecks();
        ImmersiveTips.LOG.info("{} client ready", ImmersiveTips.NAME);

        if (config.enableRemoteItemTips.get() || config.enableRemoteLoadingTips.get())
            CompletableFuture.runAsync(() -> RemoteTipConfig.fetchAndParseJson(REMOTE_TIPS));
    }

    public static void addEnabledScreen(Class<? extends Screen> screenClass) {
        EnabledScreens.add(screenClass);
    }

    // Checks a playtest script can run with `java <name>` (dev/playtest/README.md). They only run during a playtest.
    private static void registerChecks() {
    }
}
