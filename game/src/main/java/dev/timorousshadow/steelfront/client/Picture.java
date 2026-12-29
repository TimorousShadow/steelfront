package dev.timorousshadow.steelfront.client;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public record Picture(ResourceLocation texture, int wide, int high, String title, String address, float done) {
    public static Function<BlockPos, Picture> source = corner -> null;
}
