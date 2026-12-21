#version 150

uniform sampler2D DiffuseSampler;
uniform sampler2D DepthSampler;
uniform sampler2D EntitySampler;
uniform vec2 OutSize;

uniform mat4 InvProjMat;
uniform mat4 InvViewMat;
uniform vec4 Params;   // nearStart, nearEnd, ambient, ringWidth
uniform vec4 Params3;  // entity hide start, hide end, darkness on/off
uniform vec4 Params2;  // maxRadius, entitiesActive, blurStepPx
uniform vec4 Ring0;
uniform vec4 RingInfo0;
uniform vec4 Ring1;
uniform vec4 RingInfo1;
uniform vec4 Ring2;
uniform vec4 RingInfo2;
uniform vec4 Ring3;
uniform vec4 RingInfo3;
uniform vec4 Ring4;
uniform vec4 RingInfo4;
uniform vec4 Ring5;
uniform vec4 RingInfo5;
uniform vec4 Ring6;
uniform vec4 RingInfo6;
uniform vec4 Ring7;
uniform vec4 RingInfo7;

in vec2 texCoord;
out vec4 fragColor;

// Ring: xyz = position relative to the camera, w = age (0..1, >1 means unused)
// RingInfo: x = strength (0..1), y = vibration frequency (1..15)
vec3 ringColor(float freq) {
    // Sculk / warden palette: deep blue to teal-cyan.
    vec3 c = mix(vec3(0.10, 0.35, 1.00), vec3(0.20, 0.90, 0.95), clamp(freq / 15.0, 0.0, 1.0));
    return mix(vec3(0.75), c, 0.7);
}

float ringMask(vec3 rel, vec4 ring, vec4 info) {
    if (ring.w >= 1.0) return 0.0;
    float radius = ring.w * Params2.x;
    float d = length(rel - ring.xyz);
    float band = exp(-pow((d - radius) / Params.w, 2.0));
    float fade = (1.0 - ring.w) * (1.0 - ring.w); // fade out faster
    return band * fade * (0.25 + 0.55 * info.x);
}

vec3 ringGlow(vec3 rel, vec4 ring, vec4 info, out float mask) {
    mask = ringMask(rel, ring, info);
    return ringColor(info.y) * mask;
}

void main() {
    vec4 base = texture(DiffuseSampler, texCoord);
    float depth = texture(DepthSampler, texCoord).r;

    // Rebuild the camera-relative world position of this pixel.
    vec4 ndc = vec4(vec3(texCoord, depth) * 2.0 - 1.0, 1.0);
    vec4 view = InvProjMat * ndc;
    view /= view.w;
    vec3 rel = (InvViewMat * vec4(view.xyz, 1.0)).xyz;

    float dist = length(rel);
    bool sky = depth >= 0.99999;

    // Always-on near sight so you don't walk into walls blind.
    float near = sky ? 0.0 : 1.0 - smoothstep(Params.x, Params.y, dist);

    vec3 col = vec3(0.0);
    float glowOut;
    float glow = 0.0;
    col += ringGlow(rel, Ring0, RingInfo0, glowOut);
    col += ringGlow(rel, Ring1, RingInfo1, glowOut);
    col += ringGlow(rel, Ring2, RingInfo2, glowOut);
    col += ringGlow(rel, Ring3, RingInfo3, glowOut);
    col += ringGlow(rel, Ring4, RingInfo4, glowOut);
    col += ringGlow(rel, Ring5, RingInfo5, glowOut);
    col += ringGlow(rel, Ring6, RingInfo6, glowOut);
    col += ringGlow(rel, Ring7, RingInfo7, glowOut);
    // ring masks are summed through the colour; take brightness as total glow
    glow = clamp(max(col.r, max(col.g, col.b)), 0.0, 1.0);
    if (sky) col = vec3(0.0);

    // Muted, slightly desaturated sight near the player.
    float luma = dot(base.rgb, vec3(0.299, 0.587, 0.114));
    vec3 muted = mix(base.rgb, vec3(luma), 0.5);
    vec3 seen = muted * max(near, Params.z);
    // Rings reveal the geometry they pass through, tinted by sound type.
    seen += mix(muted, base.rgb, 0.5) * glow * 0.45 + col * 0.25;

    // Sonar only (no echolocation): leave the world as it is.
    if (Params3.z < 0.5) seen = base.rgb;

    // Heat-cam: entities that made a sound (or were sniffed out), visible through walls.
    // The silhouette colour encodes: r = heat (freshness), g = 1 when sniffed (different palette).
    if (Params2.y > 0.5) {
        vec2 px = Params2.z / OutSize;
        float acc = 0.0;      // blurred heat
        float cover = 0.0;    // blurred coverage
        float kindAcc = 0.0;
        float wsum = 0.0;
        for (int ix = -3; ix <= 3; ix++) {
            for (int iy = -3; iy <= 3; iy++) {
                vec2 off = vec2(float(ix), float(iy));
                float w = exp(-dot(off, off) / 6.0);
                vec2 uv = texCoord + off * px;
                vec4 e = texture(EntitySampler, uv);
                wsum += w;
                if (e.a > 0.0) {
                    // Hide the heat-cam for creatures inside your normal sight radius.
                    // Blue channel = distance to camera / 16 (baked on the CPU, see EcholocationRenderer.getHeatColor).
                    float vis = smoothstep(Params3.x, Params3.y, e.b * 16.0);
                    float a = e.a * vis;
                    acc += w * a * e.r;
                    cover += w * a;
                    kindAcc += w * a * e.g;
                }
            }
        }
        cover /= wsum;
        if (cover > 0.001) {
            float heat = acc / wsum / max(cover, 0.001);   // weighted average heat
            float kind = kindAcc / wsum / max(cover, 0.001);
            // Soft, blobby body: strongest in the centre, fading out at the blurred edges.
            float body = smoothstep(0.0, 0.9, cover);
            // Fade to nothing as the heat runs out, so it never pops off.
            float intensity = body * smoothstep(0.0, 0.3, heat) * (0.6 + 0.4 * heat);

            vec3 h;
            if (kind < 0.5) {
                // heard: cold deep blue -> teal -> near white (sculk)
                vec3 cold = vec3(0.02, 0.10, 0.38);
                vec3 warm = vec3(0.20, 0.80, 1.00);
                vec3 hot = vec3(0.85, 1.00, 1.00);
                h = heat < 0.5 ? mix(cold, warm, heat * 2.0) : mix(warm, hot, (heat - 0.5) * 2.0);
            } else {
                // sniffed: dark violet -> orange -> pale yellow
                vec3 cold = vec3(0.25, 0.03, 0.30);
                vec3 warm = vec3(1.00, 0.45, 0.10);
                vec3 hot = vec3(1.00, 0.95, 0.60);
                h = heat < 0.5 ? mix(cold, warm, heat * 2.0) : mix(warm, hot, (heat - 0.5) * 2.0);
            }
            // Bright core where coverage is high gives a hot-spot look.
            h = mix(h, vec3(1.0), smoothstep(0.7, 1.0, cover) * 0.25 * heat);
            seen = mix(seen, h, 0.8 * intensity);
        }
    }

    fragColor = vec4(seen, 1.0);
}
