package com.uxplima.multilobby.adapter.outbound;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LobbiesFileTest {

    private static final String OLD = """
            this-lobby = "lobby-1"

            # My two lobbies.
            lobbies {
              lobby-1 {
                proxy-name = "lobby1"
              }
              lobby-2 {
                proxy-name = "lobby2"
              }
            }

            status {
              interval-ms = 2000
            }
            """;

    @TempDir
    Path folder;

    @Test
    void anOldListMovesWithItsCommentAndTheRestStays() throws IOException {
        Path config = folder.resolve("config.conf");
        Files.writeString(config, OLD);

        assertThat(PluginSettings.moveLobbies(config)).isTrue();

        assertThat(Files.readString(folder.resolve(PluginSettings.LOBBIES_FILE)))
                .startsWith("# My two lobbies.\nlobbies {")
                .contains("proxy-name = \"lobby2\"");
        assertThat(Files.readString(config))
                .doesNotContain("lobbies {")
                .doesNotContain("My two lobbies")
                .contains("this-lobby = \"lobby-1\"")
                .contains("interval-ms = 2000");
    }

    @Test
    void theMovedListIsTheOneThePluginReads() throws IOException {
        Path config = folder.resolve("config.conf");
        Files.writeString(config, OLD);
        PluginSettings.moveLobbies(config);

        assertThat(new PluginSettings(config).current().directory().all())
                .extracting(lobby -> lobby.proxyName())
                .containsExactly("lobby1", "lobby2");
    }

    @Test
    void aListAlreadyInItsOwnFileIsLeftAlone() throws IOException {
        Path config = folder.resolve("config.conf");
        Files.writeString(config, OLD);
        Files.writeString(folder.resolve(PluginSettings.LOBBIES_FILE), "lobbies {}\n");

        assertThat(PluginSettings.moveLobbies(config)).isFalse();
        assertThat(Files.readString(config)).contains("lobbies {");
    }
}
