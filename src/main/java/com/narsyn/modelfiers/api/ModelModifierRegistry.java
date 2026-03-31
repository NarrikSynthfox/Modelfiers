package com.narsyn.modelfiers.api;

import net.minecraft.client.resources.model.ModelResourceLocation;

import java.util.HashMap;
import java.util.Map;

public final class ModelModifierRegistry {

    private static final Map<String, ModelModifier> REGISTRY = new HashMap<>();
    public static void register(String blockId,ModelModifier modifier) {
            REGISTRY.put(blockId, modifier);
    }
    public static String baseString(String locStr){
        return locStr.substring(0,locStr.indexOf("#"));
    }
    public static boolean containsBlock(ModelResourceLocation loc){
        return contains(baseString(loc.toString()));
    }
    public static ModelModifier get(String blockId){
        return REGISTRY.get(blockId);
    }
    public static boolean contains(String id) {
        return REGISTRY.containsKey(id);
    }
    public static Map<String, ModelModifier> getAll() {
        return Map.copyOf(REGISTRY);
    }
    public static void clear() {
        REGISTRY.clear();
    }
}