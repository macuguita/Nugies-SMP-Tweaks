#define FROM rgbColor(242, 246, 252)
#define TO rgbColor(255, 194, 212)
#define SPAN 96.0
#define SPEED 0.20

void colorGlyph(inout Glyph glyph, inout vec4 color) {
    float way = abs(fract(glyph.column / SPAN - glyph.time * SPEED) * 2.0 - 1.0);
    paint(glyph, color, mix(FROM, TO, smoothstep(0.0, 1.0, way)));
}
