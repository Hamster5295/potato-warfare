package io.github.hamster5295.potatowarfare.items.ammo;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class PoopSkyAmmoTest {
  private static final String MOD = "create_aeronautics_potato_warfare";

  private JsonObject load(String path) throws IOException {
    try (var stream = getClass().getResourceAsStream("/data/" + MOD + "/" + path + ".json")) {
      assertNotNull(stream, path);
      return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8))
          .getAsJsonObject();
    }
  }

  private JsonObject projectile(String id) throws IOException {
    var type = load("create/potato_projectile/type/" + id);
    assertEquals("#" + MOD + ":poopsky/" + id, type.get("items").getAsString());
    var entry = load("tags/item/poopsky/" + id).getAsJsonArray("values").get(0).getAsJsonObject();
    assertEquals("poopsky:" + id, entry.get("id").getAsString());
    assertFalse(entry.get("required").getAsBoolean());
    return type;
  }

  @Test
  void optionalAmmoHasMatchingBlockAndEntityEffects() throws IOException {
    var normal = projectile("poop");
    var gold = projectile("golden_poop");
    var chili = projectile("chili_poop");
    assertTrue(gold.get("damage").getAsInt() > normal.get("damage").getAsInt());
    for (String target : new String[] {"block", "entity"}) {
      String hit = "on_" + target + "_hit";
      String suffix = target.equals("block") ? "" : "_entity";
      var basic = normal.getAsJsonObject(hit);
      var strong = gold.getAsJsonObject(hit);
      var hot = chili.getAsJsonObject(hit);
      assertEquals(MOD + ":explode" + suffix, basic.get("type").getAsString());
      assertEquals(basic.get("type"), strong.get("type"));
      assertTrue(strong.get("radius").getAsFloat() > basic.get("radius").getAsFloat());
      assertEquals(MOD + ":explode_ignite" + suffix, hot.get("type").getAsString());
      assertTrue(hot.get("ignite_chance").getAsFloat() > 0);
    }
  }
}
