package bots;

import java.awt.Graphics;
import java.awt.Image;

import arena.BattleBotArena;
import arena.BotInfo;
import arena.Bullet;

public class IsmailBot extends Bot{
    private int move = BattleBotArena.STAY;
    Image up, down, left, right, current; 
    BotHelper helper = new BotHelper();
    private Bullet closestBullet;
    private boolean canShoot = true;
    @Override
    public void newRound() {
        
    }

    @Override
    public int getMove(BotInfo me, boolean shotOK, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets) {     
        
        if(bullets.length > 0){
            closestBullet = helper.findClosest(me, bullets);
        }
        BotInfo closestBot = helper.findClosest(me, liveBots);
        BotInfo closestdeadBot = helper.findClosest(me, deadBots);
        double distfromdeadBotX = closestdeadBot.getX() - me.getX();
        double distfromdeadBotY = closestdeadBot.getY() - me.getY();
        double distfromBotX = closestBot.getX() - me.getX();
        double distfromBotY = closestBot.getY() - me.getY();
        double dispfromBulletX = helper.calcDisplacement( me.getX(), closestBullet.getX());
        double dispfromBulletY = helper.calcDisplacement( me.getY(), closestBullet.getY());
        
        
        /*
         * My strategy for the first round involves my bot responding to bullets by either moving up,down,left or right depending on which axis
         * the bullet is coming from and whether there is a bot already above my bot.
         * My bot will also shoot up,down,left or right depending on if there is a bot that is in shooting range.
         **/
        if (me.getBulletsLeft() == 0) {
            canShoot = false;
        }
        if ((distfromBotX <= 20)&&(distfromBotX>=0)&&(canShoot)) {
            if (distfromBotY>0) {
                move = BattleBotArena.FIREDOWN;
            }
            else {
                move = BattleBotArena.FIREUP;
            }
        
        }
        // defensive strategy to avoid bots getting to close to mybot
        else if (Math.abs(distfromBotX) <= 26) {
            if (distfromBotY < 0) { 
                move = BattleBotArena.DOWN;
            }
            else if (distfromBotY > 0) { 
                move = BattleBotArena.UP;
            }   
    }
        
        if ((Math.abs(distfromBotY) <= 26)&&(distfromBotY>=0)&&(canShoot)) {
            if (distfromBotX>0) {
                move = BattleBotArena.FIRERIGHT;
            }
            else {
                move = BattleBotArena.FIRELEFT;
            }
    }
        // defensive strategy to avoid bullets that come from the x axis
        if ((Math.abs(dispfromBulletX) <= 26)&&(closestBullet.getYSpeed()==0)&&(closestBullet.getY() >= me.getY())&&(closestBullet.getY() <= me.getY()+26)) {
            
            if (distfromBotY < 0) { 
                move = BattleBotArena.DOWN;
            }
            else if (distfromBotY > 0) { 
                move = BattleBotArena.UP;
            }
        
        }
        // defensive strategy to avoid bullets taht come from y axis
        if ((Math.abs(dispfromBulletY) <= 26)&&(closestBullet.getXSpeed()==0)&&(me.getX() <= closestBullet.getX())&&(me.getX()+26 >= closestBullet.getX())) {
            if (distfromBotX < 0) { 
                move = BattleBotArena.RIGHT;
            }
            else if (distfromBotX > 0) { 
                move = BattleBotArena.LEFT;
            }
        }
        if (canShoot == false) {
            if (distfromdeadBotX > 0) {
                move = BattleBotArena.RIGHT;
            }
            else if (distfromdeadBotX < 0) {
                move = BattleBotArena.LEFT;
            }
            else if (distfromdeadBotY > 0) {
                move = BattleBotArena.DOWN;
            }
            else if (distfromdeadBotY < 0) {
                move = BattleBotArena.UP;
            }
            
        }
        if (me.getBulletsLeft() > 3) {
            canShoot = true;
        }
        if (me.getX() <= BattleBotArena.LEFT_EDGE + RADIUS*2) {
            move = BattleBotArena.RIGHT; 
        } else if (me.getX() >= BattleBotArena.RIGHT_EDGE - RADIUS*2) {
            move = BattleBotArena.LEFT;
        } else if (me.getY() <= BattleBotArena.TOP_EDGE + RADIUS*2) {
            move = BattleBotArena.DOWN; 
        } else if (me.getY() >= BattleBotArena.BOTTOM_EDGE - RADIUS*2) {
            move = BattleBotArena.UP; 
        }
        
        return move;
        
    }

    @Override
    public void draw(Graphics g, int x, int y) {
        if (current != null)
			g.drawImage(current, x, y, Bot.RADIUS*2, Bot.RADIUS*2, null);
    }

    @Override
    public String getName() {
        return "IsmailBot";
    }

    @Override
    public String getTeamName() {
        return "TeamIsmail";
    }

    @Override
    public String outgoingMessage() {
       return "";
    }

    @Override
    public void incomingMessage(int botNum, String msg) {
        
    }

    @Override
    public String[] imageNames() {
        String[] images = {"pikachu_up.png"};
		return images;
    }

    @Override
    public void loadedImages(Image[] images) {
        if (images != null)
		{
			current = up = images[0];

		}
    }
    
}