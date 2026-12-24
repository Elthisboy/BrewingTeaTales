package com.elthisboy.brewingteatales.test;

import com.elthisboy.brewingteatales.blocks.TeacupBlock;
import com.elthisboy.brewingteatales.content.Brewing;
import com.elthisboy.brewingteatales.content.Cup;
import com.elthisboy.brewingteatales.content.DrinkDef;
import com.elthisboy.brewingteatales.content.TeaCatalog;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.server.MinecraftServer;

import java.util.List;

/**
 * Las capturas de la pagina del mod (solo desarrollo): arma un decorado por
 * captura y las saca sin interfaz. Se corre con {@code -Pgallery}.
 */
final class GalleryScript {

    /** Altura del piso: el mundo plano tiene el pasto ahi. */
    private static final int F = -61;
    private static final int T = F + 1;
    private static final int WAIT = 60;

    /** Camara de cada captura: x y z yaw pitch hora. */
    private record Shot(String name, double x, double y, double z, float yaw, float pitch, int time) {
    }

    private static final List<Shot> SHOTS = List.of(
            new Shot("01-tea_corner", 207.5, T + 1.1, 200.7, 0F, 15F, 6000),
            new Shot("02-kettle_hearth", 244.1, T + 0.6, 202.2, -14F, 16F, 6000),
            new Shot("03-infusion_table", 284.5, T + 1.0, 202.0, 0F, 35F, 6000),
            new Shot("04-drinks", 325.0, T + 4.2, 200.3, 0F, 39F, 6000),
            new Shot("05-plantation", 366.5, T + 2.2, 197.5, 8F, 22F, 1800),
            new Shot("06-teacups", 405.0, T + 3.2, 200.6, 0F, 35F, 6000),
            new Shot("07-tea_tray", 444.5, T + 1.4, 202.2, 0F, 41F, 6000),
            new Shot("08-tea_master", 484.9, T + 0.5, 200.2, 0F, 12F, 6000));

    private final MinecraftServer server;
    private int ticks;

    GalleryScript(MinecraftServer server) {
        this.server = server;
    }

    /** Devuelve true cuando ya salieron todas. */
    boolean tick(Minecraft mc) {
        ticks++;
        mc.options.hideGui = true;
        mc.options.fov().set(50);
        mc.options.gamma().set(1.0);
        mc.options.pauseOnLostFocus = false;
        if (ticks == 1) {
            server.execute(() -> {
                run("tp @p 340 -50 200");
                run("forceload add 190 190 500 230");
            });
        }
        if (ticks == 80) {
            server.execute(this::build);
        }
        int at = ticks - 140;
        if (at < 0) {
            return false;
        }
        int index = at / WAIT;
        if (index >= SHOTS.size()) {
            return at % WAIT > 20;
        }
        Shot shot = SHOTS.get(index);
        if (at % WAIT == 0) {
            server.execute(() -> {
                run("time set " + shot.time);
                run("tp @p " + shot.x + " " + shot.y + " " + shot.z + " " + shot.yaw + " " + shot.pitch);
            });
        }
        if (at % WAIT == WAIT - 5) {
            Screenshot.grab(mc.gameDirectory, "gallery_" + shot.name + ".png", mc.getMainRenderTarget(), msg -> { });
        }
        return false;
    }

    private void run(String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
    }

    private void set(int x, int y, int z, String block) {
        run("setblock " + x + " " + y + " " + z + " " + block);
    }

    private void fill(int x1, int y1, int z1, int x2, int y2, int z2, String block) {
        run("fill " + x1 + " " + y1 + " " + z1 + " " + x2 + " " + y2 + " " + z2 + " " + block);
    }

    private static String mod(String block) {
        return "brewingteatales:" + block;
    }

    private static String drink(DrinkDef drink, String facing) {
        return mod(drink.blockId()) + "[facing=" + facing + ",filled=true,cup=" + drink.cup().getSerializedName()
                + ",milk=" + (Brewing.needsMilk(drink) || drink.cup() == Cup.TALL_GLASS)
                + ",ice=" + (drink.cup() == Cup.TALL_GLASS) + "]";
    }

    private static String drink(String id, String facing) {
        return drink(TeaCatalog.DRINKS.stream().filter(d -> d.id().equals(id)).findFirst().orElseThrow(), facing);
    }

    private static String tray(String facing, String... items) {
        StringBuilder out = new StringBuilder(mod("tea_tray") + "[facing=" + facing + "]{Items:[");
        for (int i = 0; i < items.length; i++) {
            out.append(i == 0 ? "" : ",").append("{Slot:").append(i).append("b,count:1,id:\"")
                    .append(items[i].contains(":") ? items[i] : mod(items[i])).append("\"}");
        }
        return out + "]}";
    }

    /** Fondo de una captura: piso, pared del fondo y dos costados. */
    private void room(int x, int width, int depth, String floor, String wall, String trim) {
        int z = 200;
        fill(x, F, z - 4, x + width, F, z + depth, floor);
        fill(x, T, z - 4, x + width, T + 5, z + depth, "air");
        fill(x, T, z + depth, x + width, T + 4, z + depth, wall);
        fill(x, T, z, x, T + 4, z + depth, wall);
        fill(x + width, T, z, x + width, T + 4, z + depth, wall);
        fill(x, T, z + depth, x + width, T, z + depth, trim);
        for (int post : new int[]{x, x + width}) {
            fill(post, T, z + depth, post, T + 4, z + depth, "stripped_spruce_log");
        }
    }

    private void build() {
        for (String command : List.of("weather clear", "gamerule doDaylightCycle false", "gamerule doMobSpawning false",
                "gamerule randomTickSpeed 0", "gamemode spectator @a", "tp @p 340 -50 200", "kill @e[type=!player]")) {
            run(command);
        }
        teaRoom();
        kettle();
        infusion();
        drinks();
        plantation();
        teacups();
        trays();
        shop();
    }

    private void teaRoom() {
        int x = 200;
        room(x, 14, 8, "spruce_planks", "white_terracotta", "stripped_spruce_log[axis=x]");
        fill(x, T + 5, 200, x + 14, T + 5, 208, "dark_oak_planks");
        fill(x + 2, T + 4, 201, x + 12, T + 4, 201, "air");
        fill(x + 2, T + 4, 203, x + 12, T + 4, 203, "light[level=15]");
        // Ventanas
        for (int w : new int[]{x + 2, x + 10}) {
            fill(w, T + 2, 208, w + 2, T + 3, 208, "glass_pane[east=true,west=true]");
        }
        fill(x + 5, T + 2, 208, x + 9, T + 3, 208, "bookshelf");
        fill(x + 7, T + 2, 208, x + 7, T + 3, 208, "stripped_spruce_log");
        // Mostrador del fondo
        for (int i = 1; i <= 13; i++) {
            set(x + i, T, 207, i % 3 == 0 ? "barrel[facing=north]" : "spruce_planks");
        }
        set(x + 6, T, 207, mod("tea_hearth") + "[facing=north,lit=true]");
        set(x + 6, T + 1, 207, mod("kettle") + "[contents=" + "hot" + "]");
        set(x + 8, T, 207, mod("infusion_table") + "[facing=north,cups=3,tea=3,steep=perfect]");
        set(x + 10, T, 207, mod("tea_stand") + "[facing=north]");
        set(x + 1, T + 1, 207, "potted_fern");
        set(x + 2, T + 1, 207, mod("red_teacup") + "[cups=3,facing=north]");
        set(x + 3, T + 1, 207, drink("earl_grey_tea", "north"));
        set(x + 4, T + 1, 207, mod("mug_block") + "[facing=north]");
        set(x + 5, T + 1, 207, mod("mug_block") + "[facing=east]");
        set(x + 11, T + 1, 207, mod("light_blue_teacup") + "[cups=4,facing=north]");
        set(x + 12, T + 1, 207, drink("coffee", "north"));
        set(x + 13, T + 1, 207, "potted_azure_bluet");
        // La mesa servida
        fill(x + 4, T, 203, x + 10, T, 206, "green_carpet");
        fill(x + 6, T, 204, x + 8, T, 204, "spruce_slab[type=top]");
        set(x + 6, T + 1, 204, tray("north", "scone", "croissant", "macaron", "donut"));
        set(x + 7, T + 1, 204, drink("chai_latte", "north"));
        set(x + 8, T + 1, 204, tray("north", "green_tea", "white_teacup", "biscotti", "hibiscus_flower_tea"));
        set(x + 5, T, 204, "spruce_stairs[facing=west]");
        set(x + 9, T, 204, "spruce_stairs[facing=east]");
        for (int l : new int[]{x + 4, x + 10}) {
            set(l, T + 4, 204, "lantern[hanging=true]");
        }
        set(x + 1, T, 204, "potted_flowering_azalea_bush");
        set(x + 13, T, 204, "potted_bamboo");
    }

    private void kettle() {
        int x = 240;
        room(x, 10, 5, "spruce_planks", "bricks", "bricks");
        for (int i = 1; i <= 9; i++) {
            set(x + i, T, 204, i % 2 == 0 ? "barrel[facing=north]" : "spruce_planks");
        }
        set(x + 5, T, 204, mod("tea_hearth") + "[facing=north,lit=true]");
        set(x + 5, T + 1, 204, mod("kettle") + "[contents=hot]");
        set(x + 4, T + 1, 204, mod("mug_block") + "[facing=north]");
        set(x + 6, T + 1, 204, mod(TeaCatalog.GREEN_TEA.blockId()) + "[facing=north,filled=false,cup=glass]");
        set(x + 7, T + 1, 204, mod("orange_teacup") + "[cups=2,facing=north]");
        set(x + 3, T + 1, 204, "potted_oak_sapling");
        set(x + 2, T + 3, 204, "lantern[hanging=true]");
        set(x + 2, T + 4, 204, "spruce_planks");
    }

    private void infusion() {
        int x = 280;
        room(x, 9, 5, "spruce_planks", "white_terracotta", "stripped_spruce_log[axis=x]");
        String[] steep = {"weak", "perfect", "strong"};
        for (int i = 0; i < 3; i++) {
            set(x + 3 + i, T, 204, mod("infusion_table") + "[facing=north,cups=3,tea=9,steep=" + steep[i] + "]");
        }
        fill(x + 1, T, 204, x + 2, T, 204, "spruce_planks");
        fill(x + 6, T, 204, x + 8, T, 204, "spruce_planks");
        set(x + 2, T + 1, 204, mod("mug_block") + "[facing=north]");
        set(x + 6, T + 1, 204, drink("hibiscus_flower_tea", "north"));
        set(x + 1, T + 1, 204, "potted_fern");
        set(x + 7, T + 1, 204, "potted_poppy");
    }

    private void drinks() {
        int x = 320;
        room(x, 10, 6, "spruce_planks", "green_terracotta", "stripped_oak_log[axis=x]");
        int n = 0;
        for (int row = 0; row < 3; row++) {
            fill(x + 1, T, 203 + row, x + 9, T + row, 203 + row, "stripped_oak_log[axis=x]");
            for (int i = 0; i < 8 && n < TeaCatalog.DRINKS.size(); i++) {
                set(x + 1 + i, T + 1 + row, 203 + row, drink(TeaCatalog.DRINKS.get(n++), "north"));
            }
        }
        set(x + 8, T + 3, 205, mod("kettle") + "[contents=hot]");
    }

    private void plantation() {
        int x = 360;
        fill(x - 8, F, 196, x + 22, F, 222, "grass_block");
        fill(x - 8, T, 196, x + 22, T + 9, 222, "air");
        for (int row = 0; row < 4; row++) {
            for (int i = 0; i < 13; i++) {
                int z = 201 + row * 2 + (row > 1 ? 1 : 0);
                boolean tea = row % 2 == 0;
                set(x + i, F, z, "farmland[moisture=7]");
                set(x + i, T, z, mod(tea ? "tea_crop" : "coffee_crop") + "[age=" + (row < 2 ? 7 - (i % 5 == 3 ? 2 : 0) : (i * 3) % 8) + "]");
            }
        }
        fill(x, F, 202, x + 12, F, 202, "water");
        fill(x, F, 205, x + 12, F, 205, "water");
        fill(x - 2, T, 199, x - 2, T, 211, "spruce_fence");
        fill(x + 14, T, 199, x + 14, T, 211, "spruce_fence");
        fill(x - 2, T, 211, x + 14, T, 211, "spruce_fence");
        for (int post : new int[]{x - 2, x + 14}) {
            set(post, T + 1, 211, "lantern");
        }
        set(x + 13, T, 200, "composter[level=5]");
        set(x + 13, T, 201, "barrel[facing=up]");
        int[][] trees = {{x - 4, 215}, {x + 2, 218}, {x + 8, 216}, {x + 13, 219}, {x + 18, 215}, {x - 7, 220}};
        for (int[] tree : trees) {
            run("place feature minecraft:oak " + tree[0] + " " + T + " " + tree[1]);
        }
        for (int i = 0; i < 16; i++) {
            set(x - 3 + i, T, 213 + i % 2, i % 3 == 0 ? "oxeye_daisy" : "short_grass");
        }
    }

    private void teacups() {
        int x = 400;
        room(x, 10, 6, "spruce_planks", "white_terracotta", "stripped_spruce_log[axis=x]");
        // Seis, seis y cuatro con una planta a cada lado
        for (int row = 0; row < 3; row++) {
            fill(x + 1, T, 203 + row, x + 9, T + row, 203 + row, "stripped_oak_log[axis=x]");
        }
        for (int i = 0; i < 16; i++) {
            int row = i / 6;
            set(x + 2 + i % 6 + (row == 2 ? 1 : 0), T + 1 + row, 203 + row,
                    mod(TeacupBlock.id(TeacupBlock.COLORS.get(i))) + "[facing=north,cups=" + (4 - i % 4) + "]");
        }
        set(x + 2, T + 3, 205, "potted_fern");
        set(x + 7, T + 3, 205, "potted_azure_bluet");
    }

    private void trays() {
        int x = 440;
        room(x, 9, 6, "spruce_planks", "white_terracotta", "stripped_spruce_log[axis=x]");
        fill(x + 2, T, 204, x + 6, T, 204, "stripped_oak_log[axis=x]");
        fill(x + 2, T, 205, x + 6, T, 205, "stripped_oak_log[axis=x]");
        set(x + 3, T + 1, 204, tray("north", "butterfly_pea_tea", "matcha_tea", "hibiscus_flower_tea", "galaxy_tea"));
        set(x + 4, T + 1, 204, tray("north", "scone", "macaron", "croissant", "donut"));
        set(x + 5, T + 1, 204, tray("north", "pink_teacup", "piece_of_cake", "biscotti", "cyan_teacup"));
        set(x + 2, T + 1, 205, "potted_blue_orchid");
        set(x + 6, T + 1, 205, "potted_fern");
        set(x + 4, T + 1, 205, mod("yellow_teacup") + "[cups=4,facing=north]");
    }

    private void shop() {
        int x = 480;
        room(x, 9, 6, "spruce_planks", "white_terracotta", "stripped_spruce_log[axis=x]");
        fill(x + 1, T + 1, 205, x + 8, T + 1, 205, "spruce_slab[type=bottom]");
        fill(x + 1, T, 205, x + 8, T, 205, "barrel[facing=north]");
        fill(x + 2, T + 2, 206, x + 7, T + 3, 206, "bookshelf");
        set(x + 3, T, 204, mod("tea_stand") + "[facing=north]");
        set(x + 6, T, 203, "spruce_planks");
        set(x + 7, T, 203, "spruce_planks");
        set(x + 6, T + 1, 203, mod("lime_teacup") + "[cups=3,facing=north]");
        set(x + 7, T + 1, 203, drink("yerba_mate_tea", "north"));
        run("summon villager " + (x + 4.9) + " " + T + " 203.4 {NoAI:1b,Silent:1b,Rotation:[165f,5f],"
                + "VillagerData:{profession:\"brewingteatales:tea_master\",level:3,type:\"minecraft:plains\"}}");
    }
}
