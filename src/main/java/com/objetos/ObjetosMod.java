package com.objetos;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class ObjetosMod implements ModInitializer {
    public static final Item CROC = new CrocItem(new Item.Properties().stacksTo(1));
    public static final Item SPRAY = new SprayItem(new Item.Properties().stacksTo(1));
    public static final Item CHOCOLATADA = new ChocolatadaItem(new Item.Properties().stacksTo(1));

    public static final EntityType<CrocEntity> CROC_LANZADA = EntityType.Builder
            .<CrocEntity>of(CrocEntity::new, MobCategory.MISC)
            .sized(0.4f, 0.4f)
            .clientTrackingRange(4)
            .updateInterval(1)
            .build("croc_lanzada");

    @Override
    public void onInitialize() {
        item("croc", CROC);
        item("spray_axe", SPRAY);
        item("chocolatada", CHOCOLATADA);
        Registry.register(BuiltInRegistries.ENTITY_TYPE, id("croc_lanzada"), CROC_LANZADA);

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(e -> {
            e.accept(CROC);
            e.accept(SPRAY);
            e.accept(CHOCOLATADA);
        });
    }

    private static ResourceLocation id(String nombre) {
        return ResourceLocation.fromNamespaceAndPath("objetos", nombre);
    }

    private static void item(String nombre, Item item) {
        Registry.register(BuiltInRegistries.ITEM, id(nombre), item);
    }
}
