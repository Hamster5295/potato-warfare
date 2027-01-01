package io.github.hamster5295.potatowarfare.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;

/** Generates the mod's crafting, Create mixing and Create filling recipe JSON. */
final class ModRecipeProvider implements DataProvider {
  private static final String MOD_NAMESPACE = PotatoWarfareMod.MODID;

  private final PackOutput.PathProvider recipePathProvider;

  ModRecipeProvider(final PackOutput output) {
    this.recipePathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "recipe");
  }

  @Override
  public CompletableFuture<?> run(final CachedOutput output) {
    final List<CompletableFuture<?>> futures = new ArrayList<>();
    this.save(
        output,
        futures,
        "honeycomb_steamer",
        shapedRecipe(
            new String[] {" N ", "HHH", " S "},
            JsonObjectBuilder.key(
                'N', itemIngredient("create:nozzle"),
                'H', itemIngredient("minecraft:honeycomb"),
                'S', itemIngredient("minecraft:smoker")),
            modItem("honeycomb_steamer"),
            1));
    this.save(
        output,
        futures,
        "potato_turret",
        shapedRecipe(
            new String[] {" M ", " G ", " C "},
            JsonObjectBuilder.key(
                'C', itemIngredient("create:copper_casing"),
                'G', itemIngredient("create:cogwheel"),
                'M', itemIngredient("aeronautics:mounted_potato_cannon")),
            modItem("potato_turret"),
            1));
    this.save(
        output,
        futures,
        "spyglass_scope",
        shapedRecipe(
            new String[] {" S ", " C "},
            JsonObjectBuilder.key(
                'S', itemIngredient("minecraft:spyglass"),
                'C', itemIngredient("create:andesite_casing")),
            modItem("spyglass_scope"),
            1));

    this.save(
        output,
        futures,
        "boosted_carrot_from_coal_block_mixing",
        mixingRecipe(
            ListBuilder.ingredients(
                tagIngredient("c:storage_blocks/coal"), repeatedItem("minecraft:carrot", 32)),
            modItem("boosted_carrot"),
            32));
    this.save(
        output,
        futures,
        "boosted_carrot_from_coal_mixing",
        mixingRecipe(
            ListBuilder.ingredients(
                tagIngredient("minecraft:coals"), repeatedItem("minecraft:carrot", 2)),
            modItem("boosted_carrot"),
            2));
    this.save(
        output,
        futures,
        "ember_potato_mixing",
        mixingRecipe(
            ListBuilder.ingredients(
                itemIngredient("create:cinder_flour"), itemIngredient("minecraft:potato")),
            modItem("ember_potato"),
            1));
    this.save(
        output,
        futures,
        "hot_roll_filling",
        fillingRecipe(
            ListBuilder.ingredients(
                itemIngredient("minecraft:bread"), fluidIngredient("minecraft:lava", 100)),
            modItem("hot_roll")));
    this.save(
        output,
        futures,
        "solid_gold_carrot_pressing",
        pressingRecipe(
            ListBuilder.ingredients(itemIngredient("minecraft:golden_carrot")),
            modItem("solid_gold_carrot"),
            1));
    return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
  }

  @Override
  public String getName() {
    return "Potato Warfare recipes";
  }

  private void save(
      final CachedOutput output,
      final List<CompletableFuture<?>> futures,
      final String name,
      final JsonObject json) {
    final ResourceLocation id = ResourceLocation.fromNamespaceAndPath(MOD_NAMESPACE, name);
    futures.add(DataProvider.saveStable(output, json, this.recipePathProvider.json(id)));
  }

  private static String modItem(final String path) {
    return MOD_NAMESPACE + ":" + path;
  }

  private static JsonObject itemIngredient(final String item) {
    final JsonObject json = new JsonObject();
    json.addProperty("item", item);
    return json;
  }

  private static JsonObject tagIngredient(final String tag) {
    final JsonObject json = new JsonObject();
    json.addProperty("tag", tag);
    return json;
  }

  private static JsonObject fluidIngredient(final String fluid, final int amount) {
    final JsonObject json = new JsonObject();
    json.addProperty("type", "neoforge:single");
    json.addProperty("amount", amount);
    json.addProperty("fluid", fluid);
    return json;
  }

  private static JsonArray repeatedItem(final String item, final int count) {
    final JsonArray ingredients = new JsonArray();
    for (int i = 0; i < count; i++) {
      ingredients.add(itemIngredient(item));
    }
    return ingredients;
  }

  private static JsonObject shapedRecipe(
      final String[] pattern, final JsonObject key, final String resultId, final int count) {
    final JsonObject json = new JsonObject();
    json.addProperty("type", "minecraft:crafting_shaped");
    json.addProperty("category", "misc");
    final JsonArray patternJson = new JsonArray();
    for (final String row : pattern) {
      patternJson.add(row);
    }
    json.add("pattern", patternJson);
    json.add("key", key);
    json.add("result", result(resultId, count));
    return json;
  }

  private static JsonObject mixingRecipe(
      final JsonArray ingredients, final String resultId, final int count) {
    return processingRecipe("create:mixing", "heated", ingredients, resultId, count);
  }

  private static JsonObject pressingRecipe(
      final JsonArray ingredients, final String resultId, final int count) {
    return processingRecipe("create:pressing", null, ingredients, resultId, count);
  }

  private static JsonObject processingRecipe(
      final String type,
      final String heatRequirement,
      final JsonArray ingredients,
      final String resultId,
      final int count) {
    final JsonObject json = new JsonObject();
    json.addProperty("type", type);
    if (heatRequirement != null) {
      json.addProperty("heat_requirement", heatRequirement);
    }
    json.add("ingredients", ingredients);
    final JsonArray results = new JsonArray();
    results.add(result(resultId, count));
    json.add("results", results);
    return json;
  }

  private static JsonObject fillingRecipe(final JsonArray ingredients, final String resultId) {
    final JsonObject json = new JsonObject();
    json.addProperty("type", "create:filling");
    json.add("ingredients", ingredients);
    final JsonArray results = new JsonArray();
    final JsonObject result = new JsonObject();
    result.addProperty("id", resultId);
    results.add(result);
    json.add("results", results);
    return json;
  }

  private static JsonObject result(final String id, final int count) {
    final JsonObject result = new JsonObject();
    result.addProperty("count", count);
    result.addProperty("id", id);
    return result;
  }

  private static final class JsonObjectBuilder {
    private JsonObjectBuilder() {}

    private static JsonObject key(final Object... entries) {
      final JsonObject key = new JsonObject();
      for (int i = 0; i < entries.length; i += 2) {
        key.add(String.valueOf(entries[i]), (JsonObject) entries[i + 1]);
      }
      return key;
    }
  }

  private static final class ListBuilder {
    private ListBuilder() {}

    private static JsonArray ingredients(final Object... parts) {
      final JsonArray result = new JsonArray();
      for (final Object part : parts) {
        if (part instanceof JsonArray repeated) {
          repeated.forEach(result::add);
        } else if (part instanceof JsonObject ingredient) {
          result.add(ingredient);
        } else {
          throw new IllegalArgumentException("Unsupported ingredient: " + part);
        }
      }
      return result;
    }
  }
}
