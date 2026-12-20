package de.dmonski.the_three_legacies.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import static net.minecraft.world.level.block.Blocks.*;

final class ThroneHall {
    static final ResourceKey<Level> KEY = ResourceKey.create(Registries.DIMENSION,
            Identifier.fromNamespaceAndPath("the_three_legacies","throne"));
    static final int FLOOR = 64, SEAT = FLOOR + 8;
    private final ServerLevel level;

    ThroneHall(ServerLevel level) { this.level = level; }

    private void put(int x,int y,int z,Block block) {
        level.setBlock(new BlockPos(x,FLOOR+y,z),block.defaultBlockState(),2);
    }

    private void column(int x,int z,int low,int high,Block block) {
        for (int y=low;y<=high;y++) put(x,y,z,block);
    }

    static Block stone(Legacy path) {
        return switch(path) {
            case SOUL -> AMETHYST_BLOCK;
            case BLOOD -> RED_NETHER_BRICKS;
            case BONE -> BONE_BLOCK;
            default -> MOSSY_STONE_BRICKS;
        };
    }

    private static Block light(Legacy path) {
        return switch(path) {
            case SOUL -> SOUL_LANTERN;
            case BLOOD -> SHROOMLIGHT;
            case BONE -> OCHRE_FROGLIGHT;
            default -> VERDANT_FROGLIGHT;
        };
    }

    // One strip per tick while the horn countdown runs. No overworld terrain is touched.
    void strip(int x,Legacy path) {
        int a=Math.abs(x);
        for (int z=-75;z<=75;z++) {
            int b=Math.abs(z), r=Math.max(a,b), s=Math.min(a,b);
            Legacy side=a>b ? (x<0 ? Legacy.BLOOD : Legacy.SOUL) : (z<0 ? Legacy.BONE : Legacy.FREE);
            Block trim=stone(side);
            int d=(int)Math.sqrt(a*a+b*b);
            Block tile=(x+z)%2==0 ? DEEPSLATE_TILES : POLISHED_DEEPSLATE;
            if (s==5 || r==69 || d==28 || d==51) tile=trim;
            if (s==0 && r%5==0 || d==28 && s%6==0) tile=SEA_LANTERN;
            put(x,0,z,tile);
            if (r==75) {
                column(x,z,1,10,DEEPSLATE_BRICKS);
                column(x,z,11,s%4<2 ? 13 : 11,trim);
                if (s%12==0) column(x,z,2,9,SEA_LANTERN);
            }
            // Broken arcades, low cover and four tall gateways.
            if (r==71 && s<=10) {
                if (s>=8) column(x,z,1,27,CHISELED_DEEPSLATE);
                column(x,z,26-s/3,28-s/3,trim);
                if (s==0) column(x,z,23,25,SEA_LANTERN);
            }
            for (int ring:RINGS) {
                int offset=ring==66 ? 16 : 12;
                int edge=Math.max(Math.abs(r-ring),Math.abs(s-offset));
                int height=ring==66 ? 44 : ring==43 ? 21 : 12;
                if (edge<=2) {
                    column(x,z,1,2,POLISHED_BLACKSTONE_BRICKS);
                    if (edge<=1) column(x,z,3,height-3,edge==0 ? SEA_LANTERN : trim);
                    column(x,z,height-2,height-1,CHISELED_DEEPSLATE);
                    put(x,height,z,light(side));
                }
            }
            if ((r==34 || r==56) && s>=18 && s<r-6 && s%12<7)
                column(x,z,1,1+s%3,trim);
            if (r<=14) {
                int h=Math.min(7,15-r);
                column(x,z,1,h-1,OBSIDIAN);
                put(x,h,z,r==7 || s==4 ? stone(path) : POLISHED_BLACKSTONE);
            }
        }
    }

    private static final int[] RINGS={21,43,66};

    // Nine-block reliefs on the inner faces of the four gatehouses.
    void gates() {
        crest(0,-1,BONE_BLOCK,"..#####..",".#######.","#########","#..###..#","#..###..#",".###.###.","..#####..","..#.#.#..","..#.#.#..");
        crest(-1,0,REDSTONE_BLOCK,"....#....","...##....","...###...","..#####..",".#######.",".##.####.",".##..###.","..#####..","...###...");
        crest(1,0,AMETHYST_BLOCK,"....#....","...###...","..##.##..",".##...##.","##..#..##",".##...##.","..##.##..","...###...","....#....");
        crest(0,1,MOSS_BLOCK,"....#....","..#.#.#..",".#######.","##.###.##","..#####..","...###...","....#....","...###...","..##.##..");
    }

    private void crest(int dx,int dz,Block material,String... rows) {
        for (int i=0;i<rows.length;i++) for (int j=-4;j<=4;j++) {
            int x=71*dx+j*dz,z=71*dz-j*dx;
            put(x,24-i,z,BLACKSTONE);
            if (rows[i].charAt(j+4)=='#') put(x-dx,24-i,z-dz,material);
        }
        for (int j=-5;j<=5;j++) put(70*dx+j*dz,15,70*dz-j*dx,j%3==0 ? SEA_LANTERN : material);
    }

    void throne(Legacy path) {
        for (int dir:new int[]{-1,1}) {
            for (int dx=5;dx<=7;dx++) for (int dz=-4;dz<=-2;dz++)
                column(dir*dx,dz,8,17,AIR);
            for (int i=0;i<6;i++) {
                int x=dir*(5+i/2);
                put(dir*4,7-i,8+i,stone(path));
                switch(path) {
                    case BONE -> column(x,-4,8+i,9+i,BONE_BLOCK);
                    case BLOOD -> put(dir*4,7-i,8+i,REDSTONE_BLOCK);
                    case SOUL -> put(x,12+i,-4,AMETHYST_BLOCK);
                    default -> {
                        column(dir*5,-4,8,13,DARK_OAK_LOG);
                        put(x,13+i%2,-4+i%3,MOSS_BLOCK);
                    }
                }
            }
        }
        for (int x=-3;x<=3;x++) {
            int top=17-Math.abs(x);
            column(x,-2,8,top,CHISELED_POLISHED_BLACKSTONE);
            column(x,-1,9,top-1,stone(path));
            put(x,top+1,-2,light(path));
            if (Math.abs(x)==3) for (int z=-1;z<=2;z++) {
                column(x,z,8,9,OBSIDIAN);
                put(x,10,z,light(path));
            }
        }
        for (int i:new int[]{-6,6}) for (int j:new int[]{-6,6}) {
            column(i,j,8,10,stone(path));
            put(i,11,j,light(path));
        }
    }
}
