package bots;

import java.awt.Graphics;
import java.awt.Image;
import java.awt.Color;

import arena.BattleBotArena;
import arena.BotInfo;
import arena.Bullet;

public class RyanBot extends Bot {
    private int ammo = 30;
    Image trollface;

    @Override
    public void newRound() {
        ammo = 30; // Reset ammo count at the start of a new round
    }

    @Override
    public int getMove(BotInfo me, boolean shotOK, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets) {
        // Head to the nearest gravestone if ammo is low
        if (ammo <= 10 && deadBots != null && deadBots.length > 0) {
            BotInfo nearestGravestone = findNearestGravestone(me, deadBots);
            if (nearestGravestone != null) {
                if (me.getX() < nearestGravestone.getX()) {
                    return BattleBotArena.RIGHT;
                } else if (me.getX() > nearestGravestone.getX()) {
                    return BattleBotArena.LEFT;
                } else if (me.getY() < nearestGravestone.getY()) {
                    return BattleBotArena.DOWN;
                } else if (me.getY() > nearestGravestone.getY()) {
                    return BattleBotArena.UP;
                }
            }
        }

        // Check for nearby bullets and avoid them
        for (Bullet bullet : bullets) {
            double distance = Math.sqrt(Math.pow(bullet.getX() - me.getX(), 2) + Math.pow(bullet.getY() - me.getY(), 2));
            if (distance < Bot.RADIUS * 2) {
                if (bullet.getY() < me.getY()) return BattleBotArena.DOWN;
                else if (bullet.getY() > me.getY()) return BattleBotArena.UP;
                else if (bullet.getX() < me.getX()) return BattleBotArena.RIGHT;
                else if (bullet.getX() > me.getX()) return BattleBotArena.LEFT;
            }
        }

        // Attempt to stay at least 100 pixels away from Sentry bots
        for (BotInfo bot : liveBots) {
            if (bot.getTeamName().equals("Sentry")) {
                double distance = Math.sqrt(Math.pow(bot.getX() - me.getX(), 2) + Math.pow(bot.getY() - me.getY(), 2));
                if (distance < 100) {
                    if (bot.getX() < me.getX()) return BattleBotArena.RIGHT;
                    else if (bot.getX() > me.getX()) return BattleBotArena.LEFT;
                    else if (bot.getY() < me.getY()) return BattleBotArena.DOWN;
                    else if (bot.getY() > me.getY()) return BattleBotArena.UP;
                }
            }
        }

        // Fire at a nearby robot or drone in line of sight
        if (shotOK && ammo > 0) {
            for (BotInfo bot : liveBots) {
                if (bot != me && !bot.getTeamName().equals("Sentry")) {
                    if (bot.getX() == me.getX() && bot.getY() < me.getY()) {
                        ammo--;
                        return BattleBotArena.FIREUP;
                    } else if (bot.getX() == me.getX() && bot.getY() > me.getY()) {
                        ammo--;
                        return BattleBotArena.FIREDOWN;
                    } else if (bot.getY() == me.getY() && bot.getX() < me.getX()) {
                        ammo--;
                        return BattleBotArena.FIRELEFT;
                    } else if (bot.getY() == me.getY() && bot.getX() > me.getX()) {
                        ammo--;
                        return BattleBotArena.FIRERIGHT;
                    }
                }
            }
        }

        // Random movement if no specific action is required
        int choice = (int) (Math.random() * 5);
        switch (choice) {
            case 0: return BattleBotArena.UP;
            case 1: return BattleBotArena.DOWN;
            case 2: return BattleBotArena.LEFT;
            case 3: return BattleBotArena.RIGHT;
            default: return BattleBotArena.STAY;
        }
    }

    private BotInfo findNearestGravestone(BotInfo me, BotInfo[] deadBots) {
        BotInfo nearest = null;
        double minDistance = Double.MAX_VALUE;
        for (BotInfo bot : deadBots) {
            double distance = Math.sqrt(Math.pow(bot.getX() - me.getX(), 2) + Math.pow(bot.getY() - me.getY(), 2));
            if (distance < minDistance) {
                minDistance = distance;
                nearest = bot;
            }
        }
        return nearest;
    }

    @Override
    public void draw(Graphics g, int x, int y) {
        g.drawImage(trollface, x, y, Bot.RADIUS * 2, Bot.RADIUS * 2, null);
    }

    @Override
    public String getName() {
        return "Phoenix";
    }

    @Override
    public String getTeamName() {
        return "The Local Idiots";
    }

    @Override
    public String outgoingMessage() {
        return "Sponsored by Raid: Shadow Legends";
    }

    @Override
    public void incomingMessage(int botNum, String msg) {
        // TODO Auto-generated method stub
        // throw new UnsupportedOperationException("Unimplemented method 'incomingMessage'");
    }

    @Override
    public String[] imageNames() {
        String[] images = { "Trollface.png" };
        return images;
    }

    @Override
    public void loadedImages(Image[] images) {
        trollface = images[0];
        // TODO Auto-generated method stub
        // throw new UnsupportedOperationException("Unimplemented method 'loadedImages'");
    }
}