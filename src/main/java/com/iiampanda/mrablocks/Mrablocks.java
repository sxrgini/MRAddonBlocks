package com.iiampanda.mrablocks;

import net.minecraft.resources.ResourceLocation;

public final class Mrablocks
{
    public static final String ID = "mrablocks";

    private Mrablocks()
    {
    }

    public static ResourceLocation id(String path)
    {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }
}
