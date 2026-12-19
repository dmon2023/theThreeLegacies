package de.dmonski.best_mod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import static net.minecraft.world.level.block.Blocks.*;

final class Sanctuary {
    static boolean dryVolcanoSite(ServerLevel level, BlockPos site) {
        for (int x=-7; x<=7; x++) for (int z=-7; z<=7; z++) {
            int bx=site.getX()+x, bz=site.getZ()+z;
            int floor=level.getHeight(Heightmap.Types.OCEAN_FLOOR,bx,bz);
            int top=level.getHeight(Heightmap.Types.WORLD_SURFACE,bx,bz);
            if (floor<=level.getMinY() || floor>level.getMaxY()-14) return false;
            for (int y=floor-1; y<top; y++) {
                if (!level.getFluidState(new BlockPos(bx,y,bz)).isEmpty()) return false;
            }
        }
        return true;
    }

    // All coordinates stay inside the newly generated chunk.
    static BlockPos build(ServerLevel level, Element e, BlockPos site) {
        int surface = level.getHeight(Heightmap.Types.OCEAN_FLOOR, site.getX(), site.getZ());
        int y = switch (e) {
            case FIRE -> Math.min(level.getMaxY()-14, surface+5);
            case WATER -> Math.max(level.getMinY()+4, Math.min(level.getSeaLevel()-12, surface));
            default -> site.getY();
        };
        var floor = new BlockPos(site.getX(), y, site.getZ());
        for (int x=-7; x<=7; x++) for (int z=-7; z<=7; z++) {
            double radius = Math.hypot(x,z);
            var p = floor.offset(x,0,z);
            boolean pillar = Math.abs(x)==5 && Math.abs(z)==5;
            boolean ring = radius >= 4 && radius < 5;
            boolean axis = x==0 || z==0;
            switch (e) {
                case FIRE -> {
                    if (radius > 7.7) continue;
                    int rim = (int)(Math.max(0, radius-4)*1.6) + Math.floorMod(x*z,3);
                    for (int h=-9; h<=8; h++) {
                        Block b = h<0 ? BASALT : AIR;
                        if (h==0) b = ring && !axis ? LAVA : radius < 2 ? CHISELED_POLISHED_BLACKSTONE : POLISHED_BLACKSTONE;
                        if (radius>=5 && h<=rim && !axis) b = (x+z)%4==0 ? MAGMA_BLOCK : BLACKSTONE;
                        if (pillar && h>=0 && h<8) b = h==7 ? LAVA : BASALT;
                        put(level,p.above(h),b);
                    }
                }
                case WATER -> {
                    for (int h=-2; h<=9; h++) {
                        Block b = h<0 ? DARK_PRISMARINE : WATER;
                        if (h==0) b = ring || axis ? SEA_LANTERN : PRISMARINE_BRICKS;
                        if (pillar && h<=7) b = h%3==0 ? SEA_LANTERN : DARK_PRISMARINE;
                        if (h>=7 && radius<=10-h+4) b = axis ? SEA_LANTERN : PRISMARINE_BRICKS;
                        if (h==9 && radius<3) b = WATER;
                        put(level,p.above(h),b);
                    }
                }
                case WIND -> {
                    if (radius>8.6) continue;
                    for (int h=(int)radius-9; h<=0; h++)
                        put(level,p.above(h),h==0 ? (ring || radius<1 ? GOLD_BLOCK : QUARTZ_BRICKS) : CALCITE);
                    if (pillar) for (int h=1; h<=10; h++)
                        put(level,p.above(h),h==10 ? SEA_LANTERN : h%4==0 ? GOLD_BLOCK : QUARTZ_PILLAR);
                    if (Math.max(Math.abs(x),Math.abs(z))==5) {
                        put(level,p.above(8),CHISELED_QUARTZ_BLOCK);
                        if (!axis && (x+z)%2==0) put(level,p.above(9),QUARTZ_BRICKS);
                    }
                    if (radius>7 && !axis) put(level,p.above(),QUARTZ_BRICKS);
                }
                case EARTH -> {
                    for (int h=0; h<=10; h++) {
                        Block b = AIR;
                        if (h==0) b = ring ? AMETHYST_BLOCK : POLISHED_DEEPSLATE;
                        if (radius>=7 || h>=10 || h+radius>15) b = (x*z+h)%7==0 ? AMETHYST_BLOCK : DEEPSLATE_BRICKS;
                        if (pillar) b = h%4==0 ? OCHRE_FROGLIGHT : AMETHYST_BLOCK;
                        if (h==0 && radius<1) b = OCHRE_FROGLIGHT;
                        put(level,p.above(h),b);
                    }
                }
            }
        }
        return floor.above();
    }

    private static void put(ServerLevel level, BlockPos pos, Block block) {
        level.setBlock(pos,block.defaultBlockState(),Block.UPDATE_CLIENTS);
    }
}
