package net.skymods.skyweather.weather;

/**
 * Champ météo continu et déterministe : f(seed, x, z, temps).
 * Pas de cellules : la météo varie en douceur dans l'espace et dans le temps,
 * et dérive lentement avec le vent.
 */
public final class WeatherField {
    private WeatherField() {}

    public static WeatherData sample(long seed, double x, double z, long tick,
                                     WeatherType forcedType, float forcedIntensity) {
        double t = tick / 12000.0;                       // ~10 min de jeu par "unité" de temps
        double px = x / 700.0 + tick * 0.00004;          // taille des systèmes ~700 blocs, dérive lente
        double pz = z / 700.0 + tick * 0.000015;

        double c = fbm(seed, px, pz, t);                 // couverture nuageuse / précipitations
        double f = fbm(seed + 7919L, px * 1.4 + 31.7, pz * 1.4 - 12.3, t * 0.8); // brouillard

        WeatherType type;
        float intensity;
        if (forcedType != null) {
            type = forcedType;
            intensity = (float) clamp(forcedIntensity, 0.0, 1.0);
        } else if (f > 0.72 && c < 0.65) {
            type = WeatherType.FOG;
            intensity = scale((f - 0.72) / 0.18);
        } else if (c > 0.76) {
            type = WeatherType.STORM;
            intensity = scale((c - 0.76) / 0.14);
        } else if (c > 0.63) {
            type = WeatherType.RAIN;
            intensity = scale((c - 0.63) / 0.13);
        } else if (c > 0.47) {
            type = WeatherType.CLOUDY;
            intensity = (float) clamp((c - 0.47) / 0.16, 0.0, 1.0);
        } else {
            type = WeatherType.CLEAR;
            intensity = 0f;
        }

        // Vent : direction et force varient lentement ; renforcé par les orages
        double angle = noise(seed + 101L, px * 0.5, pz * 0.5, t * 0.5) * Math.PI * 4.0;
        double speed = 2.0 + 10.0 * noise(seed + 202L, px * 0.7, pz * 0.7, t * 0.6);
        double storminess;
        if (forcedType != null) {
            storminess = type == WeatherType.STORM ? intensity : type == WeatherType.RAIN ? 0.3 * intensity : 0.0;
        } else {
            storminess = clamp((c - 0.55) / 0.35, 0.0, 1.0); // continu : pas de saut de vent au changement de type
        }
        speed += 12.0 * storminess;

        return new WeatherData(type, intensity,
                (float) (Math.cos(angle) * speed), (float) (Math.sin(angle) * speed));
    }

    private static float scale(double v) {
        return (float) (0.2 + 0.8 * clamp(v, 0.0, 1.0));
    }

    private static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : Math.min(v, hi);
    }

    // ---------- bruit de valeur 3D ----------

    private static double hash(long seed, int x, int y, int z) {
        long h = seed ^ (x * 0x9E3779B97F4A7C15L) ^ (y * 0xC2B2AE3D27D4EB4FL) ^ (z * 0x165667B19E3779F9L);
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        h ^= (h >>> 31);
        return (h >>> 11) * 0x1.0p-53;
    }

    private static double smooth(double t) {
        return t * t * (3.0 - 2.0 * t);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    static double noise(long seed, double x, double y, double z) {
        int xi = (int) Math.floor(x), yi = (int) Math.floor(y), zi = (int) Math.floor(z);
        double u = smooth(x - xi), v = smooth(y - yi), w = smooth(z - zi);
        double c000 = hash(seed, xi, yi, zi),         c100 = hash(seed, xi + 1, yi, zi);
        double c010 = hash(seed, xi, yi + 1, zi),     c110 = hash(seed, xi + 1, yi + 1, zi);
        double c001 = hash(seed, xi, yi, zi + 1),     c101 = hash(seed, xi + 1, yi, zi + 1);
        double c011 = hash(seed, xi, yi + 1, zi + 1), c111 = hash(seed, xi + 1, yi + 1, zi + 1);
        return lerp(lerp(lerp(c000, c100, u), lerp(c010, c110, u), v),
                    lerp(lerp(c001, c101, u), lerp(c011, c111, u), v), w);
    }

    private static double fbm(long seed, double x, double y, double z) {
        return (noise(seed, x, y, z)
                + 0.4 * noise(seed + 1013L, x * 2.1 + 17.3, y * 2.1 + 5.1, z * 2.1 + 9.7)) / 1.4;
    }
}
