package dev.branched.worldgen.feature;

import dev.branched.Branched;
import dev.branched.core.ResourceId;
import dev.branched.morphology.PerformancePreset;
import dev.branched.worldgen.MinecraftTreeGeometrySink;
import dev.branched.worldgen.TreePlanningService;
import dev.branched.worldgen.WorldGenPlacementContext;
import dev.branched.worldgen.WorldgenGate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import org.slf4j.Logger;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Worldgen entry point for a single static tree.
 *
 * <p>Everything is deterministic: the seed mixes world seed, dimension, exact
 * origin, species and generator version. Retry attempts only change the variant
 * salt, never the world RNG, so chunk generation order cannot alter the result.</p>
 *
 * <p>The feature creates no BlockEntity, schedules no tick and keeps no state
 * after the call returns.</p>
 */
public final class StaticTreeFeature extends Feature<StaticTreeConfiguration> {
    private static final Logger LOGGER = Branched.LOGGER;
    private static final AtomicLong PLACED = new AtomicLong();
    private static final AtomicLong REJECTED = new AtomicLong();
    private static final long FIRST_PLACEMENT_LOGS = 5L;

    private final TreePlanningService planningService = new TreePlanningService();

    public StaticTreeFeature() {
        super(StaticTreeConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<StaticTreeConfiguration> context) {
        if (!WorldgenGate.enabled()) {
            return false;
        }
        ResourceId species = context.config().species();
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        WorldGenPlacementContext world = new WorldGenPlacementContext(level);
        if (!world.isGround(origin.getX(), origin.getY() - 1, origin.getZ())) {
            reject("no_ground");
            return false;
        }

        PerformancePreset preset = WorldgenGate.performancePreset();
        TreePlanningService.PlannedTree planned = planningService.plan(
                species,
                origin.getX(),
                origin.getY(),
                origin.getZ(),
                context.config().attempts(),
                preset,
                world
        ).orElse(null);

        if (planned == null) {
            reject("plan_rejected:" + species);
            return false;
        }

        MinecraftTreeGeometrySink sink = new MinecraftTreeGeometrySink(
                level, planned.tree(), planned.profile(), planned.palette()
        );
        sink.beginTree();
        sink.commitTree();
        int written = sink.writtenCount();
        if (written > 0) {
            long count = PLACED.incrementAndGet();
            if (count <= FIRST_PLACEMENT_LOGS || count % 250L == 0L) {
                LOGGER.info("Branched placed {} at {} {} {}: {} blocks (attempt {}/{})",
                        planned.profile().id(), origin.getX(), origin.getY(), origin.getZ(),
                        written, planned.attempt() + 1, WorldgenGate.maxAttempts(context.config().attempts()));
            }
            return true;
        }
        Branched.metrics().recordRejection("write_failed");
        reject("write_failed");
        return false;
    }

    public static long placedCount() {
        return PLACED.get();
    }

    public static long rejectedCount() {
        return REJECTED.get();
    }

    private static void reject(String reason) {
        long count = REJECTED.incrementAndGet();
        if (count <= 3L || count % 500L == 0L) {
            LOGGER.info("Branched rejected a tree: {}", reason);
        }
    }
}
