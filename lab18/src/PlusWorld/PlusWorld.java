package PlusWorld;
import org.junit.Test;
import static org.junit.Assert.*;

import byowTools.TileEngine.TERenderer;
import byowTools.TileEngine.TETile;
import byowTools.TileEngine.Tileset;

import java.util.Random;

/**
 * Draws a world consisting of plus shaped regions.
 */
public class PlusWorld {
    private static final int WIDTH = 100;
    private static final int HEIGHT = 100;

    public static void addPlus(TETile[][] world, int size, TETile tile) {

        for (int x = WIDTH/2; x < WIDTH/2 + size*3; x++) {
            for (int y = WIDTH/2; y < WIDTH/2 + size; y++) {
                world[x][y] = tile;
            }
        }

        for (int x = WIDTH/2 + size; x < WIDTH/2 + size*2; x++) {
            for (int y = WIDTH/2 - size; y < WIDTH/2 + size*2; y++) {
                world[x][y] = tile;
            }
        }
    }

    public static void initializeWorld(TETile[][] world) {
        for (int x = 0; x < world.length; x++) {
            for (int y = 0; y < world[0].length; y++) {
                world[x][y] = Tileset.NOTHING;
            }
        }
    }

    public static void main(String[] args) {
        int size = 2;

        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);

        TETile[][] world = new TETile[WIDTH][HEIGHT];
        initializeWorld(world);

        addPlus(world, size, Tileset.FLOWER);

        ter.renderFrame(world);
    }
}