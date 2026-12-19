#define FROM rgbColor(178, 86, 255)
#define TO rgbColor(255, 118, 232)
#define SPAN 88.0
#define SPEED 0.28

void colorGlyph(inout Glyph glyph, inout vec4 color) {
    float way = abs(fract(glyph.column / SPAN - glyph.time * SPEED) * 2.0 - 1.0);
    paint(glyph, color, mix(FROM, TO, smoothstep(0.0, 1.0, way)));
}
