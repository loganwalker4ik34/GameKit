package dev.plumajb.gamekit.module;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public abstract class Setting {
    public final String name;

    protected Setting(String name) { this.name = name; }

    abstract JsonElement toJson();
    abstract void fromJson(JsonElement e);

    public static final class Bool extends Setting {
        public boolean value;
        Bool(String name, boolean value) { super(name); this.value = value; }
        @Override JsonElement toJson() { return new JsonPrimitive(value); }
        @Override void fromJson(JsonElement e) { if (e.isJsonPrimitive() && e.getAsJsonPrimitive().isBoolean()) value = e.getAsBoolean(); }
    }

    public static final class Num extends Setting {
        public double value;
        public final double min, max, step;
        Num(String name, double value, double min, double max, double step) {
            super(name); this.value = value; this.min = min; this.max = max; this.step = step;
        }
        public void setClamped(double v) {
            double snapped = Math.round(v / step) * step;
            value = Math.max(min, Math.min(max, snapped));
        }
        public int intValue() { return (int) Math.round(value); }
        @Override JsonElement toJson() { return new JsonPrimitive(value); }
        @Override void fromJson(JsonElement e) { if (e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber()) setClamped(e.getAsDouble()); }
    }

    public static final class Mode extends Setting {
        public final String[] modes;
        public int index;
        Mode(String name, int index, String... modes) { super(name); this.modes = modes; this.index = index; }
        public String current() { return modes[index]; }
        public void next() { index = (index + 1) % modes.length; }
        @Override JsonElement toJson() { return new JsonPrimitive(index); }
        @Override void fromJson(JsonElement e) {
            if (e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber()) {
                int i = e.getAsInt();
                if (i >= 0 && i < modes.length) index = i;
            }
        }
    }
}
