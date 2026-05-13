#version 330 core

/**
 * Text Vertex Shader
 *
 * Uniforms:
 *   mat4 projectionMatrix — orthographic 2D projection
 *
 * Attributes:
 *   vec2 inPosition — vertex position (layout 0)
 *   vec2 inTexCoord — texture UV (layout 1)
 */

layout(location = 0) in vec2 inPosition;
layout(location = 1) in vec2 inTexCoord;

out vec2 fragTexCoord;

uniform mat4 projectionMatrix;

void main() {
    gl_Position = projectionMatrix * vec4(inPosition, 0.0, 1.0);
    fragTexCoord = inTexCoord;
}
