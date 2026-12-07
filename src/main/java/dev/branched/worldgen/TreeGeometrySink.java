package dev.branched.worldgen;

import dev.branched.morphology.BlockPlacement;

/**
 * Shared geometry emission abstraction separating tree resolution from target storage
 * (live {@code WorldGenLevel}, virtual simulation level, or LOD mesh capture).
 */
public interface TreeGeometrySink {

    void beginTree();

    boolean write(BlockPlacement placement);

    void commitTree();

    void rollbackTree();
}
