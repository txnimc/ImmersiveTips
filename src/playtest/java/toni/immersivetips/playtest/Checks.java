package toni.immersivetips.playtest;

import toni.immersivetips.*;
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
import ol1v3.comparator.api.CheckSet;

/** Immersive Tips's playtest checks (`java <name>` in dev/playtest scripts). Only part of dev runs, never of the release jar. */
public final class Checks implements CheckSet {
    private static long markFrames;

    @Override
    public void register() {
        // the built-in tips came out of the resource packs, with their text translated
        ol1v3.comparator.api.Checks.register("tips_loaded", () -> {
            int local = ImmersiveTips.LocalTips.size();
            String text = local == 0 ? "" : ImmersiveTips.LocalTips.get(0).getText();
            return ol1v3.comparator.api.Checks.result(local >= 80 && !text.isEmpty() && !text.startsWith("tipsmod."), local + " local tips, first: " + text);
        });
        // `java tips_remote`: a list in the remote format becomes a tip and an item tooltip
        ol1v3.comparator.api.Checks.register("tips_remote", () -> {
            int before = ImmersiveTips.RemoteTips.size();
            RemoteTipConfig.loadTips(RemoteTipConfig.parse("""
                [{"tooltipLines": ["§6It's definitely wood!"], "id": "minecraft:oak_planks", "modId": "minecraft", "itemName": "oak_planks"},
                 {"tooltipLines": ["Remember to carry a water bucket!"], "id": "water_bucket_help", "title": "Tip", "priority": "LOW"}]"""));
            var lines = Screen.getTooltipFromItem(Minecraft.getInstance(), new ItemStack(Items.OAK_PLANKS));
            boolean inTooltip = lines.stream().anyMatch(line -> line.getString().equals("It's definitely wood!"));
            return ol1v3.comparator.api.Checks.result(inTooltip && ImmersiveTips.RemoteTips.size() == before + 1,
                "tooltip line " + inTooltip + ", remote tips " + ImmersiveTips.RemoteTips.size());
        });
        ol1v3.comparator.api.Checks.register("tips_pause", () -> {
            markFrames = TipRenderer.framesDrawn();
            Minecraft.getInstance().pauseGame(false);
            return ol1v3.comparator.api.Checks.result(true, "paused");
        });
        // a tip was drawn since the pause screen opened
        ol1v3.comparator.api.Checks.register("tips_drawn", () -> {
            long frames = TipRenderer.framesDrawn() - markFrames;
            var tip = TipRenderer.current();
            String text = tip == null || tip.subtext == null ? "" : tip.subtext.getText().getString();
            return ol1v3.comparator.api.Checks.result(frames > 0 && !text.isEmpty(), frames + " frames, tip: " + text);
        });
    }
}
