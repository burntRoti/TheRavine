#version 330 core

/**
 * Vertex Shader — The Ravine
 *
 * Uniforms:
 *   mat4 projectionMatrix — camera projection
 *   mat4 viewMatrix       — camera view
 *   mat4 modelMatrix      — object transform
 *
 * Attributes:
 *   vec3 inPosition  — vertex position (layout 0)
 *   vec3 inNormal    — vertex normal   (layout 1)
 *   vec2 inTexCoord  — texture UV      (layout 2)
 */

layout(location = 0) in vec3 inPosition;
layout(location = 1) in vec3 inNormal;
layout(location = 2) in vec2 inTexCoord;

uniform mat4 projectionMatrix;
uniform mat4 viewMatrix;
uniform mat4 modelMatrix;

out vec3 fragPos;
out vec3 fragNormal;
out vec2 fragTexCoord;

void main() {
    vec4 worldPos = modelMatrix * vec4(inPosition, 1.0);
    fragPos = worldPos.xyz;
    fragNormal = mat3(transpose(inverse(modelMatrix))) * inNormal;
    fragTexCoord = inTexCoord;
    gl_Position = projectionMatrix * viewMatrix * worldPos;
}
