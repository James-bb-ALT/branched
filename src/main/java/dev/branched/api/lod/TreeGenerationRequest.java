package dev.branched.api.lod;

import dev.branched.core.ResourceId;
import dev.branched.morphology.PerformancePreset;

/**
 * Request to plan a deterministic Branched tree for LOD generation without requiring DH Turbo at compile time.
 */
public record TreeGenerationRequest(
        ResourceId species,
        int originX,
        int originY,
        int originZ,
        int attempts,
        PerformancePreset preset
) {
}
