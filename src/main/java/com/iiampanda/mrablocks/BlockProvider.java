package com.iiampanda.mrablocks;

import com.iiampanda.morph.api.AddonApi;
import com.iiampanda.morph.api.morph.MorphVariant;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;

public class BlockProvider implements AddonApi.VariantProvider
{
    /** Set by the client: true once the Variants upgrade is owned. */
    public static volatile BooleanSupplier variantsOwned = () -> false;

    private static final List<String> PREFIXES = new java.util.ArrayList<>(List.of(
            "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black",
            "oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "pale_oak", "bamboo", "crimson", "warped"));
    private static final List<String> FAMILIES = List.of("wool", "carpet", "concrete", "terracotta", "glass", "shulker_box", "candle", "planks", "log", "wood", "stem", "hyphae", "stairs", "slab", "fence", "leaves");

    static
    {
        PREFIXES.sort(Comparator.comparingInt(String::length).reversed());
    }

    private record Family(String family, String variant)
    {
    }

    private static Family familyOf(MorphVariant variant)
    {
        String path = BuiltInRegistries.BLOCK.getKey(BlockMorphs.blockOf(variant)).getPath();
        String pre = "";
        String rest = path;
        if(rest.startsWith("stripped_"))
        {
            pre = "stripped_";
            rest = rest.substring(9);
        }
        for(String p : PREFIXES)
        {
            if(rest.startsWith(p + "_"))
            {
                String fam = rest.substring(p.length() + 1);
                for(String f : FAMILIES)
                {
                    if(fam.contains(f))
                    {
                        return new Family(pre + fam, title(p));
                    }
                }
                return null;
            }
        }
        return null;
    }

    private static String title(String s)
    {
        StringBuilder sb = new StringBuilder();
        for(String w : s.split("_"))
        {
            if(!w.isEmpty())
            {
                sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1).toLowerCase(Locale.ROOT)).append(' ');
            }
        }
        return sb.toString().trim();
    }

    private static Family active(MorphVariant variant)
    {
        return BlockMorphs.isBlock(variant) && variantsOwned.getAsBoolean() ? familyOf(variant) : null;
    }

    @Override
    public String group(MorphVariant variant)
    {
        if(!BlockMorphs.isBlock(variant))
        {
            return null;
        }
        Family f = active(variant);
        return f != null ? "mrablocks:family:" + f.family : BuiltInRegistries.BLOCK.getKey(BlockMorphs.blockOf(variant)).toString();
    }

    @Override
    public Component name(MorphVariant variant)
    {
        return BlockMorphs.isBlock(variant) ? BlockMorphs.blockOf(variant).getName() : null;
    }

    @Override
    public Component groupName(MorphVariant variant)
    {
        Family f = active(variant);
        return f == null ? null : Component.literal(title(f.family));
    }

    @Override
    public String label(MorphVariant variant)
    {
        if(!BlockMorphs.isBlock(variant))
        {
            return null;
        }
        Family f = active(variant);
        return f == null ? "" : f.variant;
    }

    @Override
    public boolean visible(MorphVariant variant)
    {
        return BlockMorphs.isBlock(variant);
    }

    @Override
    public boolean keepVariant(MorphVariant variant)
    {
        return BlockMorphs.isBlock(variant);
    }

    @Override
    public float guiPitch(LivingEntity entity)
    {
        return entity instanceof BlockMorphEntity ? 28F : 10F;
    }

    @Override
    public float guiYaw(LivingEntity entity)
    {
        return entity instanceof BlockMorphEntity ? 35F : 0F;
    }

    @Override
    public float guiScale(LivingEntity entity)
    {
        return entity instanceof BlockMorphEntity ? 0.72F : 1F;
    }
}
