package bots;
import bots.MatthewKBot;
//File handling with the text file
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;


/**
 * This is a very basic form of artificial intelligence
 * 
 * This works on a weighted average given by the sigmoid curve to encourage the picking of a smart settings strategy.
 * Over time and with testing, this will optimize the pre-game settings to maximize chances of winning.
 * 
 * @author Matthew Karunakaran
 */
public class Mattomizer_NNUE{
    //Will hold all the settings plus the score value of the botto determine how well it did.
    private float[] settings;
    private float dangerRadius;
    private float offensiveRadius;
    private float maxShootingDistance;
    private float score;
    //how many times we add a line to the text file
    private int numAdds;

    private int weight;
    private double learningRate;
        
    public Mattomizer_NNUE(int givenWeight, double givenLearningRate){
        weight = givenWeight;
        learningRate = givenLearningRate;
        numAdds = 1;
    }
    
    public static void main(String[] args) {
        
    }

    public float[] sigmoidList(float[] set){
        float[] retArr = new float[set.length];
        for(int i=0;i<set.length;i++){
            retArr[i] = sigmoid(set[i]);
        }
        return(retArr);
    }

    public float sigmoid(float a){
        float retVal = (float)(1/(1 + Math.exp(-a)));
        return(retVal);
    }
    /**
     * Grabs a pre-determined Radius where the bot runs from other bots and shoots if it can get a kill
     * @return
     */
    public float getDangerRadius(){
        return(dangerRadius);
    }
    /**
     * Grabs a pre-determined Radius where the bot will attack / chase other bots if it has enough ammo.
     * 
     * @return The offensive radius
     */
    public float getOffensiveRadius(){
        return(offensiveRadius);
    }

    public float getMaxShootingDistance(){
        return(maxShootingDistance);
    }

    public float getAvgScore(){
        //change later for round 3
        return(55);
    }

    public void setNumAdds(int givenNumAdds){
        numAdds  = givenNumAdds;
    }

    public float getScore(){
        return(score);
    }

    public void setScore(float givenScore){
        score = (float)givenScore;
    }

    public void initializeSettings(){
        dangerRadius = settings[0];
        offensiveRadius = settings[1];
        maxShootingDistance = settings[2];
        //Incase I want more settings
        score = settings[settings.length-1];
    }

    public void writeToFile(String filename) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            // Create a comma-separated string from the float array
            StringBuilder content = new StringBuilder();
            for (int i = 0; i < settings.length; i++) {
                content.append(settings[i]); // Append the float value
                if (i < settings.length - 1) {
                    content.append(","); // Add a comma separator
                }
            }
            writer.write(content.toString()); // Write to file
            writer.newLine(); // Add a new line after writing
        } catch (IOException e) {
            e.printStackTrace(); // Handle any exceptions
        }
    }

    public float[] readRandomLineFromFile(String filename) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line); // Add each line to the list
            }
        } catch (IOException e) {
            e.printStackTrace(); // Handle any exceptions
        }

        // Select a random line
        if (!lines.isEmpty()) {
            Random random = new Random();
            String randomLine = lines.get(random.nextInt(lines.size()));
            // Split the line by commas and convert to float array
            String[] stringValues = randomLine.trim().split(",");
            // Convert String[] to float[]
            float[] floatValues = new float[stringValues.length];
            for (int i = 0; i < stringValues.length; i++) {
                floatValues[i] = Float.parseFloat(stringValues[i].trim()); // Convert to float
            }
            return floatValues; // Return the float array
        }
        return new float[0]; // Return an empty array if no lines are found
    }

    
}
