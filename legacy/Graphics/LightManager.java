package Graphics;

import java.util.*;
import org.lwjgl.opengl.*;
import java.io.*;
import Game.*;

public class LightManager
{
    public static List<Light> light;
    private static int fragmentShader;
    private static int shaderProgram;
    
    static {
        LightManager.light = new ArrayList<Light>();
    }
    
    public static void init() {
        LightManager.shaderProgram = GL20.glCreateProgram();
        LightManager.fragmentShader = GL20.glCreateShader(35632);
        final StringBuilder fragmentShaderSource = new StringBuilder();
        try {
            final InputStream in = LightManager.class.getResourceAsStream("/shader.frag");
            final BufferedReader reader = new BufferedReader(new InputStreamReader(in));
            String line;
            while ((line = reader.readLine()) != null) {
                fragmentShaderSource.append(line).append("\n");
            }
            reader.close();
        }
        catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        catch (IOException e2) {
            e2.printStackTrace();
        }
        GL20.glShaderSource(LightManager.fragmentShader, fragmentShaderSource);
        GL20.glCompileShader(LightManager.fragmentShader);
        if (GL20.glGetShaderi(LightManager.fragmentShader, 35713) == 0) {
            System.err.println("Fragment shader not compiled!");
        }
        GL20.glAttachShader(LightManager.shaderProgram, LightManager.fragmentShader);
        GL20.glLinkProgram(LightManager.shaderProgram);
        GL20.glValidateProgram(LightManager.shaderProgram);
        GL11.glMatrixMode(5889);
        GL11.glLoadIdentity();
        GL11.glOrtho(0.0, Display.getWidth(), Display.getHeight(), 0.0, 1.0, -1.0);
        GL11.glMatrixMode(5888);
        GL11.glEnable(2960);
        GL11.glClearColor(0.0f, 0.0f, 0.0f, 0.0f);
    }
    
    public static void render(final float x, final float y, final float r, final float g, final float b) {
        if (x > -Camera.scrollX && x < -Camera.scrollX + Display.getWidth() && y > 0.0f && y < Display.getHeight()) {
            GL11.glColorMask(true, true, true, true);
            GL20.glUseProgram(LightManager.shaderProgram);
            GL20.glUniform2f(GL20.glGetUniformLocation(LightManager.shaderProgram, "lightLocation"), x + Camera.scrollX, Display.getHeight() - y);
            GL20.glUniform3f(GL20.glGetUniformLocation(LightManager.shaderProgram, "lightColor"), r, g, b);
            GL11.glBlendFunc(1, 1);
            GL11.glBegin(7);
            GL11.glVertex2f(0.0f, 0.0f);
            GL11.glVertex2f(0.0f, (float)Display.getHeight());
            GL11.glVertex2f(-Camera.scrollX + Display.getWidth(), (float)Display.getHeight());
            GL11.glVertex2f(-Camera.scrollX + Display.getWidth(), 0.0f);
            GL11.glEnd();
            GL20.glUseProgram(0);
            GL11.glBlendFunc(770, 771);
        }
    }
}
