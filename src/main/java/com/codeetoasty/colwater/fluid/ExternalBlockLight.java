package com.codeetoasty.colwater.fluid;

import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LightEngine;

/** Finds block light at a position without counting the light emitted there. */
final class ExternalBlockLight {
    private record Step(BlockPos pos, int loss) implements Comparable<Step> {
        @Override public int compareTo(Step other) { return Integer.compare(loss, other.loss); }
    }

    static boolean exceeds(LevelReader level, BlockPos target, int threshold) {
        int maxLoss = 14 - threshold;
        if (maxLoss < 1) return false;
        var pending = new PriorityQueue<Step>();
        Map<BlockPos, Integer> best = new HashMap<>();
        pending.add(new Step(target, 0));
        best.put(target, 0);
        while (!pending.isEmpty()) {
            Step step = pending.remove();
            if (step.loss() != best.get(step.pos())) continue;
            BlockState current = level.getBlockState(step.pos());
            if (!step.pos().equals(target) && current.getLightEmission() - step.loss() > threshold) return true;
            if (step.loss() >= maxLoss) continue;
            for (Direction direction : Direction.values()) {
                BlockPos neighbor = step.pos().relative(direction);
                if (!level.hasChunkAt(neighbor)) continue;
                BlockState from = level.getBlockState(neighbor);
                int attenuation = LightEngine.getLightDampeningInto(from, current, direction.getOpposite(),
                        Math.max(1, current.getLightDampening()));
                int loss = step.loss() + attenuation;
                if (loss <= maxLoss && loss < best.getOrDefault(neighbor, Integer.MAX_VALUE)) {
                    best.put(neighbor, loss);
                    pending.add(new Step(neighbor, loss));
                }
            }
        }
        return false;
    }
    private ExternalBlockLight() {}
}
