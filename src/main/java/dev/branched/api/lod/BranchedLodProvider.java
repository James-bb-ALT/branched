package dev.branched.api.lod;

import dev.branched.worldgen.PlacementContext;
import dev.branched.worldgen.TreeGeometrySink;

import java.util.Optional;

/**
 * Optional versioned public API allowing external LOD generators (such as DH Turbo)
 * to resolve deterministic Branched trees without depending on Branched internals.
 */
public interface BranchedLodProvider {
    int API_VERSION = 1;

    Optional<ResolvedTreeGeometry> resolveTree(TreeGenerationRequest request, PlacementContext context);

    void emitGeometry(ResolvedTreeGeometry geometry, TreeGeometrySink sink);

    static BranchedLodProvider getDefault() {
        return DefaultBranchedLodProvider.INSTANCE;
    }
}
