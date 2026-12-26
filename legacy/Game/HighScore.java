package Game;

import java.nio.file.*;
import java.io.*;
import Entity.*;

public class HighScore
{
    public static void init() {
        try {
            int hs = Integer.valueOf(Files.readAllLines(Paths.get("HighScore", new String[0])).get(0));
            EntityPlayer.highScore = hs;
            ExtraPlayButton.unlocked = Boolean.valueOf(Files.readAllLines(Paths.get("HighScore", new String[0])).get(1));
            hs = Integer.valueOf(Files.readAllLines(Paths.get("HighScore", new String[0])).get(2));
            EntityPlayer.extraHighScore = hs;
            SoundButton.mute = Boolean.valueOf(Files.readAllLines(Paths.get("HighScore", new String[0])).get(3));
            SongButton.mute = Boolean.valueOf(Files.readAllLines(Paths.get("HighScore", new String[0])).get(4));
            LangButton.lang = Files.readAllLines(Paths.get("HighScore", new String[0])).get(5);
            LightButton.light = Integer.valueOf(Files.readAllLines(Paths.get("HighScore", new String[0])).get(6));
        }
        catch (Exception e) {
            try {
                final PrintWriter writer = new PrintWriter("HighScore", "UTF-8");
                writer.println(0);
                writer.println(false);
                writer.println(0);
                writer.println(false);
                writer.println(false);
                writer.print("EN");
                writer.println(1);
                writer.close();
            }
            catch (FileNotFoundException ex) {}
            catch (UnsupportedEncodingException ex2) {}
        }
        try {
            final int hs = Integer.valueOf(Files.readAllLines(Paths.get("HighScoreIA", new String[0])).get(0));
            IA.highScore = hs;
        }
        catch (Exception e) {
            try {
                final PrintWriter writer = new PrintWriter("HighScoreIA", "UTF-8");
                writer.println(0);
                writer.close();
            }
            catch (FileNotFoundException ex3) {}
            catch (UnsupportedEncodingException ex4) {}
        }
    }
}
