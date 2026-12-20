package net.skymods.skyweather.weather;

import java.util.Random;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

public class WeatherSavedData extends SavedData {
    public final long seed;
    /** null = météo automatique. */
    public WeatherType forcedType;
    public float forcedIntensity = 1f;

    private WeatherSavedData(long seed) {
        this.seed = seed;
    }

    public WeatherSavedData() {
        this(new Random().nextLong());
        setDirty();
    }

    public static WeatherSavedData load(CompoundTag tag) {
        WeatherSavedData d = new WeatherSavedData(tag.getLong("seed"));
        if (tag.contains("forced")) {
            d.forcedType = WeatherType.byName(tag.getString("forced"));
            d.forcedIntensity = tag.getFloat("forcedIntensity");
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putLong("seed", seed);
        if (forcedType != null) {
            tag.putString("forced", forcedType.name());
            tag.putFloat("forcedIntensity", forcedIntensity);
        }
        return tag;
    }
}
