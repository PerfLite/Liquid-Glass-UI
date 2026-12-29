#version 150

in vec2 texCoord;
in vec4 vertexColor;

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform vec2 U_ScreenSize;
uniform vec2 U_Size;
uniform float U_Radius;
uniform float U_BorderWidth;
uniform vec4 U_TintColor;
uniform vec4 U_BorderColor;

out vec4 fragColor;

float sdRoundedBox(vec2 p, vec2 b, float r) {
    vec2 q = abs(p) - b + r;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

void main() {
    vec2 halfSize = U_Size * 0.5;
    vec2 localPos = texCoord * U_Size - halfSize;
    float d = sdRoundedBox(localPos, halfSize, U_Radius);

    // Anti-aliased rounded rectangle mask
    float aa = max(fwidth(d), 0.35);
    float outerAlpha = 1.0 - smoothstep(-aa, aa, d);
    if (outerAlpha <= 0.001) discard;

    // 1:1 screen-space sample from Minecraft's native blurred framebuffer
    vec2 screenUV = clamp(gl_FragCoord.xy / max(U_ScreenSize, vec2(1.0)), vec2(0.0), vec2(1.0));
    vec3 blurred = texture(Sampler0, screenUV).rgb;

    // Dark graphite frosted tint over the blurred backdrop
    vec3 col = mix(blurred, U_TintColor.rgb, U_TintColor.a);

    // Crisp inner rounded border
    float innerBorder = smoothstep(-U_BorderWidth - aa, -U_BorderWidth + aa, d);
    col = mix(col, U_BorderColor.rgb, innerBorder * U_BorderColor.a);

    fragColor = vec4(col * vertexColor.rgb * ColorModulator.rgb, outerAlpha * vertexColor.a * ColorModulator.a);
}
