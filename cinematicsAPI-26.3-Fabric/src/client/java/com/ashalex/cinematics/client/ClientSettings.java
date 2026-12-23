package com.ashalex.cinematics.client;

import com.ashalex.cinematics.CinematicsMod;
import com.ashalex.cinematics.camera.CameraSettings;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ClientSettings {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("cinematics.json");
    private static ClientSettings current = load();

    public float shake = 1f;
    public float zoom = 1f;
    public boolean moveCamera = true;
    public boolean altSkipIcon = false;

    public CameraSettings forCamera() {
        return new CameraSettings(shake, zoom, moveCamera);
    }

    public static ClientSettings get() {
        return current;
    }

    private static ClientSettings load() {
        if (Files.notExists(FILE)) return new ClientSettings();
        try {
            ClientSettings loaded = GSON.fromJson(Files.readString(FILE), ClientSettings.class);
            if (loaded != null) return loaded;
        } catch (IOException | JsonParseException e) {
            CinematicsMod.LOGGER.warn("Could not read {}, using default settings", FILE, e);
        }
        return new ClientSettings();
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            CinematicsMod.LOGGER.warn("Could not save {}", FILE, e);
        }
    }
}
