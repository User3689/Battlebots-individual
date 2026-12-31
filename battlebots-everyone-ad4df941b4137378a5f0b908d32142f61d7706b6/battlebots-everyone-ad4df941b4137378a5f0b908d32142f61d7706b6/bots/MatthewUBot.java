package bots;

import javax.imageio.ImageIO;
import java.awt.Graphics;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import arena.BattleBotArena;
import arena.BotInfo;
import arena.Bullet;

public class MatthewUBot extends Bot {
    private Image up, down, right, left, current;
    private Random random = new Random();
    private int patrolLimit = 800; 
    private int arenaHeight = 600; 
    private String lastMessage = ""; 
    private int currentMove = BattleBotArena.STAY; 
    private long lastMoveTime = System.currentTimeMillis(); 
    private int movementDuration = 50; 
    private int score = 0; 
    private Set<Integer> killedBots = new HashSet<>(); 

    public MatthewUBot() {
        loadImages(); 
    }

    private void loadImages() {
        try {
            up = ImageIO.read(new File("images/scare-crow_up.png"));
            down = ImageIO.read(new File("images/scare-crow_down.png"));
            right = ImageIO.read(new File("images/scare-crow_right.png"));
            left = ImageIO.read(new File("images/scare-crow_left.png"));

            current = up; 
        } catch (IOException e) {
            e.printStackTrace(); 
        }
    }

    @Override
    public void newRound() {
        score = 0; 
        killedBots.clear(); 
        shout("I'm ready for battle!"); 
    }

    private void shout(String message) {
        lastMessage = message; 

    }

    @Override
    public int getMove(BotInfo me, boolean shotOK, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets) {
        long currentTime = System.currentTimeMillis();

        // Enhanced bullet avoidance with evasion
        for (Bullet bullet : bullets) {
            if (isBulletHeadingTowardsMe(me, bullet)) {
                dodgeBullet(me, bullet);

                return currentMove; // Move to avoid the bullet
            }
        }

        // Check for movement strategy based on time
        if (currentTime - lastMoveTime >= movementDuration) {
            BotInfo nearestBot = findNearestBot(me, liveBots);
            
            if (nearestBot != null) {
                // Move towards the nearest bot
                currentMove = moveTowardsBot(me, nearestBot);
                current = getCurrentImage(currentMove);
            } else {
                currentMove = random.nextInt(5); 
                current = getCurrentImage(currentMove);

            }
            lastMoveTime = currentTime; 
        }


        handleWallCollisions(me);
        updateScore(deadBots);

        // Shooting strategy
        BotInfo targetBot = findNearestBot(me, liveBots);
        if (shotOK && targetBot != null) {
            shout("Bullet!"); // Shout every time a bullet is shot
            return shootAt(targetBot, me); // Pass 'me' as an argument
        }

        return currentMove;
    }

    private void dodgeBullet(BotInfo me, Bullet bullet) {
        double bulletX = bullet.getX();
        double bulletY = bullet.getY();
        double deltaX = bulletX - me.getX();
        double deltaY = bulletY - me.getY();
        double distance = Math.hypot(deltaX, deltaY);

        if (distance < 100) { // Avoidance threshold
            if (Math.abs(deltaX) > Math.abs(deltaY)) {
                // Horizontal dodge
                currentMove = deltaX < 0 ? BattleBotArena.RIGHT : BattleBotArena.LEFT;
            } else {
                // Vertical dodge
                currentMove = deltaY < 0 ? BattleBotArena.DOWN : BattleBotArena.UP;
            }
            // Optionally, add a random offset to make dodging less predictable
            if (random.nextBoolean()) {
                currentMove = random.nextBoolean() ? BattleBotArena.RIGHT : BattleBotArena.LEFT;
            }
        }
    }

    private void handleWallCollisions(BotInfo me) {

        if (me.getX() < 50) {
            currentMove = BattleBotArena.RIGHT; 
        } else if (me.getX() > patrolLimit - 50) {
            currentMove = BattleBotArena.LEFT; 
        }
        if (me.getY() < 50) {
            currentMove = BattleBotArena.DOWN; 
        } else if (me.getY() > arenaHeight - 50) {
            currentMove = BattleBotArena.UP; 
        }

    }

    private void updateScore(BotInfo[] deadBots) {

        for (BotInfo deadBot : deadBots) {
            if (!killedBots.contains(deadBot.getBotNumber())) {
                killedBots.add(deadBot.getBotNumber());
                score++;
                shout("I got one! Score: " + score);
            }
        }
    }

    private int shootAt(BotInfo target, BotInfo me) {
        if (Math.abs(target.getX() - me.getX()) < 10) {
            return target.getY() < me.getY() ? BattleBotArena.FIREUP : BattleBotArena.FIREDOWN;
        } else {
            return target.getX() < me.getX() ? BattleBotArena.FIRELEFT : BattleBotArena.FIRERIGHT;
        }
    }

    private Image getCurrentImage(int moveDirection) {
        switch (moveDirection) {
            case BattleBotArena.UP: return up;
            case BattleBotArena.DOWN: return down;
            case BattleBotArena.LEFT: return left;
            case BattleBotArena.RIGHT: return right;
            default: return current; 
        }
    }

    private int moveTowardsBot(BotInfo me, BotInfo target) {
        double deltaX = target.getX() - me.getX();
        double deltaY = target.getY() - me.getY();
        
        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            return deltaX < 0 ? BattleBotArena.LEFT : BattleBotArena.RIGHT;
        } else {
            return deltaY < 0 ? BattleBotArena.UP : BattleBotArena.DOWN;
        }

    }

    @Override
    public void draw(Graphics g, int x, int y) {
        g.drawImage(current, x, y, null);
    }

    @Override
    public String getName() {
        return "MatUBot"; 

    }

    @Override
    public String getTeamName() {
        return "Team Name"; 
    }

    @Override
    public String outgoingMessage() {
        return lastMessage;
    }

    @Override
    public void incomingMessage(int botNum, String msg) {
        // Handle incoming messages

    }

    @Override
    public String[] imageNames() {
        return new String[]{"scare-crow_up.png", "scare-crow_down.png", "scare-crow_right.png", "scare-crow_left.png"};

    }

    @Override
    public void loadedImages(Image[] images) {
        // Unused
    }

    private boolean isBulletHeadingTowardsMe(BotInfo me, Bullet bullet) {

        return (bullet.getX() > me.getX() - 20 && bullet.getX() < me.getX() + 20) ||
               (bullet.getY() > me.getY() - 20 && bullet.getY() < me.getY() + 20);
    }

    private BotInfo findNearestBot(BotInfo me, BotInfo[] liveBots) {
        BotInfo nearest = null;
        double minDistance = Double.MAX_VALUE;
        for (BotInfo bot : liveBots) {
            double distance = Math.hypot(bot.getX() - me.getX(), bot.getY() - me.getY());
            if (distance < minDistance) {
                minDistance = distance;
                nearest = bot;
            }
        }
        return nearest;
    }

    private boolean nearbyBots(BotInfo me, BotInfo[] liveBots) {
        for (BotInfo bot : liveBots) {
            if (Math.hypot(bot.getX() - me.getX(), bot.getY() - me.getY()) < 100) {
                return true;
            }
        }
        return false;
    }
}
