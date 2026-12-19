#define FROM rgbColor(110, 222, 108)
#define TO rgbColor(78, 214, 188)
#define SPAN 92.0
#define SPEED 0.24

void colorGlyph(inout Glyph glyph, inout vec4 color) {
    float way = abs(fract(glyph.column / SPAN - glyph.time * SPEED) * 2.0 - 1.0);
    paint(glyph, color, mix(FROM, TO, smoothstep(0.0, 1.0, way)));
}
