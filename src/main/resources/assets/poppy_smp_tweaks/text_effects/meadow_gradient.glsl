#define FROM rgbColor(138, 235, 112)
#define TO rgbColor(230, 248, 128)
#define SPAN 90.0
#define SPEED 0.26

void colorGlyph(inout Glyph glyph, inout vec4 color) {
    float way = abs(fract(glyph.column / SPAN - glyph.time * SPEED) * 2.0 - 1.0);
    paint(glyph, color, mix(FROM, TO, smoothstep(0.0, 1.0, way)));
}
