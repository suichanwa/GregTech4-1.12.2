package gregtechmod.common;

import gregtechmod.GT_Mod;
import gregtechmod.api.GregTech_API;
import gregtechmod.api.enums.Dyes;
import gregtechmod.api.enums.GT_ConfigCategories;
import gregtechmod.api.enums.GT_OreDictNames;
import gregtechmod.api.enums.GT_ToolDictNames;
import gregtechmod.api.enums.Materials;
import gregtechmod.api.enums.OrePrefixes;
import gregtechmod.api.util.GT_Log;
import gregtechmod.api.util.GT_ModHandler;
import gregtechmod.api.util.GT_OreDictUnificator;
import gregtechmod.api.util.GT_RecipeRegistrator;
import gregtechmod.api.util.GT_Utility;
import gregtechmod.api.util.OreDictEntry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.ProgressManager;
import net.minecraftforge.fml.common.ProgressManager.ProgressBar;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.OreDictionary.OreRegisterEvent;

@SuppressWarnings("deprecation")
public class GT_OreDictHandler {
	public static final GT_OreDictHandler instance = new GT_OreDictHandler();
	
	private final Map<OrePrefixes, List<OreDictEntry>> mEvents = new HashMap<>();
	private final List<String> mIgnoredItems = Arrays.asList(new String[]{"itemRawRubber", "itemSilicon", "itemBacon", "itemJetpackAccelerator", "itemLazurite", "itemIridium", "itemTear", "itemClaw", "itemFertilizer", "itemTar", "itemSlimeball", "itemCoke", "itemBeeswax", "itemBeeQueen", "itemForcicium", "itemForcillium", "itemRoyalJelly", "itemHoneydew", "itemHoney", "itemPollen", "itemReedTypha", "itemSulfuricAcid", "itemPotash", "itemCompressedCarbon", "itemBitumen", "itemBioFuel", "itemCokeSugar", "itemCokeCactus", "itemCharcoalSugar", "itemCharcoalCactus", "itemSludge", "itemEnrichedAlloy", "itemQuicksilver", "itemMercury", "itemOsmium", "itemUltimateCircuit", "itemEnergizedStar", "itemAntimatterMolecule", "itemAntimatterGlob", "itemCoal", "itemBoat", "itemHerbalMedicineCake", "itemCakeSponge", "itemFishandPumpkinCakeSponge", "itemSoulCleaver", "itemInstantCake", "itemWhippingCream", "itemGlisteningWhippingCream", "itemCleaver", "itemHerbalMedicineWhippingCream", "itemStrangeWhippingCream", "itemBlazeCleaver", "itemBakedCakeSponge", "itemMagmaCake", "itemGlisteningCake", "itemOgreCleaver", "itemFishandPumpkinCake", "itemMagmaWhippingCream", "itemMultimeter", "itemSuperconductor"});
	private final List<String> mIgnoredNames = Arrays.asList(new String[]{"whiteStone", "stoneSlab", "clayBowl", "clayPlate", "ceramicBowl", "ceramicPlate", "ovenRack", "clayCup", "ceramicCup", "batteryBox", "transmutationStone", "torchRedstoneActive", "coal", "charcoal", "cloth", "cobblestoneSlab", "stoneBrickSlab", "cobblestoneWall", "stoneBrickWall", "cobblestoneStair", "stoneBrickStair", "blockCloud", "blockDirt", "blockTyrian", "blockCarpet", "blockFft", "blockLavastone", "blockHolystone", "blockConcrete", "sunnariumPart", "brSmallMachineCyaniteProcessor", "meteoriteCoal", "blockCobble", "pressOreProcessor", "crusherOreProcessor", "grinderOreProcessor", "blockRubber", "blockHoney", "blockHoneydew", "blockPeat", "blockRadioactive", "blockSlime", "blockCocoa", "blockSugarCane", "blockLeather", "blockClayBrick", "solarPanelHV", "cableRedNet", "stoneBowl", "crafterWood", "taintedSoil", "brickXyEngineering", "breederUranium", "wireMill", "chunkLazurite", "aluminumNatural", "aluminiumNatural", "naturalAluminum", "naturalAluminium", "antimatterMilligram", "antimatterGram", "strangeMatter", "coalGenerator", "electricFurnace", "unfinishedTank", "valvePart", "aquaRegia", "leatherSeal", "leatherSlimeSeal", "hambone", "slimeball", "enrichedUranium", "camoPaste"});
	private final List<String> mInvalidNames = Arrays.asList(new String[]{"bloodstoneOre", "universalCable", "bronzeTube", "ironTube", "netherTube", "obbyTube", "infiniteBattery", "eliteBattery", "advancedBattery", "10kEUStore", "blueDye", "MonazitOre", "quartzCrystal", "whiteLuminiteCrystal", "darkStoneIngot", "invisiumIngot", "demoniteOrb", "enderGem", "starconiumGem", "osmoniumIngot", "tapaziteGem", "zectiumIngot", "foolsRubyGem", "rubyGem", "meteoriteGem", "adamiteShard", "sapphireGem", "copperIngot", "ironStick", "goldStick", "diamondStick", "reinforcedStick", "draconicStick", "emeraldStick", "copperStick", "tinStick", "silverStick", "bronzeStick", "steelStick", "leadStick", "manyullynStick", "arditeStick", "cobaltStick", "aluminiumStick", "alumiteStick", "oilsandsOre", "copperWire", "superconductorWire", "sulfuricAcid", "conveyorBelt", "ironWire", "aluminumWire", "aluminiumWire", "silverWire", "tinWire", "dustSiliconSmall", "AluminumOre", "plateHeavyT2", "blockWool", "alloyPlateEnergizedHardened", "gasWood", "alloyPlateEnergized", "SilverOre", "LeadOre", "TinOre", "CopperOre", "silverOre", "leadOre", "tinOre", "copperOre", "bauxiteOre", "HSLivingmetalIngot", "oilMoving", "oilStill", "oilBucket", "petroleumOre", "dieselFuel", "diamondNugget", "planks", "wood", "stick", "sticks", "naquadah", "obsidianRod", "stoneRod", "thaumiumRod", "steelRod", "netherrackRod", "woodRod", "ironRod", "cactusRod", "flintRod", "copperRod", "cobaltRod", "alumiteRod", "blueslimeRod", "arditeRod", "manyullynRod", "bronzeRod", "boneRod", "slimeRod"});
	private final List<String> mIgnoredPrefixes = Arrays.asList(new String[]{"reactor", "mffs", "projred", "ganys"});
	private boolean mActivated = false;
	
	@SubscribeEvent
    public void registerOre(OreRegisterEvent aEvent) {
		if (GT_Mod.mDoNotInit || aEvent == null || aEvent.getOre() == null || aEvent.getOre().getItem() == null || aEvent.getName() == null || aEvent.getName().equals("") || mIgnoredNames.contains(aEvent.getName())) return;
		
		try {
			if (aEvent.getOre().getCount() != 1) {
				GT_Log.log.warn("WARNING: '" + aEvent.getName() + "' is either being misused by another Mod or has been wrongly registered, as the stackSize of the Event-Stack is not 1!!!");
			}
			
			aEvent.getOre().setCount(1);
			
			ModContainer tContainer = Loader.instance().activeModContainer();
			String aMod = tContainer == null ? "minecraft" : tContainer.getModId();
			
			
	    	if (aMod.toLowerCase().contains("tconstruct") || aMod.toLowerCase().contains("xycraft") || (aMod.toLowerCase().contains("natura") || aMod.toLowerCase().contains("natural"))) return;
			if (mActivated || GregTech_API.sPostloadStarted || GT_Mod.sSortToTheEnd && GregTech_API.sLoadFinished) {
				GT_Log.log.warn("WARNING: " + aMod + " attempted to register " + aEvent.getName() + " very late at the OreDictionary! Some Functionality may not work as expected! Sometimes registration in Postload is required, but you should always register OreDictionary Items in the Load Phase whenever possible.");
			}
	    	
			String e = aMod + " -> " + aEvent.getName();
			String tAssosiation = GT_OreDictUnificator.getAssociation(aEvent.getOre());
			if(GT_Utility.isStringValid(tAssosiation) && tAssosiation.equals(aEvent.getName())) {
                GT_Log.ore.println(e + " is ambiguous, this is an Error.");
                GT_Log.log.warn("WARNING: The OreDict-Registration of " + aEvent.getName() + " by " + aMod + " is ambiguous. Please check if the Item hasn\'t already been registered under that Name, before registering it a second time!");
             } else {
            	 if (aEvent.getName().startsWith("item") && this.mIgnoredItems.contains(aEvent.getName())) {
            		 GT_Log.ore.println(e);
            		 if (aEvent.getName().equals("itemCopperWire")) {
            			 GT_OreDictUnificator.registerOre(GT_OreDictNames.craftingWireCopper, aEvent.getOre());
            		 }
            	 } else if(this.mIgnoredNames.contains(aEvent.getName())) {
                     GT_Log.ore.println(e + " is getting ignored via hardcode.");
                  } else if(aEvent.getName().equals("stone")) {
                     GT_OreDictUnificator.registerOre("stoneSmooth", aEvent.getOre());
                  } else if(aEvent.getName().equals("cobblestone")) {
                     GT_OreDictUnificator.registerOre("stoneCobble", aEvent.getOre());
                  } else if(!aEvent.getName().contains("|") && !aEvent.getName().contains("*") && !aEvent.getName().contains(":") && !aEvent.getName().contains(".") && !aEvent.getName().contains("$")) {
                      for (String tName : this.mIgnoredPrefixes) {
                    	  if (aEvent.getName().startsWith(tName)) {
                    		  GT_Log.ore.println(e + " is using an ignored Prefix and is therefor getting ignored via hardcode.");
                              return;
                    	  }
                      }

                      if(aEvent.getName().equals("copperWire")) {
                         GT_OreDictUnificator.registerOre(GT_OreDictNames.craftingWireCopper, aEvent.getOre());
                      }

                      if(aEvent.getName().equals("sheetPlastic")) {
                         GT_OreDictUnificator.registerOre(OrePrefixes.plate, Materials.Plastic, aEvent.getOre());
                      }

                      if(aEvent.getName().contains(" ")) {
                         GT_Log.ore.println(e + " is getting re-registered because the OreDict Name containing invalid spaces.");
                         GT_Log.log.warn("WARNING: \'" + aEvent.getName() + "\' is an invalid OreDictionary Name, as it contains spaces! Register it without spaces to fix that.");
                         GT_OreDictUnificator.registerOre(aEvent.getName().replaceAll(" ", ""), GT_Utility.copyAmount(1L, aEvent.getOre()));
                      } else if(this.mInvalidNames.contains(aEvent.getName())) {
                         GT_Log.ore.println(e + " is wrongly registered and therefor getting ignored.");
                         GT_Log.log.error("WARNING: \'" + aEvent.getName() + "\' is an invalid OreDictionary Name. The Name doesn\'t fit to the Type of Item and/or doesn\'t follow a proper OreDictionary Convention. If you are the Owner of the Mod who adds this Item, please do the following: ");
                         if(aEvent.getName().equals("oilsandsOre")) {
                        	GT_Log.log.error("Please change it to \'sandOil\'");
                            GT_OreDictUnificator.registerOre("sandOil", aEvent.getOre());
                         } else if(aEvent.getName().equals("10kEUStore")) {
                            GT_Log.log.error("Use \'crafting10kEUStore\', you forgot to add the prefix");
                         } else if(aEvent.getName().equals("sulfuricAcid")) {
                            GT_Log.log.error("Please use \'bottleSulfuricAcid\' instead, since it is likely a vanilla bottle containing the Material \'SulfuricAcid\'");
                         } else if(aEvent.getName().equals("stick")) {
                            GT_Log.log.error("Use \'stickWood\' instead, it is already registered in vanilla-forge");
                         } else if(aEvent.getName().equals("wood")) {
                            GT_Log.log.error("Use \'logWood\' instead, it is already registered in vanilla-forge");
                         } else if(aEvent.getName().equals("plank")) {
                            GT_Log.log.error("Use \'plankWood\' instead, it is already registered in vanilla-forge");
                         } else if(aEvent.getName().endsWith("Tube")) {
                            GT_Log.log.error("Put the \'Tube\' in the beginning of the Name to get \'tube" + GT_Utility.capitalizeString(aEvent.getName().replaceFirst("Tube", "")) + "\'");
                         } else if(aEvent.getName().endsWith("Cable")) {
                            GT_Log.log.error("Put the \'Cable\' in the beginning of the Name to get \'cable" + GT_Utility.capitalizeString(aEvent.getName().replaceFirst("Cable", "")) + "\'");
                         } else if(aEvent.getName().endsWith("Battery")) {
                            GT_Log.log.error("Put the \'Battery\' in the beginning of the Name to get \'battery" + GT_Utility.capitalizeString(aEvent.getName().replaceFirst("Battery", "")) + "\'");
                         } else if(aEvent.getName().endsWith("Ingot")) {
                            GT_Log.log.error("Put the \'Ingot\' in the beginning of the Name to get \'ingot" + GT_Utility.capitalizeString(aEvent.getName().replaceFirst("Ingot", "")) + "\'");
                         } else if(aEvent.getName().endsWith("Crystal")) {
                            GT_Log.log.error("Put the \'Crystal\' in the beginning of the Name to get \'crystal" + GT_Utility.capitalizeString(aEvent.getName().replaceFirst("Crystal", "")) + "\'");
                         } else if(aEvent.getName().endsWith("Shard")) {
                            GT_Log.log.error("Put the \'Shard\' in the beginning of the Name to get \'shard" + GT_Utility.capitalizeString(aEvent.getName().replaceFirst("Shard", "")) + "\'");
                         } else if(aEvent.getName().endsWith("Rod")) {
                            GT_Log.log.error("Put the \'Rod\' in the beginning of the Name to get \'rod" + GT_Utility.capitalizeString(aEvent.getName().replaceFirst("Rod", "")) + "\'");
                         } else if(aEvent.getName().endsWith("Orb")) {
                            GT_Log.log.error("Put the \'Orb\' in the beginning of the Name to get \'orb" + GT_Utility.capitalizeString(aEvent.getName().replaceFirst("Irb", "")) + "\'");
                         } else if(aEvent.getName().endsWith("Gem")) {
                            GT_Log.log.error("Put the \'Gem\' in the beginning of the Name to get \'gem" + GT_Utility.capitalizeString(aEvent.getName().replaceFirst("Gem", "")) + "\'");
                         } else if(aEvent.getName().endsWith("Stick")) {
                            GT_Log.log.error("Put the \'Stick\' in the beginning of the Name to get \'stick" + GT_Utility.capitalizeString(aEvent.getName().replaceFirst("Stick", "")) + "\'");
                         } else if(aEvent.getName().endsWith("Plate")) {
                            GT_Log.log.error("Put the \'Plate\' in the beginning of the Name to get \'plate" + GT_Utility.capitalizeString(aEvent.getName().replaceFirst("Plate", "")) + "\'");
                         } else if(aEvent.getName().endsWith("Ore")) {
                            GT_Log.log.error("Put the \'Ore\' in the beginning of the Name to get \'ore" + GT_Utility.capitalizeString(aEvent.getName().replaceFirst("Ore", "")) + "\'");
                         } else if(aEvent.getName().endsWith("Dye")) {
                            GT_Log.log.error("Put the \'Dye\' in the beginning of the Name to get \'dye" + GT_Utility.capitalizeString(aEvent.getName().replaceFirst("Dye", "")) + "\'");
                         } else if(aEvent.getName().endsWith("Wire")) {
                            GT_Log.log.error("Put the \'Wire\' in the beginning of the Name to get \'wire" + GT_Utility.capitalizeString(aEvent.getName().replaceFirst("Wire", "")) + "\'");
                         } else if(aEvent.getName().endsWith("Nugget")) {
                            GT_Log.log.error("Put the \'Nugget\' in the beginning of the Name to get \'nugget" + GT_Utility.capitalizeString(aEvent.getName().replaceFirst("Nugget", "")) + "\'");
                         } else {
                            GT_Log.log.error("I don\'t know exactly what to suggest about this Name, please consult me personally at GregTech.");
                         }

                         GT_Log.log.error("Private Prefixes could also be a solution if the first Suggestion doesn\'t apply. In that case the suggestion for the name is \'" + aMod + ":" + aEvent.getName() + "\' don\'t forget to insert the \':\' inbetween the Mod ID and OreDict Name, that is the most important part.");
                         GT_Log.log.error("If you are not the Owner then report it to the Owner of the Mod, which the Item belongs to.");
                      } else {
                         OrePrefixes aPrefix = OrePrefixes.getOrePrefix(aEvent.getName());
                         String tName = "";
                         if(aPrefix == null) {
                            if(aEvent.getName().toLowerCase().equals(aEvent.getName()) && !aEvent.getName().equals("glowstone")) {
                               GT_Log.log.error("Improperly registered Ore: " + aEvent.getName() + " !!!Improperly registered Ore detected!!! This Object does not follow any OreDictionary Convention, as it is 100% lowercased!!! Please report this to its Modauthor for a fix. If nothing proper is found, a good suggestion for its Name would be \'" + aMod + ":" + aEvent.getName() + "\' don\'t forget to insert the \':\' inbetween the Mod ID and OreDict Name, that is the most important part.");
                               GT_Log.ore.println(e + " is invalid due to being solely lowercased.");
                               return;
                            }

                            if(aEvent.getName().toUpperCase().equals(aEvent.getName())) {
                               GT_Log.log.error("Improperly registered Ore: " + aEvent.getName() + " !!!Improperly registered Ore detected!!! This Object does not follow any OreDictionary Convention, as it is 100% uppercased!!! Please report this to its Modauthor for a fix. If nothing proper is found, a good suggestion for its Name would be \'" + aMod + ":" + aEvent.getName() + "\' don\'t forget to insert the \':\' inbetween the Mod ID and OreDict Name, that is the most important part.");
                               GT_Log.ore.println(e + " is invalid due to being solely uppercased.");
                               return;
                            }

                            if(GT_Utility.sUpperCasedCharacters.contains(Character.valueOf(aEvent.getName().charAt(0)))) {
                               GT_Log.log.error("Improperly registered Ore: " + aEvent.getName() + " !!!Improperly registered Ore detected!!! This Object does not follow any OreDictionary Convention, because it starts with an uppercased Letter. Please report this to its Modauthor for a fix. If nothing proper is found, a good suggestion for its Name would be \'" + aMod + ":" + aEvent.getName() + "\' don\'t forget to insert the \':\' inbetween the Mod ID and OreDict Name, that is the most important part.");
                               GT_Log.ore.println(e + " is invalid due to the first character being uppercased.");
                               return;
                            }
                         } else {
                            if(aPrefix != aPrefix.mPrefixInto) {
                               tName = aEvent.getName().replaceFirst(aPrefix.toString(), aPrefix.mPrefixInto.toString());
                               if(!GT_OreDictUnificator.isRegisteringOres()) {
                                  GT_Log.ore.println(e + " uses a depricated Prefix, and is getting re-registered as " + tName);
                               }

                               GT_OreDictUnificator.registerOre(tName, aEvent.getOre());
                               return;
                            }

                            tName = aEvent.getName().replaceFirst(aPrefix.toString(), "");
                            if(tName.length() > 0) {
                               if(GT_Utility.sUpperCasedCharacters.contains(Character.valueOf(tName.charAt(0))) || GT_Utility.sNumberedCharacters.contains(Character.valueOf(tName.charAt(0))) || tName.charAt(0) == 95) {
                                  // 1.12 Block.getBlockFromItem returns Blocks.AIR for a non-block item. 1.7 returned null.
                                  Block tBlock = Block.getBlockFromItem(aEvent.getOre().getItem());
                                  if(aPrefix.mDontUnificateActively || tBlock != Blocks.AIR) {
                                     GT_OreDictUnificator.addToBlacklist(aEvent.getOre());
                                  }

                                  if(aPrefix.mIsMaterialBased) {
                                     Materials aMaterial = Materials.get(tName);
                                     if(!aPrefix.isIgnored(aMaterial)) {
                                        aPrefix.add(GT_Utility.copyAmount(1L, aEvent.getOre()));
                                     }

                                     if(aMaterial != aMaterial.mMaterialInto) {
                                        GT_OreDictUnificator.registerOre(aPrefix, aMaterial.mMaterialInto, aEvent.getOre());
                                        if(!GT_OreDictUnificator.isRegisteringOres()) {
                                           GT_Log.ore.println(e + " uses a deprecated Material and is getting re-registered as " + aPrefix.get(aMaterial.mMaterialInto));
                                        }

                                        return;
                                     }

                                     if(aPrefix.mMaterialAmount >= 0L && aPrefix.mMaterialAmount < 3628800L || aMaterial == Materials.Stone) {
                                        GT_ModHandler.addToRecyclerBlackList(GT_Utility.copyAmount(1L, aEvent.getOre()));
                                     }

                                     if(aMaterial == Materials._NULL) {
                                        GT_Log.log.warn("Material Name: " + aEvent.getName() + " !!!Unknown Material detected!!! Please report to GregTech Intergalactical for additional compatiblity. This is not an Error, it\'s just an Information.");
                                        GT_Log.ore.println(e + " uses an unknown Material. Report this to GregTech.");
                                        return;
                                     }
                                     
                                     for (Materials tReRegisteredMaterial : aMaterial.mOreReRegistrations) {
                                    	 GT_OreDictUnificator.registerOre(aPrefix, tReRegisteredMaterial, aEvent.getOre());
                                     }
                                     
                                     aMaterial.add(GT_Utility.copyAmount(1L, aEvent.getOre()));
                                     switch(aPrefix) {
                                     case battery:
                                        if(aMaterial == Materials.Basic) {
                                           GT_OreDictUnificator.registerOre("crafting10kEUStore", aEvent.getOre());
                                           GT_OreDictUnificator.registerOre("calclavia:BATTERY", aEvent.getOre());
                                        }

                                        if(aMaterial == Materials.Advanced) {
                                           GT_OreDictUnificator.registerOre("crafting100kEUStore", aEvent.getOre());
                                           GT_OreDictUnificator.registerOre("calclavia:ADVANCED_BATTERY", aEvent.getOre());
                                        }

                                        if(aMaterial == Materials.Lithium) {
                                           GT_OreDictUnificator.registerOre("crafting100kEUStore", aEvent.getOre());
                                           GT_OreDictUnificator.registerOre("craftingLiBattery", aEvent.getOre());
                                           GT_OreDictUnificator.registerOre("calclavia:ADVANCED_BATTERY", aEvent.getOre());
                                        }

                                        if(aMaterial == Materials.Elite) {
                                           GT_OreDictUnificator.registerOre("crafting1kkEUStore", aEvent.getOre());
                                        }

                                        if(aMaterial == Materials.Master) {
                                           GT_OreDictUnificator.registerOre("crafting10kkEUStore", aEvent.getOre());
                                        }

                                        if(aMaterial == Materials.Ultimate) {
                                           GT_OreDictUnificator.registerOre("crafting100kkEUStore", aEvent.getOre());
                                        }
                                        break;
                                     case circuit:
                                        if(aMaterial == Materials.Basic) {
                                           GT_OreDictUnificator.registerOre("craftingCircuitTier02", aEvent.getOre());
                                        }

                                        if(aMaterial == Materials.Advanced) {
                                           GT_OreDictUnificator.registerOre("craftingCircuitTier04", aEvent.getOre());
                                        }

                                        if(aMaterial == Materials.Data) {
                                           GT_OreDictUnificator.registerOre("craftingCircuitTier05", aEvent.getOre());
                                        }

                                        if(aMaterial == Materials.Elite) {
                                           GT_OreDictUnificator.registerOre("craftingCircuitTier06", aEvent.getOre());
                                        }

                                        if(aMaterial == Materials.Master) {
                                           GT_OreDictUnificator.registerOre("craftingCircuitTier07", aEvent.getOre());
                                        }

                                        if(aMaterial == Materials.Ultimate) {
                                           GT_OreDictUnificator.registerOre("craftingCircuitTier08", aEvent.getOre());
                                        }
                                        break;
                                     case crystal:
                                        if(aMaterial == Materials.CertusQuartz) {
                                           GT_OreDictUnificator.registerOre(OrePrefixes.gem, Materials.CertusQuartz, aEvent.getOre());
                                        }
                                        break;
                                     case gem:
                                        switch(aMaterial) {
                                        case Lapis:
                                        case Sodalite:
                                           GT_OreDictUnificator.registerOre(Dyes.dyeBlue, aEvent.getOre());
                                           break;
                                        case Lazurite:
                                           GT_OreDictUnificator.registerOre(Dyes.dyeCyan, aEvent.getOre());
                                           break;
                                        case Chocolate:
                                           GT_OreDictUnificator.registerOre(Dyes.dyeBrown, aEvent.getOre());
                                           break;
                                        case CertusQuartz:
                                           GT_OreDictUnificator.registerOre(OrePrefixes.crystal, Materials.CertusQuartz, aEvent.getOre());
                                        case Quartz:
                                        case Quartzite:
                                        case NetherQuartz:
                                           GT_OreDictUnificator.registerOre(GT_OreDictNames.craftingQuartz, aEvent.getOre());
                                        default:
                                           break;
                                        }
                                     case lense:
                                        if(aMaterial.mTransparent && aMaterial.mColor != Dyes._NULL) {
                                           GT_OreDictUnificator.registerOre("craftingLense" + aMaterial.mColor.toString().replaceFirst("dye", ""), aEvent.getOre());
                                        }
                                        break;
                                     case plate:
                                        if(aMaterial == Materials.Steel || aMaterial == Materials.StainlessSteel) {
                                           GT_OreDictUnificator.registerOre(GT_OreDictNames.craftingPlateSteel, aEvent.getOre());
                                        }

                                        if(aMaterial == Materials.Plastic) {
                                           GT_OreDictUnificator.registerOre("sheetPlastic", aEvent.getOre());
                                        }

                                        if(aMaterial == Materials.Rubber) {
                                           GT_OreDictUnificator.registerOre("sheetRubber", aEvent.getOre());
                                        }
                                        break;
                                     case cell:
                                        if(aMaterial == Materials.Empty) {
                                           GT_OreDictUnificator.addToBlacklist(aEvent.getOre());
                                        }
                                        break;
                                     case gearGt:
                                        if(aMaterial == Materials.Steel || aMaterial == Materials.StainlessSteel) {
                                           GT_OreDictUnificator.registerOre(GT_OreDictNames.craftingGearGTSteel, aEvent.getOre());
                                        }

                                        GT_OreDictUnificator.registerOre(OrePrefixes.gear, aMaterial, aEvent.getOre());
                                        break;
                                     case stick:
                                        if(!GT_RecipeRegistrator.sRodMaterialList.contains(aMaterial)) {
                                           GT_RecipeRegistrator.sRodMaterialList.add(aMaterial);
                                        }

                                        if(aMaterial == Materials.Wood) {
                                           GT_OreDictUnificator.addToBlacklist(aEvent.getOre());
                                        }

                                        if(aMaterial == Materials.Tin || aMaterial == Materials.Lead || aMaterial == Materials.SolderingAlloy) {
                                           GT_OreDictUnificator.registerOre(GT_ToolDictNames.craftingToolSolderingMetal, aEvent.getOre());
                                        }
                                        break;
                                     case dust:
                                        if(aMaterial == Materials.Wood) {
                                           GT_OreDictUnificator.registerOre("pulpWood", aEvent.getOre());
                                        }

                                        if(aMaterial == Materials.Lapis) {
                                           GT_OreDictUnificator.registerOre(Dyes.dyeBlue, aEvent.getOre());
                                        }

                                        if(aMaterial == Materials.Lazurite) {
                                           GT_OreDictUnificator.registerOre(Dyes.dyeCyan, aEvent.getOre());
                                        }

                                        if(aMaterial == Materials.Sodalite) {
                                           GT_OreDictUnificator.registerOre(Dyes.dyeBlue, aEvent.getOre());
                                        }

                                        if(aMaterial == Materials.YellowLimonite) {
                                           GT_OreDictUnificator.registerOre(Dyes.dyeYellow, aEvent.getOre());
                                        }

                                        if(aMaterial == Materials.BrownLimonite) {
                                           GT_OreDictUnificator.registerOre(Dyes.dyeBrown, aEvent.getOre());
                                        }
                                        break;
                                     case ingot:
                                        if(aMaterial == Materials.Rubber) {
                                           GT_OreDictUnificator.registerOre("itemRubber", aEvent.getOre());
                                        }

                                        if(aMaterial == Materials.Brass && aEvent.getOre().getItemDamage() == 2 && aEvent.getOre().getUnlocalizedName().equals("item.ingotBrass") && (new ItemStack(aEvent.getOre().getItem(), 1, 0)).getUnlocalizedName().contains("red")) {
                                           GT_OreDictUnificator.set(OrePrefixes.ingot, Materials.RedAlloy, new ItemStack(aEvent.getOre().getItem(), 1, 0));
                                           GT_OreDictUnificator.set(OrePrefixes.ingot, Materials.BlueAlloy, new ItemStack(aEvent.getOre().getItem(), 1, 1));
                                           GT_OreDictUnificator.set(OrePrefixes.ingot, Materials.Brass, new ItemStack(aEvent.getOre().getItem(), 1, 2));
                                        }
									 default: break;
                                     }

                                     if(aPrefix.mIsUnificatable && !aMaterial.mUnificatable) {
                                        return;
                                     }
                                  } else {
                                     aPrefix.add(GT_Utility.copyAmount(1L, aEvent.getOre()));
                                  }
                               }
                            } else {
                            	if (aEvent.getName().equals("sand")) {
                            		GT_OreDictUnificator.registerOre(OrePrefixes.block, Materials.Sand, aEvent.getOre());
                            	} else if (aEvent.getName().equals("dye")) { 
                            		GT_OreDictUnificator.registerOre(Dyes.dyeWhite, aEvent.getOre());
                            	} else if (!aPrefix.mIsSelfReferencing) {
                            		GT_Log.log.error("WARNING: \'" + aEvent.getName() + "\' is an OreDictionary Name which may cause Problems, due to being a Prefix, please use another one.");
                            		GT_Log.log.error("Private Prefixes are a solution. Please use \'" + aMod + ":" + aEvent.getName() + "\' don\'t forget to insert the \':\' inbetween the Mod ID and OreDict Name, that is the most important part.");
                            		GT_Log.ore.println(e + " uses a Prefix as full OreDict Name, and is therefor invalid.");
                            		return;
                               }

                               aPrefix.add(GT_Utility.copyAmount(1L, aEvent.getOre()));
                            }

                            switch(aPrefix) {
                            case stoneSmooth:
                               GT_OreDictUnificator.registerOre("stone", aEvent.getOre());
                               break;
                            case stoneCobble:
                               GT_OreDictUnificator.registerOre("cobblestone", aEvent.getOre());
                               break;
                            case sheet:
                               if(tName.equals("sheetPlastic")) {
                                  GT_OreDictUnificator.registerOre(OrePrefixes.plate, Materials.Plastic, aEvent.getOre());
                               }
                               break;
                            case crafting:
                               if(tName.equals("ToolSolderingMetal")) {
                                  GregTech_API.registerSolderingMetal(aEvent.getOre());
                               }

                               if(tName.equals("IndustrialDiamond")) {
                                  GT_OreDictUnificator.addToBlacklist(aEvent.getOre());
                               }

                               if(tName.equals("RawMachineTier01")) {
                                  GT_OreDictUnificator.registerOre(GT_OreDictNames.craftingRawMachineTier00, aEvent.getOre());
                               }

                               if(tName.equals("CircuitTier02")) {
                                  GT_OreDictUnificator.registerOre(OrePrefixes.circuit, Materials.Basic, aEvent.getOre());
                               }

                               if(tName.equals("CircuitTier04")) {
                                  GT_OreDictUnificator.registerOre(OrePrefixes.circuit, Materials.Advanced, aEvent.getOre());
                               }

                               if(tName.equals("CircuitTier05")) {
                                  GT_OreDictUnificator.registerOre(OrePrefixes.circuit, Materials.Data, aEvent.getOre());
                               }

                               if(tName.equals("CircuitTier06")) {
                                  GT_OreDictUnificator.registerOre(OrePrefixes.circuit, Materials.Elite, aEvent.getOre());
                               }

                               if(tName.equals("CircuitTier07")) {
                                  GT_OreDictUnificator.registerOre(OrePrefixes.circuit, Materials.Master, aEvent.getOre());
                               }

                               if(tName.equals("CircuitTier08")) {
                                  GT_OreDictUnificator.registerOre(OrePrefixes.circuit, Materials.Ultimate, aEvent.getOre());
                               }

                               if(tName.equals("WireCopper")) {
                                  GT_OreDictUnificator.registerOre(OrePrefixes.wire, Materials.Copper, aEvent.getOre());
                               }
                               break;
                            case wood:
                               if(tName.equals("Rubber")) {
                                  GT_OreDictUnificator.registerOre("logRubber", aEvent.getOre());
                               }
                               break;
                            case item:
                               if(tName.equals("Rubber")) {
                                  GT_OreDictUnificator.registerOre(OrePrefixes.ingot, Materials.Rubber, aEvent.getOre());
                               }
                            default: break;
                            }
                         }

                         GT_Log.ore.println(e);
                         List<OreDictEntry> list = mEvents.get(aPrefix);
                         OreDictEntry entry = OreDictEntry.create(aEvent.getName());
                         ItemStack copy = aEvent.getOre().copy();
                         if (list != null) {
                        	 int idx = list.indexOf(entry);
                        	 if (idx >= 0) {
                        		 list.get(idx).add(aMod, copy);
                        	 } else {
                        		 entry.add(aMod, copy);
                        		 list.add(entry);
                        	 }
                         } else {
                        	 list = new ArrayList<>();
                        	 entry.add(aMod, copy);
                    		 list.add(entry);
                         }
                         
                         this.mEvents.put(aPrefix, list);
                      }
                   } else {
                      GT_Log.ore.println(e + " is using a private Prefix and is therefor getting ignored properly.");
                   }
             }
		} catch(Throwable e) {
			GT_Log.log.catching(e);
		}
    }
	
	/**
	 * Gets called during the PreLoad-Phase
	 */
    public void registerHandler() {
    	MinecraftForge.EVENT_BUS.register(this);
        for (String tOreName : OreDictionary.getOreNames())
        	for (ItemStack tOreStack : OreDictionary.getOres(tOreName))
        		registerOre(new OreRegisterEvent(tOreName, tOreStack));
	}
    
	/**
	 * Gets called during the PostLoad-Phase
	 */
    public void activateHandler() {
    	mActivated = true;
    	long time = System.currentTimeMillis();
    	
    	ProgressBar bar = ProgressManager.push("Handling OreDict", mEvents.keySet().size(), false);
    	
    	for (Entry<OrePrefixes, List<OreDictEntry>> e : mEvents.entrySet()) {
    		bar.step(String.valueOf(e.getKey()));
    		
    		if (e.getKey() != null) {
    			e.getKey().processOre(e.getValue());
    		} else {
    			StringBuilder app = new StringBuilder();
    			app.append("WRONG ORE DICTIONARY NAMES DETECTED FOR PREFIX: ");
    			app.append(e.getKey());
    			app.append("\n");
    			
    			for (OreDictEntry entry : e.getValue()) {
    				app.append('\t');
    				app.append(entry.oreDictName);
    				app.append(":\n");
    				
    				for (Entry<ItemStack, String> en : entry.modMap.entrySet()) {
    					app.append("\t\t");
    					app.append("mod: ");
    					app.append(en.getValue());
    					app.append(", stack: ");
    					app.append(en.getKey());
    					app.append('\n');
    				}
    			}
    			
    			app.append("This Objects seems to probably not follow a valid OreDictionary Convention, or I missed a Convention. ");
    			app.append("Please report to GregTech Intergalactical for additional compatiblity. ");
    			app.append("This is not an Error, it's just an Information.");
    			GT_Log.log.warn(app.toString());
    		}
    	}
    	
    	ProgressManager.pop(bar);
    	mEvents.clear();
		GT_Log.log.warn(String.format("Time spent for oredict iterating: %.3f seconds", (System.currentTimeMillis() - time) / 1000.0D));
    }
    
	public void registerUnificationEntries() {
		GregTech_API.sUnification.mConfig.save();
		GregTech_API.sUnification.mConfig.load();
		
		for (Entry<OrePrefixes, List<OreDictEntry>> e : mEvents.entrySet()) {
			if (e.getKey() == null || !e.getKey().mIsUnificatable) {
				continue;
			}
			
			for (OreDictEntry entry : e.getValue()) {
				for (ItemStack ore : entry.ores) {
					GT_OreDictUnificator.addAssociation(entry.oreDictName, ore);
					String modName = entry.modMap.get(ore);
					
					if (GT_OreDictUnificator.isBlacklisted(ore)) {
						continue;
					}
					if (!modName.equals("minecraft") && GregTech_API.sUnification.get(GT_ConfigCategories.specialunificationtargets + "." + modName, entry.oreDictName, false)) {
						GT_OreDictUnificator.set(entry.oreDictName, ore, true, true);
					} else {
						GT_OreDictUnificator.set(entry.oreDictName, ore, false, true);
					}
				}
			}
		}
		
		GregTech_API.sUnification.mConfig.save();
	}
}