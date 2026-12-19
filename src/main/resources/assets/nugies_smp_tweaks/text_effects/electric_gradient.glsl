#define FROM rgbColor(248, 166, 250)
#define TO rgbColor(92, 242, 255)
#define SPAN 80.0
#define SPEED 0.38

void colorGlyph(inout Glyph glyph, inout vec4 color) {
    float way = abs(fract(glyph.column / SPAN - glyph.time * SPEED) * 2.0 - 1.0);
    paint(glyph, color, mix(FROM, TO, smoothstep(0.0, 1.0, way)));
}
