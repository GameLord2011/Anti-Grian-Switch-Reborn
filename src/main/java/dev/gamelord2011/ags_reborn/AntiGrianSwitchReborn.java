package dev.gamelord2011.ags_reborn;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.Style;

import java.io.IOException;

import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import org.lwjgl.sdl.SDLKeyboard;
import org.lwjgl.sdl.SDLScancode;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class AntiGrianSwitchReborn implements ClientModInitializer {
	public static final String MOD_ID = "ags_reborn";
    public static boolean enableFallingEntityBug = false;
    private static boolean controlHeld;
    private static String key;
    private static boolean countdown = false;
    private static int ticks_since_last_pressed = 0;

    private void toggleBug() {
        enableFallingEntityBug ^= true;
        Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(
            Component.translatable(enableFallingEntityBug ? AgsLang.getRuntimeKeySwitchOn() : AgsLang.getRuntimeKeySwitchOff()) // The odds that anyone'll see this are slim, but still possible.
                .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(0x9c2c2d))) // The color that Grian uses in his skin's shirt.
        );
    }

    public void onInitializeClient() {
        // register keybindings immediately using the runtime-random keys (generated at class load)
        Path configPath = FabricLoader.getInstance().getConfigDir().resolve("ags_reborn.json");
        JsonObject config = new JsonObject();
        config.addProperty("hold_ctrl", true);
        config.addProperty("key", "g");

        controlHeld = true;
        key = "g";

        if(Files.exists(configPath)) {
            String c;
            try {
                c = Files.readString(configPath);
                JsonObject cfg = JsonParser.parseString(c).getAsJsonObject();

                key = cfg.get("key").getAsString();
                controlHeld = cfg.get("hold_ctrl").getAsBoolean();
            } catch (IOException e) {}
        } else {
            try {
                Files.writeString(configPath, "{\n    \"hold_ctrl\": true,\n    \"key\": \"g\"\n}", StandardOpenOption.CREATE);
            } catch(IOException e) {
                e.printStackTrace();
            }
        }

        // key handling, more e-🐟-ent than you'd think (roughly +3 µs / client tick on my pc)
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if(countdown && ticks_since_last_pressed < 5) {
                ticks_since_last_pressed++;
                return;
            }

            if(ticks_since_last_pressed == 5) {
                countdown = false;
                ticks_since_last_pressed = 0;
                return;
            }

            ByteBuffer keebState = SDLKeyboard.SDL_GetKeyboardState();

            boolean keyPressed = keebState.get(SDLKeyboard.SDL_GetScancodeFromName(key.toUpperCase())) != 0;
            boolean ctrl = (keebState.get(SDLScancode.SDL_SCANCODE_LCTRL) | keebState.get(SDLScancode.SDL_SCANCODE_RCTRL)) != 0;

            if (controlHeld == true) {
                if (keyPressed && ctrl) {
                    toggleBug();
                    ticks_since_last_pressed = 0;
                    countdown = true;
                }
            } else {
                toggleBug();
                ticks_since_last_pressed = 0;
                countdown = true;
            }
        });
    }
}
