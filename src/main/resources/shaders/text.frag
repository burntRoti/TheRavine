#version 330 core

/**
 * Text Fragment Shader
 *
 * Uniforms:
 *   sampler2D fontAtlas — font bitmap texture (single channel)
 *   vec3      textColor — RGB text color
 */

in vec2 fragTexCoord;

out vec4 outColor;

uniform sampler2D fontAtlas;
uniform vec3 textColor;

void main() {
    float alpha = texture(fontAtlas, fragTexCoord).r;
    if (alpha < 0.01) {
        discard;
    }
    outColor = vec4(textColor, alpha);
}
