package io.github.odieusg.swiftstring.paper;

import io.github.odieusg.swiftstring.core.Swiftstring;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

/**
 * Runs before Paper looks for data packs, and writes Swiftstring's (the hidden crossbow charge
 * enchantment) into the main world's datapacks folder, so it loads on this same start-up. The pack
 * stays there if the plugin is removed, so a crossbow can never point at a missing enchantment.
 */
public final class PaperBootstrap implements PluginBootstrap {
    private static final String PACK_ROOT = "swiftstring-datapack/";
    private static final List<String> PACK_FILES = List.of(
            "data/swiftstring/enchantment/crossbow_charge.json",
            "data/swiftstring/tags/item/none.json"
    );
    // Data pack format 48 (Minecraft 1.21.1) and up: the old fields for 1.21.1 to 1.21.8,
    // min_format/max_format for 1.21.9 and later.
    private static final String PACK_MCMETA = """
            {
              "pack": {
                "description": "Swiftstring: hidden crossbow charge enchantment (written by the Swiftstring plugin)",
                "pack_format": 48,
                "supported_formats": [48, 999],
                "min_format": 48,
                "max_format": 999
              }
            }
            """;

    @Override
    public void bootstrap(BootstrapContext context) {
        Path pack = null;
        try {
            pack = worldFolder().resolve("datapacks").resolve(Swiftstring.MOD_ID);
            Files.createDirectories(pack);
            Files.writeString(pack.resolve("pack.mcmeta"), PACK_MCMETA, StandardCharsets.UTF_8);
            for (String file : PACK_FILES) {
                try (InputStream in = PaperBootstrap.class.getClassLoader().getResourceAsStream(PACK_ROOT + file)) {
                    if (in == null) {
                        throw new IOException("missing " + file + " in the plugin jar");
                    }
                    Path target = pack.resolve(file);
                    Files.createDirectories(target.getParent());
                    Files.write(target, in.readAllBytes());
                }
            }
        } catch (IOException | RuntimeException exception) {
            context.getLogger().error("Could not write the Swiftstring data pack" + (pack == null ? "" : " to " + pack)
                    + ": " + exception.getMessage() + ". Players without the mod will see the normal crossbow pull.");
        }
    }

    /** The main world's folder: server.properties level-name inside bukkit.yml's world-container. */
    static Path worldFolder() throws IOException {
        Path root = Path.of("").toAbsolutePath();
        String levelName = "world";
        Path properties = root.resolve("server.properties");
        if (Files.exists(properties)) {
            Properties values = new Properties();
            try (Reader reader = Files.newBufferedReader(properties, StandardCharsets.UTF_8)) {
                values.load(reader);
            }
            String name = values.getProperty("level-name", levelName).trim();
            if (!name.isEmpty()) {
                levelName = name;
            }
        }
        Path container = root;
        Path bukkit = root.resolve("bukkit.yml");
        if (Files.exists(bukkit)) {
            for (String line : Files.readAllLines(bukkit, StandardCharsets.UTF_8)) {
                String trimmed = line.trim();
                if (trimmed.startsWith("world-container:")) {
                    String value = trimmed.substring("world-container:".length()).trim().replace("'", "").replace("\"", "");
                    if (!value.isEmpty()) {
                        container = root.resolve(value);
                    }
                }
            }
        }
        return container.resolve(levelName);
    }
}
