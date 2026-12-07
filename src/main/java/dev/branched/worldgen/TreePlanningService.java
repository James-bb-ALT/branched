package dev.branched.worldgen;

import dev.branched.Branched;
import dev.branched.core.ResourceId;
import dev.branched.morphology.BlockPalette;
import dev.branched.morphology.MorphologyRequest;
import dev.branched.morphology.PerformancePreset;
import dev.branched.morphology.RasterizedTree;
import dev.branched.morphology.ReferenceBlockRasterizer;
import dev.branched.morphology.TreeSkeleton;
import dev.branched.species.SpeciesProfile;

import java.util.Optional;

/**
 * Shared tree planning service consumed by both {@link dev.branched.worldgen.feature.StaticTreeFeature}
 * and {@link dev.branched.api.lod.BranchedLodProvider}. Preserves exact {@code SeedMixer},
 * {@code variantSalt}, attempt ordering, morphology generation, rasterization, and fit validation.
 */
public final class TreePlanningService {
    private static final ReferenceBlockRasterizer RASTERIZER = new ReferenceBlockRasterizer();

    public record PlannedTree(
            MorphologyRequest request,
            TreeSkeleton skeleton,
            RasterizedTree tree,
            SpeciesProfile profile,
            BlockPalette palette,
            int attempt
    ) {}

    public Optional<PlannedTree> plan(
            ResourceId species,
            int originX,
            int originY,
            int originZ,
            int requestedAttempts,
            PerformancePreset preset,
            PlacementContext context
    ) {
        if (!WorldgenGate.enabled()) {
            return Optional.empty();
        }
        SpeciesProfile profile = WorldgenGate.replaceableProfile(species).orElse(null);
        if (profile == null) {
            return Optional.empty();
        }
        if (!context.isGround(originX, originY - 1, originZ)) {
            return Optional.empty();
        }

        BlockPalette palette = new BlockPalette(
                profile.log(),
                BranchMaterials.resolve(profile.log()),
                profile.leaves(),
                profile.sapling().orElse(null),
                null
        );
        int attempts = WorldgenGate.maxAttempts(requestedAttempts);
        PerformancePreset effectivePreset = preset != null ? preset : WorldgenGate.performancePreset();

        for (int attempt = 0; attempt < attempts; attempt++) {
            MorphologyRequest request = new MorphologyRequest(
                    context.worldSeed(),
                    context.dimension(),
                    originX,
                    originY,
                    originZ,
                    attempt,
                    profile
            );
            long attemptStart = System.nanoTime();
            TreeSkeleton skeleton = Branched.generator().generate(request);
            long rasterStart = System.nanoTime();
            RasterizedTree tree = RASTERIZER.rasterize(
                    skeleton, profile, palette, originX, originY, originZ, effectivePreset
            );
            Branched.metrics().recordRasterized(profile, tree, System.nanoTime() - rasterStart);
            Branched.metrics().recordAttempt(System.nanoTime() - attemptStart);

            PlacementResult fit = TreeFitValidator.validate(tree, context);
            if (fit.outcome() != PlacementResult.Outcome.PLACED) {
                Branched.metrics().recordRejection(fit.reason());
                continue;
            }
            return Optional.of(new PlannedTree(request, skeleton, tree, profile, palette, attempt));
        }
        return Optional.empty();
    }
}
