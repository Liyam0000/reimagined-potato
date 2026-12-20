# SkyWeather (Forge 1.20.1)

Météo réaliste par zone, en remplacement de la météo vanilla.

## Ce que fait le mod
- Champ météo **continu** (bruit 3D) : la météo change selon l'endroit où tu es ET dans le temps, et dérive avec le vent.
- 5 types : dégagé, nuageux, pluie, orage, brouillard — avec une intensité de 0 à 1.
- **Brouillard réel** : la distance de vue est réduite (pluie ~120-250 blocs, orage ~60-140, brouillard ~40-320).
- **Pluie / orage** : niveau de pluie et d'orage appliqués côté client (ciel sombre, sons, particules), éclairs autour des joueurs dans les orages (visuels uniquement par défaut).
- **Vent** (direction + force) et **turbulence** par zone.
- À l'activation du serveur, la règle `doWeatherCycle` est mise sur `false` (météo vanilla coupée).

## Commandes (OP niveau 2)
- `/skyweather info` — météo à ta position (style METAR)
- `/skyweather set <clear|cloudy|rain|storm|fog> [intensité 0-1]` — force la météo partout
- `/skyweather clear` — retour au mode automatique

## API pour les autres mods
```java
WeatherData d = WeatherAPI.getAt(level, pos);   // type, intensité, vent, ...
d.windX(); d.windZ();      // blocs/s, direction VERS laquelle souffle le vent
d.visibility();            // blocs
d.turbulence();            // 0..1
WeatherAPI.describe(level, pos); // texte lisible
```
Côté client, `getAt` renvoie la météo autour du joueur (synchro toutes les 0,5 s).

## Compiler
1. Récupère le MDK Forge **1.20.1-47.3.0** (files.minecraftforge.net) et copie dans ce dossier `gradlew`, `gradlew.bat` et le dossier `gradle/` (ou installe Gradle 8.x).
2. `./gradlew build` → le jar est dans `build/libs/`.
3. Test : `./gradlew runClient`.

## Limites connues
- La pluie vanilla s'affiche en neige selon le biome (comportement normal de Minecraft).
- « Nuageux » n'a pas de rendu visuel propre (seulement un léger effet sur le brouillard/couleur).
- La météo vanilla côté serveur étant coupée, les effets « il pleut » vanilla (ex. mobs, irrigation) ne suivent pas SkyWeather.
- Les effets sur la physique des avions (vent, turbulence) passent par `WeatherAPI` : à brancher dans le mod d'avion.
