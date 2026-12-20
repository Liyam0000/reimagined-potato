package net.skymods.skyweather;

import java.util.Arrays;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.skymods.skyweather.weather.WeatherData;
import net.skymods.skyweather.weather.WeatherManager;
import net.skymods.skyweather.weather.WeatherSavedData;
import net.skymods.skyweather.weather.WeatherType;

@Mod.EventBusSubscriber(modid = SkyWeather.MODID)
public final class WeatherCommands {
    private WeatherCommands() {}

    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent e) {
        register(e.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("skyweather")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("info").executes(WeatherCommands::info))
                .then(Commands.literal("clear").executes(WeatherCommands::clear))
                .then(Commands.literal("set")
                        .then(Commands.argument("type", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(
                                        Arrays.stream(WeatherType.values()).map(t -> t.name().toLowerCase()), b))
                                .executes(c -> set(c, 1.0f))
                                .then(Commands.argument("intensity", FloatArgumentType.floatArg(0f, 1f))
                                        .executes(c -> set(c, FloatArgumentType.getFloat(c, "intensity")))))));
    }

    private static int set(CommandContext<CommandSourceStack> c, float intensity) {
        String name = StringArgumentType.getString(c, "type");
        WeatherType t = WeatherType.byName(name);
        if (t == null) {
            c.getSource().sendFailure(Component.literal("Type inconnu : " + name
                    + " (clear, cloudy, rain, storm, fog)"));
            return 0;
        }
        MinecraftServer server = c.getSource().getServer();
        WeatherSavedData d = WeatherManager.data(server);
        d.forcedType = t;
        d.forcedIntensity = intensity;
        d.setDirty();
        c.getSource().sendSuccess(() -> Component.literal(
                "Météo forcée : " + t.label() + " (intensité " + intensity + ")"), true);
        return 1;
    }

    private static int clear(CommandContext<CommandSourceStack> c) {
        WeatherSavedData d = WeatherManager.data(c.getSource().getServer());
        d.forcedType = null;
        d.setDirty();
        c.getSource().sendSuccess(() -> Component.literal("Météo automatique rétablie."), true);
        return 1;
    }

    private static int info(CommandContext<CommandSourceStack> c) {
        Vec3 p = c.getSource().getPosition();
        WeatherData w = WeatherManager.sample(c.getSource().getServer(), p.x, p.z);
        c.getSource().sendSuccess(() -> Component.literal(w.describe()), false);
        return 1;
    }
}
