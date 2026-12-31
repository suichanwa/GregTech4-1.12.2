# GregTech 4 (1.12.2) CraftTweaker Integration

GregTech 4 registers ZenScript classes under `mods.gregtechmod.*` when CraftTweaker 2 is loaded.

## Imports

```zenscript
import mods.gregtechmod.recipe.RecipeMaps;
import mods.gregtechmod.recipe.RecipeFactory;
import mods.gregtechmod.recipe.Recipe;
import mods.gregtechmod.IC2Util;
```

## Available Recipe Maps

Use `RecipeMaps.getRecipeMap(name)` (case-insensitive). Real field names from `RecipeMaps`:

### Machines
- `FUSION_REACTOR`
- `CENTRIFUGE`
- `ELECTROLYZER`
- `GRINDER`
- `BLAST_FURNACE`
- `BRONZE_BLAST_FURNACE`
- `IMPLOSION_COMPRESSOR`
- `SAWMILL`
- `VACUUM_FREEZER`
- `CHEMICAL`
- `DISTILLATION`
- `WIREMILL`
- `BENDING`
- `ALLOY_SMELTING`
- `ASSEMBLING`
- `CANNING`
- `LATHE`
- `CUTTING`
- `EXTRUDING`
- `HAMMER`
- `PRINTER`
- `PULVERIZING`

### Generators / Fuels
- `DIESEL_FUELS`
- `TURBINE_FUELS`
- `HOT_FUELS`
- `DENSE_FUELS`
- `PLASMA_FUELS`
- `MAGIC_FUELS`
- `STEAM_FUELS`

### Compat / Wrapper Maps
- `MACERATION`
- `EXTRACTION`
- `COMPRESSION`
- `RECYCLING`
- `SCANNING`
- `MELTING`
- `THERMAL_BOILER`

## RecipeMap Methods & Getters

- `getRecipes() : Recipe[]`
- `findRecipe(IItemStack[] itemsIn, ILiquidStack[] liquidsIn) : Recipe`
- `register(Recipe recipe) : bool`
- `remove(Recipe recipe) : bool`
- `factory() : RecipeFactory`
- Getters: `minInputs`, `maxInputs`, `minOutputs`, `maxOutputs`, `minFluidInputs`, `maxFluidInputs`, `minFluidOutputs`, `maxFluidOutputs`

## RecipeFactory Builder

Chainable methods on `map.factory()`:
- `EUt(int energy)`
- `duration(int ticks)`
- `startEU(int amount)` (fusion recipes)
- `setShaped(bool value)`
- `nonConsumable(IItemStack stack)`
- `circuit(int config)` (integrated circuit helper)
- `input(IIngredient ingredient)` / `inputs(IIngredient... ingredients)`
- `fluidInput(ILiquidStack fluid)` / `fluidInputs(ILiquidStack... fluids)`
- `output(IItemStack output)` / `outputs(IItemStack... outputs)`
- `chancedOutput(IItemStack output, int chance)`
- `fluidOutput(ILiquidStack fluid)` / `fluidOutputs(ILiquidStack... fluids)`
- `withMeta(string key, int value)` (for example `"minTemp"` on `BLAST_FURNACE`)
- `build() : Recipe`
- `buildAndRegister()`

## Recipe Getters & Methods

- `duration`, `EUt`, `startEU`, `shaped`, `fluidRecipe`, `metaKeys`
- `getMeta(string key)`
- `outputs`, `chancedOutputs`, `getAllOutputs()`, `fluidOutputs`
- `inputs`, `fluidInputs`
- `CTIngredient`: `count`, `variants`
- `CTChancedOutput`: `stack`, `chance`

## IC2Util Helpers

```zenscript
IC2Util.removeExtractorRecipe(input, /*optional*/ output);
IC2Util.removeCompressorRecipe(input, /*optional*/ output);
IC2Util.removeThermalCentrifugeRecipe(input, /*optional*/ output);
IC2Util.removeOreWashingRecipe(input, /*optional*/ output);
IC2Util.removeMaceratorRecipe(input, /*optional*/ output);
```

## Examples

### Add a Centrifuge Recipe

```zenscript
import mods.gregtechmod.recipe.RecipeMaps;

val centrifuge = RecipeMaps.getRecipeMap("CENTRIFUGE");
centrifuge.factory()
    .input(<minecraft:dirt> * 4)
    .outputs(<minecraft:clay_ball>, <minecraft:sand>)
    .chancedOutput(<minecraft:gravel>, 5000)
    .EUt(5)
    .duration(100)
    .buildAndRegister();
```

### Add a Blast Furnace Recipe with Minimum Heat

```zenscript
import mods.gregtechmod.recipe.RecipeMaps;

val blast = RecipeMaps.getRecipeMap("BLAST_FURNACE");
blast.factory()
    .input(<ore:ingotIron>)
    .output(<minecraft:iron_block>)
    .EUt(128)
    .duration(200)
    .withMeta("minTemp", 1500)
    .buildAndRegister();
```

### Remove an Existing Recipe

```zenscript
import mods.gregtechmod.recipe.RecipeMaps;

val wiremill = RecipeMaps.getRecipeMap("WIREMILL");
val existing = wiremill.findRecipe([<minecraft:iron_ingot>], []);
if (!isNull(existing)) {
    wiremill.remove(existing);
}
```
