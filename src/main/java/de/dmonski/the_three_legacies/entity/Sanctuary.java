package de.dmonski.the_three_legacies.entity;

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
        if (e.path()!=Legacy.SOUL || !e.guardian()) return monument(level,e,site,surface);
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

    private record Palette(Block stone, Block inlay, Block glow) {}

    private static BlockPos monument(ServerLevel level, Element e, BlockPos site, int surface) {
        Palette style=switch(e) {
            case AURELIUS -> new Palette(QUARTZ_BRICKS,GOLD_BLOCK,GLOWSTONE);
            case LUMINA -> new Palette(SMOOTH_QUARTZ,AMETHYST_BLOCK,SEA_LANTERN);
            case CASSIAN -> new Palette(STONE_BRICKS,DARK_OAK_LOG,SHROOMLIGHT);
            case SERAPHIEL -> new Palette(CALCITE,CHISELED_QUARTZ_BLOCK,PEARLESCENT_FROGLIGHT);
            case THORGRIM -> new Palette(DEEPSLATE_TILES,CHISELED_DEEPSLATE,OCHRE_FROGLIGHT);
            case ASTRALIS -> new Palette(BASALT,CRYING_OBSIDIAN,SEA_LANTERN);
            case CHRONOS -> new Palette(CUT_SANDSTONE,CHISELED_SANDSTONE,GLOWSTONE);
            case YMIRION -> new Palette(PACKED_ICE,BLUE_ICE,SEA_LANTERN);
            case MORDAIN -> new Palette(DEEPSLATE_BRICKS,CHISELED_POLISHED_BLACKSTONE,VERDANT_FROGLIGHT);
            case SERAPHINA -> new Palette(RED_NETHER_BRICKS,POLISHED_BLACKSTONE,SHROOMLIGHT);
            case KHARUM -> new Palette(TUFF_BRICKS,CHISELED_TUFF,OCHRE_FROGLIGHT);
            case MALAKAR -> new Palette(OBSIDIAN,CRYING_OBSIDIAN,SEA_LANTERN);
            default -> throw new IllegalArgumentException(e.id);
        };
        boolean underground=site.getY()==16;
        boolean sky=site.getY()==210;
        boolean chapel=e==Element.AURELIUS || e==Element.SERAPHINA;
        int y=sky || underground ? site.getY() : Math.max(surface,level.getSeaLevel())+1;
        var origin=new BlockPos(site.getX(),Math.clamp(y,level.getMinY()+4,level.getMaxY()-15),site.getZ());
        for (int x=-7;x<=7;x++) for (int z=-7;z<=7;z++) {
            var base=origin.offset(x,0,z);
            int edge=Math.max(Math.abs(x),Math.abs(z));
            double r=Math.hypot(x,z);
            boolean axis=x==0 || z==0;
            boolean post=Math.abs(x)==5 && (Math.abs(z)==5 || chapel && z==0);
            boolean wall=edge==7 && Math.min(Math.abs(x),Math.abs(z))>1;
            if (sky && r>8.5) continue;
            for (int h=-2;h<=12;h++) {
                Block b=h<0 ? style.stone : AIR;
                if (h==0) b=axis || Math.abs(r-5)<.5 ? style.inlay : style.stone;
                if (h==0 && (r<1 || post)) b=style.glow;
                if (h>0) {
                    if (wall && h<=(sky ? 1 : 3)) b=style.stone;
                    if (post && h<=9) b=h%4==1 ? style.glow : style.inlay;
                    if (underground && (edge==7 || h>=10 || r+h>15)) b=(x+z+h)%8==0 ? style.glow : style.stone;
                    if (chapel && Math.abs(x)==6 && h<7) b=h>2 && z%3==0 ? TINTED_GLASS : style.stone;
                    if (chapel && h==12-Math.abs(x)) b=style.inlay;
                    if (e==Element.ASTRALIS && r>=5 && h<r-3) b=(x+z)%3==0 ? MAGMA_BLOCK : style.stone;
                    if (e==Element.YMIRION && edge>=6 && !axis && h<=Math.floorMod(x*z,8)) b=BLUE_ICE;
                    if (e==Element.CHRONOS && r>5 && r<6 && h<=6 && (axis || Math.abs(x)==Math.abs(z))) b=style.inlay;
                    if (e==Element.CASSIAN && wall && h==4 && (x+z)%2==0) b=STONE_BRICKS;
                    if (sky && edge==5 && h==8) b=axis ? style.glow : style.inlay;
                    if (e==Element.MALAKAR && z==-4 && Math.abs(x)<=1 && h<=5-Math.abs(x)) b=GOLD_BLOCK;
                }
                put(level,base.above(h),b);
            }
        }
        var center=origin.above();
        if (e.trial()) {
            put(level,center,e==Element.MORDAIN ? CHISELED_DEEPSLATE : e==Element.SERAPHINA ? CAULDRON : ANVIL);
            if (e!=Element.SERAPHINA) for (var offset:Trials.RUNES)
                put(level,center.offset(offset[0],0,offset[1]),e==Element.MORDAIN ? SOUL_SOIL : CHISELED_TUFF);
        }
        return center;
    }

    private static void put(ServerLevel level, BlockPos pos, Block block) {
        level.setBlock(pos,block.defaultBlockState(),Block.UPDATE_CLIENTS);
    }
}
