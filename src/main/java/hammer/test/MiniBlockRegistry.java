package hammer.test;

import net.minecraft.core.BlockPos;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class MiniBlockRegistry {

    private MiniBlockRegistry() {}

    public static final class MiniBlock {
        public final int x;
        public final int y;
        public final int z;
        public final int pixels;

        public MiniBlock(int x, int y, int z, int pixels) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.pixels = pixels;
        }

        // Treat (x,y,z) as the identity — pixels is just "size"
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MiniBlock other)) return false;
            return x == other.x && y == other.y && z == other.z;
        }

        @Override
        public int hashCode() {
            int result = x;
            result = 31 * result + y;
            result = 31 * result + z;
            return result;
        }
    }

    // Green “placed” minis
    private static final Map<BlockPos, Set<MiniBlock>> PLACED = new HashMap<>();
    // Red “carved out” minis (broken pixels)
    private static final Map<BlockPos, Set<MiniBlock>> HOLES  = new HashMap<>();

    private static Set<MiniBlock> getSet(Map<BlockPos, Set<MiniBlock>> map, BlockPos pos, boolean create) {
        Set<MiniBlock> set = map.get(pos);
        if (set == null && create) {
            set = new HashSet<>();
            // use immutable key so map isn’t affected by mutable BlockPos
            map.put(pos.immutable(), set);
        }
        return set;
    }

    // Old name kept for compatibility (used by older code)
    public static synchronized boolean toggle(BlockPos pos, int x, int y, int z, int pixels) {
        return togglePlaced(pos, x, y, z, pixels);
    }

    // Right-click: place/remove mini block
    public static synchronized boolean togglePlaced(BlockPos pos, int x, int y, int z, int pixels) {
        return toggleInternal(PLACED, pos, x, y, z, pixels);
    }

    // Left-click when small: carve/restore mini “hole”
    public static synchronized boolean toggleHole(BlockPos pos, int x, int y, int z, int pixels) {
        return toggleInternal(HOLES, pos, x, y, z, pixels);
    }

    private static boolean toggleInternal(Map<BlockPos, Set<MiniBlock>> map,
                                          BlockPos pos,
                                          int x, int y, int z,
                                          int pixels) {
        if (pixels < 1) {
            pixels = 1;
        } else if (pixels > 16) {
            pixels = 16;
        }

        Set<MiniBlock> set = getSet(map, pos, true);
        MiniBlock candidate = new MiniBlock(x, y, z, pixels);

        // Toggle: if it was there, remove; if it wasn’t, add.
        if (!set.add(candidate)) {
            set.remove(candidate);
            if (set.isEmpty()) {
                map.remove(pos);
            }
            return false; // now absent
        }

        return true; // now present
    }

    // Old name kept for compatibility
    public static synchronized java.util.Collection<MiniBlock> get(BlockPos pos) {
        return getPlaced(pos);
    }

    public static synchronized java.util.Collection<MiniBlock> getPlaced(BlockPos pos) {
        Set<MiniBlock> set = PLACED.get(pos);
        if (set == null || set.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return java.util.List.copyOf(set);
    }

    public static synchronized java.util.Collection<MiniBlock> getHoles(BlockPos pos) {
        Set<MiniBlock> set = HOLES.get(pos);
        if (set == null || set.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return java.util.List.copyOf(set);
    }
}
