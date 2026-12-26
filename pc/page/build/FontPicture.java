import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/**
 * Draws the letters of the game's font.ttf into one picture, the way Slick's TrueTypeFont does when the original starts (size 16, no smoothing:
 * legacy/Game/Loader.java:80), and writes their widths. Arguments: font.ttf, font.png, font.json.
 */
public final class FontPicture {
    private static final int CELL = 64; // as in java/Game/Text.java

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        Font font = Font.createFont(Font.TRUETYPE_FONT, new File(args[0])).deriveFont(16.0f);
        BufferedImage picture = new BufferedImage(16 * CELL, 16 * CELL, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = picture.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setFont(font);
        g.setColor(Color.WHITE);
        FontMetrics metrics = g.getFontMetrics();
        StringBuilder widths = new StringBuilder();
        for (char letter = 0; letter < 256; letter++) {
            int x = letter % 16 * CELL;
            int y = letter / 16 * CELL;
            g.setClip(x, y, CELL, CELL);
            g.drawString(String.valueOf(letter), x, y + metrics.getAscent());
            widths.append(letter == 0 ? "" : ",").append(Math.max(1, metrics.charWidth(letter)));
        }
        if (metrics.getHeight() > CELL) {
            throw new IllegalStateException("The letters are too high: " + metrics.getHeight());
        }
        ImageIO.write(picture, "png", new File(args[1]));
        Files.writeString(Path.of(args[2]), "{\"height\":" + metrics.getHeight() + ",\"widths\":[" + widths + "]}\n");
    }
}
