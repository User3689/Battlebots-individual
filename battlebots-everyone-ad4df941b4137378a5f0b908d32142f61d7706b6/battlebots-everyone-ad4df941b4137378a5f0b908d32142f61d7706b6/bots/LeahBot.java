package bots;

import java.awt.Graphics;
import java.awt.Image;

import arena.BattleBotArena;
import arena.BotInfo;
import arena.Bullet;

public class LeahBot extends Bot{
    Image image;
    int myMove = BattleBotArena.STAY;

    @Override
    public void newRound() {
        // TODO Auto-generated method stub
        //throw new UnsupportedOperationException("Unimplemented method 'newRound'");
    }

    @Override
    public int getMove(BotInfo me, boolean shotOK, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets) {
        // TODO Auto-generated method stub
        /*if (shotOK){
            myMove = BattleBotArena.FIREUP;
        }
        else {
            myMove = BattleBotArena.DOWN;
        }*/
        //System.out.println(bullets.length);
        myMove = BattleBotArena.STAY;
        //shotOK = true;
        for (int i = 0; i < bullets.length; i++){
            //System.out.println("Before if statements");
            if (bullets[i].getXSpeed() != 0 && bullets[i].getY() >= me.getY() && bullets[i].getY() <= (me.getY()+26)){
                if (bullets[i].getY() < (me.getY()+13)){
                    myMove = BattleBotArena.DOWN;
                    //System.out.println("Down");
                }
                if (bullets[i].getY() > (me.getY()+13)){
                    myMove = BattleBotArena.UP;
                    //System.out.println("Up");
                }
            }
            if (bullets[i].getYSpeed() != 0 && bullets[i].getX() >= me.getX() && bullets[i].getX() <= (me.getX()+26)){
                if (bullets[i].getX() > (me.getX()+13)){
                    myMove = BattleBotArena.LEFT;
                    //System.out.println("Left");
                }
                if (bullets[i].getX() < (me.getX()+13)){
                    myMove = BattleBotArena.RIGHT;
                    //System.out.println("Right");
                }
            }
            //System.out.println(myMove);

        }
        for (int j = 0; j < liveBots.length; j++){
            //(liveBots[j].getX()+26) <= me.getX() && liveBots[j].getX() <= (me.getX()+26) && 
            if (liveBots[j].getX() >= me.getX() && liveBots[j].getX() <= (me.getX()+26)){
                if (liveBots[j].getY() > me.getY()){
                    myMove = BattleBotArena.FIREDOWN;
                }
                if (liveBots[j].getY() < me.getY()){
                    myMove = BattleBotArena.FIREUP;
                }
            }
            //(liveBots[j].getY()+26) <= me.getY() && liveBots[j].getY() <= (me.getY()+26) && 
            if (liveBots[j].getY() >= me.getY() && liveBots[j].getY() <= (me.getY()+26)){
                if (liveBots[j].getX() < me.getX()){
                    myMove = BattleBotArena.FIRELEFT;
                }
                if (liveBots[j].getX() > me.getX()){
                    myMove = BattleBotArena.FIRERIGHT;
                }
            }
            /*for (int k = 0; k < deadBots.length; k++){
                System.out.println("Before if statements");
                if (deadBots[k].getY() >= me.getY() && deadBots[k].getY() <= (me.getY()+26)){
                    if (deadBots[k].getY() < (me.getY()+13)){
                        myMove = BattleBotArena.DOWN;
                        System.out.println("Down");
                    }
                    if (deadBots[k].getY() > (me.getY()+13)){
                        myMove = BattleBotArena.UP;
                        System.out.println("Up");
                    }
                }
                if (deadBots[k].getX() >= me.getX() && deadBots[k].getX() <= (me.getX()+26)){
                    if (deadBots[k].getX() > (me.getX()+13)){
                        myMove = BattleBotArena.LEFT;
                        System.out.println("Left");
                    }
                    if (deadBots[k].getX() < (me.getX()+13)){
                        myMove = BattleBotArena.RIGHT;
                        System.out.println("Right");
                    }
                }
                //System.out.println(myMove);
    
            }*/
        }
        return myMove;
        //throw new UnsupportedOperationException("Unimplemented method 'getMove'");
    }

    @Override
    public void draw(Graphics g, int x, int y) {
        // TODO Auto-generated method stub
        //throw new UnsupportedOperationException("Unimplemented method 'draw'");
    }

    @Override
    public String getName() {
        return "Leah";
        // TODO Auto-generated method stub
        //throw new UnsupportedOperationException("Unimplemented method 'getName'");
    }

    @Override
    public String getTeamName() {
        return "";
        // TODO Auto-generated method stub
        //throw new UnsupportedOperationException("Unimplemented method 'getTeamName'");
    }

    @Override
    public String outgoingMessage() {
        return "I'm Dead";
        // TODO Auto-generated method stub
        //throw new UnsupportedOperationException("Unimplemented method 'outgoingMessage'");
    }

    @Override
    public void incomingMessage(int botNum, String msg) {
        // TODO Auto-generated method stub
        //throw new UnsupportedOperationException("Unimplemented method 'incomingMessage'");
    }

    @Override
    public String[] imageNames() {
        String[] images = {"pikachu_up.png"};
        return images;
        // TODO Auto-generated method stub
        //throw new UnsupportedOperationException("Unimplemented method 'imageNames'");
    }

    @Override
    public void loadedImages(Image[] images) {
        image = images[0];
        // TODO Auto-generated method stub
        //throw new UnsupportedOperationException("Unimplemented method 'loadedImages'");
    }
    
}
