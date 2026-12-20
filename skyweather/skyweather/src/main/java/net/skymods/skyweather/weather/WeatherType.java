package net.skymods.skyweather.weather;

public enum WeatherType {
    CLEAR("Ciel dégagé"),
    CLOUDY("Nuageux"),
    RAIN("Pluie"),
    STORM("Orage"),
    FOG("Brouillard");

    private final String label;

    WeatherType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** Accepte les noms anglais et français (sans accents). */
    public static WeatherType byName(String name) {
        String n = name.toLowerCase(java.util.Locale.ROOT);
        switch (n) {
            case "clear": case "clair": case "degage": return CLEAR;
            case "cloudy": case "nuageux": return CLOUDY;
            case "rain": case "pluie": return RAIN;
            case "storm": case "orage": return STORM;
            case "fog": case "brouillard": return FOG;
            default: return null;
        }
    }

    public static WeatherType byOrdinal(int i) {
        WeatherType[] v = values();
        return (i < 0 || i >= v.length) ? CLEAR : v[i];
    }
}
