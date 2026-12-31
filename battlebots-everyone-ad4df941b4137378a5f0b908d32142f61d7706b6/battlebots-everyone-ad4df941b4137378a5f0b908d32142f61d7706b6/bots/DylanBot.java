package bots;

import java.awt.Graphics;
import java.awt.Image;

import arena.BattleBotArena;
import arena.BotInfo;
import arena.Bullet;

public class DylanBot extends Bot{
	BotHelper helper = new BotHelper();

    
	/**
	 * The radius of a Bot. Each Bot should fit into a circle inscribed into a
	 * square with height and width equal to RADIUS * 2.
	 */
	public static final int RADIUS = 13;//ROWBOTTOM was 10

	/**
	 * This is your Bot's number, a unique identifier assigned at the beginning of each round.
	 */
	protected int botNumber;

    	/**
	 * Bot image
	 */
	Image current, up, down, right, left;

	/**
	 * This method is called at the beginning of each round. Use it to perform
	 * any initialization that you require when starting a new round.
	 */
	public void newRound(){

    }

	/**
	 * This method is called at every time step to find out what you want your
	 * Bot to do. The legal moves are defined in constants in the BattleBotArena
	 * class (UP, DOWN, LEFT, RIGHT, FIREUP, FIREDOWN, FIRELEFT, FIRERIGHT, STAY,
	 * SEND_MESSAGE). <br><br>
	 *
	 * The <b>FIRE</b> moves cause a bullet to be created (if there are
	 * not too many of your bullets on the screen at the moment). Each bullet
	 * moves at speed set by the BULLET_SPEED constant in BattleBotArena. <br><br>
	 *
	 * The <b>UP</b>, <b>DOWN</b>, <b>LEFT</b>, and <b>RIGHT</b> moves cause the
	 * bot to move BOT_SPEED
	 * pixels in the requested direction (BOT_SPEED is a constant in
	 * BattleBotArena). However, if this would cause a
	 * collision with any live or dead bot, or would move the Bot outside the
	 * playing area defined by TOP_EDGE, BOTTOM_EDGE, LEFT_EDGE, and RIGHT_EDGE,
	 * the move will not be allowed by the Arena.<br><Br>
	 *
	 * The <b>SEND_MESSAGE</b> move (if allowed by the Arena) will cause a call-back
	 * to this Bot's <i>outgoingMessage()</i> method, which should return the message
	 * you want the Bot to broadcast. This will be followed with a call to
	 * <i>incomingMessage(String)</i> which will be the echo of the broadcast message
	 * coming back to the Bot.
	 *
	 * @param me		A BotInfo object with all publicly available info about this Bot
	 * @param shotOK	True if a FIRE move is currently allowed
	 * @param liveBots	An array of BotInfo objects for the other Bots currently in play
	 * @param deadBots	An array of BotInfo objects for the dead Bots littering the arena
	 * @param bullets	An array of all Bullet objects currently in play
	 * @return			A legal move (use the constants defined in BattleBotArena)
	 */
    @Override
	public int getMove(BotInfo me, boolean shotOK, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets){
        int currentY = (int)(me.getY())+Bot.RADIUS;
		int currentX = (int)(me.getX())+Bot.RADIUS;
        double distanceToTop = currentY; // Distance to the top wall
        double distanceToBottom = BattleBotArena.BOTTOM_EDGE - currentY; // Distance to the bottom wall
		double distanceToLeft = currentX+Bot.RADIUS;
		double distanceToRight = BattleBotArena.RIGHT_EDGE-currentX;
        boolean atTop = currentY<=RADIUS;
        boolean atBottom = currentY>=BattleBotArena.BOTTOM_EDGE - RADIUS * 2;
		boolean atLeft = currentX<=RADIUS;
		boolean atRight = currentX>=BattleBotArena.RIGHT_EDGE-RADIUS*2;
		boolean dangerUp = false;
        boolean dangerDown = false;
        boolean dangerLeft = false;
        boolean dangerRight = false;
		for (int i = 0;i<bullets.length;i++){
			Bullet currentBullet = bullets[i];
			int bulletX = (int) currentBullet.getX();
            int bulletY = (int) currentBullet.getY();
			int bulletXSpeed = (int)currentBullet.getXSpeed();
            int bulletYSpeed = (int)currentBullet.getYSpeed();
			if (bulletYSpeed > 0 && Math.abs(bulletX-currentX)<=20&& Math.abs(bulletY-currentY)<30) {
                dangerUp = true;  // Bullet is coming from below
            }
            if (bulletYSpeed < 0 && Math.abs(bulletX-currentX)<=20) {
                dangerDown = true;  // Bullet is coming from above
            }
            if (bulletXSpeed > 0 && Math.abs(bulletY-currentY)<=20) {
                dangerLeft = true;  // Bullet is coming from the right
            }
            if (bulletXSpeed < 0 && Math.abs(bulletY-currentY)<=20) {
                dangerRight = true;  // Bullet is coming from the left
            }
        

        // Decide movement based on threats
        if (dangerUp) {
			dangerUp = false;
			if (distanceToLeft<=distanceToRight){
            	return BattleBotArena.RIGHT;  
				
			}else{
				return BattleBotArena.LEFT;
			}
        }
        else if (dangerDown) {
			dangerDown = false;
			if (distanceToLeft>=distanceToRight){
            	return BattleBotArena.LEFT; 
			}else{
				return BattleBotArena.RIGHT;
			}
        }
        else if (dangerLeft) {
			dangerLeft = false;
			if (distanceToBottom>=distanceToTop){
            	return BattleBotArena.DOWN;  
			}else{
				return BattleBotArena.UP;
			}
        }
        else if (dangerRight) {
			dangerRight = false;
			if (distanceToBottom<=distanceToTop){
            	return BattleBotArena.UP; 
			}else{
				return BattleBotArena.DOWN;
			}
			}
	}

		for (int i = 0;i<liveBots.length;i++){
			BotInfo currentBot = liveBots[i];
			int shotRange = 80;
			BotInfo nearestBot = helper.findClosest(me, liveBots);
			int nearestBotX = (int)(nearestBot.getX())+ Bot.RADIUS;
			int nearestBotY = (int)(nearestBot.getY())+ Bot.RADIUS;
			if ((Math.abs(currentX-nearestBotX)<=shotRange)||(Math.abs(currentY-nearestBotY)<=shotRange)){
			if (currentX<nearestBotX&&Math.abs(currentY-nearestBotY)<=20) {
				return BattleBotArena.FIRERIGHT;
			}else if (currentX>nearestBotX&&Math.abs(currentY-nearestBotY)<=20){
				return BattleBotArena.FIRELEFT;
			}else if(currentY>nearestBotY&&Math.abs(currentX-nearestBotX)<=20){
				return BattleBotArena.FIREUP;
			}else if(currentY<nearestBotY&&Math.abs(currentX-nearestBotX)<=20){
				return BattleBotArena.FIREDOWN;
			}
			}else{
				if (nearestBotX<currentX){
					return BattleBotArena.LEFT;
				}else if (nearestBotX>currentX){
					return BattleBotArena.RIGHT;
				}else if(nearestBotY>currentY){
					return BattleBotArena.DOWN;
				}else{
					return BattleBotArena.RIGHT;
				}
			}
		}
		return BattleBotArena.STAY;
    }

	/**
	 * Called when it is time to draw the Bot. Your Bot should be (mostly)
	 * within a circle inscribed inside a square with top left coordinates
	 * <i>(x,y)</i> and a size of <i>RADIUS * 2</i>. If you are using an image,
	 * just put <i>null</i> for the ImageObserver - the arena has some special features
	 * to make sure your images are loaded before you will use them.
	 *
	 * @param g The Graphics object to draw yourself on.
	 * @param x The x location of the top left corner of the drawing area
	 * @param y The y location of the top left corner of the drawing area
	 */

	public void draw (Graphics g, int x, int y){
        if (current != null) {
            g.drawImage(current, x, y, RADIUS * 2, RADIUS * 2, null);
        }
    }

	/**
	 * This method will only be called once, just after your Bot is created,
	 * to set your name permanently for the entire match.
	 *
	 * @return The Bot's name
	 */
	public String getName(){
        return "DylanBot";
    }

	/**
	 * This method is called at every time step to find out what team you are
	 * currently on. Of course, there can only be one winner, but you can
	 * declare and change team allegiances throughout the match if you think
	 * anybody will care. Perhaps you can send coded broadcast message or
	 * invitation to other Bots to set up a temporary team...
	 *
	 * @return The Bot's current team name
	 */
	public String getTeamName(){
        return "Dylan's Team";
    }

	/**
	 * This is only called after you have requested a SEND_MESSAGE move (see
	 * the documentation for <i>getMove()</i>). However if you are already over
	 * your messaging cap, this method will not be called. Messages longer than
	 * 200 characters will be truncated by the arena before being broadcast, and
	 * messages will be further truncated to fit on the message area of the screen.
	 *
	 * @return The message you want to broadcast
	 */
	public String outgoingMessage(){
        return "";
    }

	/**
	 * This is called whenever the referee or a Bot sends a broadcast message.
	 *
	 * @param botNum The ID of the Bot who sent the message, or <i>BattleBotArena.SYSTEM_MSG</i> if the message is from the referee.
	 * @param msg The text of the message that was broadcast.
	 */
	public void incomingMessage(int botNum, String msg){

    }

	/**
	 * This is called by the arena at startup to find out what image names you
	 * want it to load for you. All images must be stored in the <i>images</i>
	 * folder of the project, but you only have to return their names (not
	 * their paths).<br><br>
	 *
	 * PLEASE resize your images in an image manipulation
	 * program. They should be squares of size RADIUS * 2 so that they don't
	 * take up much memory.
	 *
	 * @return An array of image names you want the arena to load.
	 */
	public String[] imageNames(){
        String[] paths = {"McLaren.jpg"};
        return paths;
        
    }

	/**
	 * Once the arena has loaded your images (see <i>imageNames()</i>), it
	 * calls this method to pass you the images it has loaded for you. Store
	 * them and use them in your draw method.<br><br>
	 *
	 * PLEASE resize your images in an
	 * image manipulation program. They should be squares of size RADIUS * 2 so
	 * that they don't take up much memory.<br><br>
	 *
	 * CAREFUL: If you got the file names wrong, the image array might be null
	 * or contain null elements.
	 *
	 * @param images The array of images (or null if there was a problem)
	 */
	public void loadedImages(Image[] images){
        if (images != null)
		{
			up = images[0];
			current = up;
		}
    }

	/**
	 * Called by the arena to assign your unique id number at the start of each round.
	 * There is probably no need to override this method.
	 *
	 * @param botNum Your ID number
	 */
	public void assignNumber(int botNum)
	{
		this.botNumber = botNum;
	}

	/**
	 * Stops Bot developers from cheating by spawning a Thread. The human referee
	 * should also check to make sure they are only using a single class and no
	 * inner classes (check to make sure there is only one .class file per Bot).
	 */
	//final public void run()
	{

	}

	/**
	 * Stops Bot developers from cheating by using a Timer. The human referee
	 * should also check to make sure they are only using a single class and no
	 * inner classes (check to make sure there is only one .class file per Bot).
	 */
	//final public void actionPerformed(ActionEvent e)
	{
		
	}
}