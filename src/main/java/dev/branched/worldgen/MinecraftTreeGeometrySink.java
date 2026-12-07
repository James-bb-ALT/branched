package dev.branched.worldgen;

import dev.branched.morphology.BlockPalette;
import dev.branched.morphology.BlockPlacement;
import dev.branched.morphology.RasterizedTree;
import dev.branched.species.SpeciesProfile;
import net.minecraft.world.level.WorldGenLevel;

/**
 * {@link TreeGeometrySink} backed by {@link WorldGenTreeWriter} for real chunk generation.
 */
public final class MinecraftTreeGeometrySink implements TreeGeometrySink {
    private final WorldGenLevel level;
    private final RasterizedTree tree;
    private final SpeciesProfile profile;
    private final BlockPalette palette;
    private int writtenCount;

    public MinecraftTreeGeometrySink(WorldGenLevel level, RasterizedTree tree,
                                     SpeciesProfile profile, BlockPalette palette) {
        this.level = level;
        this.tree = tree;
        this.profile = profile;
        this.palette = palette;
    }

    @Override
    public void beginTree() {
        this.writtenCount = 0;
    }

    @Override
    public boolean write(BlockPlacement placement) {
        return true;
    }

    @Override
    public void commitTree() {
        this.writtenCount = WorldGenTreeWriter.write(level, tree, profile, palette);
    }

    @Override
    public void rollbackTree() {
        this.writtenCount = -1;
    }

    public int writtenCount() {
        return writtenCount;
    }
}
