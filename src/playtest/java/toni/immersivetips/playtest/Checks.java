package toni.immersivetips.playtest;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import ol1v3.comparator.api.CheckSet;
import toni.immersivetips.ImmersiveTips;
import toni.immersivetips.TipRenderer;
import toni.immersivetips.foundation.config.AllConfigs;
import toni.immersivetips.foundation.data.RemoteTipConfig;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

/** Immersive Tips's playtest checks (`java <name>` in dev/playtest scripts). Only part of dev runs, never of the release jar. */
public final class Checks implements CheckSet {
    private static long markFrames;
    private static int remoteBefore;

    @Override
    public void register() {
        // the built-in tips came out of the resource packs, with their text translated
        ol1v3.comparator.api.Checks.register("tips_loaded", () -> {
            int local = ImmersiveTips.LocalTips.size();
            String text = local == 0 ? "" : ImmersiveTips.LocalTips.get(0).getText();
            return ol1v3.comparator.api.Checks.result(local >= 80 && !text.isEmpty() && !text.startsWith("tipsmod."), local + " local tips, first: " + text);
        });
        // a tip was drawn while the world was loading: run it before anything else opens a screen
        ol1v3.comparator.api.Checks.register("tips_loading", () ->
            ol1v3.comparator.api.Checks.result(TipRenderer.framesDrawn() > 0, TipRenderer.framesDrawn() + " frames on the loading screens"));
        // `java tips_fetch`: downloads a list from a server on 127.0.0.1 (after one answer that is an error), never from the real one
        ol1v3.comparator.api.Checks.register("tips_fetch", () -> {
            remoteBefore = ImmersiveTips.RemoteTips.size();
            AllConfigs.client().enableRemoteLoadingTips.set(true);
            AllConfigs.client().enableRemoteItemTips.set(true);
            ServerSocket server = listen();
            String url = "http://127.0.0.1:" + server.getLocalPort() + "/";
            Thread serving = new Thread(() -> serve(server), "tips test server");
            serving.setDaemon(true);
            serving.start();
            CompletableFuture.runAsync(() -> {
                RemoteTipConfig.fetchAndParseJson(url + "missing.json");
                RemoteTipConfig.fetchAndParseJson(url + "tooltips.json");
            });
            return ol1v3.comparator.api.Checks.result(true, url);
        });
        // the downloaded list became a tip and a line in the oak planks tooltip
        ol1v3.comparator.api.Checks.register("tips_remote", () -> {
            var lines = new ItemStack(Items.OAK_PLANKS).getTooltipLines(Minecraft.getInstance().player, TooltipFlag.Default.NORMAL);
            boolean inTooltip = lines.stream().anyMatch(line -> line.getString().equals("It's definitely wood!"));
            return ol1v3.comparator.api.Checks.result(inTooltip && ImmersiveTips.RemoteTips.size() == remoteBefore + 1,
                "tooltip line " + inTooltip + ", remote tips " + ImmersiveTips.RemoteTips.size());
        });
        ol1v3.comparator.api.Checks.register("tips_mark", () -> {
            markFrames = TipRenderer.framesDrawn();
            return ol1v3.comparator.api.Checks.result(true, "marked");
        });
        ol1v3.comparator.api.Checks.register("tips_respawn", () -> {
            Minecraft.getInstance().player.respawn();
            Minecraft.getInstance().setScreen(null);
            return ol1v3.comparator.api.Checks.result(true, "respawned");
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

    private static final String LIST = """
        [{"tooltipLines": ["\u00a76It's definitely wood!"], "id": "minecraft:oak_planks", "modId": "minecraft", "itemName": "oak_planks"},
         {"tooltipLines": ["Remember to carry a water bucket!"], "id": "water_bucket_help", "title": "Tip", "priority": "LOW"}]""";

    private static ServerSocket listen() {
        try {
            return new ServerSocket(0, 5, InetAddress.getByName("127.0.0.1"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void serve(ServerSocket server) {
        try (ServerSocket closing = server) {
            for (int i = 0; i < 2; i++) {
                try (Socket socket = closing.accept()) {
                    var reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                    String request = reader.readLine();
                    for (String line = request; line != null && !line.isEmpty(); ) line = reader.readLine();
                    boolean found = request != null && request.startsWith("GET /tooltips.json ");
                    byte[] body = (found ? LIST : "nothing here").getBytes(StandardCharsets.UTF_8);
                    socket.getOutputStream().write(("HTTP/1.1 " + (found ? "200 OK" : "404 Not Found") + "\r\nContent-Length: "
                        + body.length + "\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.UTF_8));
                    socket.getOutputStream().write(body);
                    socket.getOutputStream().flush();
                }
            }
        } catch (IOException e) {
            ImmersiveTips.LOGGER.error("tips test server", e);
        }
    }
}
