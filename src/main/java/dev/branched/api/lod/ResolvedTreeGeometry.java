package dev.branched.api.lod;

import dev.branched.core.ResourceId;
import dev.branched.morphology.BlockPlacement;
import dev.branched.morphology.TreeSkeleton;

import java.util.List;

/**
 * Immutable validated geometry of a Branched tree ready to be emitted to a {@link dev.branched.worldgen.TreeGeometrySink}.
 */
public record ResolvedTreeGeometry(
        ResourceId species,
        int attempt,
        TreeSkeleton skeleton,
        List<BlockPlacement> blocks
) {
}
