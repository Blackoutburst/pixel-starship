package Game;

import Projectiles.*;
import Effects.*;
import Display.*;
import org.lwjgl.opengl.*;
import org.newdawn.slick.*;
import Entity.*;

public class Update
{
    public static void update() {
        while (true) {
            if (EntityManager.InMenu || EntityManager.pause) {
                MenuKeyboard.update();
            }
            if (!EntityManager.InMenu) {
                Camera.move();
            }
            if (!EntityManager.InMenu) {
                ProjectilesManager.update();
            }
            if (!EntityManager.InMenu) {
                ParticlesManager.update();
            }
            EntityManager.update();
            if (!SongButton.mute) {
                if (!EntityManager.InMenu && !EntityPlayer.dead && EntityManager.Extra && PlaySong.extra.getFramePosition() > 7767000) {
                    PlaySong.extra.setFramePosition(316000);
                }
                if (!EntityManager.InMenu && !EntityPlayer.dead && !EntityManager.Extra && PlaySong.game.getFramePosition() > 6559000) {
                    PlaySong.game.setFramePosition(1091100);
                }
                if (EntityManager.InMenu && PlaySong.menu.getFramePosition() > 8861400) {
                    PlaySong.menu.setFramePosition(8500);
                }
            }
            DisplayManager.update();
            Camera.background();
            ParticlesManager.render();
            ProjectilesManager.render();
            EntityManager.render();
            ProjectilesManager.light();
            EntityManager.light();
            if (!EntityManager.InMenu) {
                if (LangButton.lang.equals("FR")) {
                    if (EntityManager.Extra) {
                        Loader.text.drawString(Display.getWidth() - Loader.text.getWidth("Meilleur Score : " + EntityPlayer.extraHighScore) - Camera.scrollX, 0.0f, "Meilleur Score : " + EntityPlayer.extraHighScore, Color.cyan);
                    }
                    else {
                        Loader.text.drawString(Display.getWidth() - Loader.text.getWidth("Meilleur Score : " + EntityPlayer.highScore) - Camera.scrollX, 0.0f, "Meilleur Score : " + EntityPlayer.highScore, Color.cyan);
                    }
                    Loader.text.drawString(Display.getWidth() - Loader.text.getWidth("Score : " + EntityPlayer.score) - Camera.scrollX, 25.0f, "Score : " + EntityPlayer.score, Color.cyan);
                    if (EntityPlayer.up <= 5) {
                        Loader.text.drawString(Display.getWidth() - Loader.text.getWidth("Puissance : " + EntityPlayer.up) - Camera.scrollX, 50.0f, "Puissance : " + EntityPlayer.up, Color.cyan);
                    }
                    else if (EntityPlayer.up == 6) {
                        Loader.text.drawString(Display.getWidth() - Loader.text.getWidth("Puissance : OR") - Camera.scrollX, 50.0f, "Puissance : OR", Color.cyan);
                    }
                    else if (EntityPlayer.up == 7) {
                        Loader.text.drawString(Display.getWidth() - Loader.text.getWidth("Puissance : Ultime") - Camera.scrollX, 50.0f, "Puissance : Ultime", Color.cyan);
                    }
                    if (EntityManager.IAon) {
                        Loader.text.drawString(-Camera.scrollX, 0.0f, "Meilleur Score : " + IA.highScore, Color.green);
                        Loader.text.drawString(-Camera.scrollX, 25.0f, "Score : " + IA.score, Color.green);
                        if (IA.up <= 5) {
                            Loader.text.drawString(-Camera.scrollX, 50.0f, "Puissance : " + IA.up, Color.green);
                        }
                        else if (IA.up == 6) {
                            Loader.text.drawString(-Camera.scrollX, 50.0f, "Puissance : OR", Color.green);
                        }
                        else if (IA.up == 7) {
                            Loader.text.drawString(-Camera.scrollX, 50.0f, "Puissance : Ultime", Color.green);
                        }
                    }
                }
                else {
                    if (EntityManager.Extra) {
                        Loader.text.drawString(Display.getWidth() - Loader.text.getWidth("High Score : " + EntityPlayer.extraHighScore) - Camera.scrollX, 0.0f, "High Score : " + EntityPlayer.extraHighScore, Color.cyan);
                    }
                    else {
                        Loader.text.drawString(Display.getWidth() - Loader.text.getWidth("High Score : " + EntityPlayer.highScore) - Camera.scrollX, 0.0f, "High Score : " + EntityPlayer.highScore, Color.cyan);
                    }
                    Loader.text.drawString(Display.getWidth() - Loader.text.getWidth("Score : " + EntityPlayer.score) - Camera.scrollX, 25.0f, "Score : " + EntityPlayer.score, Color.cyan);
                    if (EntityPlayer.up <= 5) {
                        Loader.text.drawString(Display.getWidth() - Loader.text.getWidth("Power : " + EntityPlayer.up) - Camera.scrollX, 50.0f, "Power : " + EntityPlayer.up, Color.cyan);
                    }
                    else if (EntityPlayer.up == 6) {
                        Loader.text.drawString(Display.getWidth() - Loader.text.getWidth("Power : Gold") - Camera.scrollX, 50.0f, "Power : Gold", Color.cyan);
                    }
                    else if (EntityPlayer.up == 7) {
                        Loader.text.drawString(Display.getWidth() - Loader.text.getWidth("Power : Ultimate") - Camera.scrollX, 50.0f, "Power : Ultimate", Color.cyan);
                    }
                    if (EntityManager.IAon) {
                        Loader.text.drawString(-Camera.scrollX, 0.0f, "High Score : " + IA.highScore, Color.green);
                        Loader.text.drawString(-Camera.scrollX, 25.0f, "Score : " + IA.score, Color.green);
                        if (IA.up <= 5) {
                            Loader.text.drawString(-Camera.scrollX, 50.0f, "Power : " + IA.up, Color.green);
                        }
                        else if (IA.up == 6) {
                            Loader.text.drawString(-Camera.scrollX, 50.0f, "Power : Gold", Color.green);
                        }
                        else if (IA.up == 7) {
                            Loader.text.drawString(-Camera.scrollX, 50.0f, "Power : Ultimate", Color.green);
                        }
                    }
                }
            }
            if (EntityManager.InMenu) {
                Loader.text.drawString((float)(Display.getWidth() - Loader.text.getWidth("1.0 Pre 2")), (float)(Display.getHeight() - Loader.text.getHeight()), "1.0 Pre 2", Color.white);
            }
        }
    }
}
