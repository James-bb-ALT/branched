package dev.branched.worldgen;

import dev.branched.morphology.BlockPlacement;

import java.util.function.Predicate;

/**
 * Virtual {@link TreeGeometrySink} applying a spatial/replaceability predicate before committing.
 */
public final class VirtualTreeGeometrySink extends LodTreeGeometrySink {
    private final Predicate<BlockPlacement> canPlace;

    public VirtualTreeGeometrySink(Predicate<BlockPlacement> canPlace) {
        this.canPlace = canPlace;
    }

    @Override
    public boolean write(BlockPlacement placement) {
        if (canPlace != null && !canPlace.test(placement)) {
            return false;
        }
        return super.write(placement);
    }
}
