package net.skymods.skyweather.weather;

import java.util.Locale;

/**
 * Météo en un point. Unités : vent en blocs/s (≈ m/s), visibilité en blocs (≈ m).
 * windX / windZ = direction VERS laquelle souffle le vent (x = est, z = sud).
 */
public record WeatherData(WeatherType type, float intensity, float windX, float windZ) {

    public static final WeatherData CLEAR = new WeatherData(WeatherType.CLEAR, 0f, 0f, 0f);

    public float windSpeed() {
        return (float) Math.sqrt(windX * windX + windZ * windZ);
    }

    public float windSpeedKnots() {
        return windSpeed() * 1.944f;
    }

    /** Direction D'OÙ vient le vent, en degrés boussole (0 = nord, 90 = est). */
    public float windFromDegrees() {
        double toward = Math.toDegrees(Math.atan2(windX, -windZ));
        return (float) ((toward + 180.0 + 720.0) % 360.0);
    }

    /** Visibilité horizontale en blocs. 10000 = illimitée. */
    public float visibility() {
        float i = intensity;
        return switch (type) {
            case CLEAR, CLOUDY -> 10000f;
            case RAIN -> 250f - 130f * i;
            case STORM -> 140f - 80f * i;
            case FOG -> 320f - 280f * i;
        };
    }

    /** 0 = air calme, 1 = très forte turbulence. */
    public float turbulence() {
        float i = intensity;
        return switch (type) {
            case CLEAR, FOG -> 0f;
            case CLOUDY -> 0.05f * i;
            case RAIN -> 0.10f + 0.25f * i;
            case STORM -> 0.40f + 0.60f * i;
        };
    }

    public float rainLevel() {
        return switch (type) {
            case RAIN -> 0.15f + 0.85f * intensity;
            case STORM -> 0.70f + 0.30f * intensity;
            default -> 0f;
        };
    }

    public float thunderLevel() {
        return type == WeatherType.STORM ? 0.4f + 0.6f * intensity : 0f;
    }

    public String describe() {
        String force = intensity < 0.34f ? "faible" : intensity < 0.67f ? "modérée" : "forte";
        String t = switch (type) {
            case CLEAR -> "Ciel dégagé";
            case CLOUDY -> "Nuageux";
            case RAIN -> "Pluie " + force;
            case STORM -> "Orage " + force;
            case FOG -> "Brouillard " + force;
        };
        float vis = visibility();
        String visText = vis >= 5000f ? "> 5 km"
                : vis >= 1000f ? String.format(Locale.ROOT, "%.1f km", vis / 1000f)
                : String.format(Locale.ROOT, "%d m", Math.round(vis));
        return String.format(Locale.ROOT, "%s · vent %03d°/%d kt · visibilité %s",
                t, Math.round(windFromDegrees()) % 360, Math.round(windSpeedKnots()), visText);
    }
}
