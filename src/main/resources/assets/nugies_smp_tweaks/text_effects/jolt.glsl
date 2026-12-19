// Occasional electric crackle twitch
#define STRENGTH 0.85
#define SPEED 20.0

void shapeGlyph(inout Glyph glyph) {
    float burst = step(0.82, fract(glyph.time * 0.75 + scatter(vec2(glyph.index, 3.0)) * 0.35));
    float frameStep = floor(glyph.time * SPEED);
    vec2 jump = vec2(scatter(vec2(glyph.index, frameStep)), scatter(vec2(frameStep, glyph.index + 53.0)));
    glyph.at += (jump * 2.0 - 1.0) * STRENGTH * burst;
}
