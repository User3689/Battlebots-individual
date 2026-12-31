package bots;

import java.util.Random;
import java.awt.Graphics;
import java.awt.Image;

import arena.BattleBotArena;
import arena.BotInfo;
import arena.Bullet;

public class JasonBot extends Bot {

    BotHelper helper = new BotHelper();

    Image creeper;

    private String name = null;

    private String message = null;

    private int[][] grid = new int[10][10];

    private BotInfo[] totalBotInfos;
    private int gridWidth = (BattleBotArena.RIGHT_EDGE - BattleBotArena.LEFT_EDGE) / 10;
    private int gridHeigth = (BattleBotArena.BOTTOM_EDGE - BattleBotArena.TOP_EDGE) / 10;
    private int[] bestPos = { 0, 0 };
    private int[] bestGrid = { 0, 0 };
    private boolean dodging;

    private double safeDistance;

    @Override
    public void newRound() {
        // TODO Auto-generated method stub
        // throw new UnsupportedOperationException("Unimplemented method 'newRound'");
        safeDistance = ((Bot.RADIUS * BattleBotArena.BULLET_SPEED)+20)/ BattleBotArena.BOT_SPEED;
    }

    @Override
    public int getMove(BotInfo me, boolean shotOK, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets) {
        // Try to exxclude bullets that are not shooting towards the bot
        // Currently still detecting bullets that are not shooting towards the bot,
        // which makes the bot moves weirdly
        double botcenterY = me.getY() + Bot.RADIUS;
        double botcenterX = me.getX() + Bot.RADIUS;
        safeDistance = (Bot.RADIUS * BattleBotArena.BULLET_SPEED) / BattleBotArena.BOT_SPEED;
        if (bullets.length > 0) {
            for (int i = 0; i < bullets.length; i++) {
                if (bullets[i].getXSpeed() > 0 && Math.abs(bullets[i].getY() - botcenterY) <= Bot.RADIUS
                        && (botcenterX - bullets[i].getX()) <= safeDistance && botcenterX >= bullets[i].getX()) {
                    dodging = true;
                    return bullets[i].getY() > botcenterY? BattleBotArena.UP : BattleBotArena.DOWN;
                } else if (bullets[i].getXSpeed() < 0 && Math.abs(bullets[i].getY() - botcenterY) <= Bot.RADIUS
                        && (bullets[i].getX() - botcenterX) <= safeDistance && botcenterX <= bullets[i].getX()) {
                    dodging = true;
                    return bullets[i].getY() > botcenterY? BattleBotArena.UP : BattleBotArena.DOWN;
                } else if (bullets[i].getYSpeed() > 0 && Math.abs(bullets[i].getX() - botcenterX) <= Bot.RADIUS
                        && (botcenterY - bullets[i].getY()) <= safeDistance && botcenterY >= bullets[i].getY()) {
                    dodging = true;
                    return bullets[i].getX() > botcenterX? BattleBotArena.LEFT : BattleBotArena.RIGHT;
                } else if (bullets[i].getYSpeed() < 0 && Math.abs(bullets[i].getX() - botcenterX) <= Bot.RADIUS
                        && (bullets[i].getY() - botcenterY) <= safeDistance && botcenterY <= bullets[i].getY()) {
                    dodging = true;
                    return bullets[i].getX() > botcenterX? BattleBotArena.LEFT : BattleBotArena.RIGHT;
                }
            }
        }

        if (shotOK == true) {
            for (int i = 0; i < liveBots.length; i++) {
                if (Math.abs(liveBots[i].getY() + Bot.RADIUS - botcenterY) <= Bot.RADIUS
                        && Math.abs(botcenterX - liveBots[i].getX() + Bot.RADIUS) <= 500) {
                    if (botcenterX <= liveBots[i].getX()) {
                        return BattleBotArena.FIRERIGHT;
                    } else {
                        return BattleBotArena.FIRELEFT;
                    }
                } else if (Math.abs(liveBots[i].getX() + Bot.RADIUS - botcenterX) <= Bot.RADIUS
                        && Math.abs(botcenterY - liveBots[i].getY() + Bot.RADIUS) <= 500) {
                    if (botcenterY <= liveBots[i].getY()) {
                        return BattleBotArena.FIREDOWN;
                    } else {
                        return BattleBotArena.FIREUP;
                    }
                }
            }
        }

        if (liveBots.length > 0 && deadBots.length >= 0 && dodging == false) { // credit: Ricky taught me
            totalBotInfos = new BotInfo[liveBots.length + deadBots.length]; // initialize list that will have both dead
                                                                            // and alive bots info
            for (int i = 0; i < liveBots.length; i++)
                totalBotInfos[i] = liveBots[i]; // Insert alive bots info into the total list
            for (int i = 0; i < deadBots.length; i++)
                totalBotInfos[i + liveBots.length] = deadBots[i]; // insert the dead bots info into the total list
            for (int i = 0; i < 10; i++) {
                for (int j = 0; j < 10; j++) {
                    grid[i][j] = 0; // set every grid to back to zero
                }
            }

            for (int i = 0; i < 10; i++) {
                for (int j = 0; j < 10; j++) {
                    if (i == 0 || j == 0 || i == 9 || j == 9)
                        grid[i][j]++;
                    for (int n = 0; n < totalBotInfos.length; n++) {
                        int botX = (int) (totalBotInfos[n].getX()) + Bot.RADIUS;
                        int botY = (int) (totalBotInfos[n].getY()) + Bot.RADIUS;
                        if (botX - Bot.RADIUS >= i * gridWidth && botX + Bot.RADIUS <= (i + 1) * gridWidth
                                && botY - Bot.RADIUS >= j * gridHeigth && botY + Bot.RADIUS <= (j + 1) * gridHeigth) {
                            grid[i][j]++; // if the bot lies in the grid, increase grid
                        }
                    }
                    for (int n = 0; n < bullets.length; n++) {
                        if (bullets[n].getX() - Bot.RADIUS >= i * gridWidth && bullets[n].getX() + Bot.RADIUS <= (i + 1) * gridWidth
                                && bullets[n].getY() - Bot.RADIUS >= j * gridHeigth && bullets[n].getY() + Bot.RADIUS <= (j + 1) * gridHeigth) {
                            grid[i][j]++; // if the bot lies in the grid, increase grid
                        }
                    }
                }
            }

            int smallestGridVal = grid[0][0];
            for (int i = 0; i < 10; i++) {
                for (int j = 0; j < 10; j++) {
                    if (grid[i][j] < smallestGridVal) { // determine which grid has the smallest value
                        smallestGridVal = grid[i][j];
                        bestGrid[0] = i;
                        bestGrid[1] = j;
                    }
                }
            }
            // determine the best position to move to
            // best position to move to is the center of the grid with smallest grid value
            bestPos[0] = (bestGrid[0] * gridWidth) + (gridWidth / 2);
            bestPos[1] = (bestGrid[1] * gridHeigth) + (gridHeigth / 2);

            int xDiff = bestPos[0] - (int) me.getX();
            int yDiff = bestPos[1] - (int) me.getY();
            if (Math.abs(xDiff) <= Math.abs(yDiff)) {
                if (yDiff > 3) {
                    return BattleBotArena.DOWN;
                } else if (yDiff < 0) {
                    return BattleBotArena.UP;
                }
            } else {
                if (xDiff > 3) {
                    return BattleBotArena.RIGHT;
                } else if (xDiff < 0) {
                    return BattleBotArena.LEFT;
                }
            }
        }

        // System.out.println(grid[0][0]);
        return BattleBotArena.STAY;
    }

    @Override
    public void draw(Graphics g, int x, int y) {
        g.drawImage(creeper, x, y, Bot.RADIUS * 2, Bot.RADIUS * 2, null);
        // throw new UnsupportedOperationException("Unimplemented method 'draw'");
    }

    @Override
    public String getName() {
        name = "Kimik";
        return name;
        // throw new UnsupportedOperationException("Unimplemented method 'getName'");
    }

    @Override
    public String getTeamName() {
        return "Hello?";
        // throw new UnsupportedOperationException("Unimplemented method
        // 'getTeamName'");
    }

    @Override
    public String outgoingMessage() {
        // throw new UnsupportedOperationException("Unimplemented
        // method'outgoingMessage'");
        message = null;
        return message;
    }

    @Override
    public void incomingMessage(int botNum, String msg) {
        // throw new UnsupportedOperationException("Unimplemented
        // method'incomingMessage'");
    }

    @Override
    public String[] imageNames() {
        String[] images = { "creeper.jpg" };
        return images;
        // throw new UnsupportedOperationException("Unimplemented method 'imageNames'");
    }

    @Override
    public void loadedImages(Image[] images) {
        creeper = images[0];
        // throw new UnsupportedOperationException("Unimplemented
        // method'loadedImages'");
    }

}
