package bots;

import java.awt.Graphics;
import java.awt.Image;
import java.util.Random;

import arena.BattleBotArena;
import arena.BotInfo;
import arena.Bullet;

public class SaremBot extends Bot {

    private String botName = "SaremBot";
    private Image botImage;
    private Image droneUp, droneDown, droneLeft, droneRight;
    private int moveDirection = BattleBotArena.UP;
    private boolean[][] grid;
    private BotInfo targetBot;
    private int pathRecalcCooldown = 0;

    private static final int GRID_WIDTH = 100, GRID_HEIGHT = 70;
    private static final int PATH_RECALC_INTERVAL = 10;
    private static final int SHOOT_THRESHOLD = 5;

    private final BotHelper botHelper = new BotHelper();

    // Create a grid to detect obstacles and bullets
    private void initializeGrid(BotInfo me, BotInfo[] liveBots, Bullet[] bullets) {
        grid = new boolean[GRID_WIDTH][GRID_HEIGHT];

        // Mark other bots as obstacles
        for (BotInfo bot : liveBots) {
            markBotPosition(bot);
        }

        // Mark bullet paths as dangerous
        for (Bullet bullet : bullets) {
            predictBulletPaths(bullet);
        }

        // Clear bot's immediate area from being considered an obstacle
        clearBotArea(me);
    }

    private void markBotPosition(BotInfo bot) {
        int bx = (int) bot.getX() / 10;
        int by = (int) bot.getY() / 10;
        grid[bx][by] = true;
    }

    // Predict where bullets will move
    private void predictBulletPaths(Bullet bullet) {
        int bx = (int) bullet.getX() / 10;
        int by = (int) bullet.getY() / 10;

        for (int i = 0; i < SHOOT_THRESHOLD; i++) {
            if (bullet.getXSpeed() != 0) {
                bx += bullet.getXSpeed() > 0 ? 1 : -1;
            } else {
                by += bullet.getYSpeed() > 0 ? 1 : -1;
            }

            if (isValidGridPosition(bx, by)) {
                grid[bx][by] = true;
            }
        }
    }

    private boolean isValidGridPosition(int x, int y) {
        return x >= 0 && x < GRID_WIDTH && y >= 0 && y < GRID_HEIGHT;
    }

    // Clear the bot's immediate area
    private void clearBotArea(BotInfo me) {
        int mx = (int) me.getX() / 10;
        int my = (int) me.getY() / 10;
        grid[mx][my] = false;
    }

    // A* Pathfinding algorithm to find the nearest bot
    private BotInfo findTarget(BotInfo me, BotInfo[] liveBots) {
        return botHelper.findClosest(me, liveBots);
    }

    // Shooting logic, firing in the general direction of the target
    private int fireAtTarget(BotInfo me, BotInfo target) {
        double xDiff = target.getX() - me.getX();
        double yDiff = target.getY() - me.getY();

        if (Math.abs(xDiff) > Math.abs(yDiff)) {
            return xDiff > 0 ? BattleBotArena.FIRERIGHT : BattleBotArena.FIRELEFT;
        } else {
            return yDiff > 0 ? BattleBotArena.FIREDOWN : BattleBotArena.FIREUP;
        }
    }

    @Override
    public int getMove(BotInfo me, boolean canShoot, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets) {
        if (pathRecalcCooldown > 0) pathRecalcCooldown--;

        initializeGrid(me, liveBots, bullets);

        // Targeting the nearest bot
        if (targetBot == null || pathRecalcCooldown == 0) {
            targetBot = findTarget(me, liveBots);
            pathRecalcCooldown = PATH_RECALC_INTERVAL;
        }

        // Shoot if possible
        if (canShoot && targetBot != null) {
            return fireAtTarget(me, targetBot);
        }

        // Avoid bullets and other bots based on grid
        return avoidObstacles(me);
    }

    // Moving based on grid-based avoidance
    private int avoidObstacles(BotInfo me) {
        int mx = (int) me.getX() / 10;
        int my = (int) me.getY() / 10;

        if (!grid[mx][my - 1]) {
            moveDirection = BattleBotArena.UP;
            return BattleBotArena.UP;
        } else if (!grid[mx][my + 1]) {
            moveDirection = BattleBotArena.DOWN;
            return BattleBotArena.DOWN;
        } else if (!grid[mx - 1][my]) {
            moveDirection = BattleBotArena.LEFT;
            return BattleBotArena.LEFT;
        } else if (!grid[mx + 1][my]) {
            moveDirection = BattleBotArena.RIGHT;
            return BattleBotArena.RIGHT;
        }

        // Default to random movement if stuck
        return fallbackMovement();
    }

    // Fallback random movement if stuck
    private int fallbackMovement() {
        Random rand = new Random();
        moveDirection = rand.nextInt(4) + 1; // Randomly pick a direction
        return moveDirection;
    }

    @Override
    public void draw(Graphics g, int x, int y) {
        // Select the image based on movement direction
        switch (moveDirection) {
            case BattleBotArena.UP:
                botImage = droneUp;
                break;
            case BattleBotArena.DOWN:
                botImage = droneDown;
                break;
            case BattleBotArena.LEFT:
                botImage = droneLeft;
                break;
            case BattleBotArena.RIGHT:
                botImage = droneRight;
                break;
        }
        g.drawImage(botImage, x, y, Bot.RADIUS * 2, Bot.RADIUS * 2, null);
    }

    @Override
    public String getName() {
        return botName;
    }

    @Override
    public void newRound() {
        targetBot = null;
        pathRecalcCooldown = 0;
    }

    @Override
    public String getTeamName() {
        return "Nah Id run";
    }

    @Override
    public String outgoingMessage() {
        return "";
    }

    @Override
    public void incomingMessage(int botNum, String msg) {
        // No messaging implemented
    }

    @Override
    public String[] imageNames() {
        return new String[] {
            "drone_up.png", "drone_down.png", "drone_left.png", "drone_right.png"
        };
    }

    @Override
    public void loadedImages(Image[] images) {
        // Load the images for different directions
        if (images != null && images.length == 4) {
            droneUp = images[0];
            droneDown = images[1];
            droneLeft = images[2];
            droneRight = images[3];
        }
    }
}
