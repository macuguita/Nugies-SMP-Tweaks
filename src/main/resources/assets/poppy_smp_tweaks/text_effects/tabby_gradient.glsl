#define FROM rgbColor(255, 186, 98)
#define TO rgbColor(255, 236, 186)
#define SPAN 92.0
#define SPEED 0.22

void colorGlyph(inout Glyph glyph, inout vec4 color) {
    float way = abs(fract(glyph.column / SPAN - glyph.time * SPEED) * 2.0 - 1.0);
    paint(glyph, color, mix(FROM, TO, smoothstep(0.0, 1.0, way)));
}
