package bots;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.util.ArrayList;
import java.util.Arrays;
import arena.BattleBotArena;
import arena.BotInfo;
import arena.Bullet;

public class MarcusBot extends Bot {
    Bullet[] bulletsOut;
    ArrayList<int[]> dangerSquares = new ArrayList<>();
    ArrayList<int[]> borderDangerSquares = new ArrayList<>();
    ArrayList<int[]> mySquares = new ArrayList<>();
    ArrayList<int[]> testSquares = new ArrayList<>();
    ArrayList<int[]> intersectSquares = new ArrayList<>();
    BotHelper botHelper = new BotHelper();
    int safeSquareArray = -1;
    int currentSquareTest = -1;
    private Image botImage;
    int count;

    public int getMove(BotInfo me, boolean shotOK, BotInfo[] liveBots, BotInfo[] deadBots, Bullet[] bullets) {
        try {
            // for (int i = 0; i < bullets.length; i++) { //Basic, lazer based, bullet
            // dodging code, has issue of jittering when encountered with 2 bullets on
            // either side of it
            // if (bullets[i].getXSpeed() != 0) {
            // if (bullets[i].getX() > me.getX()) {if (bullets[i].getXSpeed() < 0) {if
            // (bullets[i].getY() >= me.getY() && bullets[i].getY() <= me.getY() +
            // Bot.RADIUS * 2) {
            // if (bullets[i].getY() >= me.getY() && bullets[i].getY() <= me.getY() +
            // Bot.RADIUS) {
            // return BattleBotArena.DOWN;
            // }
            // if (bullets[i].getY() >= me.getY() + Bot.RADIUS
            // && bullets[i].getY() <= me.getY() + Bot.RADIUS * 2) {
            // return BattleBotArena.UP;
            // }
            // }}}
            // if (bullets[i].getX() < me.getX()) {if (bullets[i].getXSpeed() > 0) {if
            // (bullets[i].getY() >= me.getY() && bullets[i].getY() <= me.getY() +
            // Bot.RADIUS * 2) {
            // if (bullets[i].getY() >= me.getY() && bullets[i].getY() <= me.getY() +
            // Bot.RADIUS) {
            // return BattleBotArena.DOWN;
            // }
            // if (bullets[i].getY() >= me.getY() + Bot.RADIUS
            // && bullets[i].getY() <= me.getY() + Bot.RADIUS * 2) {
            // return BattleBotArena.UP;
            // }
            // }}}

            // }
            // if (bullets[i].getYSpeed() != 0) {
            // if (bullets[i].getY() > me.getY()) {
            // if (bullets[i].getYSpeed() < 0) {
            // if (bullets[i].getX() >= me.getX() && bullets[i].getX() <= me.getX() +
            // Bot.RADIUS * 2) {
            // if (bullets[i].getX() >= me.getX() && bullets[i].getX() <= me.getX() +
            // Bot.RADIUS) {
            // return BattleBotArena.RIGHT;
            // }
            // if (bullets[i].getX() >= me.getX() + Bot.RADIUS
            // && bullets[i].getX() <= me.getX() + Bot.RADIUS * 2) {
            // return BattleBotArena.LEFT;
            // }
            // }
            // }
            // }
            // if (bullets[i].getY() < me.getY()) {
            // if (bullets[i].getYSpeed() > 0) {
            // if (bullets[i].getX() >= me.getX() && bullets[i].getX() <= me.getX() +
            // Bot.RADIUS * 2) {
            // if (bullets[i].getX() >= me.getX() && bullets[i].getX() <= me.getX() +
            // Bot.RADIUS) {
            // return BattleBotArena.RIGHT;
            // }
            // if (bullets[i].getX() >= me.getX() + Bot.RADIUS
            // && bullets[i].getX() <= me.getX() + Bot.RADIUS * 2) {
            // return BattleBotArena.LEFT;
            // }
            // }
            // }

            // }
            // }
            // }

            // attempt at making a grid
            // 950-Bot.RADIUS*2 && liveBots[i].getX() > 50+Bot.RADIUS*2;;;;;
            // deadBots[i].getY() < 650 && deadBots[i].getY() > 50
            if ((me.getX() < 950 - Bot.RADIUS * 2 || me.getX() > 50 + Bot.RADIUS * 2)
                    && (me.getY() < 650 || me.getY() > 50)) {
                //         if (me.getY() != yArray[testSquares.get(safeSquareArray)[1]]
                //         && (Math.abs(
                //                 yArray[mySquares.get(0)[1]] - yArray[testSquares.get(safeSquareArray)[1]]) > Math
                //                         .abs(xArray[mySquares.get(0)[0]]
                //                                 - xArray[testSquares.get(safeSquareArray)[0]]))) {
                //     // System.out.println("Testing Up and Down Movement; Current Y square location:
                //     // " + yArray[mySquares.get(0)[1]]+" Current Y square goal: " +
                //     // yArray[testSquares.get(safeSquareArray)[1]]);
                //     if (yArray[mySquares.get(0)[1]] < yArray[testSquares.get(safeSquareArray)[1]]) {
                //         return BattleBotArena.DOWN;
                //     }
                //     if (yArray[mySquares.get(0)[1]] > yArray[testSquares.get(safeSquareArray)[1]]) {
                //         return BattleBotArena.UP;
                //     }
                // }
            }
            bulletsOut = bullets;
            mySquares.clear();
            for (int i = -1; i < 6; i++) {
                for (int j = -1; j < 6; j++) {
                    mySquares.add(
                            new int[] { (int) Math.round((me.getX() / 5)) + i, (int) Math.round((me.getY() / 5)) + j });
                }
            }

            int[] xArray = new int[(BattleBotArena.RIGHT_EDGE / 5)];
            for (int i = 0; i < xArray.length; i++) {
                xArray[i] = (i * 5);
            }
            int[] yArray = new int[(BattleBotArena.BOTTOM_EDGE / 5)];
            for (int i = 0; i < yArray.length; i++) {
                yArray[i] = (i * 5);
            }
            dangerSquares.clear();
            dangerSquares.addAll(borderDangerSquares);
            for (int i = 0; i < bulletsOut.length; i++) {
                if (bullets[i].getX() < me.getX() + Bot.RADIUS * 2) {
                    if (bullets[i].getXSpeed() > 0) {
                        for (int j = -4; j < 12; j += 3) {
                            dangerSquares.add(new int[] { (int) Math.round((bullets[i].getX() / 5)) + j,
                                    (int) Math.round((bullets[i].getY() / 5)) - 2 });
                            dangerSquares.add(new int[] { (int) Math.round((bullets[i].getX() / 5)) + j,
                                    (int) Math.round((bullets[i].getY() / 5)) + 2 });
                        }
                    }
                }
                if (bullets[i].getX() > me.getX()) {
                    if (bullets[i].getXSpeed() < 0) {
                        for (int j = -4; j < 12; j += 3) {
                            dangerSquares.add(new int[] { (int) Math.round((bullets[i].getX() / 5)) - j,
                                    (int) Math.round((bullets[i].getY() / 5)) - 2 });
                            dangerSquares.add(new int[] { (int) Math.round((bullets[i].getX() / 5)) - j,
                                    (int) Math.round((bullets[i].getY() / 5)) + 2 });
                        }
                    }
                }
                if (bullets[i].getY() < me.getY() + Bot.RADIUS * 2) {
                    if (bullets[i].getYSpeed() > 0) {
                        for (int j = -4; j < 12; j += 3) {
                            dangerSquares.add(new int[] { (int) Math.round((bullets[i].getX() / 5)) - 2,
                                    (int) Math.round((bullets[i].getY() / 5)) + j });
                            dangerSquares.add(new int[] { (int) Math.round((bullets[i].getX() / 5)) + 2,
                                    (int) Math.round((bullets[i].getY() / 5)) + j });
                        }
                    }
                }

                if (bullets[i].getY() > me.getY()) {
                    if (bullets[i].getYSpeed() < 0) {
                        for (int j = -4; j < 12; j += 3) {
                            dangerSquares.add(new int[] { (int) Math.round((bullets[i].getX() / 5)) - 2,
                                    (int) Math.round((bullets[i].getY() / 5)) - j });
                            dangerSquares.add(new int[] { (int) Math.round((bullets[i].getX() / 5)) + 2,
                                    (int) Math.round((bullets[i].getY() / 5)) - j });
                        }
                    }
                }
            }

            for (int i = 0; i < liveBots.length; i++) {
                //(liveBots[i].getX() < 950 - Bot.RADIUS * 2 && liveBots[i].getX() > 50 + Bot.RADIUS * 2
                        // && liveBots[i].getY() < 650 - Bot.RADIUS * 2 && liveBots[i].getY() > 50 + Bot.RADIUS * 2)
                if (true) {
                    for (int j = -4; j < 9; j += 4) {
        //                 g.drawLine(x+100 + Bot.RADIUS*2, 0, x+100 + Bot.RADIUS*2, 1000);
        //                 g.drawLine(x-100, 0, x-100, 1000);
        //                 g.drawLine(0, y+100 + Bot.RADIUS*2, 1000, y+100 + Bot.RADIUS*2);
        //                 g.drawLine(0, y-100, 1000, y-100);
                        // if ((xArray[(int) Math.round((liveBots[i].getX() / 5)) - 4] < me.getX()+100+Bot.RADIUS*2 || xArray[(int) Math.round((liveBots[i].getX() / 5)) - 4] > me.getX()-100) && (yArray[(int) Math.round((liveBots[i].getY() / 5)) + j] < me.getY()+100+Bot.RADIUS*2 || xArray[(int) Math.round((liveBots[i].getY() / 5)) + j] > me.getY()-100)){
                            dangerSquares.add(new int[] { (int) Math.round((liveBots[i].getX() / 5)) - 4,
                                (int) Math.round((liveBots[i].getY() / 5)) + j });
                        // }
                        // dangerSquares.add(new int[] { (int) Math.round((liveBots[i].getX() / 5)) - 4,
                        //         (int) Math.round((liveBots[i].getY() / 5)) + j });
                        // if ((xArray[(int) Math.round((liveBots[i].getX() / 5)) + 8] < me.getX()+100+Bot.RADIUS*2 || xArray[(int) Math.round((liveBots[i].getX() / 5)) + 8] > me.getX()-100) && (yArray[(int) Math.round((liveBots[i].getY() / 5)) + j] < me.getY()+100+Bot.RADIUS*2 || xArray[(int) Math.round((liveBots[i].getY() / 5)) + j] > me.getY()-100)){
                            dangerSquares.add(new int[] { (int) Math.round((liveBots[i].getX() / 5)) + 8,
                                (int) Math.round((liveBots[i].getY() / 5)) + j });
                        // }
                        // dangerSquares.add(new int[] { (int) Math.round((liveBots[i].getX() / 5)) + 8,
                        //         (int) Math.round((liveBots[i].getY() / 5)) + j });

                        // dangerSquares.add(new int[] { (int) Math.round((liveBots[i].getX() / 5)) + j,
                        //         (int) Math.round((liveBots[i].getY() / 5)) + 8 });

                        // dangerSquares.add(new int[] { (int) Math.round((liveBots[i].getX() / 5)) + j,
                        //         (int) Math.round((liveBots[i].getY() / 5)) - 4 });
                    }
                    dangerSquares.add(new int[] { (int) Math.round((liveBots[i].getX() / 5)) + 2,
                            (int) Math.round((liveBots[i].getY() / 5)) + 2 });
                    for (int j = -8; j < 13; j += 4) {
                        // dangerSquares.add(new int[] { (int) Math.round((liveBots[i].getX() / 5)) + 8,
                        //     (int) Math.round((liveBots[i].getY() / 5)) + j });
                        //     dangerSquares.add(new int[] { (int) Math.round((liveBots[i].getX() / 5)) -4,
                        //         (int) Math.round((liveBots[i].getY() / 5)) + j });
                        dangerSquares.add(new int[] { (int) Math.round((liveBots[i].getX() / 5)) + 4,
                                (int) Math.round((liveBots[i].getY() / 5)) + j });

                        dangerSquares.add(new int[] { (int) Math.round((liveBots[i].getX() / 5)),
                                (int) Math.round((liveBots[i].getY() / 5)) + j });

                        dangerSquares.add(new int[] { (int) Math.round((liveBots[i].getX() / 5)) + j,
                                (int) Math.round((liveBots[i].getY() / 5)) });

                        dangerSquares.add(new int[] { (int) Math.round((liveBots[i].getX() / 5)) + j,
                                (int) Math.round((liveBots[i].getY() / 5)) + 4 });

                        // dangerSquares.add(new int[] { (int) Math.round((liveBots[i].getX() / 5)) + j,
                        //             (int) Math.round((liveBots[i].getY() / 5)) + 8 });

                        //             dangerSquares.add(new int[] { (int) Math.round((liveBots[i].getX() / 5)) + j,
                        //                 (int) Math.round((liveBots[i].getY() / 5)) - 4 });
                }
                }
                
            }
            for (int i = 0; i < deadBots.length; i++) {
                if (deadBots[i].getX() < 950 && deadBots[i].getX() > 50 && deadBots[i].getY() < 650
                        && deadBots[i].getY() > 50) {
                    for (int j = -4; j < 9; j += 4) {
                        dangerSquares.add(new int[] { (int) Math.round((deadBots[i].getX() / 5)) - 4,
                                (int) Math.round((deadBots[i].getY() / 5)) + j });

                        dangerSquares.add(new int[] { (int) Math.round((deadBots[i].getX() / 5)) + 8,
                                (int) Math.round((deadBots[i].getY() / 5)) + j });

                        dangerSquares.add(new int[] { (int) Math.round((deadBots[i].getX() / 5)) + j,
                                (int) Math.round((deadBots[i].getY() / 5)) + 8 });

                        dangerSquares.add(new int[] { (int) Math.round((deadBots[i].getX() / 5)) + j,
                                (int) Math.round((deadBots[i].getY() / 5)) - 4 });
                    }
                    dangerSquares.add(new int[] { (int) Math.round((deadBots[i].getX() / 5)) + 2,
                            (int) Math.round((deadBots[i].getY() / 5)) + 2 });

                }
            }
            // for (int i = 0; i < dangerSquares.size(); i++) {
            //     for (int j = 0; j < dangerSquares.size(); j++) {
            //         if (dangerSquares.get(i)[0] == dangerSquares.get(j)[0]
            //                 && dangerSquares.get(i)[1] == dangerSquares.get(j)[1]) {
            //             dangerSquares.remove(j);
            //             break;
            //         }
            //     }
            // }
            // for (int i = 0; i < dangerSquares.size(); i++){
            //     if ((xArray[dangerSquares.get(i)[0]] > xArray[mySquares.get(0)[0]]+ 57 || xArray[dangerSquares.get(i)[0]] < xArray[mySquares.get(0)[0]] - 50)){
            //         dangerSquares.remove(i);
            //     }
            // }

            intersectSquares.clear();
            testSquares.clear();
            boolean flag = false;
            for (int i = 0; i < dangerSquares.size(); i++) {
                for (int j = 0; j < mySquares.size(); j++) {
                    if (dangerSquares.get(i)[0] == mySquares.get(j)[0]
                            && dangerSquares.get(i)[1] == mySquares.get(j)[1]) {
                        //intersectSquares.add(new int[] { dangerSquares.get(i)[0], dangerSquares.get(i)[1] });
                        // just exists for efficiency when drawing
                        // WHEN NOT DRAWING, ADD A BREAK THE SECOND THIS BECOMES VALID
                        flag = true;
                        break;
                    }

                }
            }
            if (flag) {
                // {
                //     for (int k = -7; k < 8; k += 7) {
                //         for (int l = -1; l < 6; l++) {
                //             for (int m = -1; m < 6; m++) {
                //                 testSquares.add(
                //                         new int[] { (int) Math.round((me.getX() / 5)) + l + k,
                //                                 (int) Math.round((me.getY() / 5)) + m });
                //             }
                //         }
                //     }
                //     for (int k = -7; k < 8; k += 7) {
                //         for (int l = -1; l < 6; l++) {
                //             for (int m = -1; m < 6; m++) {
                //                 testSquares.add(
                //                         new int[] { (int) Math.round((me.getX() / 5)) + l,
                //                                 (int) Math.round((me.getY() / 5)) + m + k });
                //             }
                //         }
                //     }
                // }
                if ((me.getX()-40 > 0 && me.getX()+70 < 1000) && (me.getY()-40 > 0 && me.getY()+70 < 700)){
                for (int i = -1; i < 2; i++){
                    for(int k = -1; k < 2; k++){
                        for (int l = -1; l < 6; l++) {
                                    for (int m = -1; m < 6; m++) {
                                        testSquares.add(
                                                new int[] { (int) Math.round((me.getX() / 5)) + l + i*7,
                                                        (int) Math.round((me.getY() / 5)) + m + k*7});
                                    }
                                }
                            }
                        }
                }
                else if (me.getX()-40 < 0 && me.getY()-40 < 0){
                    for (int i = 0; i < 2; i++){
                        for(int k = 0; k < 2; k++){
                            for (int l = -1; l < 6; l++) {
                                        for (int m = -1; m < 6; m++) {
                                            testSquares.add(
                                                    new int[] { (int) Math.round((me.getX() / 5)) + l + i*7,
                                                            (int) Math.round((me.getY() / 5)) + m + k*7});
                                        }
                                    }
                                }
                            }

                }
                else if (me.getX()-40 < 0 && me.getY()+70 > 700){
                    for (int i = 0; i < 2; i++){
                        for(int k = -1; k < 1; k++){
                            for (int l = -1; l < 6; l++) {
                                        for (int m = -1; m < 6; m++) {
                                            testSquares.add(
                                                    new int[] { (int) Math.round((me.getX() / 5)) + l + i*7,
                                                            (int) Math.round((me.getY() / 5)) + m + k*7});
                                        }
                                    }
                                }
                            }

                }
                else if (me.getX()+70 > 1000 && me.getY()-40 < 0){
                    for (int i = -1; i < 1; i++){
                        for(int k = 0; k < 2; k++){
                            for (int l = -1; l < 6; l++) {
                                        for (int m = -1; m < 6; m++) {
                                            testSquares.add(
                                                    new int[] { (int) Math.round((me.getX() / 5)) + l + i*7,
                                                            (int) Math.round((me.getY() / 5)) + m + k*7});
                                        }
                                    }
                                }
                            }

                }
                else if (me.getX()+70 > 1000 && me.getY()+70 > 700){
                    for (int i = -1; i < 1; i++){
                        for(int k = -1; k < 1; k++){
                            for (int l = -1; l < 6; l++) {
                                        for (int m = -1; m < 6; m++) {
                                            testSquares.add(
                                                    new int[] { (int) Math.round((me.getX() / 5)) + l + i*7,
                                                            (int) Math.round((me.getY() / 5)) + m + k*7});
                                        }
                                    }
                                }
                            }

                }
                else if (me.getX()-40 < 0){
                        for (int i = 0; i < 2; i++){
                            for(int k = -1; k < 2; k++){
                                for (int l = -1; l < 6; l++) {
                                            for (int m = -1; m < 6; m++) {
                                                testSquares.add(
                                                        new int[] { (int) Math.round((me.getX() / 5)) + l + i*7,
                                                                (int) Math.round((me.getY() / 5)) + m + k*7});
                                            }
                                        }
                                    }
                                }

                    }
                    else if (me.getX()+70 > 1000){
                        for (int i = -1; i < 1; i++){
                            for(int k = -1; k < 2; k++){
                                for (int l = -1; l < 6; l++) {
                                            for (int m = -1; m < 6; m++) {
                                                testSquares.add(
                                                        new int[] { (int) Math.round((me.getX() / 5)) + l + i*7,
                                                                (int) Math.round((me.getY() / 5)) + m + k*7});
                                            }
                                        }
                                    }
                                }

                    }
                    else if (me.getY()-40 < 0){
                        for (int i = -1; i < 2; i++){
                            for(int k = 0; k < 2; k++){
                                for (int l = -1; l < 6; l++) {
                                            for (int m = -1; m < 6; m++) {
                                                testSquares.add(
                                                        new int[] { (int) Math.round((me.getX() / 5)) + l + i*7,
                                                                (int) Math.round((me.getY() / 5)) + m + k*7});
                                            }
                                        }
                                    }
                                }

                    }
                    else if (me.getY()+70 > 700){
                        for (int i = -1; i < 2; i++){
                            for(int k = -1; k < 1; k++){
                                for (int l = -1; l < 6; l++) {
                                            for (int m = -1; m < 6; m++) {
                                                testSquares.add(
                                                        new int[] { (int) Math.round((me.getX() / 5)) + l + i*7,
                                                                (int) Math.round((me.getY() / 5)) + m + k*7});
                                            }
                                        }
                                    }
                                }

                    }
                }
            

            // System.out.println(testSquares.size() / 49 + " " + testSquares.size());

            boolean isSquareArraySafe = true;
            safeSquareArray = -1;
            if (testSquares.size() > 0) {
                // System.out.println("Yes, testSquares is > 0");
                // System.out.println("starts looping through the danger squares on the field");
                for (int j = 0; j < testSquares.size(); j += 49) {
                    isSquareArraySafe = true;
                    // System.out.println("starts looping through all of the test squares in 49
                    // chunks");
                    ktest: for (int k = 0; k < 49; k++) {
                        currentSquareTest = j + k;
                        // System.out.println("Current square being tested "+currentSquareTest+ ",
                        // Within array " + j);
                        // System.out.println(j);

                        for (int i = 0; i < dangerSquares.size(); i++) {
                            if (dangerSquares.get(i)[0] == testSquares.get(j + k)[0]
                                    && dangerSquares.get(i)[1] == testSquares.get(j + k)[1]) {
                                intersectSquares
                                        .add(new int[] { testSquares.get(j + k)[0], testSquares.get(j + k)[1] });

                                // System.out.println("a test square landed on a danger square within the 49
                                // chunk");
                                isSquareArraySafe = false;
                                break ktest;
                            }
                        }
                    }
                    if (isSquareArraySafe) {
                        if (safeSquareArray == -1
                                || botHelper.calcDistance(xArray[testSquares.get(safeSquareArray)[0]],
                                        yArray[testSquares.get(safeSquareArray)[1]], me.getX(),
                                        me.getY()) > botHelper.calcDistance(xArray[testSquares.get(j)[0]],
                                                yArray[testSquares.get(j)[1]], me.getX(), me.getY()))
                            // System.out.println("Chosen safe Array was: "+ j);
                            safeSquareArray = j;
                    }

                }
                // System.out.println("Final Chosen Array was: "+ safeSquareArray);
                // if (safeSquareArray == -1) {
                //     for (int i = -1; i < 2; i++){
                //             for(int k = -1; k < 2; k++){
                //                 for (int l = -1; l < 6; l++) {
                //                             for (int m = -1; m < 6; m++) {
                //                                 testSquares.add(
                //                                         new int[] { (int) Math.round((me.getX() / 5)) + l + i*7,
                //                                                 (int) Math.round((me.getY() / 5)) + m + k*7});
                //                             }
                //                         }
                //                     }
                //                 }
                //     // System.out.println("Yes, testSquares is > 0");
                //     // System.out.println("starts looping through the danger squares on the field");
                //     for (int j = 0; j < testSquares.size(); j += 49) {
                //         isSquareArraySafe = true;
                //         // System.out.println("starts looping through all of the test squares in 49
                //         // chunks");
                //         ktest: for (int k = 0; k < 49; k++) {
                //             currentSquareTest = j + k;
                //             // System.out.println("Current square being tested "+currentSquareTest+ ",
                //             // Within array " + j);
                //             // System.out.println(j);
    
                //             for (int i = 0; i < dangerSquares.size(); i++) {
                //                 if (dangerSquares.get(i)[0] == testSquares.get(j + k)[0]
                //                         && dangerSquares.get(i)[1] == testSquares.get(j + k)[1]) {
                //                     intersectSquares
                //                             .add(new int[] { testSquares.get(j + k)[0], testSquares.get(j + k)[1] });
    
                //                     // System.out.println("a test square landed on a danger square within the 49
                //                     // chunk");
                //                     isSquareArraySafe = false;
                //                     break ktest;
                //                 }
                //             }
                //         }
                //         if (isSquareArraySafe) {
                //             if (safeSquareArray == -1
                //                     || botHelper.calcDistance(xArray[testSquares.get(safeSquareArray)[0]],
                //                             yArray[testSquares.get(safeSquareArray)[1]], me.getX(),
                //                             me.getY()) > botHelper.calcDistance(xArray[testSquares.get(j)[0]],
                //                                     yArray[testSquares.get(j)[1]], me.getX(), me.getY()))
                //                 // System.out.println("Chosen safe Array was: "+ j);
                //                 safeSquareArray = j;
                //         }
    
                //     }
                //     // System.out.println("Final Chosen Array was: "+ safeSquareArray);
                    
                // }
            }
            if (testSquares.size() > 0) {
                if (safeSquareArray != -1) {
                    // System.out.println("Testing; Current Y square location " +
                    // yArray[mySquares.get(0)[1]]+" Current Y square goal " +
                    // yArray[testSquares.get(safeSquareArray)[1]]+ " Is previous true?: " +
                    // (yArray[mySquares.get(0)[1]] !=
                    // yArray[testSquares.get(safeSquareArray)[1]]));
                    // System.out.println("Testing for closeness; diff of Current Y square and goal
                    // " + (yArray[mySquares.get(0)[1]] -
                    // yArray[testSquares.get(safeSquareArray)[1]]) + ", Diff of xCurrent and yGoal:
                    // " + (xArray[mySquares.get(0)[0]] -
                    // xArray[testSquares.get(safeSquareArray)[0]]) + " If true, Y diff was larger:
                    // " + (Math.abs(yArray[mySquares.get(0)[1]] -
                    // yArray[testSquares.get(safeSquareArray)[1]]) >
                    // Math.abs(xArray[mySquares.get(0)[0]] -
                    // xArray[testSquares.get(safeSquareArray)[0]])));
                    if (yArray[mySquares.get(0)[1]] != yArray[testSquares.get(safeSquareArray)[1]]
                            && (Math.abs(
                                    yArray[mySquares.get(0)[1]] - yArray[testSquares.get(safeSquareArray)[1]]) >= Math
                                            .abs(xArray[mySquares.get(0)[0]]
                                                    - xArray[testSquares.get(safeSquareArray)[0]]))) {
                        // System.out.println("Testing Up and Down Movement; Current Y square location:
                        // " + yArray[mySquares.get(0)[1]]+" Current Y square goal: " +
                        // yArray[testSquares.get(safeSquareArray)[1]]);
                        if (yArray[mySquares.get(0)[1]] <= yArray[testSquares.get(safeSquareArray)[1]]) {
                            return BattleBotArena.DOWN;
                        }
                        if (yArray[mySquares.get(0)[1]] > yArray[testSquares.get(safeSquareArray)[1]]) {
                            return BattleBotArena.UP;
                        }
                    }

                    if (xArray[mySquares.get(0)[0]] != xArray[testSquares.get(safeSquareArray)[0]]
                            && (Math.abs(
                                    yArray[mySquares.get(0)[1]] - yArray[testSquares.get(safeSquareArray)[1]]) < Math
                                            .abs(xArray[mySquares.get(0)[0]]
                                                    - xArray[testSquares.get(safeSquareArray)[0]]))) {

                        if (xArray[mySquares.get(0)[0]] > xArray[testSquares.get(safeSquareArray)[0]]) {
                            return BattleBotArena.LEFT;
                        }
                        if (xArray[mySquares.get(0)[0]] <= xArray[testSquares.get(safeSquareArray)[0]]) {
                            return BattleBotArena.RIGHT;
                        }
                    }

                }

                // yArray [safeSquareArray], , me.getY()
            }
            ++count;
            if (shotOK) {
                if (count % 10 == 0) {
                    for (int i = 0; i < liveBots.length; i++) {
                        double liveBotsY = liveBots[i].getY();
                        double liveBotsX = liveBots[i].getX();
                        double meY = me.getY();
                        double meX = me.getX();
                        if (liveBotsY <= meY && liveBotsY + Bot.RADIUS >= meY) {
                            if (liveBotsX > meX) {
                                return BattleBotArena.FIRERIGHT;
                            } else if (liveBotsX < meX) {
                                return BattleBotArena.FIRELEFT;
                            }
                        }
                        if (liveBotsX <= meX && liveBotsX + Bot.RADIUS >= meX) {
                            if (liveBotsY > meY) {
                                return BattleBotArena.FIREDOWN;
                            } else if (liveBotsY < meY) {
                                return BattleBotArena.FIREUP;
                            }
                        }
                    }
                }
            }

            return BattleBotArena.STAY;
        } catch (Exception e) {
            e.printStackTrace();

        }
        return BattleBotArena.STAY;
    }

    @Override
    public void newRound() {
        count = 0;
        // for (int x = 0; x < 200; x += 5) {
        //     borderDangerSquares.add(new int[] { x, 10 });
        //     borderDangerSquares.add(new int[] { x, 130 });
        //     borderDangerSquares.add(new int[] { x, 15 });
        //     borderDangerSquares.add(new int[] { x, 125 });
        //     borderDangerSquares.add(new int[] { x, 5 });
        //     borderDangerSquares.add(new int[] { x, 135 });
        // }
        // for (int y = 0; y < 140; y += 5) {
        //     borderDangerSquares.add(new int[] { 10, y });
        //     borderDangerSquares.add(new int[] { 190, y });
        //     borderDangerSquares.add(new int[] { 15, y });
        //     borderDangerSquares.add(new int[] { 185, y });
        //     borderDangerSquares.add(new int[] { 5, y });
        //     borderDangerSquares.add(new int[] { 185, y });
        // }
    }

    @Override
    public void draw(Graphics g, int x, int y) {
        // try {
        //     g.setColor(Color.RED);
        //     int[] xArray = new int[(BattleBotArena.RIGHT_EDGE / 5)];
        //     for (int i = 0; i < xArray.length; i++) {
        //         xArray[i] = (i * 5);
        //     }
        //     int[] yArray = new int[(BattleBotArena.BOTTOM_EDGE / 5)];
        //     for (int i = 0; i < yArray.length; i++) {
        //         yArray[i] = (i * 5);
        //     }
        //     if (dangerSquares.size() > 0) {
        //         for (int j = 0; j < dangerSquares.size(); j++) {
        //             g.drawRect(xArray[dangerSquares.get(j)[0]], yArray[dangerSquares.get(j)[1]], 5, 5);
        //         }
        //     }
        //     g.setColor(Color.GREEN);
        //     for (int j = 0; j < mySquares.size(); j++) {
        //         g.drawRect(xArray[mySquares.get(j)[0]], yArray[mySquares.get(j)[1]], 5, 5);
        //     }
        //     if (testSquares.size() > 0) {
        //         g.setColor(Color.ORANGE);
        //         for (int i = 0; i < testSquares.size(); i++) {
        //             g.drawRect(xArray[testSquares.get(i)[0]], yArray[testSquares.get(i)[1]], 5, 5);
        //         }
        //     }
        //     g.setColor(Color.CYAN);
        //     for (int i = 0; i < intersectSquares.size(); i++) {
        //         g.drawRect(xArray[intersectSquares.get(i)[0]], yArray[intersectSquares.get(i)[1]], 5, 5);
        //     }
        //     g.setColor(Color.BLUE);
        //     if (testSquares.size() > 0) {
        //         if (safeSquareArray != -1) {
        //             g.drawRect(xArray[testSquares.get(safeSquareArray)[0]], yArray[testSquares.get(safeSquareArray)[1]],
        //                     5, 5);
        //             // System.out.println(safeSquareArray);
        //         }
        //     }
        //     g.setColor(Color.GREEN);
        //     g.drawRect(xArray[mySquares.get(0)[0]], yArray[mySquares.get(0)[1]], 5, 5);
        //     g.setColor(Color.MAGENTA);
        //     if (testSquares.size() > 0) {
        //         if (currentSquareTest != -1) {
        //             g.drawRect(xArray[testSquares.get(currentSquareTest)[0]],
        //                     yArray[testSquares.get(currentSquareTest)[1]],
        //                     5, 5);
        //         }
        //     }
        // g.drawLine(x+100 + Bot.RADIUS*2, 0, x+100 + Bot.RADIUS*2, 1000);
        // g.drawLine(x-100, 0, x-100, 1000);
        // g.drawLine(0, y+100 + Bot.RADIUS*2, 1000, y+100 + Bot.RADIUS*2);
        // g.drawLine(0, y-100, 1000, y-100);
        // } catch (Exception e) {
        //     e.printStackTrace();
        // }
        g.drawImage(botImage, x + 3, y + 3, null);

        
        // g.drawLine(x + Bot.RADIUS, 0, x + Bot.RADIUS, 1000);
        // g.drawLine(x + Bot.RADIUS * 2, 0, x + Bot.RADIUS * 2, 1000);

    }

    @Override
    public String getName() {
        // TODO Auto-generated method stub
        // throw new UnsupportedOperationException("Unimplemented method 'getName'");
        return "EyeBot";
    }

    @Override
    public String getTeamName() {
        // TODO Auto-generated method stub
        // throw new UnsupportedOperationException("Unimplemented method
        // 'getTeamName'");
        return "Team";
    }

    @Override
    public String outgoingMessage() {
        // TODO Auto-generated method stub
        // throw new UnsupportedOperationException("Unimplemented method
        // 'outgoingMessage'");
        return null;
    }

    @Override
    public void incomingMessage(int botNum, String msg) {
        // TODO Auto-generated method stub
        // throw new UnsupportedOperationException("Unimplemented method
        // 'incomingMessage'");
    }

    @Override
    public String[] imageNames() {
        // TODO Auto-generated method stub
        // throw new UnsupportedOperationException("Unimplemented method 'imageNames'");
        String[] imageName = { "eyecon.png" };
        return imageName;
    }

    @Override
    public void loadedImages(Image[] images) {
        // TODO Auto-generated method stub
        // throw new UnsupportedOperationException("Unimplemented method
        // 'loadedImages'");
        botImage = images[0];

    }
}