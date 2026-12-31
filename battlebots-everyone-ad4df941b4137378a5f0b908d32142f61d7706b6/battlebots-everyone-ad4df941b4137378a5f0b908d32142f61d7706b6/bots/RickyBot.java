package bots;

import java.util.ArrayList;
import java.util.Random;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;

import arena.BattleBotArena;
import arena.BotInfo;
import arena.Bullet;

public class RickyBot extends Bot
{ 
    private int saveRange = (int) (Bot.RADIUS * BattleBotArena.BULLET_SPEED / (int)(BattleBotArena.BOT_SPEED)) + Bot.RADIUS;
    private int shotRange = 100;
    private int counter = 10;
    private int bulletCount = 10;
    private int sx;
    private int sy;
    private boolean move = true;
    private boolean killMode = false;
    private double oriTan;
    private Image image;
    private double Tx = 300;
    private double Ty = 300;
    private int midX;
    private int midY;
    private String[] images = {"rolling stones.png"};
    private int[] array = new int[5];

    @Override
    public void newRound() {
        // TODO Auto-generated method stub


    }

    @Override
    public int getMove(BotInfo me, boolean shotOK, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets) {
        // TODO Auto-generated method stub

        // up, down, left, right
        midX = (int)(me.getX()) + Bot.RADIUS; 
        midY = (int)(me.getY()) + Bot.RADIUS; 
        int closestIndex = -1;
        move = true;

        if (me.getBulletsLeft() == 0) killMode = false;
        else killMode = true;


        if (bullets.length >= 0)
        {
            for (int i = 0; i < bullets.length; i++)
            {
                Bullet currentBullet = bullets[i];

                if (currentBullet.getYSpeed() != 0 && Math.abs(midX - currentBullet.getX()) <= saveRange && Math.abs(midY - currentBullet.getY()) <= Bot.RADIUS) move = false;
                else if (currentBullet.getXSpeed() != 0 && Math.abs(midX - currentBullet.getX()) <= Bot.RADIUS && Math.abs(midY - currentBullet.getY()) <= saveRange) move = false;

                if (currentBullet.getXSpeed() > 0 && midX - currentBullet.getX() < saveRange && midX > currentBullet.getX() && Math.abs(midY - currentBullet.getY()) < Bot.RADIUS)
                {
                    if (midY >= currentBullet.getY()) return BattleBotArena.DOWN;
                    else return BattleBotArena.UP;
                }
                else if (currentBullet.getXSpeed() < 0 && currentBullet.getX() - midX < saveRange && midX < currentBullet.getX() && Math.abs(midY - currentBullet.getY()) < Bot.RADIUS)
                {
                    if (midY >= currentBullet.getY()) return BattleBotArena.DOWN;
                    else return BattleBotArena.UP;
                }
                else if (currentBullet.getYSpeed() > 0 && midY - currentBullet.getY() < saveRange && midY > currentBullet.getY() && Math.abs(midX - currentBullet.getX()) < Bot.RADIUS)
                {
                    if (midX >= currentBullet.getX()) return BattleBotArena.RIGHT;
                    else return BattleBotArena.LEFT;
                }
                else if (currentBullet.getYSpeed() < 0 && currentBullet.getY() - midY < saveRange && midY < currentBullet.getY() && Math.abs(midX - currentBullet.getX()) < Bot.RADIUS)
                {
                    if (midX >= currentBullet.getX()) return BattleBotArena.RIGHT;
                    else return BattleBotArena.LEFT;
                }
            }
        }



        if (move)
        {
           



            // kill mode
            if (liveBots.length >= 0 && killMode)
            {
                BotInfo target;
                double distance, closestDist;
                target = liveBots[0];
                closestDist = Math.pow(Math.abs(me.getX() - target.getX()), 2)+Math.pow(Math.abs(me.getY() - target.getY()), 2);
                for (int i = 1; i < liveBots.length; i ++){
                    distance = Math.pow(Math.abs(me.getX() - liveBots[i].getX()), 2)+Math.pow(Math.abs(me.getY() - liveBots[i].getY()), 2);
                    if (distance < closestDist){
                        target = liveBots[i];
                        closestDist = distance;
                    }
                }

                double targetX = target.getX() + Bot.RADIUS;
                double targetY = target.getY() + Bot.RADIUS;
                
                double leftPoint = Math.pow(Math.abs(targetX - shotRange - midX), 2) + Math.pow(Math.abs(targetY - midY), 2);
                double rightPoint = Math.pow(Math.abs(targetX + shotRange - midX), 2) + Math.pow(Math.abs(targetY - midY), 2);
                double upPoint = Math.pow(Math.abs(targetX - midX), 2) + Math.pow(Math.abs(targetY - shotRange - midY), 2);
                double downPoint = Math.pow(Math.abs(targetX - midX), 2) + Math.pow(Math.abs(targetY + shotRange - midY), 2);

                for (int i = 0; i < deadBots.length; i++)
                {
                    BotInfo currentBot = deadBots[i];
                    int currentBotX = (int)(currentBot.getX()) + Bot.RADIUS;
                    int currentBotY = (int)(currentBot.getY()) + Bot.RADIUS;

                    if (Math.abs(currentBotX - targetX) <= 2*Bot.RADIUS && currentBotY - targetY <= shotRange && currentBotY > targetY)
                    {
                        upPoint = rightPoint+1;
                    }
                    else if (Math.abs(currentBotX - targetX) <= 2*Bot.RADIUS && targetY - currentBotY <= shotRange && currentBotY < targetY)
                    {
                        downPoint = rightPoint + 1;
                    }
                    else if (Math.abs(currentBotY - targetY) <= 2*Bot.RADIUS && targetX - currentBotX <= shotRange && currentBotX < targetX)
                    {
                        rightPoint = leftPoint + 1;
                    }
                    else if (Math.abs(currentBotY - targetY) <= 2*Bot.RADIUS && currentBotX - targetX <= shotRange && currentBotX > targetX)
                    {
                        leftPoint = rightPoint + 1;
                    }
                }


                double[] pointArray = {upPoint, downPoint, leftPoint, rightPoint};

                // System.out.println(upPoint + ", " + downPoint + ", " + leftPoint + ", " + rightPoint);
                

                closestIndex = 0;
                for (int i = 1; i < pointArray.length; i++)
                {
                    if (pointArray[i] < pointArray[closestIndex])
                    {
                        closestIndex = i;
                    }
                } 

                if (closestIndex == 0)
                {
                    Tx = targetX;
                    Ty = targetY - shotRange;
                    if (Ty < BattleBotArena.TOP_EDGE + Bot.RADIUS) Ty = BattleBotArena.TOP_EDGE + Bot.RADIUS;
                }
                else if (closestIndex == 1)
                {
                    Tx = targetX;
                    Ty = targetY + shotRange;
                    if (Ty > BattleBotArena.BOTTOM_EDGE - Bot.RADIUS) Ty = BattleBotArena.BOTTOM_EDGE - Bot.RADIUS;
                }
                else if (closestIndex == 2)
                {
                    Tx = targetX - shotRange;
                    Ty = targetY;
                    if (Tx < BattleBotArena.LEFT_EDGE + Bot.RADIUS) Tx = BattleBotArena.LEFT_EDGE + Bot.RADIUS;
                }
                else if (closestIndex == 3)
                {
                    Tx = targetX + shotRange;
                    Ty = targetY;
                    if (Tx > BattleBotArena.RIGHT_EDGE - Bot.RADIUS) Tx = BattleBotArena.RIGHT_EDGE - Bot.RADIUS;
                }
            }

            // else if (!killMode)
            // {
            //     for (int i = 0; i < 5; i++) array[i] = 0;

            //     for (int i = 0; i < liveBots.length; i++)
            //     {
            //         BotInfo currentBot = liveBots[i];
            //         int currentBotX = (int)(currentBot.getX()) + Bot.RADIUS;
            //         int currentBotY = (int)(currentBot.getY()) + Bot.RADIUS;

            //         double t = Math.sqrt(Math.pow(Math.abs(midX - currentBotX), 2) + Math.pow(Math.abs(midY - currentBotY), 2));
            //         if (t <= 70)
            //         {
            //             double l = Math.sqrt(Math.pow(Math.abs(midX-1 - currentBotX), 2) + Math.pow(Math.abs(midY - currentBotY), 2));
            //             double u = Math.sqrt(Math.pow(Math.abs(midX - currentBotX), 2) + Math.pow(Math.abs(midY-1 - currentBotY), 2));
            //             double d = Math.sqrt(Math.pow(Math.abs(midX - currentBotX), 2) + Math.pow(Math.abs(midY+1 - currentBotY), 2));
            //             double r = Math.sqrt(Math.pow(Math.abs(midX+1 - currentBotX), 2) + Math.pow(Math.abs(midY - currentBotY), 2));
            //             array[0] += t;
            //             array[1] += u;
            //             array[2] += d;
            //             array[3] += l;
            //             array[4] += r;
            //         }
            //     }

            //     int index = 0;
            //     double smallest = array[0];
            //     for(int i = 1; i < 5; i++)
            //     {
            //         if (array[i] > smallest)
            //         {
            //             smallest = array[i];
            //             index = i;
            //         }
            //     }
                
            //     if (index != 0) return index;
            // }
            else if (deadBots.length >= 1 && !killMode)
            {        
                BotInfo closest;
                double distance, closestDist;
                closest = deadBots[0];
                closestDist = Math.pow(Math.abs(me.getX() - closest.getX()), 2)+Math.pow(Math.abs(me.getY() - closest.getY()), 2);
                for (int i = 1; i < deadBots.length; i ++)
                {
                    distance = Math.pow(Math.abs(me.getX() - deadBots[i].getX()), 2)+Math.pow(Math.abs(me.getY() - deadBots[i].getY()), 2);
                    if (distance < closestDist && deadBots[i].getBulletsLeft() != 0)
                    {
                        closest = deadBots[i];
                        closestDist = distance;
                    }
                }
                Tx = closest.getX() + Bot.RADIUS;
                Ty = closest.getY() + Bot.RADIUS;
            }

            if (shotOK)
            {
                if (bulletCount++ >= 5 && closestIndex != -1)
                {
                    bulletCount = 0;
                    if (closestIndex == 0) 
                    {
                        if (Math.abs(Tx - midX) <= Bot.RADIUS && midY - Ty <= shotRange && Ty <= midY) return BattleBotArena.FIREDOWN;
                        else if (Math.abs(Tx - midX) <= Bot.RADIUS && Ty - midY <= 3 && Ty >= midY) return BattleBotArena.FIREDOWN;
                    }
                    else if (closestIndex == 1) 
                    {
                        if (Math.abs(Tx - midX) <= Bot.RADIUS && Ty - midY <= shotRange && Ty >= midY) return BattleBotArena.FIREUP;
                        else if (Math.abs(Tx - midX) <= Bot.RADIUS && midY - Ty  <= 3 && Ty <= midY) return BattleBotArena.FIREUP;
                    }
                    else if (closestIndex == 2) 
                    {
                        if (midX - Tx <= shotRange && Tx <= midX && Math.abs(Ty - midY) <= Bot.RADIUS) return BattleBotArena.FIRERIGHT;
                        else if (Tx - midX <= 3 && Tx >= midX && Math.abs(Ty - midY) <= Bot.RADIUS) return BattleBotArena.FIRERIGHT;
                    }
                    else if (closestIndex == 3) 
                    {
                        if (Tx - midX <= shotRange && Tx >= midX && Math.abs(Ty - midY) <= Bot.RADIUS) return BattleBotArena.FIRELEFT;
                        else if (midX - Tx <= 3 && Tx <= midX && Math.abs(Ty - midY) <= Bot.RADIUS) return BattleBotArena.FIRELEFT;
                    }
                }
            }

            // grave dodging
            if (liveBots.length >= 0 && deadBots.length >= 0)
            {        
                
                for (int i = 0; i < deadBots.length; i++)
                {
                    BotInfo currentBot = deadBots[i];
                    int currentBotX = (int)(currentBot.getX()) + Bot.RADIUS;
                    int currentBotY = (int)(currentBot.getY()) + Bot.RADIUS;
                    if (currentBotX == Tx && currentBotY == Ty && !killMode) continue;

                    if (Math.abs(currentBotX - midX) <= 2*Bot.RADIUS+3 && Math.abs(currentBotY - midY) <= 2*Bot.RADIUS+3)
                    {
                        if (midX - BattleBotArena.LEFT_EDGE <= 2*Bot.RADIUS) return BattleBotArena.RIGHT;
                        else if (BattleBotArena.RIGHT_EDGE - midX <= 2*Bot.RADIUS) return BattleBotArena.LEFT;
                        else if (BattleBotArena.BOTTOM_EDGE - midY <= 2*Bot.RADIUS) return BattleBotArena.UP;
                        else if (midY - BattleBotArena.TOP_EDGE <= 2*Bot.RADIUS) return BattleBotArena.DOWN;
                        else if (Math.abs(midX - Tx) <= 3*Bot.RADIUS)
                        {
                            // if (Math.abs(midX - (Tx + 3*Bot.RADIUS)) <= 3) return BattleBotArena.LEFT;
                            // else if (Math.abs((Tx - 3*Bot.RADIUS) - midX) <= 3) return BattleBotArena.RIGHT;
                            if (currentBotX - midX <= 2*Bot.RADIUS && midX <= currentBotX) return BattleBotArena.LEFT;
                            else if (midX - currentBotX <= 2*Bot.RADIUS && midX >= currentBotX) return BattleBotArena.RIGHT;
                            else return (midY < Ty)? BattleBotArena.DOWN:BattleBotArena.UP;
                        }
                        else
                        {
                            if (currentBotY - midY <= 2*Bot.RADIUS && midY <= currentBotY) return BattleBotArena.UP;
                            else if (midY - currentBotY <= 2*Bot.RADIUS && midY >= currentBotY) return BattleBotArena.DOWN;
                            else return (midX < Tx)? BattleBotArena.RIGHT:BattleBotArena.LEFT;
                        }
                        // if (Math.abs(Tx - currentBotX) <= 2*Bot.RADIUS)
                        // {
                        //     if (currentBotX - midX <= 2*Bot.RADIUS && midX <= currentBotX) return BattleBotArena.RIGHT;
                        //     else if (midX - currentBotX <= 2*Bot.RADIUS && midX >= currentBotX) return BattleBotArena.LEFT;
                        // }
                        // else if (currentBotY - midY <= 2*Bot.RADIUS && midY <= currentBotY) return BattleBotArena.UP;
                        // else if (midY - currentBotY <= 2*Bot.RADIUS && midY >= currentBotY) return BattleBotArena.DOWN;
                        // else return (midX < Tx)? BattleBotArena.RIGHT:BattleBotArena.LEFT;


                    }
                }
            }   


            if (Math.abs(midX - Tx) > 3 || Math.abs(midY - Ty) > 3)
            {
                if (counter++ >= 5) 
                {
                    counter = 0;
                    sx = midX;
                    sy = midY;
                    oriTan = Math.atan2(Math.abs(Ty - sy), Math.abs(Tx - sx));
                }

                double tan = Math.atan2(Math.abs(Ty - midY), Math.abs(Tx - midX));
                if (Math.abs(midY - Ty) <= 3)
                {
                    if (midX < Tx) return BattleBotArena.RIGHT;
                    else return BattleBotArena.LEFT;
                }
                else if (Math.abs(midX - Tx) <= 3)
                {
                    if (midY < Ty) return BattleBotArena.DOWN;
                    else return BattleBotArena.UP;
                }
                else 
                {
                    if (tan > oriTan) 
                    {
                        if (midY > Ty) return BattleBotArena.UP;
                        else return BattleBotArena.DOWN;
                    }
                    else
                    {
                        if (midX > Tx) return BattleBotArena.LEFT;
                        else return BattleBotArena.RIGHT;
                    }
                }
            }
        }

        

        return BattleBotArena.STAY;
    }

    @Override
    public void draw(Graphics g, int x, int y) {
        // TODO Auto-generated method stub
        g.drawImage(image, x+1, y, Bot.RADIUS*2, Bot.RADIUS*2, null);
        // g.drawLine((int) Tx,(int) Ty, midX, midY);
    }

    @Override
    public String getName() {
        // TODO Auto-generated method stub
        Random r = new Random();
        char[] charArray = {'a', 'b','c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's','t', 'u', 'v', 'w', 'x', 'y', 'z'
        , 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z'
        , '0', '1', '2', '3', '4', '5', '6', '7', '8', '9'
        , '!', '@', '#', '$', '%', '^', '&', '*', '(', ')', '+', '-', '.', '~', '|', '<', '>', '=', '-', '_', '/', ':', ';', '?', '[', ']', '{', '}', '~'};
        int nameLength = r.nextInt(10)+1;
        String name = "";
        for (int i = 0; i < nameLength; i++)
        {
            name = name+charArray[r.nextInt(91)];
        }
        
        return name;
    }

    @Override
    public String getTeamName() {
        // TODO Auto-generated method stub
        return "";
    }

    @Override
    public String outgoingMessage() {
        // TODO Auto-generated method stub
        return "";
    }

    @Override
    public void incomingMessage(int botNum, String msg) {
        // TODO Auto-generated method stub
    }

    @Override
    public String[] imageNames() {
        // TODO Auto-generated method stub
        return images;
    }

    @Override
    public void loadedImages(Image[] images) {
        // TODO Auto-generated method stub
        if (images != null)
		{
            image = images[0];
        }
    }
    
}
