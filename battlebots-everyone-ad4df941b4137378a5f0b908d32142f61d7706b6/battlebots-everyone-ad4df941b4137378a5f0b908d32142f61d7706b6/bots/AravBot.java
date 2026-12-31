package bots;

import java.awt.Graphics;
import java.awt.Image;
//import java.util.Arrays;

import arena.BotInfo;
import arena.Bullet;
import arena.BattleBotArena;

public class AravBot extends Bot {
    Image image;
    /**
     * direction to shoot in when spraying bullets
     *  5 = fire up
     * 6 = fire down
     * 7 = fire left 
     * 8 = fire right */
    int shootDirection = 5;
    /**
     * counts the current frame
     */
    int counter = 0;
    BotInfo[] allBots;
    int[] empty;
    int border =100;
    int crossedObstacle = 25;
    @Override
    public void newRound() {
    }
    @Override
    public int getMove(BotInfo me, boolean shotOK, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets) {
        counter++; // increment the counter every time called
        //// System.out.println(Arrays.toString(empty));
        Bullet closest = findClosestBullet(me, bullets);
        if (closest == null) return secondaryAction(me, shotOK, liveBots, deadBots); // if no bullets to dodge, go to secondary action
        String direction = getBulletDirection(closest, me); 
        double innderDistance = getInnerDist(closest, me, direction);
        int timeToDodge = 20; // a safe time to dodge
        if (direction == "top") {
            // if the distance to the bullet is small enough, check if by the edges and return direction accordingly
            if (Math.abs(closest.getY() - (me.getY())) / 6 - Math.abs(innderDistance / 3) < timeToDodge) return canGo(innderDistance, me) ? BattleBotArena.RIGHT : BattleBotArena.LEFT;
        } else if (direction == "bottom") { 
            // if the distance to the bullet is small enough, check if by the edges and return direction accordingly
            if (Math.abs(closest.getY() - (me.getY() + (Bot.RADIUS * 2))) / 6 - (innderDistance / 3) < timeToDodge)  return canGo(innderDistance, me) ? BattleBotArena.RIGHT : BattleBotArena.LEFT;
        } else if (direction == "left") {
            // if the distance to the bullet is small enough, check if by the edges and return direction accordingly
            if (Math.abs(closest.getX() - (me.getX())) / 6 - (innderDistance / 3) < timeToDodge) return canGo(innderDistance, me) ? BattleBotArena.DOWN : BattleBotArena.UP;
        } else if (direction == "right") {
            // if the distance to the bullet is small enough, check if by the edges and return direction accordingly
            if (Math.abs(closest.getX() - (me.getX() + (Bot.RADIUS * 2))) / 6 - (innderDistance / 3) < timeToDodge) return canGo(innderDistance, me) ? BattleBotArena.DOWN : BattleBotArena.UP;
        } // if no dodging is requiredm then do secondary action
        return secondaryAction(me, shotOK, liveBots, deadBots);
    }
    /**
     * Finds the closest bullet to the bot that may harm the bot.
     * @param me A BotInfo object with all publicly available info about this Bot
     * @param bullets An array of all Bullet objects currently in play
     * @return A Bullet object that is the closest to the bot
     */
    public Bullet findClosestBullet(BotInfo me, Bullet[] bullets) {
        if (bullets.length < 1) return null; // if no bullets in action, leave
        Bullet closestX = bullets[0]; // initialize closest bullet in the x direction
        Bullet closestY = bullets[0]; // initialize closest bullet in the y direction
        double minDistX = BattleBotArena.RIGHT_EDGE; // initialize distance to closest bullet in the x direction
        double minDistY = BattleBotArena.BOTTOM_EDGE; // initialize distance to closest bullet in the y direction
        String direction;
        int extraBorder = 20; // an offset value so dodging isnt too close 
        for (Bullet bullet : bullets) {
            if (bullet.getX() > (me.getX() - extraBorder) && bullet.getX() < (me.getX() + Bot.RADIUS * 2 + extraBorder)) { // check if in your box range 
                direction = getBulletDirection(bullet, me); // must be in the top / bottom range
                if ((direction == "top" && bullet.getYSpeed() > 0)) { // check if coming towards you from top
                    if (Math.abs((me.getY()) - bullet.getY()) < minDistX) { // check if distance is smallest
                        minDistX = Math.abs((me.getY()) - bullet.getY()); // set to distance
                        closestX = bullet; // set to closest bullet
                    }
                } else if (direction == "bottom" && bullet.getYSpeed() < 0) { // check if coming towards you from bottom
                    if (Math.abs(bullet.getY() - (me.getY() + Bot.RADIUS * 2)) < minDistX) {
                        minDistX = Math.abs(bullet.getY() - (me.getY() + Bot.RADIUS * 2)); // set to distance
                        closestX = bullet; // set to closest bullet
                    }
                }
            } else if (bullet.getY() > (me.getY() - extraBorder) && bullet.getY() < (me.getY() + Bot.RADIUS * 2 + extraBorder)) { // check if in your box range
                direction = getBulletDirection(bullet, me); // must be in the left / right range
                if ((direction == "left" && bullet.getXSpeed() > 0)) { // check if coming towards you from left
                    if (Math.abs((me.getX()) - bullet.getX()) < minDistY) { // check if distance is smallest
                        minDistY = Math.abs(bullet.getX() - (me.getX())); // set to distance
                        closestY = bullet; // set to closest bullet
                    }
                } else if (direction == "right" && bullet.getXSpeed() < 0) { // check if coming towards you from right
                    if (Math.abs(bullet.getX() - (me.getX() + Bot.RADIUS * 2)) < minDistY) { // check if distance is smallest
                        minDistY = Math.abs(bullet.getX() - (me.getX() + Bot.RADIUS * 2)); // set to distance
                        closestY = bullet; // set to closest bullet
                    }
                }
            }
        }
        // // System.out.println((distX<distY?"distX":"distY") + ": "+ Math.min(distX,distY) +" "+ (distX<distY?closestX:closestY));
        if (Math.min(minDistX, minDistY) == 700) return null; //if the closest bullet is not in our range or doesnt satisy our conditions, leave
        return (minDistX < minDistY ? closestX : closestY); // return bullet with smallest distance
    }
    /**
     * Finds the relative direction between a bot and a bullet. 
     * @param bullet A Bullet object that is currently getting checked
     * @param me A BotInfo object with all publicly available info about this Bot
     * @return String that can be "top", "bottom", "left", "right"
     */
    public String getBulletDirection(Bullet bullet, BotInfo me) {
        if (bullet.getYSpeed() != 0) return bullet.getY() > (me.getY() + Bot.RADIUS * 2) ? "bottom" : "top"; // if ypos of bullet is greater, then it is under the bot.
        return bullet.getX() > (me.getX() + Bot.RADIUS * 2) ? "right" : "left"; // if xpos of bullet is greater, then it is right of the bot
    }
    /**
     * Finds the distance between the center of a bot and a bullet
     * @param bullet A Bullet object that is currently getting checked
     * @param me A BotInfo object with all publicly available info about this Bot
     * @param direction String that can be "top", "bottom", "left", "right" and signifies the direction the bullet is coming from
     * @return double, if negative, and coming from the vertical direction, then left side of bot, if coming from horizontal direction, then top side of bot
     */
    public double getInnerDist(Bullet bullet, BotInfo me, String direction) {
        if (direction == "top" || direction == "bottom") return (bullet.getX() - (me.getX() + Bot.RADIUS)); // if negative, then left side of bot,
        return bullet.getY() - (me.getY() + Bot.RADIUS); // if negative, then top side of bot,
    }
    /**
     * Checks to see if the bot is on the very edge and decides direction accordingly
     * @param innderDistance the distance between the center of a bot and a bullet
     * @param me A BotInfo object with all publicly available info about this Bot
     * @return boolean, true means move right / down
     */
    public boolean canGo(double innderDistance, BotInfo me) {
        // true = right / down
        boolean go = innderDistance < 0;
        if ((me.getX() <= BattleBotArena.LEFT_EDGE || (me.getX() + Bot.RADIUS * 2) >= (BattleBotArena.RIGHT_EDGE)) || (me.getY() <= BattleBotArena.TOP_EDGE || (me.getY() + Bot.RADIUS * 2) >= (BattleBotArena.BOTTOM_EDGE ))) 
            go = !go; // flip direction of movement if your are too close to the edges, therefore move away from edges
        return go; // direction of movement
    }
    /**
     * Determines the secondary course of action after dodging is not required
     * @param me A BotInfo object with all publicly available info about this Bot
     * @param shotOK True iff a FIRE move is currently allowed 
     * @param liveBots An array of BotInfo objects for the other Bots currently in play
     * @return int, action to complete
     */
    public int secondaryAction(BotInfo me, boolean shotOK, BotInfo[] liveBots, BotInfo[] deadBots) {

        BotInfo closest = findClosestBot(me, liveBots, 20);
        if(closest!=null){ // if there is a bot we can aim at, then shoot it, priority 2
            int shoot = getShootDirection(closest, me, shotOK, 7); 
            if(shoot < 26) return shoot; // check failsafe before returning the shooting direction
        }
        int edgeDodge = leaveEdges(me, border, 25);
        if (edgeDodge < 25) {
            return edgeDodge;} // needs to dodge edge, then dodge edge, priority 1

        empty = findEmpty(me, liveBots, deadBots);
        int[] mypos = {(int)me.getX(), (int)me.getY()};
        BotInfo closestDead = findClosestBot(me, deadBots, 40);
        int moveToTarget = moveToTarget(mypos, empty, me, closestDead);
        if (moveToTarget < 26) return moveToTarget;
        if(canShoot(me, shotOK, 15) && me.getBulletsLeft()>10) { // if there is nothing to shoot at, then spray the entire area with bullets, priority 3
            if(shootDirection>8){ // loop between all the shooting directions 5-8 and spray fire in all directions
                shootDirection=5;
            } return shootDirection++;
        }
        return BattleBotArena.SEND_MESSAGE; // if no actions are required, taunt enemy, priority 4
    }
    /**
     * Determines the direction to move so that the bot is away from the edges and cannot get cornered easily
     * @param me A BotInfo object with all publicly available info about this Bot
     * @param offset int, distance from the edge that is considered safe
     * @param failValue int, value returned when no need to leave edge
     * @return int, direction to move
     * @return int, return failValue if no action is required
     */
    public int leaveEdges(BotInfo me, int offset, int failValue) {
        // check each border to see if you are far away enough 
        if (me.getX() < offset) return BattleBotArena.RIGHT;
        if (me.getY() < offset) return BattleBotArena.DOWN; 
        if (me.getY() + (Bot.RADIUS * 2) > (BattleBotArena.BOTTOM_EDGE - offset)) return BattleBotArena.UP;
        if (me.getX() + (Bot.RADIUS * 2) > (BattleBotArena.RIGHT_EDGE - offset)) return BattleBotArena.LEFT;
        return failValue; // if you are in the range, then return no movement required
    }
    /**
     * Find the closest bot that is in the range of the bullet to shoot at. 
     * @param me A BotInfo object with all publicly available info about this Bot
     * @param bots An array of BotInfo objects for the other Bots currently in play
     * @return A BotInfo object with all publicly available info about the closest Bot
     * @return return null if no bot is detected 
     */
    public BotInfo findClosestBot(BotInfo me, BotInfo[] bots, int extraBorder) {
        if (bots.length < 1) return null; // leave if no bots in field
        
        BotInfo closestX = bots[0]; // initialize current closest bot in the x direction
        BotInfo closestY = bots[0]; // initialize current closest bot in the y direction
        double minDistX = BattleBotArena.RIGHT_EDGE; // initialize current distance closest bot in the x direction
        double minDistY = BattleBotArena.BOTTOM_EDGE; // initialize current distance closest bot in the y direction
        // extraborder = an offset value so you can shoot enemies before they are directly in range 
        for (BotInfo bot : bots) {
            if (checkBotInRange(me.getX(), bot.getX(), extraBorder)) { // bottom or top
                if (Math.abs((me.getY()+Bot.RADIUS) - (bot.getY()+Bot.RADIUS)) < minDistX) { // check if distance is smallest
                    minDistX = Math.abs((me.getY()+Bot.RADIUS) - (bot.getY()+Bot.RADIUS)); // set to distance
                    closestX = bot; // set to closest bot
                }
            } else if (checkBotInRange(me.getY(), bot.getY(), extraBorder)) { // left or right
                if (Math.abs((me.getX()+Bot.RADIUS) - (bot.getX()+Bot.RADIUS)) < minDistY) {
                    minDistY = Math.abs((me.getX()+Bot.RADIUS) - (bot.getX()+Bot.RADIUS)); // set to distance
                    closestY = bot; // set to closest bot
                }
            }
        }
        if (Math.min(minDistX, minDistY) >= 700) {return null;} // if no bots in range, or any other conditions unsatisified, then return
        return (minDistX < minDistY ? closestX : closestY); // return bot with closest distance
    }
    /**
     * checks if bot is in range, that is directly left, right, up or down of the bot
     * @param me double, first value to check with
     * @param bot double, second value to check if in range 
     * @param extraBorder int, an added border to include in the range of checking
     * @return boolean, true if in range of bot
     */
    public boolean checkBotInRange(double me, double bot, int extraBorder){
        return me+Bot.RADIUS > bot - extraBorder && me+Bot.RADIUS < (bot + (Bot.RADIUS * 2) + extraBorder); // checks if in the range to shoot. helps with repitition.
    }
    /**
     * figures out which direction to shoot in.
     * @param bot A BotInfo object with all publicly available info about bot to get direction against
     * @param me A BotInfo object with all publicly available info about this Bot
     * @param delay int, the delay (in ticks) to run the shooting
     * @return action to shoot in a certain direction
     * @return a failsafe value of 26 in the case delay is true
     */
    public int getShootDirection(BotInfo bot, BotInfo me, boolean shotOK, int delay) { // assumes that bot is already in range 
        
            // top, bottom
            if (checkBotInRange(me.getX(), bot.getX(), 20)) {
                boolean[] decision = botTooClose(me.getY()+Bot.RADIUS,bot.getY()+Bot.RADIUS,100);
                if (!decision[0] && canShoot(me, shotOK, delay)) return decision[1]? BattleBotArena.FIREUP:BattleBotArena.FIREDOWN;
                if (decision[0]){
                    if(me.getY()+(Bot.RADIUS*2)<BattleBotArena.BOTTOM_EDGE-5 && me.getY()>BattleBotArena.TOP_EDGE+5) 
                        return decision[1]? BattleBotArena.DOWN:BattleBotArena.UP;
                    return me.getX()>bot.getX()? BattleBotArena.RIGHT:BattleBotArena.LEFT;
                }
            } else if (checkBotInRange(me.getY(), bot.getY(), 20)){
            // right, left
                boolean[] decision = botTooClose(me.getX()+Bot.RADIUS,bot.getX()+Bot.RADIUS,100);
                if (!decision[0] && canShoot(me, shotOK, delay)) return decision[1]? BattleBotArena.FIRELEFT:BattleBotArena.FIRERIGHT;
                if (decision[0]){
                    if(me.getX()+(Bot.RADIUS*2)<BattleBotArena.RIGHT_EDGE-5 && me.getX()>BattleBotArena.LEFT_EDGE+5)
                        return decision[1]? BattleBotArena.RIGHT:BattleBotArena.LEFT;
                    return me.getY()>bot.getY()? BattleBotArena.DOWN:BattleBotArena.UP;
                }
            }
            return 26;
    } 

    public boolean[] botTooClose(double pos1, double pos2, int distance){ //pos1 = me.getY() + Bot.RADIUS, pos2 = bot.getY()
        boolean[] decision = new boolean[2]; // 0: move or shoot 1: right/down or left/up
        decision[0] = Math.abs(pos2-pos1) < distance;
        decision[1] = pos2<pos1; //true
        return decision;
    }
    
    public boolean canShoot(BotInfo me, boolean shotOK, int delay){
        return (shotOK && me.getBulletsLeft()>0 && counter%delay ==0);
    }

    public int[][] findAllBots(BotInfo me, BotInfo[] liveBots, BotInfo[] deadBots){ // credit: Ricky taught me
        allBots = new BotInfo[liveBots.length+deadBots.length];
        for (int i = 0; i < liveBots.length; i++) allBots[i] = liveBots[i];
        for (int i = 0; i < deadBots.length; i++) allBots[i + liveBots.length] = deadBots[i];

        int[][] grid = new int[5][5]; //rows, columns
        for (int i = 0; i < allBots.length; i++) {
            //checkGrids:
            for (int j = 0; j < grid.length; j++) {
                for (int k = 0; k < grid[j].length; k++) {
                    if(
                        allBots[i].getX()+(Bot.RADIUS*2)<BattleBotArena.RIGHT_EDGE-border && allBots[i].getX()>BattleBotArena.LEFT_EDGE+border &&
                        allBots[i].getY()+(Bot.RADIUS*2)<BattleBotArena.BOTTOM_EDGE-border && allBots[i].getY()>BattleBotArena.TOP_EDGE+border
                    ){
                        if(allBots[i].getX()>((BattleBotArena.RIGHT_EDGE-BattleBotArena.LEFT_EDGE-(2*border))/5)*j +border && allBots[i].getX()+Bot.RADIUS<((BattleBotArena.RIGHT_EDGE-BattleBotArena.LEFT_EDGE-(2*border))/5)*(j+1) + border) {
                        if(allBots[i].getY()>((BattleBotArena.BOTTOM_EDGE-BattleBotArena.TOP_EDGE-(2*border))/5)*k +border && allBots[i].getY()+Bot.RADIUS<((BattleBotArena.BOTTOM_EDGE-BattleBotArena.TOP_EDGE-(2*border))/5)*(k+1) +border) {
                            grid[k][j]++;
                            //break checkGrids;
                            }
                        }
                    }
                }
            }
        }
        return grid;
    }
    
    public int[] findEmpty(BotInfo me,BotInfo[] liveBots,BotInfo[] deadBots){
        int[][] grid = findAllBots(me, liveBots, deadBots);
        int smallestVal = grid[0][0];
        int[] smallestPos = {0,0};
        for (int i = 1; i < grid.length-1; i++) {
            //for (int j = 1; j < grid[i].length-1; j++) {
            for (int j = grid[i].length-1; j > 1; j--) {
                if(grid[i][j]<smallestVal){
                    smallestVal = grid[i][j];
                    smallestPos[0] = j;
                    smallestPos[1] = i;
                }
            }
        }
        int[] pos = new int[2];
        pos[0] = (((BattleBotArena.RIGHT_EDGE-BattleBotArena.LEFT_EDGE-(2*border))*(2*smallestPos[0]+1))/10)+border;
        pos[1] = (((BattleBotArena.BOTTOM_EDGE-BattleBotArena.TOP_EDGE-(2*border))*(2*smallestPos[1]+1))/10)+border;
        return pos;
        // find center of the emptiest grid
    }

    public int moveToTarget(int[] mypos, int[] oppPos, BotInfo me, BotInfo closest){ //credit: Rebecca taught me
        int[] d = getDisplacement(mypos, oppPos);
        // int checkForObstacles = deadBotClose(me, closest, 50);
        // if(crossedObstacle<25){
        //     System.out.println(crossedObstacle);
        //     return crossedObstacle;
        // }
        boolean moveX = Math.abs(d[0])<Math.abs(d[1]); // true = horizontal, false = vertical
        if(moveX && Math.abs(d[0])<5) moveX=!moveX;
        if(!moveX && Math.abs(d[1])<5) moveX=!moveX;
        
        // //System.out.println(checkForObstacles);
        // if(checkForObstacles==2) moveX=false;
        // if (checkForObstacles==1) moveX=true;
        // //System.out.println(moveX);
        
        if(Math.abs(d[0])+Math.abs(d[1]) <30) return 26;
        if(moveX)return d[0]<0?BattleBotArena.LEFT : BattleBotArena.RIGHT;
        return d[1]<0?BattleBotArena.UP:BattleBotArena.DOWN;
    }

    public int[] getDisplacement(int[] pos1, int[] pos2){
        int[] dist = {pos2[0]-pos1[0], pos2[1]-pos1[1]};
        return dist;
    }

    public int deadBotClose(BotInfo me, BotInfo closest, int distance){ // 0 = not too close, 1 = vertical, 2 = horizontal
        if(closest==null) return 0;
        boolean tooClose = (Math.abs(closest.getX()+Bot.RADIUS-(me.getX()+Bot.RADIUS)) + Math.abs(closest.getY()+Bot.RADIUS-(me.getY()+Bot.RADIUS))) < distance;
        if(tooClose) {
            if(checkBotInRange(me.getX(), closest.getX(), Bot.RADIUS)){
                //crossedObstacle = (closest.getX()+Bot.RADIUS-(me.getX()+Bot.RADIUS)) > 0?BattleBotArena.LEFT : BattleBotArena.RIGHT;
                crossedObstacle = BattleBotArena.LEFT;
                return 1;
            }
            //else if(checkBotInRange(me.getY(), closest.getY(), Bot.RADIUS+10)){
                //crossedObstacle = (closest.getY()-me.getY()) > 0?BattleBotArena.UP:BattleBotArena.DOWN;
            else if(me.getY()+(Bot.RADIUS*2)>closest.getY()){
                crossedObstacle = BattleBotArena.UP;
                return 2;
            }
            // else crossedObstacle = 25;
        } else {
            crossedObstacle = 25;
        }
        return 0;
    }

    @Override
    public void draw(Graphics g, int x, int y) {
        g.drawImage(image, x, y, Bot.RADIUS * 2, Bot.RADIUS * 2, null);
        //if(empty!=null) g.drawImage(image, empty[0]-Bot.RADIUS, empty[1]-Bot.RADIUS, Bot.RADIUS * 2, Bot.RADIUS * 2, null);
    }
    @Override
    public String getName() {
        return "Aravi";
    }
    @Override
    public String getTeamName() {
        return "number 1";
    }
    @Override
    public String outgoingMessage() {
        return "Nah Id win";
    }
    @Override
    public void incomingMessage(int botNum, String msg) {
    }
    @Override
    public String[] imageNames() {
        String[] images = {"gojo.jpg"};
        return images;
    }
    @Override
    public void loadedImages(Image[] images) {
        image = images[0];
    }
}
