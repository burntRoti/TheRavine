package com.theravine.ui;

import org.joml.Vector3f;
import org.lwjgl.stb.STBTTAlignedQuad;
import org.lwjgl.stb.STBTTBakedChar;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import com.theravine.graphics.Renderer;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.logging.Logger;

import static org.lwjgl.stb.STBTruetype.*;

/**
 * Bitmap font renderer using STB Truetype.
 * Renders text as textured quads in screen space.
 */
public class FontRenderer {

    private static final Logger LOGGER = Logger.getLogger(FontRenderer.class.getName());
    private static final int BITMAP_W = 1024;
    private static final int BITMAP_H = 1024;
    private static final int FIRST_CHAR = 32;
    private static final int NUM_CHARS = 96;
    private static final float FONT_HEIGHT = 32.0f;

    private int fontTexture;
    private final STBTTBakedChar.Buffer charData;
    private boolean initialized = false;

    public FontRenderer() {
        this.charData = STBTTBakedChar.malloc(NUM_CHARS);
    }

    public void loadFont(String fontPath) throws IOException {
        ByteBuffer ttfBuffer = loadTTF(Paths.get(fontPath));
        if (ttfBuffer == null) {
            throw new IOException("Failed to load font: " + fontPath);
        }

        ByteBuffer bitmap = MemoryUtil.memAlloc(BITMAP_W * BITMAP_H);
        stbtt_BakeFontBitmap(ttfBuffer, FONT_HEIGHT, bitmap, BITMAP_W, BITMAP_H, FIRST_CHAR, charData);

        fontTexture = org.lwjgl.opengl.GL11.glGenTextures();
        org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, fontTexture);
        org.lwjgl.opengl.GL11.glTexImage2D(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, 0,
                org.lwjgl.opengl.GL11.GL_RED, BITMAP_W, BITMAP_H, 0,
                org.lwjgl.opengl.GL11.GL_RED, org.lwjgl.opengl.GL11.GL_UNSIGNED_BYTE, bitmap);
        org.lwjgl.opengl.GL11.glTexParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,
                org.lwjgl.opengl.GL11.GL_TEXTURE_MIN_FILTER, org.lwjgl.opengl.GL11.GL_LINEAR);
        org.lwjgl.opengl.GL11.glTexParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,
                org.lwjgl.opengl.GL11.GL_TEXTURE_MAG_FILTER, org.lwjgl.opengl.GL11.GL_LINEAR);
        org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, 0);

        MemoryUtil.memFree(bitmap);
        MemoryUtil.memFree(ttfBuffer);

        initialized = true;
        LOGGER.info("Font loaded: " + fontPath);
    }

    public void loadSystemFont() {
        String[] fallbacks = {
            "C:/Windows/Fonts/arial.ttf",
            "C:/Windows/Fonts/segoeui.ttf",
            "C:/Windows/Fonts/calibri.ttf",
            "C:/Windows/Fonts/tahoma.ttf"
        };
        for (String path : fallbacks) {
            try {
                loadFont(path);
                return;
            } catch (IOException e) {
                // try next
            }
        }
        LOGGER.warning("No system font could be loaded — text rendering disabled");
    }

    private ByteBuffer loadTTF(Path path) throws IOException {
        try (FileChannel fc = FileChannel.open(path, StandardOpenOption.READ)) {
            ByteBuffer buffer = MemoryUtil.memAlloc((int) fc.size());
            fc.read(buffer);
            buffer.flip();
            return buffer;
        }
    }

    /**
     * Renders text at the given screen position.
     */
    public void renderText(Renderer renderer, String text, float startX, float startY, Vector3f color) {
        if (!initialized || text == null || text.isEmpty()) {
            return;
        }

        try (MemoryStack stack = MemoryStack.stackPush()) {
            STBTTAlignedQuad quad = STBTTAlignedQuad.malloc(stack);
            FloatBuffer xBuf = stack.mallocFloat(1);
            FloatBuffer yBuf = stack.mallocFloat(1);

            xBuf.put(0, startX);
            yBuf.put(0, startY + FONT_HEIGHT);

            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                if (c < FIRST_CHAR || c >= FIRST_CHAR + NUM_CHARS) {
                    c = '?';
                }

                stbtt_GetBakedQuad(charData, BITMAP_W, BITMAP_H, c - FIRST_CHAR, xBuf, yBuf, quad, true);

                float x0 = quad.x0();
                float y0 = quad.y0();
                float x1 = quad.x1();
                float y1 = quad.y1();
                float s0 = quad.s0();
                float t0 = quad.t0();
                float s1 = quad.s1();
                float t1 = quad.t1();

                if (x1 < 0 || x0 > 3000 || y1 < 0 || y0 > 3000) {
                    continue;
                }

                renderer.renderTextQuad(x0, y0, x1, y1, s0, t0, s1, t1, color, fontTexture);
            }
        }
    }

    public boolean isInitialized() {
        return initialized;
    }

    public float getFontHeight() {
        return FONT_HEIGHT;
    }

    public void cleanup() {
        if (fontTexture != 0) {
            org.lwjgl.opengl.GL11.glDeleteTextures(fontTexture);
        }
        charData.free();
    }
}
