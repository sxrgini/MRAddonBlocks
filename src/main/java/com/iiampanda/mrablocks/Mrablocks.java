package com.iiampanda.mrablocks;

import net.minecraft.resources.Identifier;

public final class Mrablocks
{
    public static final String ID = "mrablocks";

    private Mrablocks()
    {
    }

    public static Identifier id(String path)
    {
        return Identifier.fromNamespaceAndPath(ID, path);
    }
}
