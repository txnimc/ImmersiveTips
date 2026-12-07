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
import toni.immersivetips.playtest.PlaytestChecks;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/** Client-only setup, called by each loader's client entry after {@link ImmersiveTips#init}. Never runs on a dedicated server. */
public final class ImmersiveTipsClient {
    public static final String REMOTE_TIPS = "https://raw.githubusercontent.com/txnimc/ImmersiveTips/refs/heads/main/tooltips.json";

    /** The screens tips are drawn on; more by class name in the config. */
    public static Set<Class<? extends Screen>> EnabledScreens = new HashSet<>();

    private static long markFrames;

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
        PlaytestChecks.register("mod_loaded", () -> PlaytestChecks.result(Platform.get() != null,
            "platform " + (Platform.get() == null ? "missing" : Platform.get().loader())));
        // the built-in tips came out of the resource packs, with their text translated
        PlaytestChecks.register("tips_loaded", () -> {
            int local = ImmersiveTips.LocalTips.size();
            String text = local == 0 ? "" : ImmersiveTips.LocalTips.get(0).getText();
            return PlaytestChecks.result(local >= 80 && !text.isEmpty() && !text.startsWith("tipsmod."), local + " local tips, first: " + text);
        });
        // `java tips_remote`: a list in the remote format becomes a tip and an item tooltip
        PlaytestChecks.register("tips_remote", () -> {
            int before = ImmersiveTips.RemoteTips.size();
            RemoteTipConfig.loadTips(RemoteTipConfig.parse("""
                [{"tooltipLines": ["§6It's definitely wood!"], "id": "minecraft:oak_planks", "modId": "minecraft", "itemName": "oak_planks"},
                 {"tooltipLines": ["Remember to carry a water bucket!"], "id": "water_bucket_help", "title": "Tip", "priority": "LOW"}]"""));
            var lines = Screen.getTooltipFromItem(Minecraft.getInstance(), new ItemStack(Items.OAK_PLANKS));
            boolean inTooltip = lines.stream().anyMatch(line -> line.getString().equals("It's definitely wood!"));
            return PlaytestChecks.result(inTooltip && ImmersiveTips.RemoteTips.size() == before + 1,
                "tooltip line " + inTooltip + ", remote tips " + ImmersiveTips.RemoteTips.size());
        });
        PlaytestChecks.register("tips_pause", () -> {
            markFrames = TipRenderer.framesDrawn();
            Minecraft.getInstance().pauseGame(false);
            return PlaytestChecks.result(true, "paused");
        });
        // a tip was drawn since the pause screen opened
        PlaytestChecks.register("tips_drawn", () -> {
            long frames = TipRenderer.framesDrawn() - markFrames;
            var tip = TipRenderer.current();
            String text = tip == null || tip.subtext == null ? "" : tip.subtext.getText().getString();
            return PlaytestChecks.result(frames > 0 && !text.isEmpty(), frames + " frames, tip: " + text);
        });
    }
}
