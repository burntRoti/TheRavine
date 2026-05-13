#version 330 core

/**
 * HUD Vertex Shader
 *
 * Uniforms:
 *   mat4 projectionMatrix — orthographic 2D projection
 *   mat4 modelMatrix      — element transform
 *
 * Attributes:
 *   vec3 inPosition — vertex position (layout 0)
 */

layout(location = 0) in vec3 inPosition;

uniform mat4 projectionMatrix;
uniform mat4 modelMatrix;

void main() {
    gl_Position = projectionMatrix * modelMatrix * vec4(inPosition, 1.0);
}
