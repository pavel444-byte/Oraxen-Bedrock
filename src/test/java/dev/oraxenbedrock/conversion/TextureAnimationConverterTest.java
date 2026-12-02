package dev.oraxenbedrock.conversion;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TextureAnimationConverterTest {
    @TempDir Path temp;

    @Test
    void infersSquareFramesFromTheShorterImageSide() throws Exception {
        checkFrames(16, 4, 4, 4, 4, "");
        checkFrames(4, 16, 4, 4, 4, "");
    }

    @Test
    void widthAloneKeepsTheFullImageHeight() throws Exception {
        checkFrames(8, 6, 4, 6, 2, "\"width\":4,");
    }

    @Test
    void heightAloneKeepsTheFullImageWidth() throws Exception {
        checkFrames(6, 8, 6, 4, 2, "\"height\":4,");
    }

    @Test
    void explicitFrameSizeReadsTheGridInRowMajorOrder() throws Exception {
        checkFrames(8, 12, 4, 6, 4, "\"width\":4,\"height\":6,");
    }

    private void checkFrames(int width, int height, int frameWidth, int frameHeight,
                             int count, String dimensions) throws Exception {
        Path source = temp.resolve("source.png");
        Path target = temp.resolve("out/converted.png");
        BufferedImage sheet = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        int columns = width / frameWidth;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int index = y / frameHeight * columns + x / frameWidth;
                sheet.setRGB(x, y, color(index));
            }
        }
        ImageIO.write(sheet, "png", source.toFile());
        Files.writeString(source.resolveSibling("source.png.mcmeta"),
                "{\"animation\":{" + dimensions + "\"frametime\":3}}");

        var warnings = new ArrayList<String>();
        var animation = new TextureAnimationConverter().install(source, target, warnings);
        assertNotNull(animation, () -> warnings.toString());
        assertTrue(warnings.isEmpty(), () -> warnings.toString());
        assertEquals(frameWidth, animation.frameWidth());
        assertEquals(frameHeight, animation.frameHeight());
        assertEquals(count, animation.frameCount());
        assertEquals(count == 4 ? List.of(0, 1, 2, 3) : List.of(0, 1), animation.frames());
        assertEquals(3, animation.ticksPerFrame());

        BufferedImage strip = ImageIO.read(target.toFile());
        assertEquals(frameWidth, strip.getWidth());
        assertEquals(frameHeight * count, strip.getHeight());
        for (int index = 0; index < count; index++) {
            assertEquals(color(index), strip.getRGB(frameWidth - 1, (index + 1) * frameHeight - 1));
        }
    }

    private static int color(int index) {
        return 0xff000000 | (index + 1) * 0x00172531;
    }
}
