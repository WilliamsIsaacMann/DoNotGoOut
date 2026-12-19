package com.donotgoout;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.block.Block;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Loads and saves config/donotgoout.json. Primitive fields keep their default
 * when a key is missing, so old config files keep working after an update.
 */
public final class DngoConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static volatile Values current = new Values();
    private static volatile Set<Block> exempt = Collections.emptySet();
    private static Path file;

    private DngoConfig() {
    }

    public static final class Values {
        public boolean enabled = true;
        public boolean true_darkness = true;
        public float max_darkness_alpha = 0.99F;
        public boolean mob_light_damage = true;
        public boolean mobs_avoid_light = true;
        public boolean sky_light_protects = true;
        public int light_damage_threshold = 6;
        public int instant_death_light = 15;
        public float hearts_per_second = 4.0F;
        public boolean player_gloom = true;
        public int gloom_max_light = 2;
        public int safe_light = 7;
        public int gloom_voices_seconds = 13;
        public int gloom_view_seconds = 18;
        public int gloom_manifest_seconds = 73;
        public boolean soul_enabled = true;
        public List<String> exempt_light_blocks = new ArrayList<>(Arrays.asList(
                "minecraft:sea_lantern",
                "minecraft:redstone_lamp",
                "minecraft:lit_redstone_lamp",
                "minecraft:end_portal",
                "minecraft:end_gateway",
                "minecraft:portal"));
    }

    public static Values get() {
        return current;
    }

    public static boolean isExempt(Block block) {
        return exempt.contains(block);
    }

    public static void load(Path path) {
        file = path;
        try {
            if (!Files.exists(path)) {
                save();
            } else {
                try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                    Values parsed = GSON.fromJson(reader, Values.class);
                    if (parsed != null) {
                        current = parsed;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[Do not go out.] could not read " + path + ": " + e);
        }
        resolveExemptBlocks();
    }

    /** Re-resolves registry names to blocks; call after the block registry is available. */
    public static void resolveExemptBlocks() {
        Set<Block> blocks = new LinkedHashSet<>();
        for (String name : current.exempt_light_blocks) {
            Block block = Block.getBlockFromName(name);
            if (block != null) {
                blocks.add(block);
            }
        }
        exempt = blocks;
    }

    public static void save() throws IOException {
        if (file == null) {
            return;
        }
        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            GSON.toJson(new Values(), writer);
        }
    }
}
