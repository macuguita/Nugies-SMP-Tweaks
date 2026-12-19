#define FROM rgbColor(255, 224, 92)
#define TO rgbColor(255, 146, 180)
#define SPAN 92.0
#define SPEED 0.24

void colorGlyph(inout Glyph glyph, inout vec4 color) {
    float way = abs(fract(glyph.column / SPAN - glyph.time * SPEED) * 2.0 - 1.0);
    paint(glyph, color, mix(FROM, TO, smoothstep(0.0, 1.0, way)));
}
