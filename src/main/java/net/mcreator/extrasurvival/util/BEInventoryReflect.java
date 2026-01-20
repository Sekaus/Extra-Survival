package net.mcreator.extrasurvival.util;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

/**
 * Utilities to access a BlockEntity's inventory using reflection (protected getItems() or private 'stacks'),
 * with a capability fallback. Caches Method/Field lookups per class.
 */
public final class BEInventoryReflect {
    private BEInventoryReflect() {}

    private static final ConcurrentMap<Class<?>, Optional<Method>> GET_ITEMS_METHOD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentMap<Class<?>, Optional<Field>> STACKS_FIELD_CACHE = new ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    public static Optional<NonNullList<ItemStack>> getItems(BlockEntity be) {
        if (be == null) return Optional.empty();
        Class<?> cls = be.getClass();

        // 1) Try protected getItems() via reflection
        try {
            Optional<Method> mopt = GET_ITEMS_METHOD_CACHE.computeIfAbsent(cls, c -> {
                try {
                    Method m = c.getDeclaredMethod("getItems");
                    m.setAccessible(true);
                    return Optional.of(m);
                } catch (NoSuchMethodException e) {
                    return Optional.empty();
                }
            });

            if (mopt.isPresent()) {
                Method m = mopt.get();
                Object res = m.invoke(be);
                if (res instanceof NonNullList<?> nnl) {
                    return Optional.of((NonNullList<ItemStack>) nnl);
                }
            }
        } catch (Throwable t) {
            // ignore and try next option
        }

        // 2) Try private field "stacks"
        try {
            Optional<Field> fopt = STACKS_FIELD_CACHE.computeIfAbsent(cls, c -> {
                try {
                    Field f = c.getDeclaredField("stacks");
                    f.setAccessible(true);
                    return Optional.of(f);
                } catch (NoSuchFieldException e) {
                    return Optional.empty();
                }
            });

            if (fopt.isPresent()) {
                Field f = fopt.get();
                Object val = f.get(be);
                if (val instanceof NonNullList<?> nnl) {
                    return Optional.of((NonNullList<ItemStack>) nnl);
                }
            }
        } catch (Throwable t) {
            // ignore and try capability fallback
        }

        // 3) Capability fallback (IItemHandler)
        try {
            final NonNullList<ItemStack> list = NonNullList.create();
            be.getCapability(ForgeCapabilities.ITEM_HANDLER, null).ifPresent(handler -> {
                int slots = handler.getSlots();
                for (int i = 0; i < slots; i++) {
                    list.add(handler.getStackInSlot(i));
                }
            });
            if (!list.isEmpty()) return Optional.of(list);
        } catch (Throwable t) {
            // ignore
        }

        return Optional.empty();
    }

    /** Returns true if the block entity contains at least one stack that matches the needle item. */
    public static boolean containsItem(BlockEntity be, ItemStack needle) {
        if (needle == null || needle.isEmpty()) return false;
        Optional<NonNullList<ItemStack>> maybe = getItems(be);
        if (maybe.isEmpty()) return false;
        NonNullList<ItemStack> items = maybe.get();
        for (ItemStack s : items) {
            if (!s.isEmpty() && s.is(needle.getItem())) {
                return true;
            }
        }
        return false;
    }
}