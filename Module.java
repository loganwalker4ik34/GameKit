package dev.plumajb.gamekit.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    public final String name;
    public final String description;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();
    public boolean enabled;
    /** GLFW key code, -1 = unbound. */
    public int key = -1;

    protected Module(String name, String description, Category category) {
        this.name = name; this.description = description; this.category = category;
    }

    protected Setting.Bool bool(String n, boolean def) { Setting.Bool s = new Setting.Bool(n, def); settings.add(s); return s; }
    protected Setting.Num num(String n, double def, double min, double max, double step) {
        Setting.Num s = new Setting.Num(n, def, min, max, step); settings.add(s); return s;
    }
    protected Setting.Mode mode(String n, int def, String... modes) {
        Setting.Mode s = new Setting.Mode(n, def, modes); settings.add(s); return s;
    }

    public void setEnabled(boolean v) {
        if (v == enabled) return;
        enabled = v;
        if (v) onEnable(); else onDisable();
    }

    public void toggle() { setEnabled(!enabled); }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick(MinecraftClient mc) {}
    public void onHud(DrawContext ctx, MinecraftClient mc) {}
}
