#define FROM rgbColor(255, 234, 122)
#define TO rgbColor(168, 245, 110)
#define SPAN 84.0
#define SPEED 0.28

void colorGlyph(inout Glyph glyph, inout vec4 color) {
    float way = abs(fract(glyph.column / SPAN - glyph.time * SPEED) * 2.0 - 1.0);
    paint(glyph, color, mix(FROM, TO, smoothstep(0.0, 1.0, way)));
}
