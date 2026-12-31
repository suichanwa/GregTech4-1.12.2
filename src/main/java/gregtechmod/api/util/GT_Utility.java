package gregtechmod.api.util;

import gregtechmod.api.GregTech_API;
import gregtechmod.api.enums.GT_Items;
import gregtechmod.api.enums.GT_ToolDictNames;
import gregtechmod.api.events.GT_ScannerEvent;
import gregtechmod.api.interfaces.*;
import gregtechmod.api.items.GT_EnergyArmor_Item;
import gregtechmod.api.metatileentity.BaseMetaPipeEntity;
import gregtechmod.api.metatileentity.implementations.GT_MetaPipeEntity_Item;
import gregtechmod.common.network.GT_NetworkHandler;
import gregtechmod.common.network.packet.GT_Packet;
import gregtechmod.common.network.packet.GT_SoundPacket;

import ic2.api.crops.CropCard;
import ic2.api.crops.ICropTile;
import ic2.api.recipe.IRecipeInput;
import ic2.api.recipe.RecipeOutput;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.*;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.MinecraftForge;
import gregtechmod.compat.net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.*;
import gregtechmod.compat.net.minecraftforge.fluids.FluidContainerRegistry;
import gregtechmod.compat.net.minecraftforge.fluids.IFluidContainerItem;
import gregtechmod.compat.net.minecraftforge.fluids.IFluidHandler;

import net.minecraftforge.fml.common.FMLCommonHandler;

/**
 * NEVER INCLUDE THIS FILE IN YOUR MOD!!!
 * 
 * Just a few Utility Functions I use.
 */
public class GT_Utility {
	public static volatile int VERSION = 416;
	
	public static final List<Character> sNumberedCharacters   = Arrays.asList('0', '1', '2', '3', '4', '5', '6', '7', '8', '9');
	public static final List<Character> sUpperCasedCharacters = Arrays.asList('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z');
	public static final List<Character> sLowerCasedCharacters = Arrays.asList('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z');
	
	public static final DecimalFormat sFormat = new DecimalFormat("###,###.##", new DecimalFormatSymbols(Locale.ENGLISH));
    
	public static InventoryCrafting getInventoryFromArray(ItemStack...stacks) {
		InventoryCrafting crafting = new InventoryCrafting(new Container() {
			@Override
			public boolean canInteractWith(EntityPlayer p_75145_1_) {
				return false;
			}
		}, 3, 3);
		
		if (stacks != null) {
			for (int i = 0; i < 9 && i < stacks.length; i++) {
				ItemStack stack = stacks[i];
				crafting.setInventorySlotContents(i, stack == null || stack.isEmpty() ? ItemStack.EMPTY : stack);
			}
		}
		return crafting;
	}
	
	public static int hashFluidStack(FluidStack stack) {
		int code = 1;
    	code = 31*code + hashFluid(stack.getFluid());
    	code = 31*code + stack.amount;
    	if (stack.tag != null)
    		code = 31*code + stack.tag.hashCode();
    	return code;
	}
	
	public static int hashFluid(Fluid fluid) {
		int code = 1;
		code = 31*code + fluid.getName().hashCode();
		if (fluid.getUnlocalizedName() != null)
			code = 31*code + fluid.getUnlocalizedName().hashCode();
		code = 31*code + fluid.getColor();
		code += fluid.getDensity() +
				fluid.getLuminosity() +
				fluid.getTemperature() +
				fluid.getViscosity() +
				(fluid.isGaseous() ? 1 : 0);
		return code;
	}
	
	public static String toIndexNumbers(String string) {
        char[] charArray = string.toCharArray();
        for (int i = 0; i < charArray.length; i++) {
            int relativeIndex = charArray[i] - '0';
            if (relativeIndex >= 0 && relativeIndex <= 9) {
                int newChar = '\u2080' + relativeIndex;
                charArray[i] = (char) newChar;
            }
        }
        
        return new String(charArray);
    }
	
	public static Field getPublicField(Object aObject, String aField) {
		Field rField = null;
		try {
			rField = aObject.getClass().getDeclaredField(aField);
		} catch (Throwable e) {/*Do nothing*/}
		return rField;
	}
	
	public static Field getField(Object aObject, String aField) {
		Field rField = null;
		try {
			rField = aObject.getClass().getDeclaredField(aField);
			rField.setAccessible(true);
		} catch (Throwable e) {/*Do nothing*/}
		return rField;
	}
	
	public static Field getField(Class<?> aObject, String aField) {
		Field rField = null;
		try {
			rField = aObject.getDeclaredField(aField);
			rField.setAccessible(true);
		} catch (Throwable e) {/*Do nothing*/}
		return rField;
	}
	
	public static Method getMethod(Class<?> aObject, String aMethod, Class<?>... aParameterTypes) {
		Method rMethod = null;
		try {
			rMethod = aObject.getMethod(aMethod, aParameterTypes);
			rMethod.setAccessible(true);
		} catch (Throwable e) {/*Do nothing*/}
		return rMethod;
	}

	public static Method getMethod(Object aObject, String aMethod, Class<?>... aParameterTypes) {
		Method rMethod = null;
		try {
			rMethod = aObject.getClass().getMethod(aMethod, aParameterTypes);
			rMethod.setAccessible(true);
		} catch (Throwable e) {/*Do nothing*/}
		return rMethod;
	}

	public static Field getField(Object aObject, String aField, boolean aPrivate, boolean aLogErrors) {
		try {
			Field tField = (aObject instanceof Class)?((Class<?>)aObject).getDeclaredField(aField):(aObject instanceof String)?Class.forName((String)aObject).getDeclaredField(aField):aObject.getClass().getDeclaredField(aField);
			if (aPrivate) tField.setAccessible(true);
			return tField;
		} catch (Throwable e) {
			if (aLogErrors) GT_Log.log.catching(e);
		}
		return null;
	}
	
	public static Object getFieldContent(Object aObject, String aField, boolean aPrivate, boolean aLogErrors) {
		try {
			Field tField = (aObject instanceof Class)?((Class<?>)aObject).getDeclaredField(aField):(aObject instanceof String)?Class.forName((String)aObject).getDeclaredField(aField):aObject.getClass().getDeclaredField(aField);
			if (aPrivate) tField.setAccessible(true);
			return tField.get(aObject instanceof Class || aObject instanceof String ? null : aObject);
		} catch (Throwable e) {
			if (aLogErrors) GT_Log.log.catching(e);
		}
		return null;
	}
	
	public static void setFieldContent(Object aObject, Object value, String aField, boolean aPrivate, boolean aLogErrors) {
		Field f = getField(aObject, aField, aPrivate, aLogErrors);
		try {
			f.set(aObject, value);
		} catch (Throwable e) {
			if (aLogErrors) GT_Log.log.catching(e);
		}
	}
	
	public static Object callPublicMethod(Object aObject, String aMethod, Object... aParameters) {
		return callMethod(aObject, aMethod, false, false, true, aParameters);
	}

	public static Object callPrivateMethod(Object aObject, String aMethod, Object... aParameters) {
		return callMethod(aObject, aMethod, true, false, true, aParameters);
	}
	
	public static Object callMethod(Object aObject, String aMethod, boolean aPrivate, boolean aUseUpperCasedDataTypes, boolean aLogErrors, Object... aParameters) {
		try {
			Class<?>[] tParameterTypes = new Class<?>[aParameters.length];
			for (byte i = 0; i < aParameters.length; i++) {
				if (aParameters[i] instanceof Class) {
					tParameterTypes[i] = (Class<?>)aParameters[i];
					aParameters[i] = null;
				} else {
					tParameterTypes[i] = aParameters[i].getClass();
				}
				if (!aUseUpperCasedDataTypes) {
					if (tParameterTypes[i] == Boolean.class	) tParameterTypes[i] = boolean.class;	else
					if (tParameterTypes[i] == Byte.class	) tParameterTypes[i] = byte.class;		else
					if (tParameterTypes[i] == Short.class	) tParameterTypes[i] = short.class;		else
					if (tParameterTypes[i] == Integer.class	) tParameterTypes[i] = int.class;		else
					if (tParameterTypes[i] == Long.class	) tParameterTypes[i] = long.class;		else
					if (tParameterTypes[i] == Float.class	) tParameterTypes[i] = float.class;		else
					if (tParameterTypes[i] == Double.class	) tParameterTypes[i] = double.class;
				}
			}
			
			Method tMethod = (aObject instanceof Class)?((Class<?>)aObject).getMethod(aMethod, tParameterTypes):aObject.getClass().getMethod(aMethod, tParameterTypes);
			if (aPrivate) tMethod.setAccessible(true);
			return tMethod.invoke(aObject, aParameters);
		} catch (Throwable e) {
			if (aLogErrors) GT_Log.log.catching(e);
		}
		return null;
	}
	
	public static Object callConstructor(String aClass, int aConstructorIndex, Object aReplacementObject, boolean aLogErrors, Object... aParameters) {
		if (aConstructorIndex < 0) {
			try {
				for (Constructor<?> tConstructor : Class.forName(aClass).getConstructors()) {
					try {
						return tConstructor.newInstance(aParameters);
					} catch (Throwable e) {/*Do nothing*/}
				}
			} catch (Throwable e) {
				if (aLogErrors) GT_Log.log.catching(e);
			}
		} else {
			try {
				return Class.forName(aClass).getConstructors()[aConstructorIndex].newInstance(aParameters);
			} catch (Throwable e) {
				if (aLogErrors) GT_Log.log.catching(e);
			}
		}
		return aReplacementObject;
	}
	
	public static String capitalizeString(String aString) {
		if (aString != null && aString.length() > 0) return aString.substring(0, 1).toUpperCase() + aString.substring(1);
		return "";
	}
	
    @SuppressWarnings("unchecked")
	public static boolean getPotion(EntityLivingBase aPlayer, int aPotionIndex) {
        try  {
        	Field tPotionHashmap = null;
        	
            Field[] var3 = EntityLivingBase.class.getDeclaredFields();
            int var4 = var3.length;
            
            for (int var5 = 0; var5 < var4; ++var5) {
                Field var6 = var3[var5];
                if (var6.getType() == HashMap.class) {
                    tPotionHashmap = var6;
                    tPotionHashmap.setAccessible(true);
                    break;
                }
            }
            
            if (tPotionHashmap != null) return ((HashMap<Integer, PotionEffect>)tPotionHashmap.get(aPlayer)).get(aPotionIndex) != null;
        } catch (Throwable e) {
        	if (GregTech_API.DEBUG_MODE) GT_Log.log.catching(e);
        }
    	return false;
    }
	
    public static String getClassName(Object aObject) {
    	if (aObject == null) return "null";
    	return aObject.getClass().getName().substring(aObject.getClass().getName().lastIndexOf(".")+1);
    }
    
    @SuppressWarnings("unchecked")
	public static void removePotion(EntityLivingBase aPlayer, int aPotionIndex) {
		if (aPlayer == null) return;
		net.minecraft.potion.Potion potion = net.minecraft.potion.Potion.getPotionById(aPotionIndex);
		if (potion != null) aPlayer.removePotionEffect(potion);
	}
	
	public static boolean getFullInvisibility(EntityPlayer aPlayer) {
		try {
			if (aPlayer.isInvisible()) {
				for (int i = 0; i < 4; i++) {
					if (aPlayer.inventory.armorInventory.get(i) != null) {
						if (aPlayer.inventory.armorInventory.get(i).getItem() instanceof GT_EnergyArmor_Item) {
							if ((((GT_EnergyArmor_Item)aPlayer.inventory.armorInventory.get(i).getItem()).mSpecials & 512) != 0) {
								if (GT_ModHandler.canUseElectricItem(aPlayer.inventory.armorInventory.get(i), 10000)) {
									return true;
								}
							}
						}
					}
				}
			}
		} catch(Throwable e) {if (GregTech_API.DEBUG_MODE) GT_Log.log.catching(e);}
		return false;
	}
	
	@SuppressWarnings("unchecked")
	public static ItemStack suckOneItemStackAt(World aWorld, double aX, double aY, double aZ, double aL, double aH, double aW) {
		for (EntityItem tItem : (ArrayList<EntityItem>)aWorld.getEntitiesWithinAABB(EntityItem.class, new net.minecraft.util.math.AxisAlignedBB(aX, aY, aZ, aX+aL, aY+aH, aZ+aW))) {
			if (!tItem.isDead) {
				aWorld.removeEntity(tItem);
				tItem.setDead();
				return tItem.getItem();
			}
		}
		return null;
	}

	public static byte getOppositeSide(int aSide) {
		return (byte)ForgeDirection.getOrientation(aSide).getOpposite().ordinal();
	}
	
	public static byte getTier(int aValue) {
		byte i = -1;
		while (++i < GregTech_API.VOLTAGES.length) if (aValue <= GregTech_API.VOLTAGES[i]) return i;
		return i;
	}
	
	public static void sendChatToPlayer(EntityPlayer aPlayer, String aChatMessage) {
		GT_Utility.sendChatToPlayer(aPlayer, new TextComponentString(aChatMessage));
	}
	
	public static void sendChatToPlayer(EntityPlayer aPlayer, ITextComponent aChatMessage) {
		if (aPlayer != null && aChatMessage != null) {
			aPlayer.sendMessage(aChatMessage);
		}
	}
	
	public static boolean TE_CHECK = false, BC_CHECK = false, CHECK_ALL = true;
	
	public static void checkAvailabilities() {
		if (CHECK_ALL) {
			try {
				// 1.12 Thermal Dynamics removed cofh.api.transport.IItemDuct. Item ducts are TileDuctItem.
				Class<?> tClass = cofh.thermaldynamics.duct.tiles.TileDuctItem.class;
				tClass.getCanonicalName();
				TE_CHECK = true;
			} catch(Throwable e) {/**/}
			try {
				// BuildCraft 7.99 removed IPipeTile. Pipe tiles are IPipeHolder.
				Class<?> tClass = buildcraft.api.transport.pipe.IPipeHolder.class;
				tClass.getCanonicalName();
				BC_CHECK = true;
			} catch(Throwable e) {/**/}
			CHECK_ALL = false;
		}
	}
	
	public static boolean isConnectableNonInventoryPipe(Object aTileEntity, int aSide) {
		if (aTileEntity == null) return false;
		checkAvailabilities();
		if (TE_CHECK) if (aTileEntity instanceof cofh.thermaldynamics.duct.tiles.TileDuctItem) return true;
		if (BC_CHECK) if (aTileEntity instanceof buildcraft.api.transport.pipe.IPipeHolder) {
			buildcraft.api.transport.pipe.IPipe pipe = ((buildcraft.api.transport.pipe.IPipeHolder)aTileEntity).getPipe();
			return pipe != null && pipe.isConnected(net.minecraft.util.EnumFacing.getFront(aSide));
		}
		return false;
	}
	
	/**
	 * Moves Stack from Inv-Slot to Inv-Slot, without checking if its even allowed.
	 * @return the Amount of moved Items
	 */
	public static byte moveStackIntoPipe(IInventory aTileEntity1, Object aTileEntity2, int[] aGrabSlots, int aGrabFrom, int aPutTo, List<ItemStack> aFilter, boolean aInvertFilter, byte aMaxTargetStackSize, byte aMinTargetStackSize, byte aMaxMoveAtOnce, byte aMinMoveAtOnce) {
		if (aTileEntity1 == null || aMaxTargetStackSize <= 0 || aMinTargetStackSize <= 0 || aMinTargetStackSize > aMaxTargetStackSize || aMaxMoveAtOnce <= 0 || aMinMoveAtOnce > aMaxMoveAtOnce) return 0;
		if (aTileEntity2 != null) {
			checkAvailabilities();
			if (TE_CHECK && aTileEntity2 instanceof cofh.thermaldynamics.duct.tiles.TileDuctItem) {
				cofh.thermaldynamics.duct.item.DuctUnitItem duct = null;
				for (Object unit : ((cofh.thermaldynamics.duct.tiles.TileDuctItem)aTileEntity2).getDuctUnits()) {
					if (unit instanceof cofh.thermaldynamics.duct.item.DuctUnitItem) {
						duct = (cofh.thermaldynamics.duct.item.DuctUnitItem) unit;
						break;
					}
				}
				if (duct == null) return 0;
				for (int i = 0; i < aGrabSlots.length; i++) {
					if (listContainsItem(aFilter, aTileEntity1.getStackInSlot(aGrabSlots[i]), true, aInvertFilter)) {
						if (isAllowedToTakeFromSlot(aTileEntity1, aGrabSlots[i], (byte)aGrabFrom, aTileEntity1.getStackInSlot(aGrabSlots[i]))) {
							if (Math.max(aMinMoveAtOnce, aMinTargetStackSize) <= aTileEntity1.getStackInSlot(aGrabSlots[i]).getCount()) {
								ItemStack tStack = copyAmount(Math.min(aTileEntity1.getStackInSlot(aGrabSlots[i]).getCount(), Math.min(aMaxMoveAtOnce, aMaxTargetStackSize)), aTileEntity1.getStackInSlot(aGrabSlots[i]));
								ItemStack remains = duct.insertItem(net.minecraft.util.EnumFacing.getFront(aPutTo), copy(tStack), false);
								byte tMovedItemCount = (byte)(tStack.getCount() - (remains == null ? 0 : remains.getCount()));
								if (tMovedItemCount >= 0) {
									aTileEntity1.decrStackSize(aGrabSlots[i], tMovedItemCount);
									aTileEntity1.markDirty();
									return tMovedItemCount;
								}
							}
						}
					}
				}
				
				return 0;
			}
			if (BC_CHECK && aTileEntity2 instanceof buildcraft.api.transport.pipe.IPipeHolder) {
				buildcraft.api.transport.pipe.IPipe pipe = ((buildcraft.api.transport.pipe.IPipeHolder)aTileEntity2).getPipe();
				if (pipe == null || !(pipe.getFlow() instanceof buildcraft.api.transport.IInjectable)) return 0;
				buildcraft.api.transport.IInjectable flow = (buildcraft.api.transport.IInjectable) pipe.getFlow();
				net.minecraft.util.EnumFacing facing = net.minecraft.util.EnumFacing.getFront(aPutTo);
				for (int i = 0; i < aGrabSlots.length; i++) {
					if (listContainsItem(aFilter, aTileEntity1.getStackInSlot(aGrabSlots[i]), true, aInvertFilter)) {
						if (isAllowedToTakeFromSlot(aTileEntity1, aGrabSlots[i], (byte)aGrabFrom, aTileEntity1.getStackInSlot(aGrabSlots[i]))) {
							if (Math.max(aMinMoveAtOnce, aMinTargetStackSize) <= aTileEntity1.getStackInSlot(aGrabSlots[i]).getCount()) {
								ItemStack tStack = copyAmount(Math.min(aTileEntity1.getStackInSlot(aGrabSlots[i]).getCount(), Math.min(aMaxMoveAtOnce, aMaxTargetStackSize)), aTileEntity1.getStackInSlot(aGrabSlots[i]));
								try {
									ItemStack simulated = flow.injectItem(copy(tStack), false, facing, null, 0.01D);
									int tMovedItemCount = tStack.getCount() - (simulated == null || simulated.isEmpty() ? 0 : simulated.getCount());
									if (tMovedItemCount >= Math.max(aMinMoveAtOnce, aMinTargetStackSize)) {
										ItemStack toInsert = copyAmount(tMovedItemCount, tStack);
										ItemStack left = flow.injectItem(toInsert, true, facing, null, 0.01D);
										int inserted = toInsert.getCount() - (left == null || left.isEmpty() ? 0 : left.getCount());
										aTileEntity1.decrStackSize(aGrabSlots[i], inserted);
										aTileEntity1.markDirty();
										return (byte) inserted;
									}
								} catch (Throwable e) {
									return 0;
								}
							}
						}
					}
				}
				return 0;
			}
		}
		return 0;
	}
	
	/**
	 * Moves Stack from Inv-Slot to Inv-Slot, without checking if its even allowed. (useful for internal Inventory Operations)
	 * @return the Amount of moved Items
	 */
	public static byte moveStackFromSlotAToSlotB(IInventory aTileEntity1, IInventory aTileEntity2, int aGrabFrom, int aPutTo, byte aMaxTargetStackSize, byte aMinTargetStackSize, byte aMaxMoveAtOnce, byte aMinMoveAtOnce) {
		if (aTileEntity1 == null || aTileEntity2 == null || aMaxTargetStackSize <= 0 || aMinTargetStackSize <= 0 || aMinTargetStackSize > aMaxTargetStackSize || aMaxMoveAtOnce <= 0 || aMinMoveAtOnce > aMaxMoveAtOnce) return 0;
		
		ItemStack tStack1 = aTileEntity1.getStackInSlot(aGrabFrom), tStack2 = aTileEntity2.getStackInSlot(aPutTo), tStack3 = null;
		// 1.12 inventories return ItemStack.EMPTY, not null, for an open slot.
		if (tStack1 != null && tStack1.isEmpty()) tStack1 = null;
		if (tStack2 != null && tStack2.isEmpty()) tStack2 = null;
		if (tStack1 != null) {
			if (tStack2 != null && !areStacksEqual(tStack1, tStack2)) return 0;
			tStack3 = copy(tStack1);
			aMaxTargetStackSize = (byte)Math.min(aMaxTargetStackSize, Math.min(tStack3.getMaxStackSize(), Math.min(tStack2==null?Integer.MAX_VALUE:tStack2.getMaxStackSize(), aTileEntity2.getInventoryStackLimit())));
			tStack3.setCount(Math.min(tStack3.getCount(), aMaxTargetStackSize - (tStack2 == null?0:tStack2.getCount())));
			if (tStack3.getCount() > aMaxMoveAtOnce) tStack3.setCount(aMaxMoveAtOnce);
			if (tStack3.getCount() + (tStack2==null?0:tStack2.getCount()) >= aMinTargetStackSize && tStack3.getCount() >= aMinMoveAtOnce) {
				tStack3 = aTileEntity1.decrStackSize(aGrabFrom, tStack3.getCount());
				aTileEntity1.markDirty();
				if (tStack3 != null) {
					if (tStack2 == null) {
						aTileEntity2.setInventorySlotContents(aPutTo, copy(tStack3));
						aTileEntity1.markDirty();
					} else {
						tStack2.grow(tStack3.getCount());
					}
					return (byte)tStack3.getCount();
				}
			}
		}
		return 0;
	}
	
	public static boolean isAllowedToTakeFromSlot(IInventory aTileEntity, int aSlot, byte aSide, ItemStack aStack) {
		if (ForgeDirection.getOrientation(aSide) == ForgeDirection.UNKNOWN) {
			return isAllowedToTakeFromSlot(aTileEntity, aSlot, (byte)0, aStack)
				|| isAllowedToTakeFromSlot(aTileEntity, aSlot, (byte)1, aStack)
				|| isAllowedToTakeFromSlot(aTileEntity, aSlot, (byte)2, aStack)
				|| isAllowedToTakeFromSlot(aTileEntity, aSlot, (byte)3, aStack)
				|| isAllowedToTakeFromSlot(aTileEntity, aSlot, (byte)4, aStack)
				|| isAllowedToTakeFromSlot(aTileEntity, aSlot, (byte)5, aStack);
		}
		if (aTileEntity instanceof ISidedInventory) return ((ISidedInventory)aTileEntity).canExtractItem(aSlot, aStack, ForgeDirection.getOrientation(aSide).getFacing());
		return true;
	}
	
	public static boolean isAllowedToPutIntoSlot(IInventory aTileEntity, int aSlot, byte aSide, ItemStack aStack) {
		if (ForgeDirection.getOrientation(aSide) == ForgeDirection.UNKNOWN) {
			return isAllowedToPutIntoSlot(aTileEntity, aSlot, (byte)0, aStack)
				|| isAllowedToPutIntoSlot(aTileEntity, aSlot, (byte)1, aStack)
				|| isAllowedToPutIntoSlot(aTileEntity, aSlot, (byte)2, aStack)
				|| isAllowedToPutIntoSlot(aTileEntity, aSlot, (byte)3, aStack)
				|| isAllowedToPutIntoSlot(aTileEntity, aSlot, (byte)4, aStack)
				|| isAllowedToPutIntoSlot(aTileEntity, aSlot, (byte)5, aStack);
		}
		if (aTileEntity instanceof ISidedInventory && !((ISidedInventory)aTileEntity).canInsertItem(aSlot, aStack, ForgeDirection.getOrientation(aSide).getFacing())) return false;
		return aTileEntity.isItemValidForSlot(aSlot, aStack);
	}
	
	/**
	 * Moves Stack from Inv-Side to Inv-Side.
	 * @return the Amount of moved Items
	 */
	public static byte moveOneItemStack(Object aTileEntity1, Object aTileEntity2, byte aGrabFrom, byte aPutTo, List<ItemStack> aFilter, boolean aInvertFilter, byte aMaxTargetStackSize, byte aMinTargetStackSize, byte aMaxMoveAtOnce, byte aMinMoveAtOnce) {
		if (aTileEntity1 != null && aTileEntity1 instanceof IInventory) return moveOneItemStack((IInventory)aTileEntity1, aTileEntity2, aGrabFrom, aPutTo, aFilter, aInvertFilter, aMaxTargetStackSize, aMinTargetStackSize, aMaxMoveAtOnce, aMinMoveAtOnce, true);
		return 0;
	}
	
	/**
	 * This is only because I needed an additional Parameter for the Double Chest Check.
	 */
	private static byte moveOneItemStack(IInventory aTileEntity1, Object aTileEntity2, byte aGrabFrom, byte aPutTo, List<ItemStack> aFilter, boolean aInvertFilter, byte aMaxTargetStackSize, byte aMinTargetStackSize, byte aMaxMoveAtOnce, byte aMinMoveAtOnce, boolean aDoCheckChests) {
		if (aTileEntity1 == null || aMaxTargetStackSize <= 0 || aMinTargetStackSize <= 0 || aMaxMoveAtOnce <= 0 || aMinTargetStackSize > aMaxTargetStackSize || aMinMoveAtOnce > aMaxMoveAtOnce) return 0;
		
		int[] tGrabSlots = null;
		if (aTileEntity1 instanceof ISidedInventory) tGrabSlots = ((ISidedInventory)aTileEntity1).getSlotsForFace(ForgeDirection.getOrientation(aGrabFrom).getFacing());
		if (tGrabSlots == null) {
			tGrabSlots = new int[aTileEntity1.getSizeInventory()];
			for (int i = 0; i < tGrabSlots.length; i++) tGrabSlots[i] = i;
		}
		
		if (aTileEntity2 != null && aTileEntity2 instanceof IInventory) {
			int[] tPutSlots = null;
			if (aTileEntity2 instanceof ISidedInventory) tPutSlots = ((ISidedInventory)aTileEntity2).getSlotsForFace(ForgeDirection.getOrientation(aPutTo).getFacing());
			
			if (tPutSlots == null) {
				tPutSlots = new int[((IInventory)aTileEntity2).getSizeInventory()];
				for (int i = 0; i < tPutSlots.length; i++) tPutSlots[i] = i;
			}
			
			for (int i = 0; i < tGrabSlots.length; i++) {
				if (listContainsItem(aFilter, aTileEntity1.getStackInSlot(tGrabSlots[i]), true, aInvertFilter) && isAllowedToTakeFromSlot(aTileEntity1, tGrabSlots[i], aGrabFrom, aTileEntity1.getStackInSlot(tGrabSlots[i]))) {
					for (int j = 0; j < tPutSlots.length; j++) {
						if (isAllowedToPutIntoSlot((IInventory)aTileEntity2, tPutSlots[j], aPutTo, aTileEntity1.getStackInSlot(tGrabSlots[i]))) {
							byte tMovedItemCount = moveStackFromSlotAToSlotB(aTileEntity1, (IInventory)aTileEntity2, tGrabSlots[i], tPutSlots[j], aMaxTargetStackSize, aMinTargetStackSize, aMaxMoveAtOnce, aMinMoveAtOnce);
							if (tMovedItemCount > 0) return tMovedItemCount;
						}
					}
				}
			}
			
			if (aDoCheckChests && aTileEntity1 instanceof TileEntityChest) {
				TileEntityChest tTileEntity1 = (TileEntityChest)aTileEntity1;
				if (tTileEntity1.adjacentChestChecked) {
					byte tAmount = 0;
					if (tTileEntity1.adjacentChestXNeg != null) {
						tAmount = moveOneItemStack(tTileEntity1.adjacentChestXNeg, aTileEntity2, aGrabFrom, aPutTo, aFilter, aInvertFilter, aMaxTargetStackSize, aMinTargetStackSize, aMaxMoveAtOnce, aMinMoveAtOnce, false);
					} else if (tTileEntity1.adjacentChestZNeg != null) {
						tAmount = moveOneItemStack(tTileEntity1.adjacentChestZNeg, aTileEntity2, aGrabFrom, aPutTo, aFilter, aInvertFilter, aMaxTargetStackSize, aMinTargetStackSize, aMaxMoveAtOnce, aMinMoveAtOnce, false);
					} else if (tTileEntity1.adjacentChestXPos != null) {
						tAmount = moveOneItemStack(tTileEntity1.adjacentChestXPos, aTileEntity2, aGrabFrom, aPutTo, aFilter, aInvertFilter, aMaxTargetStackSize, aMinTargetStackSize, aMaxMoveAtOnce, aMinMoveAtOnce, false);
					} else if (tTileEntity1.adjacentChestZPos != null) {
						tAmount = moveOneItemStack(tTileEntity1.adjacentChestZPos, aTileEntity2, aGrabFrom, aPutTo, aFilter, aInvertFilter, aMaxTargetStackSize, aMinTargetStackSize, aMaxMoveAtOnce, aMinMoveAtOnce, false);
					}
					if (tAmount != 0) return tAmount;
				}
			}
			if (aDoCheckChests && aTileEntity2 instanceof TileEntityChest) {
				TileEntityChest tTileEntity2 = (TileEntityChest)aTileEntity2;
				if (tTileEntity2.adjacentChestChecked) {
					byte tAmount = 0;
					if (tTileEntity2.adjacentChestXNeg != null) {
						tAmount = moveOneItemStack(aTileEntity1, tTileEntity2.adjacentChestXNeg, aGrabFrom, aPutTo, aFilter, aInvertFilter, aMaxTargetStackSize, aMinTargetStackSize, aMaxMoveAtOnce, aMinMoveAtOnce, false);
					} else if (tTileEntity2.adjacentChestZNeg != null) {
						tAmount = moveOneItemStack(aTileEntity1, tTileEntity2.adjacentChestZNeg, aGrabFrom, aPutTo, aFilter, aInvertFilter, aMaxTargetStackSize, aMinTargetStackSize, aMaxMoveAtOnce, aMinMoveAtOnce, false);
					} else if (tTileEntity2.adjacentChestXPos != null) {
						tAmount = moveOneItemStack(aTileEntity1, tTileEntity2.adjacentChestXPos, aGrabFrom, aPutTo, aFilter, aInvertFilter, aMaxTargetStackSize, aMinTargetStackSize, aMaxMoveAtOnce, aMinMoveAtOnce, false);
					} else if (tTileEntity2.adjacentChestZPos != null) {
						tAmount = moveOneItemStack(aTileEntity1, tTileEntity2.adjacentChestZPos, aGrabFrom, aPutTo, aFilter, aInvertFilter, aMaxTargetStackSize, aMinTargetStackSize, aMaxMoveAtOnce, aMinMoveAtOnce, false);
					}
					if (tAmount != 0) return tAmount;
				}
			}
		}
		
		return moveStackIntoPipe(aTileEntity1, aTileEntity2, tGrabSlots, aGrabFrom, aPutTo, aFilter, aInvertFilter, aMaxTargetStackSize, aMinTargetStackSize, aMaxMoveAtOnce, aMinMoveAtOnce);
	}
	
	/**
	 * Moves Stack from Inv-Side to Inv-Slot.
	 * @return the Amount of moved Items
	 */
	public static byte moveOneItemStackIntoSlot(Object aTileEntity1, Object aTileEntity2, byte aGrabFrom, int aPutTo, List<ItemStack> aFilter, boolean aInvertFilter, byte aMaxTargetStackSize, byte aMinTargetStackSize, byte aMaxMoveAtOnce, byte aMinMoveAtOnce) {
		if (aTileEntity1 == null || !(aTileEntity1 instanceof IInventory) || aPutTo < 0 || aMaxTargetStackSize <= 0 || aMinTargetStackSize <= 0 || aMaxMoveAtOnce <= 0 || aMinTargetStackSize > aMaxTargetStackSize || aMinMoveAtOnce > aMaxMoveAtOnce) return 0;
		
		int[] tGrabSlots = null;
		if (aTileEntity1 instanceof ISidedInventory) tGrabSlots = ((ISidedInventory)aTileEntity1).getSlotsForFace(ForgeDirection.getOrientation(aGrabFrom).getFacing());
		if (tGrabSlots == null) {
			tGrabSlots = new int[((IInventory)aTileEntity1).getSizeInventory()];
			for (int i = 0; i < tGrabSlots.length; i++) tGrabSlots[i] = i;
		}
		
		if (aTileEntity2 != null && aTileEntity2 instanceof IInventory) {
			for (int i = 0; i < tGrabSlots.length; i++) {
				if (listContainsItem(aFilter, ((IInventory)aTileEntity1).getStackInSlot(tGrabSlots[i]), true, aInvertFilter)) {
					if (isAllowedToTakeFromSlot((IInventory)aTileEntity1, tGrabSlots[i], aGrabFrom, ((IInventory)aTileEntity1).getStackInSlot(tGrabSlots[i]))) {
						if (isAllowedToPutIntoSlot((IInventory)aTileEntity2, aPutTo, (byte)6, ((IInventory)aTileEntity1).getStackInSlot(tGrabSlots[i]))) {
							byte tMovedItemCount = moveStackFromSlotAToSlotB((IInventory)aTileEntity1, (IInventory)aTileEntity2, tGrabSlots[i], aPutTo, aMaxTargetStackSize, aMinTargetStackSize, aMaxMoveAtOnce, aMinMoveAtOnce);
							if (tMovedItemCount > 0) return tMovedItemCount;
						}
					}
				}
			}
		}
		
		moveStackIntoPipe(((IInventory)aTileEntity1), aTileEntity2, tGrabSlots, aGrabFrom, aPutTo, aFilter, aInvertFilter, aMaxTargetStackSize, aMinTargetStackSize, aMaxMoveAtOnce, aMinMoveAtOnce);
		return 0;
	}
	
	/**
	 * Moves Stack from Inv-Slot to Inv-Slot.
	 * @return the Amount of moved Items
	 */
	public static byte moveFromSlotToSlot(IInventory aTileEntity1, IInventory aTileEntity2, int aGrabFrom, int aPutTo, List<ItemStack> aFilter, boolean aInvertFilter, byte aMaxTargetStackSize, byte aMinTargetStackSize, byte aMaxMoveAtOnce, byte aMinMoveAtOnce) {
		if (aTileEntity1 == null || aTileEntity2 == null || aGrabFrom < 0 || aPutTo < 0 || aMaxTargetStackSize <= 0 || aMinTargetStackSize <= 0 || aMaxMoveAtOnce <= 0 || aMinTargetStackSize > aMaxTargetStackSize || aMinMoveAtOnce > aMaxMoveAtOnce) return 0;
		if (listContainsItem(aFilter, aTileEntity1.getStackInSlot(aGrabFrom), true, aInvertFilter)) {
			if (isAllowedToTakeFromSlot(aTileEntity1, aGrabFrom, (byte)6, aTileEntity1.getStackInSlot(aGrabFrom))) {
				if (isAllowedToPutIntoSlot(aTileEntity2, aPutTo, (byte)6, aTileEntity1.getStackInSlot(aGrabFrom))) {
					byte tMovedItemCount = moveStackFromSlotAToSlotB(aTileEntity1, aTileEntity2, aGrabFrom, aPutTo, aMaxTargetStackSize, aMinTargetStackSize, aMaxMoveAtOnce, aMinMoveAtOnce);
					if (tMovedItemCount > 0) return tMovedItemCount;
				}
			}
		}
		return 0;
	}
	
	public static boolean listContainsItem(Collection<ItemStack> aList, ItemStack aStack, boolean aTrueIfListEmpty, boolean aInvertFilter) {
		if (aStack == null || aStack.getCount() < 1) return false;
		if (aList == null) return aTrueIfListEmpty;
		while (aList.contains(null)) aList.remove(null);
		if (aList.size() < 1) return aTrueIfListEmpty;
		Iterator<ItemStack> tIterator = aList.iterator();
		ItemStack tStack = null;
		while (tIterator.hasNext()) if ((tStack = tIterator.next())!= null && areStacksEqual(aStack, tStack)) return !aInvertFilter;
		return aInvertFilter;
	}
	
	public static boolean areStacksOrToolsEqual(ItemStack aStack1, ItemStack aStack2) {
		if (aStack1 != null && aStack2 != null && aStack1.getItem() == aStack2.getItem()) {
			if (aStack1.getItem().isDamageable()) return true;
			return ((aStack1.getTagCompound() == null) == (aStack2.getTagCompound() == null)) && (aStack1.getTagCompound() == null || aStack1.getTagCompound().equals(aStack2.getTagCompound())) && (Items.FEATHER.getDamage(aStack1) == Items.FEATHER.getDamage(aStack2) || Items.FEATHER.getDamage(aStack1) == GregTech_API.ITEM_WILDCARD_DAMAGE || Items.FEATHER.getDamage(aStack2) == GregTech_API.ITEM_WILDCARD_DAMAGE);
		}
		return false;
	}
	
	public static boolean areStacksEqual(ItemStack aStack1, ItemStack aStack2) {
		return areStacksEqual(aStack1, aStack2, false);
	}
	
	public static boolean areStacksEqual(ItemStack aStack1, ItemStack aStack2, boolean aIgnoreNBT) {
		return aStack1 != null && aStack2 != null && aStack1.getItem() == aStack2.getItem() && (aIgnoreNBT || ((aStack1.getTagCompound() == null) == (aStack2.getTagCompound() == null)) && (aStack1.getTagCompound() == null || aStack1.getTagCompound().equals(aStack2.getTagCompound()))) && (Items.FEATHER.getDamage(aStack1) == Items.FEATHER.getDamage(aStack2) || Items.FEATHER.getDamage(aStack1) == GregTech_API.ITEM_WILDCARD_DAMAGE || Items.FEATHER.getDamage(aStack2) == GregTech_API.ITEM_WILDCARD_DAMAGE);
	}
	
	public static boolean areUnificationsEqual(ItemStack aStack1, ItemStack aStack2) {
		return areUnificationsEqual(aStack1, aStack2, false);
	}
	
	public static boolean areUnificationsEqual(ItemStack aStack1, ItemStack aStack2, boolean aIgnoreNBT) {
		return areStacksEqual(GT_OreDictUnificator.get(aStack1), GT_OreDictUnificator.get(aStack2), aIgnoreNBT);
	}
	
	public static String getFluidName(Fluid aFluid, boolean aLocalized) {
		if (aFluid == null) return "";
		String rName = aLocalized ? aFluid.getLocalizedName(new FluidStack(aFluid, 1)) : aFluid.getUnlocalizedName();
		if (rName.contains(".")) return capitalizeString(rName.replaceAll("fluid.", "").replaceAll("tile.", ""));
		return rName;
	}
	
	public static String getFluidName(FluidStack aFluid, boolean aLocalized) {
		if (aFluid == null) return "";
		return getFluidName(aFluid.getFluid(), aLocalized);
	}
	
	public static boolean areFluidStackSame(FluidStack f1, FluidStack f2) {
		return f1 == null && f2 == null ? true : (f1 != null && f2 != null ? f1.isFluidEqual(f2) && f1.amount == f2.amount : false);
	}
	
    public static ItemStack fillFluidContainer(FluidStack aFluid, ItemStack aStack) {
		if (isStackInvalid(aStack) || aFluid == null) return null;
		return FluidContainerRegistry.fillFluidContainer(aFluid, aStack);
	}
    
    public static boolean containsFluid(ItemStack aStack, FluidStack aFluid) {
		if (isStackInvalid(aStack) || aFluid == null) return false;
		FluidStack tFluid = FluidContainerRegistry.getFluidForFilledItem(aStack);
		return tFluid != null && tFluid.amount <= aFluid.amount && tFluid.isFluidEqual(aFluid);
	}
    
	public static FluidStack getFluidForFilledItem(ItemStack aStack) {
		if (isStackInvalid(aStack)) return null;
		FluidStack rFluid = FluidContainerRegistry.getFluidForFilledItem(aStack);
		if (rFluid != null) return rFluid.copy();
		return null;
	}
	
	public static ItemStack getContainerForFilledItem(ItemStack aStack) {
		if (isStackInvalid(aStack)) return null;
		if (FluidContainerRegistry.isContainer(aStack)) return FluidContainerRegistry.drainFluidContainer(aStack);
		return null;
	}
	
	public static int getFilledContainerCapacity(ItemStack container) {
		if (isStackInvalid(container)) return 0;
		return FluidContainerRegistry.getContainerCapacity(container);
	}
	
	@SuppressWarnings("deprecation")
	public static ItemStack getContainerItem(ItemStack aStack) {
		if (isStackInvalid(aStack)) return null;
		if (aStack.getItem().hasContainerItem()) return aStack.getItem().getContainerItem(aStack);
		/** These are all special Cases, in which it is intended to have only GT Blocks outputting those Container Items */
		if (GT_Items.Cell_Empty.isStackEqual(aStack, false, true)) return null;
		
		int tCapsuleCount = GT_ModHandler.getCapsuleCellContainerCount(aStack);
		if (tCapsuleCount > 0) return GT_Items.Cell_Empty.get(tCapsuleCount);
		
		if (GT_OreDictUnificator.isItemStackInstanceOf(aStack, GT_ToolDictNames.craftingToolForgeHammer) || GT_OreDictUnificator.isItemStackInstanceOf(aStack, GT_ToolDictNames.craftingToolWireCutter)) {
			return copyMetaData(Items.FEATHER.getDamage(aStack) + 1, aStack);
		}
		
		return null;
	}
	
	public static boolean removeSimpleIC2MachineRecipe(ItemStack aInput, ic2.api.recipe.IBasicMachineRecipeManager aRecipeList, ItemStack aOutput) {
		if (aRecipeList == null || !(aRecipeList instanceof ic2.core.recipe.BasicMachineRecipeManager)) return false;
		ic2.core.recipe.BasicMachineRecipeManager concrete = (ic2.core.recipe.BasicMachineRecipeManager) aRecipeList;
		boolean removed = false;
		java.util.List<ic2.api.recipe.MachineRecipe<ic2.api.recipe.IRecipeInput, java.util.Collection<ItemStack>>> snapshot = new java.util.ArrayList<ic2.api.recipe.MachineRecipe<ic2.api.recipe.IRecipeInput, java.util.Collection<ItemStack>>>();
		for (ic2.api.recipe.MachineRecipe<ic2.api.recipe.IRecipeInput, java.util.Collection<ItemStack>> rec : aRecipeList.getRecipes()) snapshot.add(rec);
		for (ic2.api.recipe.MachineRecipe<ic2.api.recipe.IRecipeInput, java.util.Collection<ItemStack>> rec : snapshot) {
			boolean inOk = aInput == null || rec.getInput().matches(aInput);
			boolean outOk = aOutput == null;
			if (!outOk && rec.getOutput() != null) {
				for (ItemStack stack : rec.getOutput()) {
					if (stack != null && stack.isItemEqual(aOutput) && stack.getCount() == aOutput.getCount()) outOk = true;
				}
			}
			if (inOk && outOk) {
				java.util.List<ItemStack> inputs = rec.getInput().getInputs();
				ItemStack probe = aInput != null ? aInput : (inputs == null || inputs.isEmpty() ? ItemStack.EMPTY : inputs.get(0));
				concrete.removeRecipe(probe, rec.getOutput());
				removed = true;
			}
		}
		return removed;
	}
	
	public static boolean addSimpleIC2MachineRecipe(ItemStack aInput, ic2.api.recipe.IBasicMachineRecipeManager aRecipeList, NBTTagCompound aNBT, Object... aOutput) {
		if (isStackInvalid(aInput) || aOutput.length == 0 || aRecipeList == null) return false;
		String tOreName = GT_OreDictUnificator.getAssociation(aInput);
		IRecipeInput in = isStringValid(tOreName)
				? ic2.api.recipe.Recipes.inputFactory.forOreDict(tOreName, aInput.getCount())
				: ic2.api.recipe.Recipes.inputFactory.forStack(copy(aInput), aInput.getCount());
		return addSimpleIC2MachineRecipe(in, aRecipeList, aNBT, GT_OreDictUnificator.getStackArray(true, aOutput));
	}
	
	public static boolean addSimpleIC2MachineRecipe(IRecipeInput input, ic2.api.recipe.IBasicMachineRecipeManager aRecipeList, NBTTagCompound meta, ItemStack...outputs) {
		outputs = Arrays.stream(outputs).filter(val -> val != null).toArray(i -> new ItemStack[i]);
		if (input == null || outputs.length == 0 || aRecipeList == null) return false;
		return aRecipeList.addRecipe(input, meta, false, outputs);
	}
	
	private static int sBookCount = 0;
	
	public static ItemStack getWrittenBook(String aTitle, String aAuthor, String... aPages) {
		if (isStringInvalid(aTitle) || isStringInvalid(aAuthor) || aPages.length <= 0) return null;
		sBookCount++;
		ItemStack rStack = new ItemStack(Items.WRITTEN_BOOK, 1);
        NBTTagCompound tNBT = new NBTTagCompound();
        tNBT.setString("title", aTitle);
        tNBT.setString("author", aAuthor);
        NBTTagList tNBTList = new NBTTagList();
        for (byte i = 0; i < aPages.length; i++) {
	        if (i < 48) {
	        	if (aPages[i].length() < 256)
	        		tNBTList.appendTag(new NBTTagString(aPages[i]));
	        	else
	        		GT_Log.log.error("WARNING: String for written Book too long! -> " + aPages[i]);
	        } else {
        		GT_Log.log.error("WARNING: Too much Pages for written Book! -> " + aTitle);
	        	break;
	        }
        }
		tNBTList.appendTag(new NBTTagString("Credits to " + aAuthor + " for writing this Book. This was Book Nr. " + sBookCount + " at its creation. Gotta get 'em all!"));
        tNBT.setTag("pages", tNBTList);
        rStack.setTagCompound(tNBT);
        GregTech_API.sBookList.put(aTitle, rStack);
		return copy(rStack);
	}
	
	public static Map<GT_PlayedSound, Integer> sPlayedSoundMap = new HashMap<GT_PlayedSound, Integer>();
	
	public static boolean doSoundAtClient(String aSoundName, int aTimeUntilNextSound, float aSoundStrength) {
		return doSoundAtClient(aSoundName, aTimeUntilNextSound, aSoundStrength, GregTech_API.gregtechmod.getThePlayer());
	}
	
	public static boolean doSoundAtClient(String aSoundName, int aTimeUntilNextSound, float aSoundStrength, Entity aEntity) {
		if (aEntity == null) return false;
		return doSoundAtClient(aSoundName, aTimeUntilNextSound, aSoundStrength, aEntity.posX, aEntity.posY, aEntity.posZ);
	}
	
	public static boolean doSoundAtClient(String aSoundName, int aTimeUntilNextSound, float aSoundStrength, double aX, double aY, double aZ) {
		return doSoundAtClient(aSoundName, aTimeUntilNextSound, aSoundStrength, 0.9F + new Random().nextFloat() * 0.2F, aX, aY, aZ);
	}
	
	public static boolean doSoundAtClient(String aSoundName, int aTimeUntilNextSound, float aSoundStrength, float aSoundModulation, double aX, double aY, double aZ) {
		GT_PlayedSound tSound;
		if (isStringInvalid(aSoundName) || !FMLCommonHandler.instance().getEffectiveSide().isClient() || sPlayedSoundMap.keySet().contains(tSound = new GT_PlayedSound(aSoundName, aX, aY, aZ)) || GregTech_API.gregtechmod.getThePlayer() == null || !GregTech_API.gregtechmod.getThePlayer().world.isRemote) return false;
		playNamedSound(GregTech_API.gregtechmod.getThePlayer().world, aX, aY, aZ, aSoundName, aSoundStrength, aSoundModulation);
		sPlayedSoundMap.put(tSound, aTimeUntilNextSound);
		return true;
	}
	
	public static boolean sendSoundToPlayers(World aWorld, String aSoundName, float aSoundStrength, float aSoundModulation, int aX, int aY, int aZ) {
		if (isStringInvalid(aSoundName) || aWorld == null || aWorld.isRemote) return false;
		aSoundModulation = aSoundModulation < 0 ? (1.0F + (aWorld.rand.nextFloat() - aWorld.rand.nextFloat()) * 0.2F) * 0.7F : aSoundModulation;
		net.minecraft.util.SoundEvent sound = net.minecraft.util.SoundEvent.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(aSoundName.toLowerCase(java.util.Locale.ROOT)));
		if (sound != null) {
			aWorld.playSound(null, aX + 0.5D, aY + 0.5D, aZ + 0.5D, sound, net.minecraft.util.SoundCategory.BLOCKS, aSoundStrength, aSoundModulation);
			return true;
		}
		GT_SoundPacket tPacket = new GT_SoundPacket(aSoundName, aX, aY, aZ, aSoundStrength, aSoundModulation);
		sendPacketToAllPlayersInRange(aWorld, tPacket, aX, aZ);
		return true;
	}
	
	public static void sendPacketToAllPlayersInRange(World aWorld, GT_Packet aPacket, int aX, int aZ) {
		if (aWorld == null || aWorld.isRemote || aPacket == null) return;
		for (EntityPlayer tPlayer : aWorld.playerEntities) {
			if (tPlayer instanceof EntityPlayerMP) {
				double dx = tPlayer.posX - (aX + 0.5D);
				double dz = tPlayer.posZ - (aZ + 0.5D);
				if (dx * dx + dz * dz <= 64.0D * 64.0D) {
					GT_NetworkHandler.sendPacket(aPacket, (EntityPlayerMP) tPlayer);
				}
			}
		}
	}
	
	public static String parseChanceString(int chance) {
		return parseNumberToString(chance * 1.0D / 100.0D);
	}
	
	public static int stackToInt(ItemStack aStack) {
		if (isStackInvalid(aStack)) return -1;
		return stackToInt(aStack, Items.FEATHER.getDamage(aStack) == GregTech_API.ITEM_WILDCARD_DAMAGE);
	}
	
	/**
	 * Could be used to save items to NBT, but only to match existing stacks, not load it from this number
	 * For saving with ability to load better to save stack direct to NBT
	 */
	public static int stackToInt(ItemStack aStack, boolean aForceWildcard) {
		if (isStackInvalid(aStack)) return -1;
		int meta = aForceWildcard ? GregTech_API.ITEM_WILDCARD_DAMAGE : Items.FEATHER.getDamage(aStack);
		return System.identityHashCode(aStack.getItem()) * 11 + meta;
	}

	/**
	 * Stable id for covers. {@link #stackToInt} uses identity hash codes, which change every launch,
	 * so a cover saved with that id does not match after a restart.
	 */
	public static int stackUniversalId(ItemStack stack) {
		if (isStackInvalid(stack)) return -1;
		String name = stack.getUnlocalizedName();
		if (isStringInvalid(name)) return -1;
		return Objects.hash(name, Integer.valueOf(Items.FEATHER.getDamage(stack)));
	}
	
	public static int fluidStackToInt(FluidStack fluid) {
    	int code = 1;
    	code = 31*code + fluid.getFluid().hashCode();
    	if (fluid.tag != null)
    		code = 31*code + fluid.tag.hashCode();
		return code < 0 ? code : -code;
	}
	
	public static ItemStack getCoverByID(int aStack) {
		return GregTech_API.sCoversItems.get(Integer.valueOf(aStack));
	}
	
	public static boolean isBlockValid(Object aBlock) {
		return aBlock != null &&  (aBlock instanceof Block) && Block.getIdFromBlock((Block)aBlock) != 0;
	}
	
	public static boolean isBlockInvalid(Object aBlock) {
		return aBlock == null || !(aBlock instanceof Block) || Block.getIdFromBlock(((Block)aBlock)) == 0;
	}
	
	public static boolean isStringValid(Object aString) {
		return aString != null && !aString.toString().isEmpty();
	}
	
	public static boolean isStringInvalid(Object aString) {
		return aString == null || aString.toString().isEmpty();
	}
	
	public static boolean isStackValid(Object aStack) {
		return aStack != null &&  (aStack instanceof ItemStack) && ((ItemStack)aStack).getItem() != null && ((ItemStack)aStack).getCount() >= 0;
	}
	
	public static boolean isStackInvalid(Object aStack) {
		return aStack == null || !(aStack instanceof ItemStack) || ((ItemStack)aStack).getItem() == null || ((ItemStack)aStack).getCount() <  0;
	}
	
	public static boolean isFluidStackValid(FluidStack fluid) {
		return fluid != null && fluid.getFluid() != null && fluid.amount > 0;
	}
	
	public static boolean isDebugItem(ItemStack aStack) {
		return GT_Items.Tool_Cheat.isStackEqual(aStack, true, true) || areStacksEqual(GT_ModHandler.getIC2Item("debug", 1), aStack, true);
	}
	
	public static boolean isItemStackInIntList(ItemStack aStack, Collection<Integer> aList) {
		if (isStackInvalid(aStack) || aList == null) return false;
		return aList.contains(Integer.valueOf(stackUniversalId(aStack)));
	}
	
	public static boolean isItemStackInList(ItemStack aStack, Collection<ItemStackKey> aList) {
		return isItemStackInList(aStack, aList, false);
	}
	
	public static boolean isItemStackInList(ItemStack aStack, Collection<ItemStackKey> aList, boolean wildcard) {
		if (isStackInvalid(aStack) || aList == null) return false;
		return aList.contains(ItemStackKey.from(aStack, true));
	}

	public static boolean isOpaqueBlock(World aWorld, int aX, int aY, int aZ) {
		Block tBlock = aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock();
		if (tBlock != null) {
			return tBlock.isOpaqueCube(aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)));
		}
		
		return false;
	}
	
	public static boolean hasBlockHitBox(World aWorld, int aX, int aY, int aZ) {
		if (!aWorld.isAirBlock(new net.minecraft.util.math.BlockPos(aX, aY, aZ))) {
			return aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getCollisionBoundingBox(aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getDefaultState(), aWorld, new net.minecraft.util.math.BlockPos(aX, aY, aZ)) != null;
		}
		
		return false;
	}
	
	/**
	 * Converts a Number to a String with format like 10,000.10
	 */
    public static <T extends Number> String parseNumberToString(T aNumber) {
    	return sFormat.format(aNumber);
    }
    
    public static NBTTagCompound getNBTContainingBoolean(NBTTagCompound aNBT, Object aTag, boolean aValue) {
    	if (aNBT == null) aNBT = new NBTTagCompound();
    	aNBT.setBoolean(aTag.toString(), aValue);
    	return aNBT;
    }
    
    public static NBTTagCompound getNBTContainingByte(NBTTagCompound aNBT, Object aTag, byte aValue) {
    	if (aNBT == null) aNBT = new NBTTagCompound();
    	aNBT.setByte(aTag.toString(), aValue);
    	return aNBT;
    }
    
    public static NBTTagCompound getNBTContainingShort(NBTTagCompound aNBT, Object aTag, short aValue) {
    	if (aNBT == null) aNBT = new NBTTagCompound();
    	aNBT.setShort(aTag.toString(), aValue);
    	return aNBT;
    }
    
    public static NBTTagCompound getNBTContainingInteger(NBTTagCompound aNBT, Object aTag, int aValue) {
    	if (aNBT == null) aNBT = new NBTTagCompound();
    	aNBT.setInteger(aTag.toString(), aValue);
    	return aNBT;
    }
    
    public static NBTTagCompound getNBTContainingFloat(NBTTagCompound aNBT, Object aTag, float aValue) {
    	if (aNBT == null) aNBT = new NBTTagCompound();
    	aNBT.setFloat(aTag.toString(), aValue);
    	return aNBT;
    }
    
    public static NBTTagCompound getNBTContainingDouble(NBTTagCompound aNBT, Object aTag, double aValue) {
    	if (aNBT == null) aNBT = new NBTTagCompound();
    	aNBT.setDouble(aTag.toString(), aValue);
    	return aNBT;
    }
    
    public static NBTTagCompound getNBTContainingString(NBTTagCompound aNBT, Object aTag, Object aValue) {
    	if (aNBT == null) aNBT = new NBTTagCompound();
    	if (aValue == null) return aNBT;
    	aNBT.setString(aTag.toString(), aValue.toString());
    	return aNBT;
    }
    
	public static ItemStack setStack(ItemStack aSetStack, ItemStack aToStack) {
		if (isStackInvalid(aSetStack) || isStackInvalid(aToStack)) return null;
		gregtechmod.api.util.GT_Utility.changeItem(aSetStack, aToStack.getItem());
		((ItemStack)aSetStack).setCount(((ItemStack)aToStack).getCount());
		Items.FEATHER.setDamage((ItemStack)aSetStack, Items.FEATHER.getDamage((ItemStack)aToStack));
		((ItemStack)aSetStack).setTagCompound(((ItemStack)aToStack).getTagCompound());
		return (ItemStack)aSetStack;
	}
	
	public static ItemStack[] copyStackArray(ItemStack... aStacks) {
		ItemStack[] rStacks = new ItemStack[aStacks.length];
		for (int i = 0; i < aStacks.length; i++) rStacks[i] = copy(aStacks[i]);
		return rStacks;
	}
	
	public static ItemStack copy(ItemStack... aStacks) {
		for (ItemStack tStack : aStacks) if (isStackValid(tStack)) return tStack.copy();
		return null;
	}
	
	public static FluidStack copy(FluidStack fluid, int amount) {
		fluid = fluid.copy();
		fluid.amount = amount;
		return fluid;
	}
	
	public static List<ItemStack> copy(Collection<ItemStack> stacks) {
		return stacks.stream().map(ItemStack::copy).collect(Collectors.toList());
	}
	
	public static ItemStack copy(int amount, ItemStack stack) {
		if (amount >= 0 && stack != null) {
			ItemStack copy = stack.copy();
			copy.setCount(amount);
			return copy;
		}
		
		return null;
	}
	
	public static ItemStack copyAmount(long aAmount, ItemStack... aStacks) {
		ItemStack rStack = copy(aStacks);
		if (isStackInvalid(rStack)) return null;
		if (aAmount > 64) aAmount = 64; else if (aAmount == -1) aAmount = 111; else if (aAmount < 0) aAmount = 0;
		rStack.setCount((byte)aAmount);
		return rStack;
	}
	
	public static ItemStack copyAmount(long aAmount, Object... aStacks) {
		ItemStack rStack = copy(GT_Utility.cast(aStacks));
		
		if (isStackInvalid(rStack)) return null;
		if (aAmount > 64) aAmount = 64; else if (aAmount == -1) aAmount = 111; else if (aAmount < 0) aAmount = 0;
		rStack.setCount((byte)aAmount);
		return rStack;
	}
	
	public static ItemStack[] cast(Object...objects) {
		Objects.requireNonNull(objects);
		ItemStack[] result = new ItemStack[objects.length];
		try {
			for (int i  = 0; i < objects.length; i++)
				result[i] = (ItemStack) objects[i];
		} catch (ClassCastException e) {
			GT_Log.log.throwing(e);
			throw new IllegalArgumentException("Array can not contain not ItemStacks!");
		}
		
		return result;
	}
	
	public static ItemStack copyMetaData(long aMetaData, ItemStack... aStacks) {
		ItemStack rStack = copy(aStacks);
		if (isStackInvalid(rStack)) return null;
		Items.FEATHER.setDamage(rStack, (short)aMetaData);
		return rStack;
	}
	
	public static ItemStack copyAmountAndMetaData(long aAmount, long aMetaData, ItemStack... aStacks) {
		ItemStack rStack = copyAmount(aAmount, aStacks);
		if (isStackInvalid(rStack)) return null;
		Items.FEATHER.setDamage(rStack, (short)aMetaData);
		return rStack;
	}
	
	/**
	 * returns a copy of an ItemStack with its Stacksize being multiplied by aMultiplier
	 */
	public static ItemStack mul(long aMultiplier, ItemStack... aStacks) {
		ItemStack rStack = copy(aStacks);
		if (rStack == null) return null;
		rStack.setCount((int) (rStack.getCount() * aMultiplier));
		return rStack;
	}
	
	public static ItemStack mul(long aMultiplier, Object... aStacks) {
		return GT_Utility.mul(aMultiplier, GT_Utility.cast(aStacks));
	}
	
	/**
	 * Loads an ItemStack properly.
	 */
	public static ItemStack loadItem(NBTTagCompound aNBT) {
		ItemStack rStack = new ItemStack(aNBT);
		try {
			if (rStack != null && (rStack.getItem().getClass().getName().startsWith("ic2.core.migration"))) {
				rStack.getItem().onUpdate(rStack, GregTech_API.sDummyWorld, null, 0, false);
			}
		} catch(Throwable e) {
			GT_Log.log.catching(e);
		}
		return GT_OreDictUnificator.get(true, rStack);
	}
	
	public static <E> E selectItemInList(int aIndex, E aReplacement, List<E> aList) {
		if (aList == null || aList.isEmpty()) return aReplacement;
		if (aList.size() <= aIndex) return aList.get(aList.size() - 1);
		if (aIndex < 0) return aList.get(0);
		return aList.get(aIndex);
	}
	
	@SafeVarargs
	public static <E> E selectItemInList(int aIndex, E aReplacement, E... aList) {
		if (aList == null || aList.length == 0) return aReplacement;
		if (aList.length <= aIndex) return aList[aList.length - 1];
		if (aIndex < 0) return aList[0];
		return aList[aIndex];
	}
	
    public static Map<GT_MetaPipeEntity_Item, Long> scanPipes(GT_MetaPipeEntity_Item aMetaTileEntity, Map<GT_MetaPipeEntity_Item, Long> aMap, long aStep, boolean aSuckItems) {
    	aStep+=aMetaTileEntity.getStepSize();
    	if (aMetaTileEntity.pipeCapacityCheck()) if (aMap.get(aMetaTileEntity) == null || aMap.get(aMetaTileEntity) > aStep) {
    		aMap.put(aMetaTileEntity, aStep);
	    	for (byte i = 0; i < 6; i++) {
	    		if (aSuckItems) {
		    		if (aMetaTileEntity.getBaseMetaTileEntity().getCoverBehaviorAtSide(i).letsItemsIn(i, aMetaTileEntity.getBaseMetaTileEntity().getCoverIDAtSide(i), aMetaTileEntity.getBaseMetaTileEntity().getCoverDataAtSide(i), aMetaTileEntity.getBaseMetaTileEntity())) {
			    		IGregTechTileEntity tItemPipe = aMetaTileEntity.getBaseMetaTileEntity().getIGregTechTileEntityAtSide(i);
	    				if (aMetaTileEntity.getBaseMetaTileEntity().getColorization() >= 0) {
		    				byte tColor = tItemPipe.getColorization();
		    				if (tColor >= 0 && (tColor & 15) != (aMetaTileEntity.getBaseMetaTileEntity().getColorization() & 15)) {
		    					continue;
		    				}
		    			}
			    		if (tItemPipe != null && tItemPipe instanceof BaseMetaPipeEntity) {
				    		IMetaTileEntity tMetaTileEntity = tItemPipe.getMetaTileEntity();
				    		if (tMetaTileEntity != null && tMetaTileEntity instanceof GT_MetaPipeEntity_Item && tItemPipe.getCoverBehaviorAtSide(getOppositeSide(i)).letsItemsOut(getOppositeSide(i), tItemPipe.getCoverIDAtSide(getOppositeSide(i)), tItemPipe.getCoverDataAtSide(getOppositeSide(i)), tItemPipe)) {
				    			scanPipes((GT_MetaPipeEntity_Item)tMetaTileEntity, aMap, aStep, aSuckItems);
				    		}
			    		}
		    		}
	    		} else {
		    		if (aMetaTileEntity.getBaseMetaTileEntity().getCoverBehaviorAtSide(i).letsItemsOut(i, aMetaTileEntity.getBaseMetaTileEntity().getCoverIDAtSide(i), aMetaTileEntity.getBaseMetaTileEntity().getCoverDataAtSide(i), aMetaTileEntity.getBaseMetaTileEntity())) {
			    		IGregTechTileEntity tItemPipe = aMetaTileEntity.getBaseMetaTileEntity().getIGregTechTileEntityAtSide(i);
	    				if (tItemPipe != null) {
	    					if (aMetaTileEntity.getBaseMetaTileEntity().getColorization() >= 0) {
			    				byte tColor = tItemPipe.getColorization();
			    				if (tColor >= 0 && (tColor & 15) != (aMetaTileEntity.getBaseMetaTileEntity().getColorization() & 15)) {
			    					continue;
			    				}
			    			}
				    		if (tItemPipe instanceof BaseMetaPipeEntity) {
					    		IMetaTileEntity tMetaTileEntity = tItemPipe.getMetaTileEntity();
					    		if (tMetaTileEntity != null && tMetaTileEntity instanceof GT_MetaPipeEntity_Item && tItemPipe.getCoverBehaviorAtSide(getOppositeSide(i)).letsItemsIn(getOppositeSide(i), tItemPipe.getCoverIDAtSide(getOppositeSide(i)), tItemPipe.getCoverDataAtSide(getOppositeSide(i)), tItemPipe)) {
					    			scanPipes((GT_MetaPipeEntity_Item)tMetaTileEntity, aMap, aStep, aSuckItems);
					    		}
				    		}
	    				}
		    		}
	    		}
	    	}
    	}
    	return aMap;
    }
    
	/**
	 * Why the fuck do neither Java nor Guava have a Function to do this?
	 */
    public static <K, V extends Comparable<V>> LinkedHashMap<K,V> sortMapByValuesAcending(Map<K,V> aMap) {
        List<Map.Entry<K,V>> tEntrySet = new LinkedList<Map.Entry<K,V>>(aMap.entrySet());
        Collections.sort(tEntrySet, new Comparator<Map.Entry<K,V>>() {@Override public int compare(Entry<K, V> aValue1, Entry<K, V> aValue2) {return aValue1.getValue().compareTo(aValue2.getValue());}});
        LinkedHashMap<K,V> rMap = new LinkedHashMap<K,V>();
        for (Map.Entry<K,V> tEntry : tEntrySet) rMap.put(tEntry.getKey(), tEntry.getValue());
        return rMap;
    }
    
	/**
	 * Why the fuck do neither Java nor Guava have a Function to do this?
	 */
    public static <K, V extends Comparable<V>> LinkedHashMap<K,V> sortMapByValuesDescending(Map<K,V> aMap) {
        List<Map.Entry<K,V>> tEntrySet = new LinkedList<Map.Entry<K,V>>(aMap.entrySet());
        Collections.sort(tEntrySet, new Comparator<Map.Entry<K,V>>() {@Override public int compare(Entry<K, V> aValue1, Entry<K, V> aValue2) {return -aValue1.getValue().compareTo(aValue2.getValue());}});
        LinkedHashMap<K,V> rMap = new LinkedHashMap<K,V>();
        for (Map.Entry<K,V> tEntry : tEntrySet) rMap.put(tEntry.getKey(), tEntry.getValue());
        return rMap;
    }
    
	/**
	 * This checks if the Dimension is really a Dimension and not another Planet or something.
	 * Used for my Teleporter.
	 */
	public static boolean isRealDimension(int aDimensionID) {
		Class<?> provider = null;
		try {
			provider = Class.forName("com.xcompwiz.mystcraft.world.WorldProviderMyst");
			if (provider.isAssignableFrom(DimensionManager.getProvider(aDimensionID).getClass())) return true;
		} catch (Throwable e) {}
		try {
			provider = Class.forName("twilightforest.world.WorldProviderTwilightForest");
			if (provider.isAssignableFrom(DimensionManager.getProvider(aDimensionID).getClass())) return true;
		} catch (Throwable e) {}
		return GregTech_API.sDimensionalList.contains(aDimensionID);
	}
	
	public static boolean moveEntityToDimensionAtCoords(Entity aEntity, int aDimension, double aX, double aY, double aZ) {
		WorldServer tTargetWorld = DimensionManager.getWorld(aDimension), tOriginalWorld = DimensionManager.getWorld(aEntity.world.provider.getDimension());
		if (tTargetWorld != null && tOriginalWorld != null) {
			if (aEntity.getRidingEntity() != null) aEntity.dismountRidingEntity();
			for (Entity tPassenger : new java.util.ArrayList<Entity>(aEntity.getPassengers())) tPassenger.dismountRidingEntity();
			
			if (aEntity instanceof EntityPlayerMP) {
				EntityPlayerMP aPlayer = (EntityPlayerMP)aEntity;
				aPlayer.getServer().getPlayerList().transferPlayerToDimension(aPlayer, aDimension, aPlayer.getServerWorld().getDefaultTeleporter());
				aPlayer.connection.setPlayerLocation(aX+0.5, aY+0.5, aZ+0.5, aPlayer.rotationYaw, aPlayer.rotationPitch);
			} else {
				aEntity.setPosition(aX+0.5, aY+0.5, aZ+0.5);
				aEntity.world.removeEntity(aEntity);
				aEntity.dimension = aDimension;
				aEntity.isDead = false;
	            net.minecraft.util.ResourceLocation tKey = EntityList.getKey(aEntity);
	            Entity tNewEntity = tKey == null ? null : EntityList.createEntityByIDFromName(tKey, tTargetWorld);
	            if (tNewEntity != null) {
	            	net.minecraft.nbt.NBTTagCompound tCopy = new net.minecraft.nbt.NBTTagCompound();
	            	aEntity.writeToNBT(tCopy);
	            	tNewEntity.readFromNBT(tCopy);
	            	tNewEntity.copyLocationAndAnglesFrom(aEntity);
		            aEntity.setDead();
	            	tNewEntity.isDead = false;
	            	boolean temp = tNewEntity.forceSpawn;
		            tNewEntity.forceSpawn = true;
	            	tTargetWorld.spawnEntity(tNewEntity);
		            tNewEntity.forceSpawn = temp;
	            	tNewEntity.isDead = false;
	            	aEntity = tNewEntity;
	            }
			}
			
			if (aEntity instanceof EntityLivingBase) {
				((EntityLivingBase)aEntity).setPositionAndUpdate(aX, aY, aZ);
			} else {
				aEntity.setPosition(aX, aY, aZ);
			}
			
            tOriginalWorld.resetUpdateEntityTick();
            tTargetWorld.resetUpdateEntityTick();
			return true;
		}
		return false;
	}
	
	public static int getCoordinateScan(ArrayList<String> aList, EntityPlayer aPlayer, World aWorld, int aScanLevel, int aX, int aY, int aZ, int aSide, float aClickX, float aClickY, float aClickZ) {
		if (aList == null) return 0;
		
		ArrayList<String> tList = new ArrayList<String>();
		int rEUAmount = 0;
		
		TileEntity tTileEntity = aWorld.getTileEntity(new net.minecraft.util.math.BlockPos(aX, aY, aZ));
	    
	    Block tBlock = aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock();
	    
    	tList.add("-----");
	    try {
		    if (tTileEntity != null && tTileEntity instanceof IInventory)
		    	tList.add("Name: " + ((IInventory)tTileEntity).getName() + "  ID: " + Block.getIdFromBlock(tBlock) + "  MetaData: " + aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getMetaFromState(aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ))));
		    else
		    	tList.add("Name: " + tBlock.getUnlocalizedName() + "  ID: " + Block.getIdFromBlock(tBlock) + "  MetaData: " + aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)).getBlock().getMetaFromState(aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ))));
		    tList.add("Block class: §e" + tBlock.getClass().getSimpleName());
		    if (tTileEntity != null) tList.add("TileEntity class: §e" + tTileEntity.getClass().getSimpleName());
		    tList.add("Hardness: " + tBlock.getBlockHardness(aWorld.getBlockState(new net.minecraft.util.math.BlockPos(aX, aY, aZ)), aWorld, new net.minecraft.util.math.BlockPos(aX, aY, aZ)) + "  Blast Resistance: " + tBlock.getExplosionResistance(aPlayer));
		    tList.add("-----");
		} catch(Throwable e) {if (GregTech_API.DEBUG_MODE) GT_Log.log.catching(e);}
	    if (tTileEntity != null) {
			try {if (tTileEntity instanceof IFluidHandler) {
				rEUAmount+=500;
			    FluidTankInfo[] tTanks = ((IFluidHandler)tTileEntity).getTankInfo(ForgeDirection.getOrientation(aSide));
			    if (tTanks != null) for (byte i = 0; i < tTanks.length; i++) {
			    	tList.add("Tank " + i + ": " + (tTanks[i].fluid==null?0:tTanks[i].fluid.amount) + " / " + tTanks[i].capacity + " " + (tTanks[i].fluid==null?"":GT_Utility.capitalizeString(tTanks[i].fluid.getFluid().getUnlocalizedName().replaceFirst("fluid.", ""))));
			    }
			}} catch(Throwable e) {if (GregTech_API.DEBUG_MODE) GT_Log.log.catching(e);}
			try {if (tTileEntity instanceof ic2.api.reactor.IReactorChamber) {
				rEUAmount+=500;
			    ic2.api.reactor.IReactor tReactor = ((ic2.api.reactor.IReactorChamber)tTileEntity).getReactorInstance(); if (tReactor instanceof TileEntity) tTileEntity = (TileEntity)tReactor;
			}} catch(Throwable e) {if (GregTech_API.DEBUG_MODE) GT_Log.log.catching(e);}
			try {if (tTileEntity instanceof ic2.api.reactor.IReactor) {
				rEUAmount+=500;
				tList.add("Heat: " + ((ic2.api.reactor.IReactor)tTileEntity).getHeat() + "/" + ((ic2.api.reactor.IReactor)tTileEntity).getMaxHeat()
						+ "  HEM: " + ((ic2.api.reactor.IReactor)tTileEntity).getHeatEffectModifier() + "  Base EU Output: "/* + ((ic2.api.reactor.IReactor)tTileEntity).getOutput()*/);
			}} catch(Throwable e) {if (GregTech_API.DEBUG_MODE) GT_Log.log.catching(e);}
			try {if (tTileEntity instanceof ic2.api.tile.IWrenchable) {
				rEUAmount+=100;
		        tList.add("Facing: " + ((ic2.api.tile.IWrenchable)tTileEntity).getFacing(aWorld, new net.minecraft.util.math.BlockPos(aX, aY, aZ)));
			    tList.add(((ic2.api.tile.IWrenchable)tTileEntity).wrenchCanRemove(aWorld, new net.minecraft.util.math.BlockPos(aX, aY, aZ), aPlayer)?"You can remove this with a Wrench":"You can NOT remove this with a Wrench");
			}} catch(Throwable e) {if (GregTech_API.DEBUG_MODE) GT_Log.log.catching(e);}
			try {if (tTileEntity instanceof ic2.api.energy.tile.IEnergyTile) {
				rEUAmount+=200;
			    //aList.add(((ic2.api.energy.tile.IEnergyTile)tTileEntity).isAddedToEnergyNet()?"Added to E-net":"Not added to E-net! Bug?");
			}} catch(Throwable e) {if (GregTech_API.DEBUG_MODE) GT_Log.log.catching(e);}
			try {if (tTileEntity instanceof ic2.api.energy.tile.IEnergySink) {
				rEUAmount+=400;
		        //aList.add("Demanded Energy: " + ((ic2.api.energy.tile.IEnergySink)tTileEntity).demandsEnergy());
		        tList.add("Sink Tier: " + ((ic2.api.energy.tile.IEnergySink)tTileEntity).getSinkTier());
		    }} catch(Throwable e) {if (GregTech_API.DEBUG_MODE) GT_Log.log.catching(e);}
			try {if (tTileEntity instanceof ic2.api.energy.tile.IEnergySource) {
				rEUAmount+=400;
		        //aList.add("Max Energy Output: " + ((ic2.api.energy.tile.IEnergySource)tTileEntity).getMaxEnergyOutput());
		    }} catch(Throwable e) {if (GregTech_API.DEBUG_MODE) GT_Log.log.catching(e);}
			try {if (tTileEntity instanceof ic2.api.energy.tile.IEnergyConductor) {
				rEUAmount+=200;
		        tList.add("Conduction Loss: " + ((ic2.api.energy.tile.IEnergyConductor)tTileEntity).getConductionLoss());
		    }} catch(Throwable e) {if (GregTech_API.DEBUG_MODE) GT_Log.log.catching(e);}
			try {if (tTileEntity instanceof ic2.api.tile.IEnergyStorage) {
				rEUAmount+=200;
		        tList.add("Contained Energy: " + ((ic2.api.tile.IEnergyStorage)tTileEntity).getStored() + " of " + ((ic2.api.tile.IEnergyStorage)tTileEntity).getCapacity());
		        //aList.add(((ic2.api.tile.IEnergyStorage)tTileEntity).isTeleporterCompatible(ic2.api.Direction.YP)?"Teleporter Compatible":"Not Teleporter Compatible");
			}} catch(Throwable e) {if (GregTech_API.DEBUG_MODE) GT_Log.log.catching(e);}
			try {if (tTileEntity instanceof IUpgradableMachine) {
				rEUAmount+=500;
		    	int tValue = 0;
		    	tList.add("** Machine upgrades **");
		    	if (0 < (tValue = ((IUpgradableMachine)tTileEntity).getOverclockerUpgradeCount())) tList.add(" - " + tValue	+ " Overclocker Upgrades");
		    	if (0 < (tValue = ((IUpgradableMachine)tTileEntity).getTransformerUpgradeCount())) tList.add(" - " + tValue	+ " Transformer Upgrades");
		    	if (0 < (tValue = ((IUpgradableMachine)tTileEntity).getUpgradeStorageVolume()   )) tList.add(" - " + tValue	+ " Upgraded EU Capacity");
		    }} catch(Throwable e) {if (GregTech_API.DEBUG_MODE) GT_Log.log.catching(e);}
			try {if (tTileEntity instanceof IMachineProgress) {
				rEUAmount+=400;
		    	int tValue = 0;
		    	if (0 < (tValue = ((IMachineProgress)tTileEntity).getMaxProgress())) tList.add("Progress: " + tValue + " / " + ((IMachineProgress)tTileEntity).getProgress());
		    }} catch(Throwable e) {if (GregTech_API.DEBUG_MODE) GT_Log.log.catching(e);}
			try {if (tTileEntity instanceof ICoverable) {
				rEUAmount+=300;
		    	String tString = ((ICoverable)tTileEntity).getCoverBehaviorAtSide((byte)aSide).getDescription((byte)aSide, ((ICoverable)tTileEntity).getCoverIDAtSide((byte)aSide), ((ICoverable)tTileEntity).getCoverDataAtSide((byte)aSide), (ICoverable)tTileEntity);
		    	if (tString != null && !tString.equals("")) tList.add(tString);
		    }} catch(Throwable e) {if (GregTech_API.DEBUG_MODE) GT_Log.log.catching(e);}
			try {if (tTileEntity instanceof IGregTechTileEntity) {
		    	tList.add("Owned by: " + ((IGregTechTileEntity)tTileEntity).getOwnerName());
		    }} catch(Throwable e) {if (GregTech_API.DEBUG_MODE) GT_Log.log.catching(e);}
			try {if (tTileEntity instanceof ic2.api.crops.ICropTile) {
				ICropTile crop = (ICropTile) tTileEntity;
				CropCard card = crop.getCrop();
				
				if (crop.getScanLevel() < 4) {
					rEUAmount+=10000;
					crop.setScanLevel((byte)4);
				}
				if (card != null) {
					rEUAmount+=1000;
					tList.add("Type -- Crop-Name: " + card.getId()
			        		+ "  Growth: " + crop.getStatGrowth()
			        		+ "  Gain: " + crop.getStatGain()
			        		+ "  Resistance: " + crop.getStatResistance()
			        		);
			        tList.add("Plant -- Fertilizer: " + crop.getStorageNutrients()
			        		+ "  Water: " + crop.getStorageWater()
			        		+ "  Weed-Ex: " + crop.getStorageWeedEX()
			        		+ "  Scan-Level: " + crop.getScanLevel()
			        		);
			        tList.add("Environment -- Nutrients: " + crop.getTerrainNutrients()
			        		+ "  Humidity: " + crop.getTerrainHumidity()
			        		+ "  Air-Quality: " + crop.getTerrainAirQuality()
			        		);
			        String tString = "";
			        for (String tAttribute : card.getAttributes())
			        	tString += ", " + tAttribute;
			        tList.add("Attributes:" + tString.replaceFirst(",", ""));
			        tList.add("Discovered by: " + card.getDiscoveredBy());
			        if (!aWorld.isRemote && aPlayer.capabilities.isCreativeMode) 
			        	crop.setCurrentSize((byte) Math.min(crop.getCurrentSize() + 1, crop.getCrop().getMaxSize()));
				}
			}} catch(Throwable e) {if (GregTech_API.DEBUG_MODE) GT_Log.log.catching(e);}
    	}
	    try {if (tBlock instanceof IDebugableBlock) {
	    	rEUAmount+=500;
	        ArrayList<String> temp = ((IDebugableBlock)tBlock).getDebugInfo(aPlayer, aX, aY, aZ, aScanLevel);
	        if (temp != null) tList.addAll(temp);
	    }} catch(Throwable e) {if (GregTech_API.DEBUG_MODE) GT_Log.log.catching(e);}
	    
	    GT_ScannerEvent tEvent = new GT_ScannerEvent(aWorld, aPlayer, aX, aY, aZ, (byte)aSide, aScanLevel, tBlock, tTileEntity, tList, aClickX, aClickY, aClickZ);
	    tEvent.mEUCost = rEUAmount;
	    MinecraftForge.EVENT_BUS.post(tEvent);
	    if (!tEvent.isCanceled()) {
	    	aList.addAll(tList);
	    }
		return tEvent.mEUCost;
	}
	
	/**
	 * @return an Array containing the X and the Y Coordinate of the clicked Point, with the top left Corner as Origin, like on the Texture Sheet. return values should always be between 0.0F and 1.0F as long as aX, aY and aZ are valid.
	 */
	public static float[] getClickedFacingCoords(byte aSide, float aX, float aY, float aZ) {
		switch (aSide) {
		case  0: return new float[] {1-aX,   aZ};
		case  1: return new float[] {  aX,   aZ};
		case  2: return new float[] {1-aX, 1-aY};
		case  3: return new float[] {  aX, 1-aY};
		case  4: return new float[] {  aZ, 1-aY};
		case  5: return new float[] {1-aZ, 1-aY};
		default: return new float[] {0.5F, 0.5F};
		}
	}
	
	/**
	 * This Function determines the direction a Block gets when being Wrenched.
	 * returns -1 if invalid. Even though that could never happen.
	 */
	public static byte determineWrenchingSide(byte aSide, float aX, float aY, float aZ) {
		byte tBack = getOppositeSide(aSide);
		switch (aSide) {
		case  0: case  1:
			if (aX < 0.25) {
				if (aZ < 0.25) return tBack;
				if (aZ > 0.75) return tBack;
				return 4;
			}
			if (aX > 0.75) {
				if (aZ < 0.25) return tBack;
				if (aZ > 0.75) return tBack;
				return 5;
			}
			if (aZ < 0.25) return 2;
			if (aZ > 0.75) return 3;
			return aSide;
		case  2: case  3:
			if (aX < 0.25) {
				if (aY < 0.25) return tBack;
				if (aY > 0.75) return tBack;
				return 4;
			}
			if (aX > 0.75) {
				if (aY < 0.25) return tBack;
				if (aY > 0.75) return tBack;
				return 5;
			}
			if (aY < 0.25) return 0;
			if (aY > 0.75) return 1;
			return aSide;
		case  4: case  5:
			if (aZ < 0.25) {
				if (aY < 0.25) return tBack;
				if (aY > 0.75) return tBack;
				return 2;
			}
			if (aZ > 0.75) {
				if (aY < 0.25) return tBack;
				if (aY > 0.75) return tBack;
				return 3;
			}
			if (aY < 0.25) return 0;
			if (aY > 0.75) return 1;
			return aSide;
		}
		return -1;
	}

	/** Item identity is final on 1.12.2. Java 8 still allows this reflective write. */
	private static java.lang.reflect.Field sItemStackItemField;
	private static java.lang.reflect.Field sItemStackDelegateField;
	private static boolean sItemStackFieldsInit = false;

	public static void changeItem(ItemStack stack, net.minecraft.item.Item item) {
		if (stack == null || item == null) return;
		if (!sItemStackFieldsInit) {
			sItemStackFieldsInit = true;
			try {
				sItemStackItemField = ItemStack.class.getDeclaredField("field_151002_e");
			} catch (NoSuchFieldException e) {
				try {
					sItemStackItemField = ItemStack.class.getDeclaredField("item");
				} catch (NoSuchFieldException ignored) {}
			}
			if (sItemStackItemField != null) sItemStackItemField.setAccessible(true);
			try {
				sItemStackDelegateField = ItemStack.class.getDeclaredField("delegate");
				sItemStackDelegateField.setAccessible(true);
			} catch (NoSuchFieldException ignored) {}
		}
		try {
			if (sItemStackItemField != null) sItemStackItemField.set(stack, item);
			if (sItemStackDelegateField != null) sItemStackDelegateField.set(stack, item.delegate);
		} catch (Throwable e) {
			GT_Log.log.error("Failed to change ItemStack item to " + item, e);
		}
	}

	public static void playNamedSound(World world, double x, double y, double z, String name, float volume, float pitch) {
		if (world == null || name == null || name.isEmpty()) return;
		net.minecraft.util.SoundEvent sound = net.minecraft.util.SoundEvent.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(name.toLowerCase(java.util.Locale.ROOT)));
		if (sound != null) world.playSound(x, y, z, sound, net.minecraft.util.SoundCategory.BLOCKS, volume, pitch, false);
	}
}
