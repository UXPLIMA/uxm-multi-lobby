package com.uxplima.multilobby;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import com.uxplima.uxmlib.config.HoconConfig;
import org.junit.jupiter.api.Test;

class ShippedLobbyNamesTest {

    private static final Path RESOURCES = Path.of("src/main/resources");

    @Test
    void everyShippedLobbyIsNamedInEveryShippedLanguage() throws IOException {
        List<String> lobbies = HoconConfig.load(RESOURCES.resolve("lobbies.conf")).keys("lobbies").stream()
                .toList();
        assertThat(lobbies).isNotEmpty();

        try (Stream<Path> files = Files.list(RESOURCES.resolve("messages"))) {
            List<Path> languages = files.filter(
                            file -> file.getFileName().toString().endsWith(".conf"))
                    .toList();
            assertThat(languages).hasSizeGreaterThanOrEqualTo(2);
            for (Path language : languages) {
                HoconConfig catalogue = HoconConfig.load(language);
                for (String lobby : lobbies) {
                    assertThat(catalogue.getString("lobby." + lobby + ".name", ""))
                            .as("%s names %s", language.getFileName(), lobby)
                            .isNotBlank();
                }
            }
        }
    }
}
