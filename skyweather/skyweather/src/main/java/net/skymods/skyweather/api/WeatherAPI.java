package net.skymods.skyweather.api;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.skymods.skyweather.client.ClientWeather;
import net.skymods.skyweather.weather.WeatherData;
import net.skymods.skyweather.weather.WeatherManager;

/**
 * API publique pour les autres mods (et le mod SkyATC, via réflexion).
 * Côté serveur : calcul exact à la position demandée.
 * Côté client : météo autour du joueur (dernière synchro serveur).
 */
public final class WeatherAPI {
    private WeatherAPI() {}

    public static WeatherData getAt(Level level, BlockPos pos) {
        if (level.dimension() != Level.OVERWORLD) return WeatherData.CLEAR;
        if (level instanceof ServerLevel sl) {
            return WeatherManager.sample(sl.getServer(), pos.getX() + 0.5, pos.getZ() + 0.5);
        }
        return ClientWeather.target();
    }

    /** Texte lisible (type de METAR simplifié). */
    public static String describe(Level level, BlockPos pos) {
        return getAt(level, pos).describe();
    }

    /** {windX, windZ} en blocs/s, direction VERS laquelle souffle le vent. */
    public static double[] wind(Level level, BlockPos pos) {
        WeatherData d = getAt(level, pos);
        return new double[] { d.windX(), d.windZ() };
    }

    public static float visibility(Level level, BlockPos pos) {
        return getAt(level, pos).visibility();
    }

    public static float turbulence(Level level, BlockPos pos) {
        return getAt(level, pos).turbulence();
    }
}
