#version 150

in vec2 texCoord;
in vec4 vertexColor;

uniform vec4 ColorModulator;
uniform vec2 U_Size;
uniform float U_Mode;
uniform float U_Progress;
uniform float U_Pulse;
uniform float U_Param1;
uniform float U_Param2;

out vec4 fragColor;

const float TWO_PI = 6.28318530718;

// Exact SDF for an uneven capsule (smooth teardrop flame profile)
float sdUnevenCapsule(vec2 p, float r1, float r2, float h) {
    p.x = abs(p.x);
    float b = (r1 - r2) / h;
    float a = sqrt(max(1.0 - b * b, 0.0001));
    float k = dot(p, vec2(-b, a));
    if (k < 0.0) return length(p) - r1;
    if (k > a * h) return length(p - vec2(0.0, h)) - r2;
    return dot(p, vec2(a, b)) - r1;
}

vec4 blendOver(vec4 src, vec4 dst) {
    float outA = src.a + dst.a * (1.0 - src.a);
    if (outA <= 0.0001) return vec4(0.0);
    vec3 outRGB = (src.rgb * src.a + dst.rgb * dst.a * (1.0 - src.a)) / outA;
    return vec4(outRGB, outA);
}

void main() {
    vec2 p = (texCoord - 0.5) * U_Size;
    float aa = max(length(vec2(dFdx(p.x), dFdy(p.y))) * 0.75, 0.30);

    vec4 col = vec4(0.0);

    if (U_Mode < 0.5) {
        // Mode 0: Anti-aliased circular progress ring with rounded caps and soft glow
        float r = U_Param1;
        float thick = U_Param2;
        float dRing = abs(length(p) - r) - thick * 0.5;

        // Subtle frosted glass background ring
        float bgAlpha = (1.0 - smoothstep(-aa, aa, dRing)) * 0.18;
        col = vec4(1.0, 1.0, 1.0, bgAlpha);

        if (U_Progress > 0.002) {
            float ang = mod(atan(p.x, -p.y), TWO_PI) / TWO_PI;
            float dArc;
            if (U_Progress >= 0.998) {
                dArc = dRing;
            } else {
                float endA = U_Progress * TWO_PI;
                vec2 pStart = vec2(0.0, -r);
                vec2 pEnd = vec2(sin(endA) * r, -cos(endA) * r);
                float dCaps = min(length(p - pStart), length(p - pEnd)) - thick * 0.5;
                dArc = (ang <= U_Progress) ? dRing : dCaps;
            }

            float gradT = clamp(ang / max(U_Progress, 0.001), 0.0, 1.0);
            vec3 arcRgb = mix(vec3(1.0, 0.55, 0.17), vec3(1.0, 0.85, 0.40), gradT);

            // Soft radial glow around the active arc
            float glowA = exp(-max(dArc, 0.0) * 0.95) * 0.32;
            col = blendOver(vec4(1.0, 0.58, 0.18, glowA), col);

            // Crisp anti-aliased progress stroke
            float arcA = 1.0 - smoothstep(-aa, aa, dArc);
            col = blendOver(vec4(arcRgb, arcA), col);
        }
    } else if (U_Mode < 1.5) {
        // Mode 1: Anti-aliased teardrop flame clipped smoothly by fuel level
        float rBot = U_Param1;
        float hSpan = U_Param2;
        float rTop = 0.45;
        float yBot = hSpan * 0.34;
        float totalH = hSpan + rBot + rTop;
        float bottomY = yBot + rBot;

        float dFlame = sdUnevenCapsule(vec2(p.x, yBot - p.y), rBot, rTop, hSpan);

        // Frosted silhouette
        float bgA = (1.0 - smoothstep(-aa, aa, dFlame)) * 0.16;
        col = vec4(1.0, 1.0, 1.0, bgA);

        if (U_Progress > 0.002) {
            float hNorm = clamp((bottomY - p.y) / totalH, 0.0, 1.0);
            float fillMask = 1.0 - smoothstep(U_Progress - 0.035, U_Progress + 0.035, hNorm);

            // Soft outer ember glow smoothly fading to zero
            float glowA = exp(-max(dFlame, 0.0) * 0.90) * 0.28 * fillMask * U_Pulse;
            col = blendOver(vec4(1.0, 0.52, 0.16, glowA), col);

            // Smooth vertical fire gradient inside the teardrop
            vec3 fireBottom = vec3(0.91, 0.29, 0.12);
            vec3 fireMid = vec3(1.0, 0.56, 0.18);
            vec3 fireTop = vec3(1.0, 0.88, 0.42);
            vec3 fireCol = hNorm < 0.5
                ? mix(fireBottom, fireMid, hNorm * 2.0)
                : mix(fireMid, fireTop, (hNorm - 0.5) * 2.0);

            float flameA = (1.0 - smoothstep(-aa, aa, dFlame)) * fillMask * U_Pulse;
            col = blendOver(vec4(fireCol, flameA), col);
        }
    } else {
        // Mode 2: Anti-aliased glowing cyan glass bubble ring
        float r = U_Param1;
        float thick = U_Param2;
        float dRing = abs(length(p) - r) - thick * 0.5;
        float glowA = exp(-max(dRing, 0.0) * 1.4) * 0.28 * U_Pulse;
        col = blendOver(vec4(0.38, 0.84, 1.0, glowA), col);

        float ringA = (1.0 - smoothstep(-aa, aa, dRing)) * U_Pulse;
        col = blendOver(vec4(0.62, 0.90, 1.0, ringA), col);
    }

    if (col.a <= 0.002) discard;
    fragColor = vec4(col.rgb * vertexColor.rgb * ColorModulator.rgb, col.a * vertexColor.a * ColorModulator.a);
}
