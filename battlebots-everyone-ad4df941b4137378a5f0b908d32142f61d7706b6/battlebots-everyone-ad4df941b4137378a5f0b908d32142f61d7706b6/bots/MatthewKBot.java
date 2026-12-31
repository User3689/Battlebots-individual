package bots;

import java.awt.Graphics;
import java.awt.Image;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;

import arena.BattleBotArena;
import arena.BotInfo;
import arena.Bullet;
//hastset and faster sorting
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
//Writing and reading files for Neurons
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
//NNUE
import bots.Mattomizer_NNUE;

public class MatthewKBot extends Bot {
    private String msg = null;
    private int[] options;
    private int minMoveIn;
    private int maxMoveIn;
    private double lowestManhattan;
    private double manHattanDistance;
    //distances from edges
    double distFromTop;
    double distFromBottom;
    double distFromRight;
    double distFromLeft;
    double[] edgeCase;
    //Bot id target number
    private double targetBot;
    private int move;
    private float avgScore;
    private float lastScore;
    private double moveDx;
    private double moveDy;
    //information about the arena for the robot
    private int bulletsLeft;
    private double[][] dangerBullets;
    //0: x, 1: y, 2: dx, 3: dy, 4: distance squared, 5: ammo remaining
    private double[][] dangerBots;
    private double[][] targetBots;
    private double[][] graves;
    private Mattomizer_NNUE nnue;


    BotHelper helper = new BotHelper();
    Image current, up, down, right, left;
    public MatthewKBot(){
        nnue = new Mattomizer_NNUE(1, 0.01);
        lastScore = 0;
        avgScore = nnue.getAvgScore();
    }
    @Override
    public void newRound() {
        if(nnue.getScore() - lastScore > avgScore){
            nnue.setNumAdds(15);
        }
        move = 9;
        //set a neuron to control a judgemental danger radius
        maxMoveIn = 30;
        minMoveIn = 20;
        lastScore = nnue.getScore();
        avgScore = nnue.getAvgScore();
    }

    @Override
    public int getMove(BotInfo me, boolean shotOK, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets) {
        //First lets determine our legal options
        //1:up, 2:down, 3:left, 4:right
        nnue.setScore((float)me.getScore());
        move = 9;
        options = (shotOK) ? new int[] {1,2,3,4,5,6,7,8,9} : new int[] {1,2,3,4,5};
        //Grab information from the arena before making decisions
        dangerBullets = getBulletsInRadius(100, me, bullets); //bullets in small territory
        dangerBots = getBotsInRadius(100, me, liveBots); //bots in small territory
        targetBots = getBotsInRadius(200, me, liveBots); //bots in big teritory
        graves = getBotsInRadius(10000, me, deadBots);
        //Edges
        distFromLeft = Math.abs(getX(me) - BattleBotArena.LEFT_EDGE)-RADIUS;
        distFromRight = Math.abs(getX(me)+RADIUS - BattleBotArena.RIGHT_EDGE);
        distFromTop = Math.abs(getY(me) - BattleBotArena.TOP_EDGE)-RADIUS;
        distFromBottom = Math.abs(getY(me)+RADIUS - BattleBotArena.BOTTOM_EDGE);
        /*
         * Prioritize defence before offence.
         * 
         * This holds logic to dudge bullets as best as possible.
         */
        for(int i = 0; i < dangerBullets.length; i++){
            if(inHitPath(dangerBullets[i][2],dangerBullets[i][3],dangerBullets[i][4],dangerBullets[i][5])){
                //Once determined that the robot will die if it doesn't move, calculate the minimum distance needed to move
                if (dangerBullets[i][4]!=0) {
                    //moving horizontally so move vertically to dodge
                    options = removeOptions(options,3,4,5,6,7,8,9);
                    //move up if bullet is lower and down if bullet is higher. Except for if on edge. Change to edge and deadbots
                    moveDx = 0;
                    moveDy = (dangerBullets[i][2]>=0)? RADIUS - dangerBullets[i][2]: -1*RADIUS - dangerBullets[i][2];
                    options = (dangerBullets[i][3]>0)? removeOptions(options,2) : removeOptions(options,1);
                    move = options[(int)System.currentTimeMillis() % options.length];
                    //fix and correct for obsticalsw
                    move = makeMove(move,moveDx,moveDy);
                    return(move);
                } else if(dangerBullets[i][5]!=0){
                    options = removeOptions(options,1,2,5,6,7,8,9);
                    //move left if bullet is more right. right if bullet is more left. Except for if on edge. Change to edge and deadbots # if bullet between bot and blocking. 2 if bot between bullet and blocking
                    moveDx = (dangerBullets[i][2]>=0)? RADIUS - dangerBullets[i][2]: -1*RADIUS-dangerBullets[i][2];
                    moveDy = 0;
                    options = (dangerBullets[i][2]>=0)? removeOptions(options,4) : removeOptions(options,3);
                    move = options[(int)System.currentTimeMillis() % options.length];
                    //fix and correct for obsticals
                    move = makeMove(move,moveDx,moveDy);
                    return(move);
                }
            }
        }
        /*
         * Two territories: 
         *      Danger:
         *          - same as bullet dangerzone
         *          - The bot will go for the other bot out of self defence
         *          - Will go after dangerous bot if ammo count is greater than 4
         *      Offence:
         *          - Has a bigger radius to target bots. Will only trigger if there is enough ammo (to be determined);
         */

        if(bulletsLeft >= 0 && bulletsLeft <= 8){
            if(dangerBots.length >= 1){
                //run from a targetBot and shoot if it gets in distance.
                for(int i = 0; i < dangerBots.length;i++){
                    if(shotOK){
                        
                    }else{

                    }
                }
            }
        }else if(bulletsLeft >= 9){
            if(targetBots.length >= 1){
                //pathfind to the nearest accesable bot.
                //find any deadbots in the way
                lowestManhattan = 9999;

                for(int i = 0; i<targetBots.length;i++){
                    manHattanDistance = Math.abs(targetBots[i][2])+Math.abs(targetBots[i][3]);
                    if (manHattanDistance <= lowestManhattan) {
                        lowestManhattan = manHattanDistance;
                        targetBot = i;
                    }
                }
                //shoot at the bot if possible
                if(inShootingDist(targetBots[(int)targetBot][2],targetBots[(int)targetBot][3])){
                    move = shootBot(targetBots[(int)targetBot]);
                }
            }
        }
        return(move);
    }


    //Corrections for the bot when moving in the path of the obsticals
    private int makeMove(int givenMove, double givenMoveDx, double givenMoveDy){
        int[] availableMoves = {1,2,3,4};
        int retMove = givenMove;

        double intendedDx = 0;
        double intendedDy = 0;
        
        // Adjust intended direction based on givenMove
        switch (givenMove) {
            case 1: intendedDy = -BattleBotArena.BOT_SPEED; break;
            case 2: intendedDy = BattleBotArena.BOT_SPEED; break;
            case 3: intendedDx = -BattleBotArena.BOT_SPEED; break;
            case 4: intendedDx = BattleBotArena.BOT_SPEED; break;
        }

         // Check if graves are in the path and block movement
        boolean graveInPath = false;
        for (int i = 0; i < graves.length; i++) {
            if (Math.abs(graves[i][3]) + RADIUS > Math.abs(givenMoveDy) && 
                graves[i][3] * intendedDy > 0) {
                graveInPath = true;
                break;
            }
            if (Math.abs(graves[i][2]) + RADIUS > Math.abs(givenMoveDx) && 
                graves[i][2] * intendedDx > 0) {
                graveInPath = true;
                break;
            }
        }

        // Check if the edge of the board is too close in the chosen direction
        boolean edgeInPath = false;
        switch (givenMove) {
            case 1: edgeInPath = distFromTop <= Math.abs(givenMoveDy); break;
            case 2: edgeInPath = distFromBottom <= Math.abs(givenMoveDy); break;
            case 3: edgeInPath = distFromLeft <= Math.abs(givenMoveDx); break;
            case 4: edgeInPath = distFromRight <= Math.abs(givenMoveDx); break;
        }

        // If there's a grave in the chosen path, move in the opposite direction
        if (graveInPath||edgeInPath) {
            retMove = oppositeDirectionOfMove(givenMove);
        }
        return(retMove);
    }

    private int shootBot(double[] givenTargetBot){
        int shotDir;
        if(Math.abs(givenTargetBot[2]) < RADIUS){
            shotDir = (givenTargetBot[3] > 0)? 6: 5;
        }else if(Math.abs(givenTargetBot[3]) < RADIUS){
            shotDir = (givenTargetBot[2] > 0)? 8: 7;
        }else{
            shotDir = 0;
        }
        return(shotDir);
    }


    
    private boolean inShootingDist(double dx, double dy){
        //replace with neurons
        if(Math.abs(dx) <= 100 || Math.abs(dy) <= 100){
            return(true);
        }else{
            return(false);
        } // change later when you finish this function.
    }

    /**
     * <b>inNoDodgeZone</b>
     * 
     * This funciton determines if a bullet and bot are in a configuration such that it's impossible for the bot to escape the bullet
     * 
     * This function can be used both on offence and defence.
     *      On defence (main use):
     *          Used to determine if mattomizer is going to die.
     * 
     *      On offence (side use):
     *          Can be used to determine if shooting a bullet will result in a guarenteed kill.
     * 
     * @param dieX The x position of the bot about to die
     * @param dieY The y position of the bot about to die
     * @param killerX The X posiiton of the bullet / bot about to kill
     * @param killerY The y position of the bullet / bot about to kill
     * 
     * @return screwed
     */
    private boolean inNoDodgeZone(double dieX, double dieY, double killerX, double killerY){
        boolean screwed;
        screwed = true;
        return(screwed);
    }
    
    private int[] removeOptions(int[] givenOptions, int... optionsToRemove) {
        //Use hashset for O(1) lookups to check if option should be removed
        HashSet<Integer> toRemoveSet = new HashSet<>();
        for(int opt:optionsToRemove){
            toRemoveSet.add(opt);
        }
        // Create a list to hold the new options
        ArrayList<Integer> newArr = new ArrayList<>(givenOptions.length);
        //add those not in the hashset to arraylist
        for(int opt: givenOptions){
            if(!toRemoveSet.contains(opt)){
                newArr.add(opt);
            }
        }
        //convert to int array
        int[] retArr = new int[newArr.size()];
        for(int i=0;i<newArr.size();i++){
            retArr[i] = newArr.get(i);
        }
        return(retArr);
    }

    private void printArr(int[] arr){
        for(int i=0;i<arr.length;i++){
            System.out.print(arr[i] + " ");
        }
        //System.out.println();
    }
    /**
     * Gets all bots in a given radius.
     * Works for both alive and dead bots.
     * 
     * @param givenRadius input a radius to search for the bots
     * @param me mattomizer bot
     * @param bots all bots
     * @return Any bots in the given radius.
     */
    private double[][] getBotsInRadius(int givenRadius, BotInfo me, BotInfo[] bots){
        int count = 0;
        double[][]botsInRadius = new double[bots.length][7];
        //set a few variables for quick execution
        double radiusSquared = givenRadius*givenRadius;
        double meX = getX(me);
        double meY = getY(me);

        for(BotInfo bot: bots){
            if(bot.getBotNumber() != me.getBotNumber()){
                double botX = bot.getX() + RADIUS;
                double botY = bot.getY() + RADIUS;
                double dx = botX - meX;
                double dy = botY - meY;
                double distanceSquared = dx*dx+dy*dy; 
                if(distanceSquared <= radiusSquared){
                    double ammoRemaining = (double)bot.getBulletsLeft();
                    botsInRadius[count++] = new double[]{botX,botY,dx,dy,distanceSquared,ammoRemaining,bot.getBotNumber()};
                }

            }
        }
        botsInRadius = Arrays.copyOf(botsInRadius, count);
        Arrays.sort(botsInRadius, Comparator.comparingDouble(bot -> bot[4]));
        return(botsInRadius);
    }
    /**
     * Gets all bullets headed towards the bot in the given radius.
     * 
     * 
     * @param givenRadius The radius of the dangerzone
     * @param me The mattomizer robot
     * @param bullets All bullets in the map
     * @return All bullets in the given radius with their characteristics.
     */
    private double[][] getBulletsInRadius(int givenRadius, BotInfo me, Bullet[] bullets){
        int count = 0;
        double[][]bulletsInRadius = new double[bullets.length][7];

        double radiusSquared = givenRadius*givenRadius;
        double meX = getX(me);
        double meY = getY(me);

        for(Bullet bullet : bullets){
            double buX = bullet.getX();
            double buY = bullet.getY();
            double dx = buX - meX;
            double dy = buY - meY;
            double sx = bullet.getXSpeed();
            double sy = bullet.getYSpeed();
            double nextDx = dx+sx;
            double nextDy = dy+sy;
            //Save processor time
            double distanceSquared = dx*dx+dy*dy;
            if(distanceSquared<=radiusSquared && (Math.abs(dx) > Math.abs(nextDx) || Math.abs(dy) > Math.abs(nextDy))){

                bulletsInRadius[count++] = new double[]{buX,buY,dx,dy,sx,sy,distanceSquared};
            }
        }
        bulletsInRadius = Arrays.copyOf(bulletsInRadius, count);
        Arrays.sort(bulletsInRadius, Comparator.comparingDouble(bullet -> bullet[6]));
        return(bulletsInRadius);
    }
    /**
     * Determines if a bullet is on track to hit the bot or not
     * Receive opposite axis velocity and delta d
     * 
     * @param givenBulletDx
     * @param givenBulletDy
     * @param givenSpeedX
     * @param givenSpeedY
     * @return true if the bullet is going to hit the bot. False if otherwise
     */
    private boolean inHitPath(double givenBulletDx, double givenBulletDy, double givenSpeedX, double givenSpeedY){
        if(Math.abs(givenBulletDx) < RADIUS && givenSpeedY!=0){
            return(true);
        }else if(Math.abs(givenBulletDy) < RADIUS && givenSpeedX!=0){
            return(true);
        }else{
            return(false);
        }
    }


    private void print2dArr(double[][] arr){
        for(int i = 0;i<arr.length;i++){
            for(int j = 0;j<arr[i].length;j++){
                System.out.print(arr[i][j] + '_');
            }
            //System.out.println();
        }
    }

    private double getX(BotInfo me){
        return(me.getX()+RADIUS);
    }
    private double getY(BotInfo me){
        return(me.getY()+RADIUS);
    }

    private int oppositeDirectionOfMove(int givenMove){
        if(givenMove%2 == 0){
            return(givenMove - 1);            
        }else{
            return(givenMove + 1);
        }
    }

    



    //*******************************************************************************************************************************
    @Override
    public void draw(Graphics g, int x, int y) {
    if (current != null)
        g.drawImage(current, x, y, Bot.RADIUS * 2, Bot.RADIUS * 2, null);  // Drawing the resized image
    else {
        g.setColor(Color.lightGray);
        g.fillOval(x, y, Bot.RADIUS * 2, Bot.RADIUS * 2);
    }
}

    @Override
    public String getName() {
        // TODO Auto-generated method stub
        String name = "Mattomizer";
        return name;
    }

    @Override
    public String getTeamName() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public String outgoingMessage() {
        String x = msg;
		msg = null;
		return x;
    }

    @Override
    public void incomingMessage(int botNum, String msg) {
        // TODO Auto-generated method stub
    }

    @Override
    public String[] imageNames() {
        String[] paths = {"mattomizer-removebg-preview.png", "mattomizer-removebg-preview.png", "mattomizer-removebg-preview.png", "mattomizer-removebg-preview.png"};
        return paths;
    }

    @Override
    public void loadedImages(Image[] images) {
        if (images != null)
        {
            if (images.length > 0)
                up = images[0];
            if (images.length > 1)
                down = images[1];
            if (images.length > 2)
                right = images[2];
            if (images.length > 3)
                left = images[3];
            if (images.length > 4)
                // Resize the new image to fit the bot's radius
                current = images[4].getScaledInstance(Bot.RADIUS*2, Bot.RADIUS*2, Image.SCALE_SMOOTH);
            else
                current = up; // Default to up if not loaded
        }
    }
    
}