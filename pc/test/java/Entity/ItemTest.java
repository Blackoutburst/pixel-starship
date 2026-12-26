package Entity;

import Game.Camera;
import Graphics.TextureLoader;
import Projectiles.Projectile;
import Projectiles.ProjectilesManager;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;
import org.newdawn.slick.opengl.Texture;
import pc.ExtraGame;
import pc.Keys;

/** Where each item can be picked up, how big its picture is, what it does to the power at every level; and when the two warnings come. */
public final class ItemTest {
    public static void main(String[] args) throws Exception {
        power();
        pickup();
        pictures();
        ultimateHowOften();
        warnings();
        bullets();
        RulesTest.end();
    }

    private static String powers(int kind) {
        StringBuilder out = new StringBuilder();
        for (int power = 0; power <= 7; power++) {
            RulesTest.only(kind, 900, 450);
            EntityPlayer.up = power;
            ExtraGame.frame(0);
            out.append(EntityPlayer.up);
        }
        return out.toString();
    }

    private static void power() {
        RulesTest.check("power after a green power up at 0 to 7", "12345567", powers(Peek.POWER_UP));
        RulesTest.check("after gold", "66666667", powers(Peek.GOLD_POWER));
        RulesTest.check("after ultimate, gold never taken before", "01234577", powers(Peek.ULTIMATE_POWER));
        RulesTest.check("after a red power down", "00123456", powers(Peek.POWER_DOWN));
        for (int kind : new int[] {Peek.SHIELD, Peek.GOLD_SHIELD, Peek.ULTIMATE_SHIELD, Peek.POINT, Peek.X_POINT}) {
            RulesTest.check("item " + kind + " does nothing to the power", "01234567", powers(kind));
        }
    }

    /** All items: taken exactly when the ship's 90x90 and the item's 180x180 overlap. Power downs are one frame late. */
    private static void pickup() {
        java.util.Random random = new java.util.Random(4);
        for (int kind = Peek.POWER_UP; kind <= Peek.POWER_DOWN; kind++) {
            int wrong = 0;
            int taken = 0;
            float w = 0;
            float h = 0;
            for (int i = 0; i < 2000; i++) {
                Entity e = RulesTest.only(kind, 915 - 220 + random.nextInt(360), 495 - 220 + random.nextInt(350));
                EntityPlayer.up = 6; // otherwise the ultimate power cannot be taken
                w = e.w;
                h = e.h;
                float x = e.x;
                float y = e.y;
                float ship = EntityPlayer.xc;
                ExtraGame.frame(0);
                // Power downs are in the list of the rocks, which is updated before the ship: they see its place of the frame before.
                ship = kind == Peek.POWER_DOWN ? ship : EntityPlayer.xc;
                boolean overlap = ship + 90 > x && ship < x + 180 && EntityPlayer.yc + 90 > y && EntityPlayer.yc < y + 180;
                wrong += overlap == e.dead ? 0 : 1;
                taken += e.dead ? 1 : 0;
            }
            RulesTest.check("item " + kind + ": size, places where 90x90 on 180x180 is not the rule", "180.0x180.0 0 true", w + "x" + h + " " + wrong + " " + (taken > 500 && taken < 1500));
        }
    }

    /** What can be seen of the picture: the item is drawn 180x180 with one 32x32 field of its file, and most of that is empty. */
    private static void pictures() throws Exception {
        for (String name : new String[] {"power", "goldPower", "ultimatePower", "powerDown", "shieldItem", "goldShield", "ultimateShield", "point", "xPoint"}) {
            BufferedImage image = ImageIO.read(new File("../legacy/res/" + name + ".png"));
            StringBuilder out = new StringBuilder();
            for (int field = 0; field < 2; field++) { // the two it changes between
                int left = 32;
                int top = 32;
                int right = 0;
                int bottom = 0;
                for (int x = 0; x < 32; x++) {
                    for (int y = 0; y < 32; y++) {
                        if (image.getRGB(field * 32 + x, y) >>> 24 != 0) {
                            left = Math.min(left, x);
                            top = Math.min(top, y);
                            right = Math.max(right, x + 1);
                            bottom = Math.max(bottom, y + 1);
                        }
                    }
                }
                double scale = 180 / 32.0;
                out.append(String.format(Locale.ROOT, "%.0fx%.0f at %.0f,%.0f ", (right - left) * scale, (bottom - top) * scale, left * scale, top * scale));
            }
            String one = name.toLowerCase(Locale.ROOT).contains("power") ? "73x79 at 51,51 " : "79x79 at 51,51 ";
            RulesTest.check("picture of " + name + ", what is not empty", image.getWidth() + "x" + image.getHeight() + " " + one + one, image.getWidth() + "x" + image.getHeight() + " " + out);
        }
    }

    /** Frames of flight between two ultimate powers, and until the first. */
    private static void ultimateHowOften() {
        RulesTest.quiet(1);
        int frame = 0;
        int first = 0;
        for (; EntityPlayer.xc < 300000 - 90 && !EntityPlayer.dead; frame++) {
            EntityPlayer.shield = 1000; // the giant ship fires
            ExtraGame.frame(0);
            first = first == 0 && EntityPlayer.xc >= 225000 - 90 ? frame : first;
        }
        RulesTest.check("the first ultimate power, frames after the start", "12854 to 16803", first + " to " + frame);
        float low = Float.MAX_VALUE;
        float high = 0;
        for (int i = 0; i < 3000; i++) {
            ExtraGame.start(i);
            Entity e = RulesTest.firstOf(Peek.ULTIMATE_POWER);
            RulesTest.empty();
            EntityManager.Items.add(e);
            EntityPlayer.up = 6;
            ExtraGame.frame(0);
            e.x = 900 - Camera.scrollX;
            e.y = 450;
            float before = e.x;
            ExtraGame.frame(0);
            low = Math.min(low, e.x - before);
            high = Math.max(high, e.x - before);
        }
        RulesTest.check("the next one after it was taken: 300000 to 400000 further, 15789 to 21053 frames at full speed", true,
                low >= 299999 && low < 300500 && high <= 400001 && high > 399500);
    }

    private static final class Binds extends Texture {
        int count;

        @Override
        public void bind() {
            count++;
        }
    }

    /** Flies from the start with nothing in the way. Everything as x of the ship and frame, by what the game itself draws and does. */
    private static void warnings() throws ReflectiveOperationException {
        Field strength = EntityPlayer.class.getDeclaredField("a");
        strength.setAccessible(true);
        Texture warning = TextureLoader.warning;
        Texture beam = TextureLoader.backshipLazer;
        Binds warnings = new Binds();
        Binds beams = new Binds();
        TextureLoader.warning = warnings;
        TextureLoader.backshipLazer = beams;
        RulesTest.quiet(1);
        StringBuilder out = new StringBuilder();
        boolean shown = false;
        boolean lasers = false;
        boolean giant = false;
        boolean whole = false;
        boolean aims = false;
        for (int frame = 1; ProjectilesManager.BSprojectiles.isEmpty(); frame++) {
            warnings.count = 0;
            beams.count = 0;
            ExtraGame.frame(0);
            String at = Math.round(EntityPlayer.xc) + "/" + frame;
            // Drawn from x 22500 to 25000 and 50000 to 52500, but it fades away before the end.
            if (warnings.count > 0 && strength.getFloat(Peek.player()) > 0 != shown) {
                shown = !shown;
                out.append(shown ? "warning " : "faded ").append(at).append(", ");
            }
            if (beams.count > 0 && !lasers) {
                lasers = true;
                out.append("edge lasers drawn ").append(at).append(", ");
            }
            float front = Peek.giantShip().x + 213 + Camera.scrollX;
            if (front > 0.5 && !giant) {
                giant = true;
                out.append("giant ship ").append(at).append(", ");
            }
            if (front > 212.5 && !whole) {
                whole = true;
                out.append("all of it ").append(at).append(", ");
            }
            if (BackShip.aim && !aims) {
                aims = true;
                out.append("aims ").append(at).append(", ");
            }
            if (!ProjectilesManager.BSprojectiles.isEmpty()) {
                out.append("fires ").append(at);
            }
        }
        TextureLoader.warning = warning;
        TextureLoader.backshipLazer = beam;
        RulesTest.check("warnings, x/frame", "warning 22511/1826, faded 24149/1945, warning 50016/3608, edge lasers drawn 50033/3609, giant ship 50033/3609, "
                + "faded 51835/3713, all of it 53728/3821, aims 55200/3904, fires 58202/4071", out.toString());

        // When the edges begin to kill.
        for (int key : new int[] {Keys.UP, Keys.DOWN}) {
            RulesTest.quiet(1);
            int frame = RulesTest.framesUntil(5000, key, i -> EntityPlayer.dead);
            // At the death the ship's place is no longer copied to xc.
            RulesTest.check("a ship at the " + (key == Keys.UP ? "top" : "bottom") + " edge dies at x/frame", "51018/3666", Math.round(Peek.player().x) + "/" + frame);
        }

        // The first enemies: x of the ship in the middle of the screen when one comes into sight.
        float first = Float.MAX_VALUE;
        double sum = 0;
        for (int seed = 0; seed < 3000; seed++) {
            ExtraGame.start(seed);
            float nearest = Float.MAX_VALUE;
            for (Entity e : EntityManager.Enemy) {
                nearest = Math.min(nearest, e.x);
            }
            first = Math.min(first, nearest);
            sum += nearest / 3000;
        }
        java.lang.System.out.printf(Locale.ROOT, "      nearest enemy: at x %.0f at the earliest, %.0f on average; in sight 1005 before that for a ship in the middle%n", first, sum);
        RulesTest.check("no enemy before x 25000, on average the first is within 28000 to 29000", true, first >= 25000 && first < 25010 && sum > 28000 && sum < 29000);
    }

    /** Pixels per frame on the screen at full flight speed. */
    private static void bullets() {
        RulesTest.check("machine gun, bullet right and down per frame", "-25,0 ", speeds(Peek.MACHINE_GUN));
        RulesTest.check("shotgun, its 5 bullets", "-21,-7 -22,-4 -23,-1 -22,2 -22,5 ", speeds(Peek.SHOTGUN));
        for (int kind = Peek.MACHINE_GUN; kind <= Peek.SNIPER; kind++) {
            Entity e = RulesTest.only(kind, 1830 + 3000, 495);
            EntityPlayer.shield = 1000;
            int on = RulesTest.framesUntil(1000, 0, i -> !ProjectilesManager.Eprojectiles.isEmpty());
            boolean justArrived = e.x + Camera.scrollX > 1829 && on * 10.5 > 3000 && on * 10 < 3020;
            RulesTest.check("enemy " + kind + " fires in the frame it reaches the edge, bullets", "true " + (kind == Peek.SHOTGUN ? 5 : 1), justArrived + " " + ProjectilesManager.Eprojectiles.size());
        }
        StringBuilder shots = new StringBuilder();
        for (int power = 5; power <= 7; power += 2) {
            RulesTest.quiet(1);
            Camera.speed = 4500;
            EntityPlayer.up = power;
            ExtraGame.frame(Keys.FIRE);
            Projectile p = null;
            for (Projectile one : ProjectilesManager.projectiles) {
                p = one.rotation == 0 ? one : p;
            }
            float x = p.x + Camera.scrollX;
            ExtraGame.frame(0);
            shots.append(Math.round(p.x + Camera.scrollX - x)).append(" ");
        }
        RulesTest.check("own shots on the screen, power 5 and 7", "41 51 ", shots.toString());
    }

    private static String speeds(int kind) {
        RulesTest.only(kind, 1829, 495);
        Camera.speed = 4500;
        EntityPlayer.shield = 1000;
        ProjectilesManager.Eprojectiles.clear();
        RulesTest.framesUntil(200, 0, i -> !ProjectilesManager.Eprojectiles.isEmpty());
        List<Projectile> all = List.copyOf(ProjectilesManager.Eprojectiles);
        float[] x = new float[all.size()];
        float[] y = new float[all.size()];
        for (int i = 0; i < x.length; i++) {
            x[i] = all.get(i).x + Camera.scrollX;
            y[i] = all.get(i).y;
        }
        ExtraGame.frame(0);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < x.length; i++) {
            out.append(Math.round(all.get(i).x + Camera.scrollX - x[i])).append(",").append(Math.round(all.get(i).y - y[i])).append(" ");
        }
        return out.toString();
    }
}
