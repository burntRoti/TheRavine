package com.theravine.graphics;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryUtil;

import com.theravine.util.Constants;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

/**
 * The ONLY class allowed to make direct OpenGL calls.
 * Manages rendering state, projection/view matrices, fog, lighting, HUD, and text.
 */
public class Renderer {

    private static final Logger LOGGER = Logger.getLogger(Renderer.class.getName());
    private static final int MAX_LIGHTS = 8;

    private final Matrix4f projectionMatrix;
    private final Matrix4f viewMatrix;
    private ShaderProgram shaderProgram;
    private ShaderProgram hudShader;
    private ShaderProgram textShader;
    private Mesh hudQuad;
    private final Matrix4f hudProjection;
    private int windowWidth;
    private int windowHeight;

    // Text rendering
    private int textVao;
    private int textVbo;
    private static final int TEXT_VERTICES = 6 * 4; // 6 vertices, 4 floats each (x,y,u,v)

    private final List<PointLight> pointLights;

    public Renderer() {
        this.projectionMatrix = new Matrix4f();
        this.viewMatrix = new Matrix4f();
        this.hudProjection = new Matrix4f();
        this.pointLights = new ArrayList<>();
    }

    public void init() throws Exception {
        LOGGER.info("Initializing renderer");
        shaderProgram = new ShaderProgram("shaders/basic.vert", "shaders/fog_lighting.frag");
        hudShader = new ShaderProgram("shaders/hud.vert", "shaders/hud.frag");
        textShader = new ShaderProgram("shaders/text.vert", "shaders/text.frag");
        hudQuad = Mesh.createQuad();

        // Text VAO/VBO
        textVao = glGenVertexArrays();
        textVbo = glGenBuffers();
        glBindVertexArray(textVao);
        glBindBuffer(GL_ARRAY_BUFFER, textVbo);
        glBufferData(GL_ARRAY_BUFFER, TEXT_VERTICES * Float.BYTES, GL_DYNAMIC_DRAW);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(0, 2, GL_FLOAT, false, 4 * Float.BYTES, 0);
        glEnableVertexAttribArray(1);
        glVertexAttribPointer(1, 2, GL_FLOAT, false, 4 * Float.BYTES, 2 * Float.BYTES);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glBindVertexArray(0);

        glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);
        glCullFace(GL_BACK);
        LOGGER.info("Renderer initialized");
    }

    public void resize(int width, int height) {
        this.windowWidth = width;
        this.windowHeight = height;
        glViewport(0, 0, width, height);
        float aspect = (float) width / (float) Math.max(height, 1);
        projectionMatrix.setPerspective(
                (float) Math.toRadians(Constants.FIELD_OF_VIEW),
                aspect,
                Constants.NEAR_PLANE,
                Constants.FAR_PLANE
        );
    }

    public void clear() {
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
    }

    public void beginFrame(Camera camera) {
        shaderProgram.bind();
        viewMatrix.set(camera.getViewMatrix());
        shaderProgram.setUniform("projectionMatrix", projectionMatrix);
        shaderProgram.setUniform("viewMatrix", viewMatrix);
        shaderProgram.setUniform("ambientLevel", Constants.AMBIENT_DARKNESS);
        shaderProgram.setUniform("fogDensity", 0.15f);
        shaderProgram.setUniform("fogColor", new Vector3f(0.0f, 0.0f, 0.0f));
        shaderProgram.setUniform("cameraPos", camera.getPosition());

        int lightCount = Math.min(pointLights.size(), MAX_LIGHTS);
        shaderProgram.setUniform("lightCount", lightCount);
        for (int i = 0; i < lightCount; i++) {
            PointLight light = pointLights.get(i);
            String prefix = "pointLights[" + i + "]";
            shaderProgram.setUniform(prefix + ".position", light.getPosition());
            shaderProgram.setUniform(prefix + ".color", light.getColor());
            shaderProgram.setUniform(prefix + ".radius", light.getRadius());
            shaderProgram.setUniform(prefix + ".intensity", light.getIntensity());
        }
    }

    public void renderMesh(Mesh mesh, Matrix4f modelMatrix) {
        shaderProgram.setUniform("modelMatrix", modelMatrix);
        mesh.render();
    }

    public void endFrame() {
        shaderProgram.unbind();
    }

    public void beginHUD(int width, int height) {
        glDisable(GL_DEPTH_TEST);
        glDisable(GL_CULL_FACE);
        hudShader.bind();
        hudProjection.setOrtho2D(0.0f, width, height, 0.0f);
        hudShader.setUniform("projectionMatrix", hudProjection);
    }

    public void renderHUDElement(float x, float y, float width, float height, Vector3f color) {
        Matrix4f model = new Matrix4f()
                .translate(x, y, 0.0f)
                .scale(width, height, 1.0f);
        hudShader.setUniform("modelMatrix", model);
        hudShader.setUniform("color", color);
        hudQuad.render();
    }

    public void endHUD() {
        hudShader.unbind();
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);
    }

    /**
     * Begins text rendering.
     *
     * @param width  framebuffer width
     * @param height framebuffer height
     */
    public void beginText(int width, int height) {
        glDisable(GL_DEPTH_TEST);
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        textShader.bind();
        hudProjection.setOrtho2D(0.0f, width, height, 0.0f);
        textShader.setUniform("projectionMatrix", hudProjection);
    }

    /**
     * Renders a single character quad for text.
     *
     * @param x0    left
     * @param y0    top
     * @param x1    right
     * @param y1    bottom
     * @param s0    texture left
     * @param t0    texture top
     * @param s1    texture right
     * @param t1    texture bottom
     * @param color text color
     * @param texId font texture
     */
    public void renderTextQuad(float x0, float y0, float x1, float y1,
                                float s0, float t0, float s1, float t1,
                                Vector3f color, int texId) {
        float[] data = {
            x0, y0, s0, t0,
            x0, y1, s0, t1,
            x1, y1, s1, t1,
            x0, y0, s0, t0,
            x1, y1, s1, t1,
            x1, y0, s1, t0,
        };

        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_2D, texId);
        textShader.setUniform("fontAtlas", 0);
        textShader.setUniform("textColor", color);

        glBindVertexArray(textVao);
        glBindBuffer(GL_ARRAY_BUFFER, textVbo);
        FloatBuffer buffer = MemoryUtil.memAllocFloat(data.length);
        buffer.put(data).flip();
        glBufferSubData(GL_ARRAY_BUFFER, 0, buffer);
        MemoryUtil.memFree(buffer);

        glDrawArrays(GL_TRIANGLES, 0, 6);

        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glBindVertexArray(0);
    }

    /**
     * Ends text rendering.
     */
    public void endText() {
        textShader.unbind();
        glDisable(GL_BLEND);
        glEnable(GL_DEPTH_TEST);
    }

    public void addPointLight(PointLight light) {
        pointLights.add(light);
    }

    public void clearLights() {
        pointLights.clear();
    }

    public void cleanup() {
        LOGGER.info("Cleaning up renderer");
        if (shaderProgram != null) {
            shaderProgram.cleanup();
        }
        if (hudShader != null) {
            hudShader.cleanup();
        }
        if (textShader != null) {
            textShader.cleanup();
        }
        if (hudQuad != null) {
            hudQuad.cleanup();
        }
        glDeleteBuffers(textVbo);
        glDeleteVertexArrays(textVao);
    }

    public Matrix4f getProjectionMatrix() {
        return projectionMatrix;
    }

    public Matrix4f getViewMatrix() {
        return viewMatrix;
    }
}
