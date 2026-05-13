package com.theravine.graphics;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.glBindFragDataLocation;

/**
 * Loads, compiles, and links vertex and fragment shaders.
 * Provides uniform setters for common types.
 */
public class ShaderProgram {

    private static final Logger LOGGER = Logger.getLogger(ShaderProgram.class.getName());

    private final int programId;

    /**
     * Loads and compiles shaders from classpath resources.
     *
     * @param vertexResource   path to .vert resource
     * @param fragmentResource path to .frag resource
     * @throws Exception if shader compilation or linking fails
     */
    public ShaderProgram(String vertexResource, String fragmentResource) throws Exception {
        String vertexSource = loadResource(vertexResource);
        String fragmentSource = loadResource(fragmentResource);

        int vertexId = compileShader(vertexSource, GL_VERTEX_SHADER);
        int fragmentId = compileShader(fragmentSource, GL_FRAGMENT_SHADER);

        programId = glCreateProgram();
        if (programId == 0) {
            throw new RuntimeException("Failed to create shader program");
        }

        glAttachShader(programId, vertexId);
        glAttachShader(programId, fragmentId);

        glBindAttribLocation(programId, 0, "inPosition");
        glBindAttribLocation(programId, 1, "inNormal");
        glBindAttribLocation(programId, 2, "inTexCoord");

        glLinkProgram(programId);
        if (glGetProgrami(programId, GL_LINK_STATUS) == GL_FALSE) {
            String info = glGetProgramInfoLog(programId);
            throw new RuntimeException("Shader linking failed: " + info);
        }

        glValidateProgram(programId);
        if (glGetProgrami(programId, GL_VALIDATE_STATUS) == GL_FALSE) {
            String info = glGetProgramInfoLog(programId);
            LOGGER.warning("Shader validation warning: " + info);
        }

        glDetachShader(programId, vertexId);
        glDetachShader(programId, fragmentId);
        glDeleteShader(vertexId);
        glDeleteShader(fragmentId);

        LOGGER.info("Shader program linked: " + vertexResource + " + " + fragmentResource);
    }

    private String loadResource(String path) throws Exception {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(path)) {
            if (is == null) {
                throw new RuntimeException("Resource not found: " + path);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        }
    }

    private int compileShader(String source, int type) {
        int id = glCreateShader(type);
        glShaderSource(id, source);
        glCompileShader(id);
        if (glGetShaderi(id, GL_COMPILE_STATUS) == GL_FALSE) {
            String info = glGetShaderInfoLog(id);
            throw new RuntimeException("Shader compilation failed: " + info);
        }
        return id;
    }

    /**
     * Binds this shader program for use.
     */
    public void bind() {
        glUseProgram(programId);
    }

    /**
     * Unbinds any shader program.
     */
    public void unbind() {
        glUseProgram(0);
    }

    /**
     * @return the OpenGL program ID
     */
    public int getProgramId() {
        return programId;
    }

    /**
     * Sets a mat4 uniform.
     */
    public void setUniform(String name, Matrix4f value) {
        int loc = glGetUniformLocation(programId, name);
        if (loc >= 0) {
            float[] buffer = new float[16];
            value.get(buffer);
            glUniformMatrix4fv(loc, false, buffer);
        }
    }

    /**
     * Sets a vec3 uniform.
     */
    public void setUniform(String name, Vector3f value) {
        int loc = glGetUniformLocation(programId, name);
        if (loc >= 0) {
            glUniform3f(loc, value.x, value.y, value.z);
        }
    }

    /**
     * Sets a float uniform.
     */
    public void setUniform(String name, float value) {
        int loc = glGetUniformLocation(programId, name);
        if (loc >= 0) {
            glUniform1f(loc, value);
        }
    }

    /**
     * Sets an int uniform.
     */
    public void setUniform(String name, int value) {
        int loc = glGetUniformLocation(programId, name);
        if (loc >= 0) {
            glUniform1i(loc, value);
        }
    }

    /**
     * Deletes the shader program.
     */
    public void cleanup() {
        unbind();
        if (programId != 0) {
            glDeleteProgram(programId);
        }
    }
}
