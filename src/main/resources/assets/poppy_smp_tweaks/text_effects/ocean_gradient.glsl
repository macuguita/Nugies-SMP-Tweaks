#define FROM rgbColor(72, 152, 240)
#define TO rgbColor(122, 240, 242)
#define SPAN 96.0
#define SPEED 0.22

void colorGlyph(inout Glyph glyph, inout vec4 color) {
    float way = abs(fract(glyph.column / SPAN - glyph.time * SPEED) * 2.0 - 1.0);
    paint(glyph, color, mix(FROM, TO, smoothstep(0.0, 1.0, way)));
}
