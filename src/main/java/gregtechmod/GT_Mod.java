package gregtechmod;

import gregtechmod.api.GTConsts;
import gregtechmod.api.GregTech_API;
import gregtechmod.api.enums.GT_ConfigCategories;
import gregtechmod.api.enums.GT_Items;
import gregtechmod.api.enums.Materials;
import gregtechmod.api.interfaces.IGT_Mod;
import gregtechmod.api.metatileentity.BaseMetaPipeEntity;
import gregtechmod.api.metatileentity.BaseMetaTileEntity;
import gregtechmod.api.util.GT_Config;
import gregtechmod.api.util.GT_Log;
import gregtechmod.api.util.GT_ModHandler;
import gregtechmod.api.util.GT_OreDictUnificator;
import gregtechmod.api.interfaces.IMetaTileEntity;
import gregtechmod.common.GT_AnvilHandler;
import gregtechmod.integration.crafttweaker.GregTechTweaker;
import gregtechmod.common.GT_GUIHandler;
import gregtechmod.common.GT_OreDictHandler;
import gregtechmod.common.GT_Proxy;
import gregtechmod.common.GT_TickHandler;
import gregtechmod.common.blocks.GT_BlockMetaID_Block;
import gregtechmod.common.blocks.GT_BlockMetaID_Block2;
import gregtechmod.common.blocks.GT_BlockMetaID_Machine;
import gregtechmod.common.blocks.GT_BlockMetaID_Ore;
import gregtechmod.common.blocks.GT_BlockMetaID_Stone1;
import gregtechmod.common.blocks.GT_Block_LightSource;
import gregtechmod.common.covers.GT_Cover_Generic;
import gregtechmod.common.covers.GT_Cover_None;
import gregtechmod.common.covers.GT_Cover_Redstone;
import gregtechmod.common.items.GT_MetaBlock2_Item;
import gregtechmod.common.items.GT_MetaBlock_Item;
import gregtechmod.common.items.GT_MetaMachine_Item;
import gregtechmod.common.items.GT_MetaOre_Item;
import gregtechmod.common.items.GT_MetaStone1_Item;
import gregtechmod.common.network.GT_ConnectionHandler;
import gregtechmod.common.network.GT_NetworkHandler;
import gregtechmod.common.tileentities.deprecated.GT_TileEntity_ComputerCube;
import gregtechmod.common.tileentities.deprecated.GT_TileEntity_LightSource;
import gregtechmod.common.tileentities.deprecated.GT_TileEntity_PlayerDetector;
import gregtechmod.common.tileentities.deprecated.GT_TileEntity_Sonictron;
import gregtechmod.common.tileentities.deprecated.TileEntitySuperconductor;
import gregtechmod.loaders.load.GT_CoverBehaviorLoader;
import gregtechmod.loaders.load.GT_SonictronLoader;
import gregtechmod.loaders.misc.GT_CoverLoader;
import gregtechmod.loaders.misc.GT_TooEasyModeLoader;
import gregtechmod.loaders.preload.GT_CircuitBehaviorLoader;
import gregtechmod.loaders.preload.GT_DictRegistratorPostItem;
import gregtechmod.loaders.preload.GT_DictRegistratorPreItem;
import gregtechmod.loaders.preload.GT_ItemLoader;
import gregtechmod.loaders.preload.GT_MetaTileEntityLoader;
import gregtechmod.loaders.preload.GT_OreProcessingLoader;

import java.io.File;
import java.io.PrintStream;
import java.util.Calendar;
import java.util.List;

import org.apache.logging.log4j.Logger;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.network.Packet;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.event.FMLConstructionEvent;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLInterModComms;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.registries.IForgeRegistry;

/**
 * Phase 2 loader. Items register on {@link RegistryEvent.Register} because the
 * item registry freezes before {@link FMLPreInitializationEvent}.
 * Mod id stays {@code gregtech_addon}.
 */
@Mod(modid = GT_Mod.MODID, name = "GregTech-Addon", version = GT_Mod.MOD_VERSION, dependencies = "required-after:ic2")
@Mod.EventBusSubscriber(modid = GT_Mod.MODID)
public class GT_Mod implements IGT_Mod {
    public static final String MODID = "gregtech_addon";
    /** Tag 4.16.44. The 1.7.10 {@code @Mod} string was still {@code 4.16.40}. */
    public static final String MOD_VERSION = "v416.44";
    /** 4.16.44 API identity. Compared with {@code ==} against every API {@code VERSION}. */
    public static volatile int VERSION = 416;

    public static Logger logger;

    @Mod.Instance(MODID)
    public static GT_Mod instance;

    public static GT_Proxy gregtechproxy;
    public static IForgeRegistry<Item> itemRegistry;
    public static boolean sNerfedStoneTools = true;
    /** 1.7.10 field. Config overwrite waits until the load phase that reads it. */
    public static boolean sSortToTheEnd = true;
    public static boolean mDoNotInit = false;

    public static boolean sThaumiumObtainable = false;
    public static boolean sNerfDustCrafting = true;
    public static boolean sCraftingUnification = true;
    public static boolean sInventoryUnification = true;
    public static boolean sIncreaseDungeonLoot = true;
    public static boolean sAxeWhenAdventure = true;
    public static boolean sSurvivalIntoAdventure = false;
    public static boolean sNerfedWoodPlank = true;
    public static boolean sNerfedWoodenTools = true;
    public static boolean sInvisibleOres = false;
    public static boolean sHardRock = false;
    public static boolean sHungerEffect = true;
    public static boolean mOnline = true;
    public static boolean mAlreadyPlayed = false;
    public static int sItemDespawnTime = 6000;
    public static int sUpgradeCount = 4;
    public static int sBlockStackSize = 64;
    public static int sOreStackSize = 64;
    public static int sWoodStackSize = 64;
    public static int sPlankStackSize = 64;
    public static net.minecraft.world.World mUniverse = null;
    public static final java.util.ArrayList<String> mSoundNames = new java.util.ArrayList<String>();
    public static final java.util.ArrayList<net.minecraft.item.ItemStack> mSoundItems = new java.util.ArrayList<net.minecraft.item.ItemStack>();
    public static final java.util.ArrayList<Integer> mSoundCounts = new java.util.ArrayList<Integer>();
    public static String sMessage = "";

    public GT_Mod() {
        instance = this;
        GregTech_API.gregtechmod = this;
        GT_LoadPhase.checkVersions();
    }

    public static void registerItem(Item item, String name) {
        if (item == null) return;
        if (item.getRegistryName() == null) item.setRegistryName(MODID, name);
        itemRegistry.register(item);
    }

    /**
     * Subset of the 1.7.10 preload that items and the ore-dictionary unificator need.
     * Blocks, tile entities, recipes, covers, and renderers stay out until their phases.
     */
    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        if (GregTech_API.sBlockList[1] != null) return;
        IForgeRegistry<Block> registry = event.getRegistry();
        registerBlock(registry, new GT_BlockMetaID_Block(), "block", 0);
        registerBlock(registry, new GT_BlockMetaID_Machine(), "machine", 1);
        registerBlock(registry, new GT_BlockMetaID_Ore(), "ore", 2);
        registerBlock(registry, new GT_Block_LightSource(), "light_source", 3);
        registerBlock(registry, new GT_BlockMetaID_Block2(), "block_2", 4);
        registerBlock(registry, new GT_BlockMetaID_Stone1(), "stone", 5);
        GregTech_API.registerMachineBlock(GregTech_API.sBlockList[0], new boolean[]{true, true, false, false, false, false, true, false, false, false, true, false, false, true, true, true});
        GregTech_API.registerMachineBlock(GregTech_API.sBlockList[1], new boolean[]{true});
        GregTech_API.registerMachineBlock(GregTech_API.sBlockList[4], new boolean[]{false, false, false, false, false, false, false, false, true, true, false, false, false, true});
        GregTech_API.registerMachineBlock(GregTech_API.sBlockList[4], 13);
    }

    private static void registerBlock(IForgeRegistry<Block> registry, Block block, String name, int index) {
        block.setRegistryName(MODID, name);
        registry.register(block);
        GregTech_API.sBlockList[index] = block;
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        itemRegistry = event.getRegistry();
        if (GregTech_API.sPreloadStarted) return;
        if (GregTech_API.sBlockList[0] != null) registerItem(new GT_MetaBlock_Item(GregTech_API.sBlockList[0]), "block");
        if (GregTech_API.sBlockList[1] != null) registerItem(new GT_MetaMachine_Item(GregTech_API.sBlockList[1]), "machine");
        if (GregTech_API.sBlockList[2] != null) registerItem(new GT_MetaOre_Item(GregTech_API.sBlockList[2]), "ore");
        if (GregTech_API.sBlockList[3] != null) registerItem(new ItemBlock(GregTech_API.sBlockList[3]), "light_source");
        if (GregTech_API.sBlockList[4] != null) registerItem(new GT_MetaBlock2_Item(GregTech_API.sBlockList[4]), "block_2");
        if (GregTech_API.sBlockList[5] != null) registerItem(new GT_MetaStone1_Item(GregTech_API.sBlockList[5]), "stone");

        if (FMLCommonHandler.instance().getSide().isClient()) {
            try {
                gregtechproxy = (GT_Proxy) Class.forName("gregtechmod.common.GT_Client").getDeclaredConstructor().newInstance();
            } catch (Throwable e) {
                GT_Log.log.error("Failed to instantiate GT_Client, falling back to GT_Proxy", e);
                gregtechproxy = new GT_Proxy();
            }
        } else {
            gregtechproxy = new gregtechmod.common.GT_Server();
        }
        GregTech_API.gregtechmod = instance;
        if (GregTech_API.sRecipeAdder == null) GregTech_API.sRecipeAdder = new gregtechmod.common.GT_RecipeAdder();
        if (GregTech_API.sDummyWorld == null) GregTech_API.sDummyWorld = new gregtechmod.common.GT_DummyWorld();

        File configRoot = Loader.instance().getConfigDir();
        File gtDir = new File(configRoot, "GregTech");
        if (!gtDir.exists()) gtDir.mkdirs();

        Configuration mainConfig = new Configuration(new File(gtDir, "GregTech.cfg"));
        mainConfig.load();
        GregTech_API.sRecipeFile = new GT_Config(new Configuration(new File(gtDir, "DynamicConfig.cfg")));
        GregTech_API.sMachineFile = new GT_Config(new Configuration(new File(gtDir, "MachineStats.cfg")));
        GregTech_API.sWorldgenFile = new GT_Config(new Configuration(new File(gtDir, "WorldGeneration.cfg")));
        GregTech_API.sMaterialProperties = new GT_Config(new Configuration(new File(gtDir, "MaterialProperties.cfg")));
        GregTech_API.sUnification = new GT_Config(new Configuration(new File(gtDir, "Unification.cfg")));
        GregTech_API.sSpecialFile = new GT_Config(new Configuration(new File(gtDir, "Other.cfg")));
        GregTech_API.sIDFile = new GT_Config(GT_Config.sConfigFileIDs = new Configuration(new File(gtDir, "IDs.cfg")));

        GregTech_API.sSpecialFile.mConfig.getCategory(GT_ConfigCategories.enchants.toString()).setComment("There you can set allowed enchant IDs to specific GT tools\nIt will let you apply choosen enchant in anvil to GT tool");
        GregTech_API.sUnification.mConfig.getCategory(GT_ConfigCategories.forceoredict.toString()).setComment("Forced OreDict registration\nAs examples, not any mod devs registering their blocks of ingots to OreDict\nTo disable force name type \"false\" insteadof name");

        openOreDictLog(configRoot);

        GregTech_API.sPreloadStarted = true;
        GT_Log.log.info("Getting required Items of other Mods.");
        GT_Items.Cell_Empty.set(GT_ModHandler.getIC2Item("cell", 1L));
        GT_Items.Cell_Water.set(GT_ModHandler.getIC2Item("waterCell", 1L));
        GT_Items.Cell_Lava.set(GT_ModHandler.getIC2Item("lavaCell", 1L));
        GT_Items.Cell_Air.set(GT_ModHandler.getIC2Item("airCell", 1L));
        GT_Items.IC2_Mixed_Metal_Ingot.set(GT_ModHandler.getIC2Item("mixedMetalIngot", 1L));
        GT_Items.IC2_Fertilizer.set(GT_ModHandler.getIC2Item("fertilizer", 1L));
        GT_Items.IC2_Resin.set(GT_ModHandler.getIC2Item("resin", 1L));
        GT_Items.IC2_Crop_Seeds.set(GT_ModHandler.getIC2Item("cropSeed", 1L));
        GT_Items.IC2_Grin_Powder.set(GT_ModHandler.getIC2Item("grinPowder", 1L));
        GT_Items.IC2_Energium_Dust.set(GT_ModHandler.getIC2Item("energiumDust", 1L));
        GT_Items.IC2_Scrap.set(GT_ModHandler.getIC2Item("scrap", 1L));
        GT_Items.IC2_Scrapbox.set(GT_ModHandler.getIC2Item("scrapBox", 1L));
        GT_Items.IC2_Fuel_Rod_Empty.set(GT_ModHandler.getIC2Item("fuelRod", 1L));
        GT_Items.IC2_Food_Can_Empty.set(GT_ModHandler.getIC2Item("tinCan", 1L));
        GT_Items.IC2_Food_Can_Filled.set(GT_ModHandler.getIC2Item("filledTinCan", 1L, 0));
        // IC2 1.12.2 ItemTinCan has no spoiled subtype (meta 1 has no model/texture).
        GT_Items.IC2_Food_Can_Spoiled.set(GT_ModHandler.getIC2Item("filledTinCan", 1L, 0));
        GT_Items.IC2_Industrial_Diamond.set(GT_ModHandler.getIC2Item("industrialDiamond", 1L, new ItemStack(Items.DIAMOND, 1)));
        GT_Items.IC2_Compressed_Coal_Ball.set(GT_ModHandler.getIC2Item("compressedCoalBall", 1L));
        GT_Items.IC2_Compressed_Coal_Chunk.set(GT_ModHandler.getIC2Item("coalChunk", 1L));
        GT_Items.Tool_Sword_Bronze.set(GT_ModHandler.getIC2Item("bronzeSword", 1L));
        GT_Items.Tool_Pickaxe_Bronze.set(GT_ModHandler.getIC2Item("bronzePickaxe", 1L));
        GT_Items.Tool_Shovel_Bronze.set(GT_ModHandler.getIC2Item("bronzeShovel", 1L));
        GT_Items.Tool_Axe_Bronze.set(GT_ModHandler.getIC2Item("bronzeAxe", 1L));
        GT_Items.Tool_Hoe_Bronze.set(GT_ModHandler.getIC2Item("bronzeHoe", 1L));
        GT_Items.Tool_Hammer_Forge.set(GT_ModHandler.getIC2Item("ForgeHammer", 1L));
        GT_Items.Credit_Iron.set(GT_ModHandler.getIC2Item("coin", 1L));
        GT_Items.Circuit_Basic.set(GT_ModHandler.getIC2Item("electronicCircuit", 1L));
        GT_Items.Circuit_Advanced.set(GT_ModHandler.getIC2Item("advancedCircuit", 1L));
        GT_Items.Upgrade_Overclocker.set(GT_ModHandler.getIC2Item("overclockerUpgrade", 1L));
        GT_Items.Upgrade_Transformer.set(GT_ModHandler.getIC2Item("transformerUpgrade", 1L));
        GT_Items.Upgrade_Battery.set(GT_ModHandler.getIC2Item("energyStorageUpgrade", 1L));

        GregTech_API.DEBUG_MODE = mainConfig.get("general", "Debug", false).getBoolean(false);
        GregTech_API.SECONDARY_DEBUG_MODE = mainConfig.get("general", "Debug2", false).getBoolean(false);
        GregTech_API.TICKS_FOR_LAG_AVERAGING = mainConfig.get("general", "TicksForLagAveragingWithScanner", 25).getInt(25);
        GregTech_API.MILLISECOND_THRESHOLD_UNTIL_LAG_WARNING = mainConfig.get("general", "MillisecondsPassedInGTTileEntityUntilLagWarning", 100).getInt(100);
        GregTech_API.IC_ENERGY_COMPATIBILITY = mainConfig.get("compatibility", "Industrialcraft.Energy", true).getBoolean(true);
        GregTech_API.RF_ENERGY_COMPATIBILITY = mainConfig.get("compatibility", "Cofh.Energy", true).getBoolean(true);
        GregTech_API.sMachineExplosions = mainConfig.get("machines", "machines_explosion_damage", true).getBoolean(false);
        GregTech_API.sMachineFlammable = mainConfig.get("machines", "machines_flammable", true).getBoolean(false);
        GregTech_API.sMachineNonWrenchExplosions = mainConfig.get("machines", "explosions_on_nonwrenching", true).getBoolean(false);
        GregTech_API.sMachineWireFire = mainConfig.get("machines", "wirefire_on_explosion", true).getBoolean(false);
        GregTech_API.sMachineFireExplosions = mainConfig.get("machines", "fire_causes_explosions", true).getBoolean(false);
        GregTech_API.sMachineRainExplosions = mainConfig.get("machines", "rain_causes_explosions", true).getBoolean(false);
        GregTech_API.sMachineThunderExplosions = mainConfig.get("machines", "lightning_causes_explosions", true).getBoolean(false);
        GregTech_API.sConstantEnergy = mainConfig.get("machines", "constant_need_of_energy", true).getBoolean(false);
        GregTech_API.sColoredGUI = mainConfig.get("machines", "colored_guis_when_painted", true).getBoolean(false);
        GregTech_API.sDoShowAllItemsInCreative = mainConfig.get("general", "show_all_metaitems_in_creative_and_NEI", false).getBoolean(false);
        GregTech_API.sHideUnusedIngotVariants = mainConfig.get("general", "hide_unused_ingot_variants", true, "Hide unused multi-ingot/multi-plate variants (ingotDouble..Quintuple, plateDouble..Quintuple) from creative and HEI/JEI.").getBoolean(true);
        GregTech_API.sDisableHiddenMetaItems = mainConfig.get("general", "disable_hidden_metaitems", false, "When true, skip generating items/OreDict entries matched by hide_unused_ingot_variants, hidden_metaitem_prefixes, and hidden_materials. Leave false for existing worlds.").getBoolean(false);
        GregTech_API.sHideZeroUseMetaItems = mainConfig.get("general", "hide_zero_use_metaitems", false, "When true, auto-hide any metaitem_1 variant with zero JEI/HEI recipe inputs and outputs at runtime.").getBoolean(false);
        GregTech_API.sRemoveIC2SimpleRecipes = mainConfig.get("general", "remove_ic2_simple_recipes", false, "When true, remove IC2 simple crafting-grid shortcut recipes (1 ingot + forge hammer -> plate, plate + forge hammer -> item casing, plate + cutter -> uninsulated cable, crushed/purified bronze dust mix) so progression routes through GregTech tools and machines.").getBoolean(false);
        GregTech_API.sHiddenMetaItemPrefixes.clear();
        for (String s : mainConfig.get("general", "hidden_metaitem_prefixes", new String[0], "Case-insensitive OrePrefixes names to hide (e.g. ingotDouble, plateDense, round, bolt, screw, ring).").getStringList()) {
            String trimmed = s == null ? "" : s.trim().toLowerCase(java.util.Locale.ROOT);
            if (!trimmed.isEmpty()) GregTech_API.sHiddenMetaItemPrefixes.add(trimmed);
        }
        GregTech_API.sHiddenMaterials.clear();
        for (String s : mainConfig.get("general", "hidden_materials", new String[0], "Case-insensitive Materials names to hide (e.g. Cerium, Dysprosium, Lanthanum, Neodymium, Yttrium).").getStringList()) {
            String trimmed = s == null ? "" : s.trim().toLowerCase(java.util.Locale.ROOT);
            if (!trimmed.isEmpty()) GregTech_API.sHiddenMaterials.add(trimmed);
        }
        sNerfedStoneTools = mainConfig.get("general", "smallerStoneToolDurability", true).getBoolean(true);

        sItemDespawnTime = mainConfig.get("general", "ItemDespawnTime", 6000).getInt(6000);
        sNerfDustCrafting = mainConfig.get("general", "NerfDustCrafting", true).getBoolean(true);
        sIncreaseDungeonLoot = mainConfig.get("general", "IncreaseDungeonLoot", true).getBoolean(true);
        sAxeWhenAdventure = mainConfig.get("general", "AdventureModeStartingAxe", true).getBoolean(true);
        sSurvivalIntoAdventure = mainConfig.get("general", "forceAdventureMode", false).getBoolean(false);
        sHungerEffect = mainConfig.get("general", "AFK_Hunger", false).getBoolean(false);
        sHardRock = mainConfig.get("general", "harderstone", false).getBoolean(false);
        sInvisibleOres = mainConfig.get("general", "hiddenores", true).getBoolean(true);
        sInventoryUnification = mainConfig.get("general", "InventoryUnification", true).getBoolean(true);
        sCraftingUnification = mainConfig.get("general", "CraftingUnification", true).getBoolean(true);
        sNerfedWoodPlank = mainConfig.get("general", "WoodNeedsSawForCrafting", true).getBoolean(true);
        sNerfedWoodenTools = mainConfig.get("general", "smallerWoodToolDurability", true).getBoolean(true);
        sSortToTheEnd = mainConfig.get("general", "EnsureToBeLoadedLast", true).getBoolean(true);
        if (mainConfig.get("general", "TooEasyMode", false).getBoolean(false)) {
            GregTech_API.sAfterGTPostload.add(new GT_TooEasyModeLoader());
        }
        mOnline = mainConfig.get("general", "online", true).getBoolean(false);
        sUpgradeCount = Math.min(64, Math.max(1, mainConfig.get("features", "UpgradeStacksize", 4).getInt()));
        sOreStackSize = Math.min(64, Math.max(16, mainConfig.get("features", "MaxOreStackSize", 64).getInt()));
        sWoodStackSize = Math.min(64, Math.max(16, mainConfig.get("features", "MaxLogStackSize", 64).getInt()));
        sPlankStackSize = Math.min(64, Math.max(16, mainConfig.get("features", "MaxPlankStackSize", 64).getInt()));
        sBlockStackSize = Math.min(64, Math.max(16, mainConfig.get("features", "MaxOtherBlockStackSize", 64).getInt()));
        GT_Config.system = (!GregTech_API.DEBUG_MODE && Calendar.getInstance().get(Calendar.MONTH) + 1 == 4 && Calendar.getInstance().get(Calendar.DATE) >= 1 && Calendar.getInstance().get(Calendar.DATE) <= 2);
        mainConfig.save();
        gregtechmod.common.config.GT_ToolBalanceConfig.load(mainConfig.getConfigFile().getParentFile());

        Materials.init(GregTech_API.sMaterialProperties);
        GT_OreDictHandler.instance.registerHandler();
        new GT_ItemLoader().run();
        new GT_DictRegistratorPreItem().run();
        new GT_DictRegistratorPostItem().run();
        for (Runnable toRun : GregTech_API.sToolsRegiter) {
            if (toRun != null) {
                try {
                    toRun.run();
                } catch (Throwable e) {
                    GT_Log.log.catching(e);
                }
            }
        }
        GregTech_API.sToolsRegiter.clear();
        GT_OreDictUnificator.activateUnificator();
        if (GregTech_API.sGTCoverload.isEmpty()) GregTech_API.sGTCoverload.add(new GT_CoverLoader());
        new GT_Cover_None();
        new GT_Cover_Generic();
        new GT_Cover_Redstone();
        new GT_OreProcessingLoader().run();
        new GT_CircuitBehaviorLoader().run();
        new GT_CoverBehaviorLoader().run();
        new GT_SonictronLoader().run();
        new GT_MetaTileEntityLoader().run();
        int machines = 0;
        for (IMetaTileEntity meta : GregTech_API.mMetaTileList) if (meta != null) machines++;
        GT_Log.log.info("Registered meta tiles count={}", Integer.valueOf(machines));
        GregTech_API.sPreloadFinished = true;
        if (GT_Log.ore != null) GT_Log.ore.flush();
        GT_Log.log.info("Preload-Phase finished.");
    }

    private static void openOreDictLog(File configRoot) {
        GT_Log.mOreDictLogFile = new File(configRoot.getParentFile(), "logs/GT_OreDict.log");
        File parent = GT_Log.mOreDictLogFile.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        if (!GT_Log.mOreDictLogFile.exists()) {
            try {
                GT_Log.mOreDictLogFile.createNewFile();
            } catch (Throwable e) {}
        }
        try {
            List<String> bufferedLog = ((GT_Log.LogBuffer) GT_Log.ore).mBufferedOreDictLog;
            GT_Log.ore = new PrintStream(GT_Log.mOreDictLogFile);
            GT_Log.ore.println("**********************************************************************");
            GT_Log.ore.println("* This is the complete Log of the GregTech OreDictionary Handler     *");
            GT_Log.ore.println("* Everything in the OreDict goes through it sometimes causing Errors *");
            GT_Log.ore.println("* These Errors are getting logged aswell as properly registered Ores *");
            GT_Log.ore.println("* If you see something fishy going on in this Log, such as improper  *");
            GT_Log.ore.println("* Items being registered, then mention it to the corresponding Mod   *");
            GT_Log.ore.println("* In case it mentions GregTech itself improperly registering Stuff   *");
            GT_Log.ore.println("* then please contact me about that immediatly                       *");
            GT_Log.ore.println("*                                                                    *");
            GT_Log.ore.println("* In case of something being 'ignored properly', that one isnt a Bug *");
            GT_Log.ore.println("**********************************************************************");
            bufferedLog.forEach(line -> GT_Log.ore.println(line));
            GT_Log.ore.flush();
        } catch (Throwable e) {}
    }

    @EventHandler
    public void onConstruction(FMLConstructionEvent event) {
        // CraftTweaker runs its scripts in its own preInit. That is before this mod's preInit.
        if (Loader.isModLoaded(GTConsts.CT_MODID)) {
            GregTechTweaker.init();
        }
    }

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger = event.getModLog();
        logger.info("GregTech-Addon {} preInit", MOD_VERSION);
        Class<? extends BaseMetaTileEntity> tileClass = GregTech_API.constructBaseMetaTileEntity().getClass();
        GameRegistry.registerTileEntity(tileClass, new ResourceLocation(MODID, "metatileentity"));
        GameRegistry.registerTileEntity(BaseMetaPipeEntity.class, new ResourceLocation(MODID, "metapipeentity"));
        GameRegistry.registerTileEntity(GT_TileEntity_ComputerCube.class, new ResourceLocation(MODID, "gregtech_computercube"));
        GameRegistry.registerTileEntity(GT_TileEntity_Sonictron.class, new ResourceLocation(MODID, "sonictron"));
        GameRegistry.registerTileEntity(TileEntitySuperconductor.class, new ResourceLocation(MODID, "superconductorwire"));
        GameRegistry.registerTileEntity(GT_TileEntity_PlayerDetector.class, new ResourceLocation(MODID, "playerdetector"));
        GameRegistry.registerTileEntity(GT_TileEntity_LightSource.class, new ResourceLocation(MODID, "gt_lightsource"));
        logger.info("GregTech-Addon registered machine tile {}", tileClass.getName());
        new GT_NetworkHandler().run();
        new GT_ConnectionHandler().run();
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new GT_GUIHandler());
        MinecraftForge.EVENT_BUS.register(new GT_TickHandler());
        MinecraftForge.EVENT_BUS.register(GT_AnvilHandler.class);
        if (FMLCommonHandler.instance().getSide().isClient()) {
            try {
                Class.forName("gregtechmod.api.enums.GT_ItemTextures").getDeclaredConstructor().newInstance();
            } catch (Throwable e) {
                logger.error("GT item textures failed to register", e);
            }
        }
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        if (Loader.isModLoaded("waila")) {
            FMLInterModComms.sendMessage("waila", "register", "gregtechmod.integration.waila.GT_WailaPlugin.register");
        }
    }

    @EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        if (FMLCommonHandler.instance().getSide().isClient()) {
            try {
                gregtechproxy.registerRenderers();
            } catch (Throwable e) {
                logger.error("Failed to register GT client renderers", e);
            }
        }
        if (Loader.isModLoaded("minefactoryreloaded")) {
            gregtechmod.integration.mfr.GT_MFRCompat.register();
        }
        if (Loader.isModLoaded("buildcraftcore")) {
            gregtechmod.loaders.load.GT_ItemIterator.registerBuildCraftWrenches();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void registerRecipes(RegistryEvent.Register<IRecipe> event) {
        if (GregTech_API.sRecipeAdder == null) GregTech_API.sRecipeAdder = new gregtechmod.common.GT_RecipeAdder();
        if (GregTech_API.sDummyWorld == null) GregTech_API.sDummyWorld = new gregtechmod.common.GT_DummyWorld();
        GT_LoadPhase.load();
        GT_LoadPhase.postload();
        GT_ModHandler.flushDeferredCraftingRecipes();
        if (GregTech_API.sRemoveIC2SimpleRecipes) {
            removeIC2SimpleRecipes();
        }
        if (GregTech_API.sRecipeFile.get(GT_ConfigCategories.Recipes.harderrecipes, "circuitRedAlloy", true)) {
            removeRedstoneCircuitRecipes();
        }
        ensureBronzeArmorRecipes();
        if (Loader.isModLoaded(GTConsts.CT_MODID)) {
            GT_Log.log.info("GT4 phase8 ct centrifuge recipes={}", Integer.valueOf(gregtechmod.common.recipe.RecipeMaps.CENTRIFUGE.getRecipes().size()));
        }
    }

    private static void removeIC2SimpleRecipes() {
        net.minecraftforge.registries.IForgeRegistryModifiable<IRecipe> registry =
            (net.minecraftforge.registries.IForgeRegistryModifiable<IRecipe>) net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES;
        List<ResourceLocation> toRemove = new java.util.ArrayList<ResourceLocation>();
        for (IRecipe r : registry.getValuesCollection()) {
            ResourceLocation rn = r.getRegistryName();
            if (rn == null || !"ic2".equals(rn.getResourceDomain())) continue;
            ItemStack out = r.getRecipeOutput();
            if (out == null || out.isEmpty() || out.getItem().getRegistryName() == null) continue;
            String outPath = out.getItem().getRegistryName().getResourcePath();
            boolean remove = false;
            if ("plate".equals(outPath) || "casing".equals(outPath)) {
                remove = true;
            } else if ("cable".equals(outPath) && recipeUsesIC2Tool(r, "cutter")) {
                remove = true;
            } else if ("dust".equals(outPath)) {
                String ul = out.getUnlocalizedName();
                if (ul != null && ul.toLowerCase(java.util.Locale.ROOT).contains("bronze")) {
                    remove = true;
                }
            }
            if (remove) toRemove.add(rn);
        }
        for (ResourceLocation rn : toRemove) {
            registry.remove(rn);
        }
        GT_Log.log.info("GT4 removed {} IC2 simple crafting recipes", Integer.valueOf(toRemove.size()));
    }

    private static boolean recipeUsesIC2Tool(IRecipe r, String toolPath) {
        for (net.minecraft.item.crafting.Ingredient ing : r.getIngredients()) {
            if (ing == null) continue;
            for (ItemStack st : ing.getMatchingStacks()) {
                if (st == null || st.isEmpty() || st.getItem().getRegistryName() == null) continue;
                ResourceLocation irn = st.getItem().getRegistryName();
                if ("ic2".equals(irn.getResourceDomain()) && toolPath.equals(irn.getResourcePath())) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void removeRedstoneCircuitRecipes() {
        ItemStack basic = GT_Items.Circuit_Basic.get(1);
        ItemStack adv = GT_Items.Circuit_Advanced.get(1);
        net.minecraftforge.registries.IForgeRegistryModifiable<IRecipe> registry =
            (net.minecraftforge.registries.IForgeRegistryModifiable<IRecipe>) net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES;
        List<ResourceLocation> toRemove = new java.util.ArrayList<ResourceLocation>();
        for (IRecipe r : registry.getValuesCollection()) {
            ResourceLocation rn = r.getRegistryName();
            if (rn == null || !"ic2".equals(rn.getResourceDomain())) continue;
            ItemStack out = r.getRecipeOutput();
            if (out == null || out.isEmpty()) continue;
            boolean isCircuit = (basic != null && basic.isItemEqual(out)) || (adv != null && adv.isItemEqual(out));
            if (isCircuit && recipeUsesItem(r, Items.REDSTONE)) {
                toRemove.add(rn);
            }
        }
        for (ResourceLocation rn : toRemove) {
            registry.remove(rn);
        }
        GT_Log.log.info("GT4 removed {} IC2 redstone circuit recipes (circuitRedAlloy=true)", Integer.valueOf(toRemove.size()));
    }

    private static boolean recipeUsesItem(IRecipe r, Item target) {
        for (net.minecraft.item.crafting.Ingredient ing : r.getIngredients()) {
            if (ing == null) continue;
            for (ItemStack st : ing.getMatchingStacks()) {
                if (st != null && !st.isEmpty() && st.getItem() == target) return true;
            }
        }
        return false;
    }

    private static void ensureBronzeArmorRecipes() {
        String[][] pieces = new String[][] {
            { "bronze_helmet",     "PPP", "PHP" },
            { "bronze_chestplate", "PHP", "PPP", "PPP" },
            { "bronze_leggings",   "PPP", "PHP", "P P" },
            { "bronze_boots",      "P P", "PHP" }
        };
        for (String[] p : pieces) {
            String itemName = p[0];
            ItemStack out = GT_ModHandler.findModItem("ic2", itemName, 1);
            if (out == null || out.isEmpty()) continue;
            int found = 0;
            for (IRecipe r : net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getValuesCollection()) {
                ItemStack res = r.getRecipeOutput();
                if (res != null && !res.isEmpty() && res.getItem() == out.getItem()) {
                    found++;
                    GT_Log.log.info("GT4 bronze armor recipe present: {} -> {} ({})", r.getRegistryName(), res, r.getClass().getSimpleName());
                }
            }
            if (found == 0) {
                Object[] shaped;
                if (p.length == 3) {
                    shaped = new Object[] { p[1], p[2], 'P', "plateBronze", 'H', gregtechmod.api.enums.GT_ToolDictNames.craftingToolHardHammer.toString() };
                } else {
                    shaped = new Object[] { p[1], p[2], p[3], 'P', "plateBronze", 'H', gregtechmod.api.enums.GT_ToolDictNames.craftingToolHardHammer.toString() };
                }
                gregtechmod.api.util.GT_CraftingRegistry.add(new net.minecraftforge.oredict.ShapedOreRecipe(GT_ModHandler.nextRecipeName("bronze_armor"), out, shaped));
                GT_Log.log.info("GT4 restored missing bronze armor recipe: ic2:{}", itemName);
            }
        }
    }

    @EventHandler
    public void onServerStarting(FMLServerStartingEvent event) {
        if (mDoNotInit) return;
        mUniverse = null;
        GT_TickHandler.isFirstTick = true;
        for (IMetaTileEntity meta : GregTech_API.mMetaTileList) {
            try {
                if (meta != null) meta.onServerStart();
            } catch (Throwable e) {
                GT_Log.log.catching(e);
            }
        }
    }

    @EventHandler
    public void onServerStopping(FMLServerStoppingEvent event) {
        if (mDoNotInit) return;
        for (IMetaTileEntity meta : GregTech_API.mMetaTileList) {
            try {
                if (meta != null) meta.onServerStop();
            } catch (Throwable e) {
                GT_Log.log.catching(e);
            }
        }
        mUniverse = null;
        GregTech_API.sWirelessRedstone.clear();
    }

    /**
     * One-shot world check. Set {@code GT4_PHASE3_PROOF=true} on the game process.
     * Places meta 0, logs the tile, then breaks it. Does nothing on a normal start.
     */
    @EventHandler
    public void onServerStarted(FMLServerStartedEvent event) {
        GregTech_API.sWirelessRedstone.clear();
        if (!"true".equalsIgnoreCase(System.getenv("GT4_PHASE3_PROOF"))) return;
        try {
            World world = FMLCommonHandler.instance().getMinecraftServerInstance().getWorld(0);
            BlockPos pos = world.getTopSolidOrLiquidBlock(new BlockPos(8, 0, 8)).up();
            ItemStack stack = new ItemStack(GregTech_API.sBlockList[1], 1, 0);
            GT_MetaMachine_Item item = (GT_MetaMachine_Item) stack.getItem();
            boolean placed = item.placeBlockAt(stack, null, world, pos, EnumFacing.UP, 0.5F, 0.5F, 0.5F, GregTech_API.sBlockList[1].getDefaultState());
            TileEntity tile = world.getTileEntity(pos);
            logger.info("GT4 phase3 proof placed={} pos={} block={} tile={} invalid={}",
                    Boolean.valueOf(placed), pos, world.getBlockState(pos).getBlock().getRegistryName(),
                    tile == null ? "null" : tile.getClass().getName(), Boolean.valueOf(tile != null && tile.isInvalid()));
            boolean broken = world.setBlockToAir(pos);
            TileEntity after = world.getTileEntity(pos);
            logger.info("GT4 phase3 proof broken={} pos={} block={} tile={}",
                    Boolean.valueOf(broken), pos, world.getBlockState(pos).getBlock().getRegistryName(),
                    after == null ? "null" : after.getClass().getName());
        } catch (Throwable e) {
            logger.error("GT4 phase3 proof failed", e);
        }
    }

    public boolean addSonictronSound(net.minecraft.item.ItemStack aItemStack, String aSoundName) {
        if (aItemStack == null || aItemStack.isEmpty() || aSoundName == null || aSoundName.equals("")) return false;
        mSoundItems.add(aItemStack);
        mSoundNames.add(aSoundName);
        mSoundCounts.add(aSoundName.startsWith("note.") ? Integer.valueOf(25) : Integer.valueOf(1));
        return true;
    }

    public static File getSaveDirectory() {
        return mUniverse != null && mUniverse.getSaveHandler() != null ? mUniverse.getSaveHandler().getWorldDirectory() : null;
    }

    @Override
    public boolean allowPacketToBeSent(Packet aPacket, EntityPlayerMP aPlayer) {
        return true;
    }

    @Override
    public boolean isServerSide() {
        return gregtechproxy.isServerSide();
    }

    @Override
    public boolean isClientSide() {
        return gregtechproxy.isClientSide();
    }

    @Override
    public EntityPlayer getThePlayer() {
        return gregtechproxy.getThePlayer();
    }

    @Override
    public int addArmor(String aArmorPrefix) {
        return gregtechproxy.addArmor(aArmorPrefix);
    }

    @Override
    public void doSonictronSound(ItemStack aStack, net.minecraft.world.World aWorld, double aX, double aY, double aZ) {
        gregtechproxy.doSonictronSound(aStack, aWorld, aX, aY, aZ);
    }
}
