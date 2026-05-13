#version 330 core

/**
 * Fragment Shader — Fog + Lighting
 *
 * Uniforms:
 *   vec3  cameraPos      — viewer position
 *   float ambientLevel   — base ambient brightness (e.g. 0.05)
 *   float fogDensity     — exponential fog density (e.g. 0.15)
 *   vec3  fogColor       — fog color (black)
 *   int   lightCount     — active point lights (max 8)
 *
 * PointLight struct uniforms (array index i):
 *   pointLights[i].position  — vec3
 *   pointLights[i].color     — vec3
 *   pointLights[i].radius    — float
 *   pointLights[i].intensity — float
 */

in vec3 fragPos;
in vec3 fragNormal;
in vec2 fragTexCoord;

out vec4 outColor;

uniform vec3 cameraPos;
uniform float ambientLevel;
uniform float fogDensity;
uniform vec3 fogColor;
uniform int lightCount;

struct PointLight {
    vec3 position;
    vec3 color;
    float radius;
    float intensity;
};

uniform PointLight pointLights[8];

void main() {
    vec3 normal = normalize(fragNormal);
    vec3 viewDir = normalize(cameraPos - fragPos);

    vec3 result = vec3(0.0);

    // Ambient
    result += vec3(ambientLevel);

    // Point lights (Phong per-fragment)
    for (int i = 0; i < lightCount; i++) {
        PointLight light = pointLights[i];
        vec3 lightDir = light.position - fragPos;
        float distance = length(lightDir);
        lightDir = normalize(lightDir);

        if (distance > light.radius) {
            continue;
        }

        // Attenuation
        float attenuation = 1.0 - (distance / light.radius);
        attenuation = max(attenuation, 0.0);
        attenuation = attenuation * attenuation;

        // Diffuse
        float diff = max(dot(normal, lightDir), 0.0);
        vec3 diffuse = diff * light.color * light.intensity * attenuation;

        // Specular
        vec3 reflectDir = reflect(-lightDir, normal);
        float spec = pow(max(dot(viewDir, reflectDir), 0.0), 32.0);
        vec3 specular = spec * light.color * light.intensity * attenuation * 0.3;

        result += diffuse + specular;
    }

    // Brighter base color for visibility
    vec3 objectColor = vec3(0.75, 0.72, 0.68);
    result *= objectColor;

    // Fog - reduced impact so torch is more visible
    float dist = length(cameraPos - fragPos);
    float fogFactor = exp(-fogDensity * dist * 0.6);
    fogFactor = clamp(fogFactor, 0.0, 1.0);
    result = mix(fogColor, result, fogFactor);

    outColor = vec4(result, 1.0);
}
