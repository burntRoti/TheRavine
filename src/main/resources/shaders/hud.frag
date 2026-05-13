#version 330 core

/**
 * HUD Fragment Shader
 *
 * Uniforms:
 *   vec3 color — solid RGB color
 */

out vec4 outColor;

uniform vec3 color;

void main() {
    outColor = vec4(color, 1.0);
}
