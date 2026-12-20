package net.skymods.skyweather.client;

import net.skymods.skyweather.weather.WeatherData;

/** État météo côté client (aucune dépendance à Minecraft : sûr à charger partout). */
public final class ClientWeather {
    private ClientWeather() {}

    private static WeatherData target = WeatherData.CLEAR;
    private static boolean first = true;

    // valeurs lissées
    public static float rain, thunder, turbulence, windX, windZ;
    public static float fog = 512f;

    public static WeatherData target() {
        return target;
    }

    public static void receive(WeatherData d) {
        target = d;
        if (first) {
            snap();
            first = false;
        }
    }

    public static void reset() {
        target = WeatherData.CLEAR;
        first = true;
        snap();
    }

    private static void snap() {
        rain = target.rainLevel();
        thunder = target.thunderLevel();
        turbulence = target.turbulence();
        windX = target.windX();
        windZ = target.windZ();
        fog = Math.min(target.visibility(), 512f);
    }

    public static void tick() {
        float k = 0.04f;
        rain += (target.rainLevel() - rain) * k;
        thunder += (target.thunderLevel() - thunder) * k;
        turbulence += (target.turbulence() - turbulence) * k;
        windX += (target.windX() - windX) * k;
        windZ += (target.windZ() - windZ) * k;
        fog += (Math.min(target.visibility(), 512f) - fog) * k;
    }
}
