#version 150

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;

in vec4 tint;
in vec2 uv;

out vec4 fragColor;

void main() {
    float d = texture(Sampler0, uv).a;
    vec2 texels = fwidth(uv) * vec2(textureSize(Sampler0, 0));
    float width = clamp(0.5 * max(texels.x, texels.y) / 10.0, 0.004, 0.45);
    float a = smoothstep(0.5 - width, 0.5 + width, d) * tint.a;
    if (a < 0.004) {
        discard;
    }
    fragColor = vec4(tint.rgb, a) * ColorModulator;
}
