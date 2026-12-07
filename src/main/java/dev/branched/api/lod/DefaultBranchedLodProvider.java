package dev.branched.api.lod;

import dev.branched.morphology.BlockPlacement;
import dev.branched.worldgen.PlacementContext;
import dev.branched.worldgen.TreeGeometrySink;
import dev.branched.worldgen.TreePlanningService;

import java.util.Optional;

/**
 * Default {@link BranchedLodProvider} backed by {@link TreePlanningService}.
 */
public final class DefaultBranchedLodProvider implements BranchedLodProvider {
    static final DefaultBranchedLodProvider INSTANCE = new DefaultBranchedLodProvider();
    private final TreePlanningService planningService = new TreePlanningService();

    private DefaultBranchedLodProvider() {
    }

    @Override
    public Optional<ResolvedTreeGeometry> resolveTree(TreeGenerationRequest request, PlacementContext context) {
        return planningService.plan(
                request.species(),
                request.originX(),
                request.originY(),
                request.originZ(),
                request.attempts(),
                request.preset(),
                context
        ).map(planned -> new ResolvedTreeGeometry(
                planned.profile().id(),
                planned.attempt(),
                planned.skeleton(),
                planned.tree().blocks()
        ));
    }

    @Override
    public void emitGeometry(ResolvedTreeGeometry geometry, TreeGeometrySink sink) {
        sink.beginTree();
        for (BlockPlacement placement : geometry.blocks()) {
            sink.write(placement);
        }
        sink.commitTree();
    }
}
