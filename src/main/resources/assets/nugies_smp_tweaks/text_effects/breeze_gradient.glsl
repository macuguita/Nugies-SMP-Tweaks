#define FROM rgbColor(216, 243, 255)
#define TO rgbColor(146, 172, 255)
#define SPAN 88.0
#define SPEED 0.32

void colorGlyph(inout Glyph glyph, inout vec4 color) {
    float way = abs(fract(glyph.column / SPAN - glyph.time * SPEED) * 2.0 - 1.0);
    paint(glyph, color, mix(FROM, TO, smoothstep(0.0, 1.0, way)));
}
