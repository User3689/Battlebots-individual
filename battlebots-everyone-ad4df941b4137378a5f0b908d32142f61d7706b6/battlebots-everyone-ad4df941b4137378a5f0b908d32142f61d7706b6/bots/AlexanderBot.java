package bots;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.util.ArrayList;
import java.util.HashMap;
import arena.BattleBotArena;
import arena.BotInfo;
import arena.Bullet;

public class AlexanderBot extends Bot {

    private static final HashMap<Integer, Boolean> validMoves = new HashMap<>();
    static {
        validMoves.put(BattleBotArena.UP, true);
        validMoves.put(BattleBotArena.RIGHT, true);
        validMoves.put(BattleBotArena.DOWN, true);
        validMoves.put(BattleBotArena.LEFT, true);
    }

    private PosData meData;
    private ArrayList<PosData> graveList = new ArrayList<>();
    private ArrayList<BulletData> bulletList = new ArrayList<>();

    private int shotTimer;

    private int lastMove = -1;

    private boolean isThrowingError;

    @Override
    public void newRound() {
        isThrowingError = false;
        drawTimer = 0;
        shotTimer = 0;
        roundStarted = false;
        shotAngle = -1;
        spawnTimer = 0;
    }

    private Pos2d getMiddle(BotInfo bot) {
        return new Pos2d(bot.getX() + Bot.RADIUS / 2.0, bot.getY() + Bot.RADIUS / 2.0);
    }

    private boolean botInLine(Pos2d mePos, Pos2d botPos) {
        if (mePos.getX() + Bot.RADIUS / 1.9 > botPos.getX() - Bot.RADIUS / 1.9 && mePos.getX() - Bot.RADIUS / 1.9 < botPos.getX() + Bot.RADIUS / 1.9)
            return true;
        
        if (mePos.getY() + Bot.RADIUS / 1.9 > botPos.getY() - Bot.RADIUS / 1.9 && mePos.getY() - Bot.RADIUS / 1.9 < botPos.getY() + Bot.RADIUS / 1.9)
            return true;

        return false;
    }

    private boolean strictBotInLine(Pos2d mePos, Pos2d botPos) {
        if (mePos.getX() + Bot.RADIUS / 3.3 > botPos.getX() - Bot.RADIUS / 3.3 && mePos.getX() - Bot.RADIUS / 3.3 < botPos.getX() + Bot.RADIUS / 3.3)
            return true;
        
        if (mePos.getY() + Bot.RADIUS / 3.3 > botPos.getY() - Bot.RADIUS / 3.3 && mePos.getY() - Bot.RADIUS / 3.3 < botPos.getY() + Bot.RADIUS / 3.3)
            return true;

        return false;
    }

    private BotInfo getClosest(Pos2d mePos, BotInfo[] bots, boolean excludeOutOfAmmo) {
        if (bots.length == 0) return null;

        double minDist = -1;
        int index = -1;

        for (int i = 0; i < bots.length; i++) {
            if (excludeOutOfAmmo && bots[i].getBulletsLeft() == 0) continue;

            Pos2d botPos = getMiddle(bots[i]);

            double distance = Math.abs(mePos.getX() - botPos.getX()) + Math.abs(mePos.getY() - botPos.getY());
            if (distance < minDist || index == -1) {
                index = i;
                minDist = distance;
            }
        }

        if (index == -1) return null;

        return bots[index];
    }

    public boolean isShotOk() {
        return shotOK && me.getBulletsLeft() > 0;
    }

    private BotInfo me;
    private boolean shotOK;

    private boolean roundStarted;

    private Pos2d mePos;
    private Pos2d lastPos;

    private int lastPosTimer;

    @Override
    public int getMove(BotInfo me, boolean shotOK, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets) {
        try {
            roundStarted = true;

            this.me = me;
            this.shotOK = shotOK;

            if (shotTimer != 6) shotTimer++;

            lastPos = mePos == null ? null : mePos.copy();
            mePos = getMiddle(me);
            
            Pos2d closestBot = getMiddle(getClosest(mePos, liveBots, false));
            if (isShotOk() && shotTimer >= 3 && strictBotInLine(mePos, closestBot) && BotHelper.manhattanDist(mePos.getX(), mePos.getY(), closestBot.getX(), closestBot.getY()) <= 65) {
                // BOT IS VERY CLOSE SHOOT FAST!
                shotTimer = 0;

                if (Math.abs(mePos.getY() - closestBot.getY()) > Math.abs(mePos.getX() - closestBot.getX()))
                    return mePos.getY() > closestBot.getY() ? BattleBotArena.FIREUP : BattleBotArena.FIREDOWN;
                else
                    return mePos.getX() > closestBot.getX() ? BattleBotArena.FIRELEFT : BattleBotArena.FIRERIGHT;
            }

            meData = new PosData(me.getX(), me.getY(), Bot.RADIUS * 2.0, Bot.RADIUS * 2.0);

            BotInfo graveToTarget = getClosest(mePos, deadBots, true);
            boolean isCloseToGrave;
            if (graveToTarget == null || BotHelper.manhattanDist(graveToTarget.getX(), graveToTarget.getY(), closestBot.getX(), closestBot.getY()) > 80)
                isCloseToGrave = graveToTarget == null ? false : BotHelper.manhattanDist(mePos.getX(), mePos.getY(), graveToTarget.getX() + Bot.RADIUS, graveToTarget.getY() + Bot.RADIUS) <= Bot.RADIUS * 4.0;
            else
                isCloseToGrave = false;

            BotInfo[] avoidance;
            if (isCloseToGrave || me.getBulletsLeft() == 0) {
                avoidance = new BotInfo[deadBots.length + liveBots.length];
                for (int i = 0; i < deadBots.length; i++)
                    avoidance[i] = deadBots[i];

                for (int i = 0; i < liveBots.length; i++)
                    avoidance[i + deadBots.length] = liveBots[i];
            } else avoidance = deadBots;

            graveList.clear();
            for (BotInfo bot : avoidance) {
                if ((isCloseToGrave || me.getBulletsLeft() == 0) && bot.getBulletsLeft() != 0) continue;

                graveList.add(new PosData(bot.getX(), bot.getY(), Bot.RADIUS * 2.0, Bot.RADIUS * 2.0));
            }

            bulletList.clear();
            for (Bullet bullet : bullets) {
                if (Math.hypot(mePos.getX() - bullet.getX(), mePos.getY() - bullet.getY()) > Bot.RADIUS * 10) continue;

                if (bullet.getXSpeed() == 0.0) {
                    if (mePos.getY() - Bot.RADIUS * 1.2 > bullet.getY() && bullet.getYSpeed() < 0) continue;
                    if (mePos.getY() + Bot.RADIUS * 1.2 < bullet.getY() && bullet.getYSpeed() > 0) continue;
                } else {
                    if (mePos.getX() - Bot.RADIUS * 1.2 > bullet.getX() && bullet.getXSpeed() < 0) continue;
                    if (mePos.getX() + Bot.RADIUS * 1.2 < bullet.getX() && bullet.getXSpeed() > 0) continue;
                }

                bulletList.add(new BulletData(bullet.getX(), bullet.getY(), bullet));
            }

            BulletData bullet = findPos(meData, bulletList);
            if (bullet != null) {
                // GOING TO INTERSECT WITH BULLET SOON
                double deltaX = mePos.getX() - bullet.getX();
                double deltaY = mePos.getY() - bullet.getY();

                // Dodging takes priority so return here
                if (Math.abs(bullet.getXSpeed()) < 0.1) {
                    double nextPos = mePos.getX() + Math.copySign(Bot.RADIUS, deltaX) + deltaX;
                    if (nextPos <= BattleBotArena.LEFT_EDGE || nextPos >= BattleBotArena.RIGHT_EDGE)
                        return deltaX < 0 ? BattleBotArena.RIGHT : BattleBotArena.LEFT;
                    else {
                        if (checkPos(new PosData(me.getX() + deltaX, me.getY()), graveList))
                            return deltaX < 0 ? BattleBotArena.RIGHT : BattleBotArena.LEFT;
                        else
                            return deltaX > 0 ? BattleBotArena.RIGHT : BattleBotArena.LEFT;
                    }
                } else {
                    double nextPos = mePos.getY() + Math.copySign(Bot.RADIUS, deltaY) + deltaY;
                    if (nextPos <= BattleBotArena.TOP_EDGE || nextPos >= BattleBotArena.RIGHT_EDGE)
                        return deltaY < 0 ? BattleBotArena.DOWN : BattleBotArena.UP;
                    else {
                        if (checkPos(new PosData(me.getX(), me.getY() + deltaY), graveList))
                            return deltaY < 0 ? BattleBotArena.DOWN : BattleBotArena.UP;
                        else
                            return deltaY > 0 ? BattleBotArena.DOWN : BattleBotArena.UP;
                    }
                }
            }

            int mustEqual = me.getLastMove() == BattleBotArena.STAY ? 60 : 30;
            if (me.getLastMove() != BattleBotArena.STAY && (lastPosTimer < 0 || mePos.equals(lastPos))) {
                if (++lastPosTimer >= mustEqual || lastPosTimer < 0) {
                    if (lastPosTimer >= mustEqual) lastPosTimer = -10;
                    
                    return (int) Math.floor(Math.random() * 4) + 1;
                }
            } else lastPosTimer = 0;

            BotInfo closestGrave = getClosest(mePos, deadBots, false);

            // IF IM STUCK GET OUT (this takes priority)
            if (closestGrave != null && closestGrave.getBulletsLeft() == 0 && checkPos(meData, graveList)) {
                Pos2d target = getMiddle(closestGrave);
                Pos2d difference = new Pos2d(target.getX() - mePos.getX(), target.getY() - mePos.getY()).mult(-1);

                if (Math.atan2(Math.abs(difference.getY()), Math.abs(difference.getX())) < Math.PI / 4.0) {
                    if (checkPos(new PosData(me.getX() + Math.copySign(BattleBotArena.BOT_SPEED, difference.getX()), me.getY()), bulletList))
                        return BattleBotArena.STAY;
                    else
                        return difference.getX() > 0 ? BattleBotArena.RIGHT : BattleBotArena.LEFT;
                } else {
                    if (checkPos(new PosData(me.getX(), me.getY() + Math.copySign(BattleBotArena.BOT_SPEED, difference.getY())), bulletList))
                        return BattleBotArena.STAY;
                    else
                        return difference.getY() > 0 ? BattleBotArena.DOWN : BattleBotArena.UP;
                }
            }

            if (isShotOk() && shotTimer == 6) {
                for (BotInfo bot : liveBots) {
                    Pos2d botPos = getMiddle(bot);
                    if (botInLine(mePos, botPos) && (bot.isOverheated() || BotHelper.manhattanDist(mePos.getX(), mePos.getY(), botPos.getX(), botPos.getY()) <= 200)) {
                        double dx = mePos.getX() - bot.getX();
                        double dy = mePos.getY() - bot.getY();

                        if (checkPos(new PosData(mePos.getX(), mePos.getY(), Math.abs(dx) > Math.abs(dy) ? -dx : 1, Math.abs(dy) > Math.abs(dx) ? -dy : 1), graveList))
                            continue;
                        
                        shotTimer = 0;

                        if (Math.abs(dy) > Math.abs(dx))
                            return mePos.getY() > bot.getY() ? BattleBotArena.FIREUP : BattleBotArena.FIREDOWN;
                        else
                            return mePos.getX() > bot.getX() ? BattleBotArena.FIRELEFT : BattleBotArena.FIRERIGHT;
                    }
                }
            }
            
            Pos2d target;
            Pos2d difference;

            if (graveToTarget != null && isCloseToGrave) {
                target = getMiddle(graveToTarget);
            } else if (me.getBulletsLeft() > 0 || graveToTarget == null) {
                BotInfo targetingBot = getClosest(mePos, liveBots, false);
                target = getMiddle(targetingBot);

                Pos2d[] locations = new Pos2d[4];
                double distance = targetingBot.getBulletsLeft() > 0 ? 80 : Bot.RADIUS * 2.0;
                double height = Bot.RADIUS;

                // LEFT
                if (target.getX() - distance - Bot.RADIUS > BattleBotArena.LEFT_EDGE && !checkPos(new PosData(target.getX() - distance, target.getY() - height / 2.0, distance, height), graveList))
                    locations[0] = new Pos2d(target.getX() - distance, target.getY());

                // TOP
                if (target.getY() - distance - Bot.RADIUS > BattleBotArena.TOP_EDGE && !checkPos(new PosData(target.getX() - height / 2.0, target.getY() - distance, height, distance), graveList))
                    locations[1] = new Pos2d(target.getX(), target.getY() - distance);

                // RIGHT
                if (target.getX() + distance + Bot.RADIUS < BattleBotArena.RIGHT_EDGE && !checkPos(new PosData(target.getX() + distance, target.getY() - height / 2.0, -distance, height), graveList))
                    locations[2] = new Pos2d(target.getX() + distance, target.getY());

                // BOTTOM
                if (target.getY() + distance + Bot.RADIUS < BattleBotArena.BOTTOM_EDGE && !checkPos(new PosData(target.getX() - height / 2.0, target.getY() + distance, height, -distance), graveList))
                    locations[3] = new Pos2d(target.getX(), target.getY() + distance);

                double minDist = -1;
                int index = -1;

                for (int i = 0; i < locations.length; i++) {
                    if (locations[i] != null) {
                        double dist = BotHelper.manhattanDist(locations[i].getX(), locations[i].getY(), mePos.getX(), mePos.getY());
                        if (dist < minDist || index == -1) {
                            minDist = dist;
                            index = i;
                        }
                    }
                }

                if (index != -1)
                    target = locations[index];
            } else
                // GO COLLECT BULLETS
                target = getMiddle(graveToTarget);

            difference = target.copy().minus(mePos);

            int move = BattleBotArena.STAY;

            if (Math.atan2(Math.abs(difference.getY()), Math.abs(difference.getX())) < Math.PI / 4.0) {
                move = difference.getX() > 0 ? BattleBotArena.RIGHT : BattleBotArena.LEFT;

                if (lastMove != -1 && move == lastMove)
                    move = difference.getX() < 0 ? BattleBotArena.RIGHT : BattleBotArena.LEFT;

                if (checkPos(new PosData(me.getX() + Math.copySign(BattleBotArena.BOT_SPEED, difference.getX()), me.getY()), graveList)) {
                    if (lastMove == -1) lastMove = difference.getY() > 0 ? BattleBotArena.DOWN : BattleBotArena.UP;

                    if (checkPos(new PosData(me.getX(), me.getY() + Math.copySign(BattleBotArena.BOT_SPEED, difference.getY())), graveList))
                        lastMove = difference.getY() < 0 ? BattleBotArena.DOWN : BattleBotArena.UP;

                    if (checkPos(new PosData(me.getX(), me.getY() + Math.copySign(BattleBotArena.BOT_SPEED, difference.getY())), bulletList)) {
                        lastMove = BattleBotArena.STAY;
                        lastPosTimer = 0;
                    }

                    move = lastMove;
                } else {
                    lastMove = -1;

                    if (checkPos(new PosData(me.getX() + Math.copySign(BattleBotArena.BOT_SPEED, difference.getX()), me.getY()), bulletList)) {
                        move = BattleBotArena.STAY;
                        lastPosTimer = 0;
                    }
                }
            } else {
                move = difference.getY() > 0 ? BattleBotArena.DOWN : BattleBotArena.UP;

                if (lastMove != -1 && move == lastMove)
                    move = difference.getY() < 0 ? BattleBotArena.DOWN : BattleBotArena.UP;

                if (checkPos(new PosData(me.getX(), me.getY() + Math.copySign(BattleBotArena.BOT_SPEED, difference.getY())), graveList)) {
                    if (lastMove == -1) lastMove = difference.getX() > 0 ? BattleBotArena.RIGHT : BattleBotArena.LEFT;
                    
                    if (checkPos(new PosData(me.getX() + Math.copySign(BattleBotArena.BOT_SPEED, difference.getX()), me.getY()), graveList))
                        lastMove = difference.getX() < 0 ? BattleBotArena.RIGHT : BattleBotArena.LEFT;

                    if (checkPos(new PosData(me.getX() + Math.copySign(BattleBotArena.BOT_SPEED, difference.getX()), me.getY()), bulletList)) {
                        lastMove = BattleBotArena.STAY;
                        lastPosTimer = 0;
                    }

                    move = lastMove;
                } else {
                    lastMove = -1;

                    if (checkPos(new PosData(me.getX(), me.getY() + Math.copySign(BattleBotArena.BOT_SPEED, difference.getY())), bulletList)) {
                        move = BattleBotArena.STAY;
                        lastPosTimer = 0;
                    }
                }
            }

            return move;
        } catch (Exception e) {
            isThrowingError = true;

            System.out.println("Error (AlexanderBot): " + e + " Line: " + e.getStackTrace()[0].getLineNumber());
            // e.printStackTrace();
        }   

        return BattleBotArena.STAY;
    }

    private <T> T findPos(PosData pos, ArrayList<T> posList) {
        if (posList.contains(pos)) return posList.get(posList.indexOf(pos));

        return null;
    }

    private boolean checkPos(PosData pos, ArrayList<?> posList) {
        return posList.contains(pos);
    }

    private int drawTimer;
    private int shotAngle;

    private int spawnTimer;

    @Override
    public void draw(Graphics g, int x, int y) {
        try {
            if (!roundStarted) {
                if (spawnTimer == 0) // Preload/render images (for some reason it wouldn't load...?)
                    for (int i = 0; i < spawnImages.length; i++) 
                        g.drawImage(spawnImages[i], -100, -100, null);

                if (++spawnTimer < 30 && spawnTimer >= 10) {
                    g.drawImage(spawnImages[(int) Math.floor((spawnTimer - 10) / 2.0)], x - (int) (Bot.RADIUS * 1.6), y - (int) (Bot.RADIUS * 2.0), null);
                }
                
                if (spawnTimer >= 18) {
                    g.drawImage(botImage, x + 3, y + 2, null);
                }

                return;
            }

            if (isThrowingError)
                g.drawImage(errorImage, x + 3, y + 2, null);
            else
                g.drawImage(botImage, x + 3, y + 2, null);

            if (me.getThinkTime() > BattleBotArena.PROCESSOR_LIMIT * 0.90) return;

            int lastMove = me.getLastMove();

            if (lastMove == BattleBotArena.FIREDOWN) {
                shotAngle = 90;
                drawTimer = 1;
            } else if (lastMove == BattleBotArena.FIRELEFT) {
                shotAngle = 180;
                drawTimer = 1;
            } else if (lastMove == BattleBotArena.FIREUP) {
                shotAngle = -90;
                drawTimer = 1;
            } else if (lastMove == BattleBotArena.FIRERIGHT) {
                shotAngle = 0;
                drawTimer = 1;
            }

            if (drawTimer % 4 != 0) {
                Image img = null;
                int xDiff = 0;
                int yDiff = 0;

                if (shotAngle == 0) {
                    img = shootImages.get("right")[drawTimer++];
                    xDiff = Bot.RADIUS * 2;
                } else if (shotAngle == 90) {
                    img = shootImages.get("down")[drawTimer++];
                    yDiff = Bot.RADIUS * 2;
                } else if (shotAngle == 180) {
                    img = shootImages.get("left")[drawTimer++];
                    xDiff = -Bot.RADIUS * 4;
                } else if (shotAngle == -90) {
                    img = shootImages.get("up")[drawTimer++];
                    yDiff = -Bot.RADIUS * 4;
                }

                g.drawImage(img, x + xDiff, y + yDiff, null);
            }

            // g.setColor(Color.GREEN);

            // g.drawRect((int) meData.getX(), (int) meData.getY(), (int) meData.getWidth(), (int) meData.getHeight());

            // g.setColor(Color.RED);

            // for (BulletData data : bulletList) {
            //     g.drawRect((int) data.getX(), (int) data.getY(), (int) data.getWidth(), (int) data.getHeight());
            // }

            // g.setColor(Color.YELLOW);

            // for (PosData pos : graveList) {
            //     g.drawRect((int) pos.getX(), (int) pos.getY(), (int) pos.getWidth(), (int) pos.getHeight());
            // }
        } catch (Exception e) {
            isThrowingError = true;

            System.out.println("Error (AlexanderBot): " + e + " Line: " + e.getStackTrace()[0].getLineNumber());
        }
    }

    @Override
    public String getName() {
        // Return a random name so that people can't target my bot
        try {
            String candidateChars  = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
            String str = "";
            for (int i = 0; i < (int) Math.floor(Math.random() * 5) + 5; i++) {
                String add = "" + candidateChars.charAt((int) Math.floor(Math.random() * candidateChars.length()));
                str += Math.random() < 0.5 ? add : add.toLowerCase();
            }

            return str;
        } catch (Exception e) {
            isThrowingError = true;

            System.out.println("Error (AlexanderBot): " + e + " Line: " + e.getStackTrace()[0].getLineNumber());
            return "Driver.java";
        }
    }

    @Override
    public String getTeamName() {
        return null;
    }

    @Override
    public String outgoingMessage() {
       return null;
    }

    @Override
    public void incomingMessage(int botNum, String msg) {}

    @Override
    public String[] imageNames() {
        try {
            String basePath = "AlexanderBot/";
            String s = "shootAnimation/";
            String[] shoot = new String[4 * 4];
            for (int i = 0; i < 4; i++)
                shoot[i] = basePath + s + "right/" + i % 4 + ".gif";
            for (int i = 4; i < 8; i++)
                shoot[i] = basePath + s + "down/" + i % 4 + ".gif";
            for (int i = 8; i < 12; i++)
                shoot[i] = basePath + s + "left/" + i % 4 + ".gif";
            for (int i = 12; i < 16; i++)
                shoot[i] = basePath + s + "up/" + i % 4 + ".gif";

            String[] strs = new String[2 + shoot.length + 10];
            strs[0] = "starfish4.png";
            strs[1] = basePath + "error.png";

            for (int i = 0; i < shoot.length; i++)
                strs[i + 2] = shoot[i];

            int k = 0;
            for (int i = 18; i < 28; i++) {
                strs[i] = basePath + "spawnAnimation/" + (k++) + ".gif";
            }

            return strs;
        } catch (Exception e) {
            isThrowingError = true;

            System.out.println("Error (AlexanderBot): " + e + " Line: " + e.getStackTrace()[0].getLineNumber());
            return new String[0];
        }
    }

    private Image botImage;
    private Image errorImage;
    private HashMap<String, Image[]> shootImages = new HashMap<>();
    private Image[] spawnImages = new Image[10];

    @Override
    public void loadedImages(Image[] images) {
        try {
            botImage = images[0];
            errorImage = images[1];

            shootImages.put("right", new Image[4]);
            shootImages.put("down", new Image[4]);
            shootImages.put("left", new Image[4]);
            shootImages.put("up", new Image[4]);

            int k;

            int width = 50;
            int height = 20;

            k = 0;
            for (int i = 2; i < 6; i++)
                shootImages.get("right")[k++] = images[i].getScaledInstance(width, height, Image.SCALE_FAST);

            k = 0;
            for (int i = 6; i < 10; i++)
                shootImages.get("down")[k++] = images[i].getScaledInstance(height, width, Image.SCALE_FAST);

            k = 0;
            for (int i = 10; i < 14; i++)
                shootImages.get("left")[k++] = images[i].getScaledInstance(width, height, Image.SCALE_FAST);

            k = 0;
            for (int i = 14; i < 18; i++)
                shootImages.get("up")[k++] = images[i].getScaledInstance(height, width, Image.SCALE_FAST);

            k = 0;
            for (int i = 18; i < 28; i++)
                spawnImages[k++] = images[i].getScaledInstance((int) (Bot.RADIUS * 5.0), (int) (Bot.RADIUS * 5.0), Image.SCALE_FAST);

        } catch (Exception e) {
            isThrowingError = true;
            
            System.out.println("Error (AlexanderBot): " + e + " Line: " + e.getStackTrace()[0].getLineNumber());
        }
    }

    private static double copySign(double value) {
        if (value > 0)
            return 1;
        else if (value < 0)
            return -1;

        return 0;
    }

    private static class BulletData extends PosData {
        private Bullet bullet;

        protected BulletData(double x1, double y1, Bullet bullet) {
            super(x1 - Math.copySign(1, bullet.getXSpeed()), y1 - Math.copySign(1, bullet.getYSpeed()), copySign(bullet.getXSpeed()) * 5.6 * BattleBotArena.BULLET_SPEED + Math.copySign(1, bullet.getXSpeed()), copySign(bullet.getYSpeed()) * 5.6 * BattleBotArena.BULLET_SPEED + + Math.copySign(1, bullet.getYSpeed()));
            this.bullet = bullet;
        }

        protected double getXSpeed() {
            return bullet.getXSpeed();
        }

        protected double getYSpeed() {
            return bullet.getYSpeed();
        }

        @Override
        public boolean equals(Object other) {
            if (other == null) return false;

            PosData data = (PosData) other;
            return this.p1.getX() < data.p2.getX() && this.p2.getX() > data.p1.getX()
                && this.p1.getY() > data.p2.getY() && this.p2.getY() < data.p1.getY();
        }
    }

    private static class PosData {
        protected Pos2d p1;
        protected Pos2d p2;

        protected Pos2d size;

        private PosData(double x1, double y1) {
            p1 = new Pos2d(x1, y1);
            p2 = new Pos2d(x1 + Bot.RADIUS * 2.0, y1 + Bot.RADIUS * 2.0);
            size = new Pos2d(Bot.RADIUS * 2.0, Bot.RADIUS * 2.0);
        }

        private PosData(double x1, double y1, double width, double height) {
            double minX = Math.min(x1, x1 + width);
            double minY = Math.min(y1, y1 + height);

            p1 = new Pos2d(minX, minY);
            p2 = new Pos2d(p1.getX() + Math.abs(width), p1.getY() + Math.abs(height));
            size = new Pos2d(Math.abs(width), Math.abs(height));
        }

        protected double getX() {
            return p1.getX();
        }

        protected double getY() {
            return p1.getY();
        }

        protected double getWidth() {
            return size.getX();
        }

        protected double getHeight() {
            return size.getY();
        }

        @Override
        public boolean equals(Object other) {
            if (other == null) return false;

            PosData otherData = (PosData) other;
            return p1.getX() <= otherData.p2.getX() && p1.getY() <= otherData.p2.getY() && p2.getX() >= otherData.p1.getX() && p2.getY() >= otherData.p1.getY();
        }
    }

    private static class Pos2d {
        private double posX;
        private double posY;

        /**
         * Creates a new Pos2d that stores an x and y position
         * @param x the x position
         * @param y the y position
         */
        public Pos2d(double x, double y)
        {
            this.posX = x;
            this.posY = y;
        }

        /**
         * set the x and y position to the pos2d
         * @param x the new x position
         * @param y the new y position
         * @return itself
         */
        public Pos2d set(double x, double y) {
            this.posX = x;
            this.posY = y;

            return this;
        }

        /**
         * Sets the x position of the pos2d
         * @param x the new x position
         * @return itself
         */
        public Pos2d setX(double x) {
            this.posX = x;

            return this;
        }

         /**
         * Sets the y position of the pos2d
         * @param y the new y position
         * @return itself
         */
        public Pos2d setY(double y) {
            this.posY = y;

            return this;
        }

        /**
         * pluss an x and y component to the current pos2d
         * @param x plusition x
         * @param y plusition y
         * @return itself
         */
        public Pos2d plus(double x, double y) {
            this.posX += x;
            this.posY += y;

            return this;
        }

        /**
         * pluss a pos2d to another pos2d
         * @param otherPos the pos to plus onto this pos
         * @return itself
         */
        public Pos2d plus(Pos2d otherPos) {
            return plus(otherPos.getX(), otherPos.getY());
        }

        public Pos2d plus(double x, double y, boolean copy) {
            if (copy)
                return copy().plus(x, y);
            else
                return plus(x, y);
        }

        /**
         * Subtracts an x and y component to the current pos2d
         * @param x sub x
         * @param y sub y
         * @return itself
         */
        public Pos2d minus(double x, double y) {
            plus(-x, -y);

            return this;
        }

        /**
         * Subtracts a pos2d to another pos2d
         * @param otherPos the pos to subtract onto this pos
         * @return itself
         */
        public Pos2d minus(Pos2d otherPos) {
            minus(otherPos.getX(), otherPos.getY());

            return this;
        }

        /**
         * Multipies both the x and y component by a multiplier
         * @param mul the multipier
         * @return itself
         */
        public Pos2d mult(double mul) {
            this.posX *= mul;
            this.posY *= mul;

            return this;
        }

        /**
         * Multipies the x by a multiplier
         * @param mul the multipier
         * @return itself
         */
        public Pos2d multX(double mul) {
            this.posX *= mul;

            return this;
        }


        /**
         * Multipies the y by a multiplier
         * @param mul the multipier
         * @return itself
         */
        public Pos2d multY(double mul) {
            this.posY *= mul;

            return this;
        }

        /**
         * Divides both the x and y component by a divisor
         * @param mul the divisor
         * @return itself
         */
        public Pos2d div(double div) {
            this.posX /= div;
            this.posY /= div;

            return this;
        }

        /**
         * Divides the x component by a divisor
         * @param mul the divisor
         * @return itself
         */
        public Pos2d divX(double div) {
            this.posX /= div;

            return this;
        }

        /**
         * Divides the y component by a divisor
         * @param mul the divisor
         * @return itself
         */
        public Pos2d divY(double div) {
            this.posY /= div;

            return this;
        }

        /**
         * @return the x position
         */
        public double getX() {
            return posX;
        }

        /**
         * @return the y position
         */
        public double getY() {
            return posY;
        }

        /**
         * Creates a new copy of the current pos2d
         * @return the copy
         */
        public Pos2d copy() {
            return new Pos2d(posX, posY);
        }

        @Override
        public String toString() {
            return "Pos2d (X: " + posX + ", Y: " + posY + ")";
        }

        @Override
        public boolean equals(Object other) {
            if (other == null) return false;
            Pos2d otherPos = (Pos2d) other;

            return this.posX == otherPos.posX && this.posY == otherPos.posY;
        }
    }
    
}
