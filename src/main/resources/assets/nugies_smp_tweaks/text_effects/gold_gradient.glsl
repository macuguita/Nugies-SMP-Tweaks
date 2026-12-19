#define FROM rgbColor(245, 168, 28)
#define TO rgbColor(255, 242, 145)
#define SPAN 84.0
#define SPEED 0.26

void colorGlyph(inout Glyph glyph, inout vec4 color) {
    float way = abs(fract(glyph.column / SPAN - glyph.time * SPEED) * 2.0 - 1.0);
    paint(glyph, color, mix(FROM, TO, smoothstep(0.0, 1.0, way)));
}
