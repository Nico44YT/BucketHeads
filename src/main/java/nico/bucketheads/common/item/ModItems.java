package nico.bucketheads.common.item;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import nico.bucketheads.Bucketheads;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;

public class ModItems {
    public static Set<Item> items = new HashSet<>();

    public static void register() {
    }

    public static <T extends Item> T register(String name, Item.Settings settings, Function<Item.Settings, T> factory) {
        T item = Registry.register(Registries.ITEM, Bucketheads.id(name), factory.apply(settings));
        items.add(item);
        return item;
    }
}
