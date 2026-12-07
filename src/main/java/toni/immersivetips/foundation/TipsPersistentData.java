package toni.immersivetips.foundation;

import com.google.gson.Gson;
import toni.immersivetips.ImmersiveTips;
import toni.immersivetips.platform.Platform;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** immersivetips.json in the game folder: play time and the tips that were shown often enough. */
public class TipsPersistentData {
    private static final Gson GSON = new Gson();
    public static Date timeStarted = new Date();

    /** Seconds. */
    public int playtime;
    public List<Integer> seenTips = new ArrayList<>();

    public TipsPersistentData() {
    }

    public TipsPersistentData(Integer playtime, List<Integer> seenTips) {
        this.playtime = playtime;
        this.seenTips = seenTips;
    }

    private static Path file() {
        return Platform.get().gameDir().resolve("immersivetips.json");
    }

    public void save() {
        long millis = new Date().getTime() - timeStarted.getTime();
        playtime += (int) (millis / 1000);
        timeStarted = new Date();

        try (Writer writer = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
            GSON.toJson(this, writer);
        } catch (Exception e) {
            ImmersiveTips.LOGGER.error("Failed to save ImmersiveTips PersistentData! ", e);
        }
    }

    public static TipsPersistentData load() {
        if (!Files.exists(file()))
            return new TipsPersistentData();

        try (Reader reader = Files.newBufferedReader(file(), StandardCharsets.UTF_8)) {
            TipsPersistentData data = GSON.fromJson(reader, TipsPersistentData.class);
            if (data == null) return new TipsPersistentData();
            data.seenTips = data.seenTips == null ? new ArrayList<>() : new ArrayList<>(data.seenTips);
            return data;
        } catch (Exception e) {
            ImmersiveTips.LOGGER.error("Failed to load ImmersiveTips PersistentData! ", e);
            return new TipsPersistentData();
        }
    }
}
