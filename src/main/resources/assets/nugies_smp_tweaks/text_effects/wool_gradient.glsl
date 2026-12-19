#define FROM rgbColor(250, 246, 235)
#define TO rgbColor(212, 222, 235)
#define SPAN 96.0
#define SPEED 0.18

void colorGlyph(inout Glyph glyph, inout vec4 color) {
    float way = abs(fract(glyph.column / SPAN - glyph.time * SPEED) * 2.0 - 1.0);
    paint(glyph, color, mix(FROM, TO, smoothstep(0.0, 1.0, way)));
}
