// Diagonal metallic glint sweeping across badges and text
#define SPAN 32.0
#define SLANT 0.65
#define BAND_WIDTH 0.55
#define CYCLE 5.0
#define SPEED 1.35
#define INTENSITY 0.5

void colorGlyph(inout Glyph glyph, inout vec4 color) {
    if (glyph.shadow) return;
    float y = clamp(glyph.at.y / max(glyph.size.y, 1.0), 0.0, 1.0);
    float phase = glyph.column / SPAN + y * SLANT - glyph.time * SPEED;
    if (mod(phase, CYCLE) < BAND_WIDTH) {
        color.rgb = mix(color.rgb, vec3(1.0), INTENSITY);
    }
}
