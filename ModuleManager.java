package dev.plumajb.gamekit.module;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.plumajb.gamekit.Compat;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class ModuleManager {
    private ModuleManager() {}

    public static final KillAura KILL_AURA = new KillAura();
    public static final TriggerBot TRIGGER_BOT = new TriggerBot();
    public static final AutoMace AUTO_MACE = new AutoMace();
    public static final AutoTotem AUTO_TOTEM = new AutoTotem();
    public static final Speed SPEED = new Speed();
    public static final AutoSprint AUTO_SPRINT = new AutoSprint();
    public static final BunnyHop BUNNY_HOP = new BunnyHop();
    public static final Flight FLIGHT = new Flight();
    public static final Esp ESP = new Esp();
    public static final Fullbright FULLBRIGHT = new Fullbright();
    public static final Snow SNOW = new Snow();
    public static final SkinChanger SKIN_CHANGER = new SkinChanger();
    public static final Hud HUD = new Hud();

    public static final List<Module> ALL = List.of(KILL_AURA, TRIGGER_BOT, AUTO_MACE, AUTO_TOTEM,
            SPEED, AUTO_SPRINT, BUNNY_HOP, FLIGHT, ESP, FULLBRIGHT, SNOW, SKIN_CHANGER, HUD);

    private static final boolean[] keyWasDown = new boolean[ALL.size()];
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("gamekit.json"); }

    public static void tick(MinecraftClient mc) {
        long win = Compat.windowHandle(mc);
        for (int i = 0; i < ALL.size(); i++) {
            Module m = ALL.get(i);
            boolean down = m.key >= 0 && GLFW.glfwGetKey(win, m.key) == GLFW.GLFW_PRESS;
            if (down && !keyWasDown[i] && mc.currentScreen == null && mc.player != null) m.toggle();
            keyWasDown[i] = down;
        }
        if (mc.player == null || mc.world == null) return;
        for (Module m : ALL) if (m.enabled) m.onTick(mc);
    }

    public static void renderHud(DrawContext ctx, MinecraftClient mc) {
        if (mc.player == null) return;
        for (Module m : ALL) if (m.enabled) m.onHud(ctx, mc);
    }

    public static void load() {
        try (Reader r = Files.newBufferedReader(path())) {
            JsonObject root = GSON.fromJson(r, JsonObject.class);
            if (root == null) return;
            for (Module m : ALL) {
                JsonElement je = root.get(m.name);
                if (je == null || !je.isJsonObject()) continue;
                JsonObject o = je.getAsJsonObject();
                if (o.has("key")) m.key = o.get("key").getAsInt();
                if (o.has("enabled")) m.enabled = o.get("enabled").getAsBoolean();
                JsonObject s = o.has("settings") && o.get("settings").isJsonObject() ? o.getAsJsonObject("settings") : new JsonObject();
                for (Setting st : m.settings) if (s.has(st.name)) st.fromJson(s.get(st.name));
            }
        } catch (Exception ignored) { /* first run or unreadable file: keep defaults */ }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : ALL) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled);
            o.addProperty("key", m.key);
            JsonObject s = new JsonObject();
            for (Setting st : m.settings) s.add(st.name, st.toJson());
            o.add("settings", s);
            root.add(m.name, o);
        }
        try (Writer w = Files.newBufferedWriter(path())) {
            GSON.toJson(root, w);
        } catch (Exception e) {
            System.err.println("[gamekit] config save failed: " + e);
        }
    }
}
