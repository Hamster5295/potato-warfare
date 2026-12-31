package io.github.hamster5295.potatowarfare.datagen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** Validates that every generated language file has the same non-empty key set. */
class LanguageKeyConsistencyTest {
  private static final String LANG_ROOT = "/assets/create_aeronautics_potato_warfare/lang/";
  private static final Pattern ENTRY =
      Pattern.compile("^\\s*\"((?:\\\\.|[^\"])*)\"\\s*:\\s*\"((?:\\\\.|[^\"])*)\"\\s*,?\\s*$");

  @Test
  void englishAndChineseKeysMatch() throws IOException {
    final Map<String, String> english = readLanguage("en_us.json");
    final Map<String, String> chinese = readLanguage("zh_cn.json");

    assertFalse(english.isEmpty());
    assertEquals(english.keySet(), chinese.keySet());
    for (final Map.Entry<String, String> entry : english.entrySet()) {
      assertFalse(entry.getValue().isBlank(), "Empty English translation: " + entry.getKey());
      assertFalse(
          chinese.get(entry.getKey()).isBlank(), "Empty Chinese translation: " + entry.getKey());
    }
  }

  private static Map<String, String> readLanguage(final String fileName) throws IOException {
    final String content;
    try (InputStream stream =
        LanguageKeyConsistencyTest.class.getResourceAsStream(LANG_ROOT + fileName)) {
      assertNotNull(stream);
      content = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
    }
    final Map<String, String> result = new LinkedHashMap<>();
    for (final String line : content.split("\\R")) {
      final Matcher matcher = ENTRY.matcher(line);
      if (matcher.matches()) {
        result.put(matcher.group(1), matcher.group(2));
      }
    }
    return result;
  }
}
