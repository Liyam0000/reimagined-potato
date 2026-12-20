package net.skymods.skyweather.weather;

import net.minecraft.server.MinecraftServer;

public final class WeatherManager {
    private WeatherManager() {}

    public static WeatherSavedData data(MinecraftServer server) {
        return server.overworld().getDataStorage()
                .computeIfAbsent(WeatherSavedData::load, WeatherSavedData::new, "skyweather");
    }

    /** Météo à la position (x, z), côté serveur. */
    public static WeatherData sample(MinecraftServer server, double x, double z) {
        WeatherSavedData d = data(server);
        return WeatherField.sample(d.seed, x, z, server.overworld().getGameTime(),
                d.forcedType, d.forcedIntensity);
    }
}
