package bots;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;

import arena.BattleBotArena;
import arena.BotInfo;
import arena.Bullet;

import java.util.*;

class Node implements Comparable<Node> {
    int x, y;
    double gCost, hCost;
    Node parent;

    Node(int x, int y) {
        this.x = x;
        this.y = y;
        this.gCost = 0;
        this.hCost = 0;
        this.parent = null;
    }

    double getFCost() {
        return gCost + hCost;
    }

    public int compareTo(Node other) {
        return Double.compare(this.getFCost(), other.getFCost());
    }
}

/**
 * The bot is written by Rick Liu.
 *
 * @author Rick Liu
 * @version 1.3 (Oct 14, 2024)
 */
public class RickBot extends Bot {

	/**
	 * My name
	 */
	String name;
	/**
	 * My next message or null if nothing to say
	 */
	String nextMessage = null;
	/**
	 * Array of happy drone messages
	 */
	private String[] messages = {"You're all done.", "I love Mr. Brooks."};
	/**
	 * Image for drawing
	 */
	Image up, down, left, right, current;
	/**
	 * Current move
	 */
	private int move = BattleBotArena.UP;
	/**
	 * My last location - used for detecting when I am stuck
	 */
	private double x, y;
    /**
     * The width of arena
     */
    private final int ARENA_WIDTH = BattleBotArena.RIGHT_EDGE-BattleBotArena.LEFT_EDGE;
    /**
     * The height of arena
     */
    private final int ARENA_HEIGHT = BattleBotArena.BOTTOM_EDGE-BattleBotArena.TOP_EDGE;
    /**
     * Width of detection
     */
    private final int LENGTH_OF_DETECTION = ARENA_WIDTH/5;
    /**
     * Fake Infinite Number
     */
    private final int INF = 0x3f3f3f3f;
    /**
     * Avoid consecutive shots
     */
    // TODO: CHANGE TO 10
    private final int MAX_SHOOT_CNT = 10;
    private int shootCnt = MAX_SHOOT_CNT;
    private final int MAX_CHANGE_TARGET_CNT = 100;
    private int changeTargetCnt = 0;
    /**
     * threaten range
     */
    private final int THREATEN_RANGE = 14;
    private final int BULLET_DETECTION_WIDTH = 9;
    /**
     * Grid, length of 10
     * 0 for clear
     * 1 for self
     * 2 for enemy live bots
     * 3 for dead enemy bots
     * 4 for horizontal bullets
     * 5 for vertical bullets
     * 8 for targeting tomb
     */
    private int[][] grid = new int[200][140];
    // corresponding to BattleBotArena's UP, DOWN, LEFT, RIGHT
    private final int[] dx = new int[]{0,0,-1,1};
    private final int[] dy = new int[]{-1,1,0,0};
    private BotHelper helper = new BotHelper();
    private List<Node> myPath;
    private String targetName, tombName;
    private int spawnTime = 0;
    private boolean dodgingBullets = false;
    private int tombX, tombY;
    private ArrayList<String> notValidTombStones = new ArrayList<>();
	/**
	 * Draw the current Drone image
	 */
	public void draw(Graphics g, int x, int y) {
		g.drawImage(current, x, y, Bot.RADIUS*2, Bot.RADIUS*2, null);
	}
    
    public void initGrid(BotInfo me, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets) {
        // initialize
        for(int i = 0; i < grid.length; i++)
            for(int j = 0; j < grid[0].length; j++)
                grid[i][j] = 0;
        // live bots, 7*7
        for(BotInfo bot : liveBots) {
            int nx = (int)(bot.getX()/5);
            int ny = (int)(bot.getY()/5);
            for(int i = nx-3; i <= nx+3; i++) {
                for(int j = ny-3; j <= ny+3; j++) {
                    if(i < 0 || i >= grid.length || j < 0 || j >= grid[0].length) continue;
                    grid[i][j] = 2;
                }
            }
        }
        // dead bots
        for(BotInfo bot : deadBots) {
            // if(bot.getName().equals(tombName)) continue;
            int nx = (int)(bot.getX()/5);
            int ny = (int)(bot.getY()/5);
            for(int i = nx-3; i <= nx+3; i++) {
                for(int j = ny-3; j <= ny+3; j++) {
                    if(i < 0 || i >= grid.length || j < 0 || j >= grid[0].length) continue;
                    grid[i][j] = bot.getName().equals(tombName)?8:3;
                }
            }
        }
        // bullets
        for(Bullet newBullet : bullets) {
            int nx = (int)(newBullet.getX()/5);
            int ny = (int)(newBullet.getY()/5);
            // threatening area has a length of THREATEN_RANGE
            for(int i = 0; i < THREATEN_RANGE; i++) {
                if(nx < 0 || nx >= grid.length || ny < 0 || ny >= grid[0].length) continue;
                if(Math.abs(newBullet.getXSpeed()) != 0) {
                    // move horizontally
                    for(int deltaY = -BULLET_DETECTION_WIDTH/2-2; deltaY <= BULLET_DETECTION_WIDTH/2-2; deltaY++) {
                        int newY = ny+deltaY;
                        if(newY < 0 || newY >= grid[0].length) continue;
                        grid[nx][newY] = 4;
                    }
                    if(newBullet.getXSpeed() > 0) nx++;
                    else nx--;
                } else {
                    // move vertically
                    for(int deltaX = -BULLET_DETECTION_WIDTH/2-2; deltaX <= BULLET_DETECTION_WIDTH/2-2; deltaX++) {
                        int newX = nx+deltaX;
                        if(newX < 0 || newX >= grid.length) continue;
                        grid[newX][ny] = 5;
                    }
                    if(newBullet.getYSpeed() > 0) ny++;
                    else ny--;
                }
            }
        }
        // self
        // int mx = (int)(me.getX()/10);
        // int my = (int)(me.getY()/10);
        // grid[mx][my] = 1;
    }
    
    public List<Node> findFinalPath(Node nd) {
        List<Node> path = new ArrayList<>();
        while(nd != null) {
            path.add(nd);
            nd = nd.parent;
        }
        // change to start to end
        Collections.reverse(path);
        // System.out.println("FOUND!!! Length of "+path.size());
        if(!path.isEmpty())
            path.remove(0);
        // System.out.println("list size:" + path.size());
        return path;
    }
    // returns only the grid location, needs to be converted to actual location
    public List<Node> AStarFindPath(int startX, int startY, int endX, int endY) {
        // for(int i = 0; i < grid.length; i++) {
        //     for(int j = 0; j < grid[0].length; j++) {
        //         if(grid[i][j] != 0)
        //             System.out.print(grid[i][j]+" ");
        //         else
        //             System.out.print("  ");
        //     }
        //     System.out.println();
        // }
        // System.out.println("Start: "+startX+" "+startY);
        // System.out.println("End: "+endX+" "+endY);

        // Special detection if stuck in bullets
        if(grid[startX][startY] == 4 || grid[startX][startY] == 5) {
            int newTargetX = endX, newTargetY = endY, tmpX = startX, tmpY = startY;
            dodgingBullets = true;
            if(grid[startX][startY] == 4) {
                // horizontal
                newTargetX = startX;
                for(int i = 1; i < 11; i++) {
                    int delta = i%2==1?i:-i;
                    tmpY += delta;
                    if(tmpY >= grid[0].length || tmpY < 0) continue;
                    if(grid[startX][tmpY] == 0) {
                        newTargetY = tmpY;
                        break;
                    }
                }
                // stuck by bots / dead bodies
                if(newTargetY-startY > 0) {
                    for(int i = 0; i < 7; i++) {
                        if((newTargetY+i < 0 || newTargetY+i >= grid[0].length) || grid[newTargetX][newTargetY+i] != 0) {
                            newTargetY = startY-1;
                        }
                    }
                } else {
                    for(int i = 0; i < 7; i++) {
                        if((newTargetY-i < 0 || newTargetY-i >= grid[0].length) || grid[newTargetX][newTargetY-i] != 0) {
                            newTargetY = startY+1;
                        }
                    }
                }
            } else {
                // vertical
                newTargetY = startY;
                for(int i = 1; i < 11; i++) {
                    int delta = i%2==1?i:-i;
                    tmpX += delta;
                    if(tmpX >= grid.length || tmpX < 0) continue;
                    if(grid[tmpX][startY] == 0) {
                        newTargetX = tmpX;
                        break;
                    }
                }
                // stuck by bots / dead bodies
                if(newTargetX-startX > 0) {
                    for(int i = 0; i < 7; i++) {
                        if((newTargetX+i < 0 || newTargetX+i >= grid.length) || grid[newTargetX+i][newTargetY] != 0) {
                            newTargetX = startX-1;
                        }
                    }
                } else {
                    for(int i = 0; i < 7; i++) {
                        if((newTargetX-i < 0 || newTargetX-i >= grid.length) || grid[newTargetX-i][newTargetY] != 0) {
                            newTargetX = startX+1;
                        }
                    }
                }
            }
            if(newTargetX != endX || newTargetY != endY) {
                List<Node> returnList = new ArrayList<Node>();
                returnList.add(new Node(newTargetX, newTargetY));
                return returnList;
            }
        } else dodgingBullets = false;
        
        int loopTime = 0;
        PriorityQueue<Node> pq = new PriorityQueue<>();
        // initialize
        boolean[][] vis = new boolean[grid.length][grid[0].length];
        Node startNode = new Node(startX, startY);
        pq.add(startNode);
        // impossible
        if(tombName == null && (Math.abs(startY-endY) < THREATEN_RANGE*2 && Math.abs(startX-endX) < THREATEN_RANGE*2)) {
            // System.out.println("IMPOSSIBLE");
            List<Node> returnList = new ArrayList<Node>();
            return returnList;
        }
            
        
        while(!pq.isEmpty()) {
            loopTime++;
            if(loopTime >= 5000) {
                // System.out.println("OVERHEAT");
                List<Node> returnList = new ArrayList<Node>();
                return returnList;
            }
            // System.out.println("loop against "+targetName);
            // System.out.println("new pq");
            // for(Node a : pq) {
            //     System.out.println(a.x+" "+a.y);
            // }
            Node cur = pq.poll();
            // if get to target
            boolean atTarget = false;
            if(tombName == null && ((cur.x == endX && Math.abs(cur.y-endY) < THREATEN_RANGE*2) || (cur.y == endY && Math.abs(cur.x-endX) < THREATEN_RANGE*2))) atTarget = true;
            if(tombName != null && cur.x == endX && cur.y == endY) atTarget = true;
            if(atTarget) {
                // System.out.println("loopTime: "+loopTime);
                return findFinalPath(cur);
            }
            vis[cur.x][cur.y] = true;
            // traverse 4 directions
            for(int i = 0; i < 4; i++) {
                int nx = cur.x+dx[i];
                int ny = cur.y+dy[i];
                // in grid, not visited, not a obstacle
                boolean hasObstacle = false, outOfBound = false;
                for(int ii = nx-3; ii <= nx+3; ii++)
                    for(int jj = ny-3; jj <= ny+3; jj++) {
                        if(ii < 0 || ii >= grid.length || jj < 0 || jj >= grid[0].length) {
                            outOfBound = true;
                            continue;
                        }
                        if(grid[ii][jj] != 0 && grid[ii][jj] != 1 && grid[ii][jj] != 8)
                            hasObstacle = true;
                    }
                if(!outOfBound && !vis[nx][ny] && !hasObstacle) {
                    Node nxt = new Node(nx,ny);
                    double newGCost = cur.gCost+1;
                    if(!pq.contains(nxt) || newGCost < nxt.gCost) {
                        nxt.gCost = newGCost;
                        nxt.hCost = BotHelper.manhattanDist(nx, ny, endX, endY);
                        nxt.parent = cur;
                        if(!pq.contains(nxt)) pq.add(nxt);
                    }
                }
            }
        }
        List<Node> returnList = new ArrayList<Node>();
        return returnList;
    }
	
    public String findEnemy(BotInfo me, BotInfo[] liveBots) {
        try {
            BotInfo[] newBotInfo = Arrays.copyOf(liveBots, liveBots.length);
            BotInfo targetBot = helper.findClosest(me, newBotInfo);
            // System.out.println("Bot: "+newBotInfo.length);
            while(true) {
                double d = Math.sqrt(Math.pow(me.getX()-targetBot.getX(),2)+Math.pow(me.getY()-targetBot.getY(),2));
                if (d < Bot.RADIUS*2 || AStarFindPath((int)(me.getX()/5), (int)(me.getY()/5), (int)(targetBot.getX()/5), (int)(targetBot.getY()/5)).isEmpty()) {
                    // find next closest one
                    // TODO: Possible error
                    BotInfo[] newBotInfo2 = new BotInfo[newBotInfo.length-1];
                    int index = 0;
                    for(BotInfo bot : newBotInfo) {
                        if(Math.abs(bot.getX()-targetBot.getX()) < 1e-4 && Math.abs(bot.getY()-targetBot.getY()) < 1e-4) {
                            continue;
                        }
                        newBotInfo2[index] = bot;
                        index++;
                    }
                    newBotInfo = Arrays.copyOf(newBotInfo2, newBotInfo2.length);
                    targetBot = helper.findClosest(me, newBotInfo);
                } else {
                    break;
                }
            }
            return targetBot.getName();
        } catch (Exception e) {
            return helper.findClosest(me, liveBots).getName();
        }
    }

    public String findTomb(BotInfo me, BotInfo[] deadBots) {
        BotInfo[] newBotInfo = Arrays.copyOf(deadBots, deadBots.length);
        BotInfo targetTomb = helper.findClosest(me, newBotInfo);
        // System.out.println("Tomb: "+newBotInfo.length);
        while(true) {
            if (targetTomb.getBulletsLeft() <= 0 || AStarFindPath((int)(me.getX()/5), (int)(me.getY()/5), (int)(targetTomb.getX()/5), (int)(targetTomb.getY()/5)).isEmpty()) {
                // find next closest one
                BotInfo[] newBotInfo2 = new BotInfo[newBotInfo.length-1];
                int index = 0;
                for(BotInfo tomb : newBotInfo) {
                    if(Math.abs(tomb.getX()-targetTomb.getX()) < 1e-4 && Math.abs(tomb.getY()-targetTomb.getY()) < 1e-4) {
                        continue;
                    }
                    newBotInfo2[index] = tomb;
                    index++;
                }
                newBotInfo = Arrays.copyOf(newBotInfo2, newBotInfo2.length);
                targetTomb = helper.findClosest(me, newBotInfo);
            } else {
                break;
            }
        }
        // System.out.println("TargetTomb Bullets Left: "+targetTomb.getBulletsLeft());
        return targetTomb.getName();
    }
    
	/**
	 * Move in squares and fire every now and then.
	 */
	public int getMove(BotInfo me, boolean shotOK, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets) {
        // System.out.println(tombName);
        spawnTime++;
        try {
            if(shootCnt > 0) shootCnt--;
            if(changeTargetCnt > 0) changeTargetCnt--;
            // else, find path to go for enemy
            initGrid(me, liveBots, deadBots, bullets);
            // find target
            int targetX = -1, targetY = -1;
            int loopTime = 0;
            while(true) {
                loopTime++;
                if(loopTime > 100) {
                    // System.out.println("infinite loop");
                    break;
                }
                if(targetName == null || changeTargetCnt == 0) {
                // if(changeTargetCnt == 0) {
                    targetName = findEnemy(me, liveBots);
                    changeTargetCnt = MAX_CHANGE_TARGET_CNT;
                }
                for(BotInfo bot : liveBots) {
                    if(bot.getName().equals(targetName)) {
                        targetX = (int)(bot.getX()/5);
                        targetY = (int)(bot.getY()/5);
                        break;
                    }
                }
                if(targetX != -1) break;
                targetName = null;
            }
            if(me.getBulletsLeft() > 0) tombName = null;
            if(me.getBulletsLeft() == 0 && deadBots.length != 0 && tombName == null) {
                targetName = null;
                // find target
                tombX = -1;
                tombY = -1;
                while(true) {
                    if(tombName == null) {
                        tombName = findTomb(me, deadBots);
                    }
                    for(BotInfo bot : deadBots) {
                        if(bot.getName().equals(tombName)) {
                            tombX = (int)(bot.getX()/5);
                            tombY = (int)(bot.getY()/5);
                            break;
                        }
                    }
                    if(tombX != -1) break;
                    tombName = null;
                }
            }
            // find path
            int mx = (int)(me.getX()/5);
            int my = (int)(me.getY()/5);
            if(tombName == null) {
                myPath = AStarFindPath(mx,my,targetX,targetY);
                
                if(!dodgingBullets) {
                    // shoot if close && not dodging bullets
                    if(me.getBulletsLeft() > 0) {
                        BotInfo thisTarget = helper.findClosest(me, liveBots);
                        int thisTargetX = (int)(thisTarget.getX()/5);
                        int thisTargetY = (int)(thisTarget.getY()/5);
                        if(shootCnt == 0 && (Math.abs(mx-thisTargetX) <= 2 || Math.abs(my-thisTargetY) <= 2)) {
                            // running out of ammo
                            if(me.getBulletsLeft() == 1 && deadBots.length != 0) {
                                targetName = null;
                                // find target
                                tombX = -1;
                                tombY = -1;
                                while(true) {
                                    if(tombName == null) {
                                        tombName = findTomb(me, deadBots);
                                    }
                                    for(BotInfo bot : deadBots) {
                                        if(bot.getName().equals(tombName)) {
                                            tombX = (int)(bot.getX()/5);
                                            tombY = (int)(bot.getY()/5);
                                            break;
                                        }
                                    }
                                    if(tombX != -1) break;
                                    tombName = null;
                                }
                            } else tombName = null;
                            shootCnt = MAX_SHOOT_CNT;
                            if(Math.abs(mx-thisTargetX) <= 2) {
                                if(my < thisTargetY) return BattleBotArena.FIREDOWN;
                                return BattleBotArena.FIREUP;
                            } else {
                                if(mx < thisTargetX) return BattleBotArena.FIRERIGHT;
                                return BattleBotArena.FIRELEFT;
                            }
                        }

                        // Special detection if getting too close with enemy // helper.calcDistance(mx, my, targetX, targetY) < THREATEN_RANGE*2
                        // if((helper.calcDistance(mx, my, targetX, targetY) < THREATEN_RANGE*2 && (Math.abs(mx-targetX) <= 4 || Math.abs(my-targetY) <= 4))) {
                        if((Math.abs(mx-targetX) <= 4 && Math.abs(my-targetY) <= 4)) {
                            int bestIndex = -1;
                            double longestDistance = -1;
                            for(int i = 0; i < 4; i++) {
                                int nx = mx+dx[i];
                                int ny = my+dy[i];
                                if(nx < 0 || nx >= grid.length || ny < 0 || ny >= grid[0].length) continue;
                                if(grid[nx][ny] != 0) continue;
                                if(helper.calcDistance(nx, ny, targetX, targetY) > longestDistance) {
                                    longestDistance = helper.calcDistance(nx, ny, targetX, targetY);
                                    bestIndex = i;
                                }
                            }
                            myPath = new ArrayList<Node>();
                            myPath.add(new Node(mx+dx[bestIndex], my+dy[bestIndex]));
                        }
                    }
                }
                // System.out.println("new path targeting "+targetName+" with length "+myPath.size());
                // for (Node node : myPath) {
                //     System.out.println("Step: (" + node.x + ", " + node.y + ")");
                // }

                // then normal moving by A*
                if(!myPath.isEmpty()) {
                    int nxtX = myPath.get(0).x;
                    int nxtY = myPath.get(0).y;
                    if(mx < nxtX) return BattleBotArena.RIGHT;
                    else if(mx > nxtX) return BattleBotArena.LEFT;
                    else if(my < nxtY) return BattleBotArena.DOWN;
                    else if(my > nxtY) return BattleBotArena.UP;
                    else return BattleBotArena.SEND_MESSAGE;
                } else {
                    // System.out.println("NO PATH!");
                }
            } else if(deadBots.length != 0){
                initGrid(me, liveBots, deadBots, bullets);
                myPath = AStarFindPath(mx, my, tombX, tombY);
                // System.out.println("new path targeting tomb "+tombName);
                // System.out.println("Init Loc: "+mx+" "+my);
                // for (Node node : myPath) {
                //     System.out.println("Step: (" + node.x + ", " + node.y + ")");
                // }
                if(!myPath.isEmpty()) {
                    // System.out.println("MOVING");
                    int nxtX = myPath.get(0).x;
                    int nxtY = myPath.get(0).y;
                    if(mx < nxtX) return BattleBotArena.RIGHT;
                    else if(mx > nxtX) return BattleBotArena.LEFT;
                    else if(my < nxtY) return BattleBotArena.DOWN;
                    else if(my > nxtY) return BattleBotArena.UP;
                    else return BattleBotArena.SEND_MESSAGE;
                } else {
                    notValidTombStones.add(tombName);
                }
            }
            // System.out.println("NOTHING TO DO!");
            // return BattleBotArena.SEND_MESSAGE;
            for(int i = 0; i < 4; i++) {
                boolean canGo = true;
                for(int t = 1; t <= 3; t++) {
                    mx += dx[i];
                    my += dy[i];
                    if(grid[mx][my] != 0) {
                        canGo = false;
                        break;
                    }
                }
                if(canGo) {
                    if(i == 0) return BattleBotArena.UP;
                    if(i == 1) return BattleBotArena.DOWN;
                    if(i == 2) return BattleBotArena.LEFT;
                    return BattleBotArena.RIGHT;
                }
            }
            return BattleBotArena.SEND_MESSAGE;
        } catch(Exception e) {
            // hide errors

            // StackTraceElement[] stackTrace = e.getStackTrace();
            // System.out.println("An error occurred: " + e.getMessage());
            // if (stackTrace.length > 0) {
            //     StackTraceElement element = stackTrace[0];
            //     System.out.println("Error occurred in class: " + element.getClassName());
            //     System.out.println("Error occurred in method: " + element.getMethodName());
            //     System.out.println("Error occurred in file: " + element.getFileName());
            //     System.out.println("Error occurred at line number: " + element.getLineNumber());
            // }
            // System.out.println();
            return BattleBotArena.SEND_MESSAGE;
        }
	}

	/**
	 * Construct and return my name
	 */
	public String getName()
	{
		return "G.O.A.T.";
	}

	/**
	 * Team Arena!
	 */
	public String getTeamName() {
		return "blahhhh";
	}

	/**
	 * Pick a random starting direction
	 */
	public void newRound() {
		spawnTime = 0;
        myPath = null;
        targetName = null;
        tombName = null;
        changeTargetCnt = 0;

	}

	/**
	 * Image names
	 */
	public String[] imageNames()
	{
		// String[] images = {"pikachu_up.png","pikachu_down.png","pikachu_left.png","pikachu_right.png"};
        // String[] images = {"gpt.jpg", "gpt.jpg", "gpt.jpg", "gpt.jpg"};
        String[] images = {"china.png", "china.png", "china.png", "china.png"};
 		return images;
	}

	/**
	 * Store the loaded images
	 */
	public void loadedImages(Image[] images)
	{
		if (images != null)
		{
			current = up = images[0];
			down = images[1];
			left = images[2];
			right = images[3];
		}
	}

	/**
	 * Send my next message and clear out my message buffer
	 */
	public String outgoingMessage()
	{
		int index = (int)(Math.random()*messages.length);
		return messages[index];
	}

	/**
	 * Required abstract method
	 */
	public void incomingMessage(int botNum, String msg)
	{

	}

}