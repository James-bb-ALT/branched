package dev.branched.worldgen;

import dev.branched.morphology.BlockPlacement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Zero-world-mutation {@link TreeGeometrySink} that captures validated placements (with
 * {@link LeafDistance} filtering applied on commit) for virtual simulation or LOD generation.
 */
public class LodTreeGeometrySink implements TreeGeometrySink {
    private final List<BlockPlacement> staged = new ArrayList<>();
    private final List<BlockPlacement> committed = new ArrayList<>();

    @Override
    public void beginTree() {
        staged.clear();
    }

    @Override
    public boolean write(BlockPlacement placement) {
        staged.add(placement);
        return true;
    }

    @Override
    public void commitTree() {
        Map<Long, Integer> leafDistances = LeafDistance.distances(staged);
        committed.clear();
        for (BlockPlacement placement : staged) {
            if (placement.role().name().equals("LEAVES")) {
                long key = LeafDistance.key(placement.x(), placement.y(), placement.z());
                if (!leafDistances.containsKey(key)) {
                    continue;
                }
            }
            committed.add(placement);
        }
        staged.clear();
    }

    @Override
    public void rollbackTree() {
        staged.clear();
    }

    public List<BlockPlacement> placements() {
        return Collections.unmodifiableList(committed);
    }
}
