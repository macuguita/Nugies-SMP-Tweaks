// Metallic gradient for the Admin role tag
#define TOP rgbColor(187, 231, 217)
#define BASE rgbColor(141, 215, 191)
#define BOTTOM rgbColor(116, 176, 157)

void colorGlyph(inout Glyph glyph, inout vec4 color) {
    if (color.a <= 0.1) return;

    float v = clamp(glyph.at.y / max(glyph.size.y, 1.0), 0.0, 1.0);
    vec3 gradient = v < 0.5 ? mix(TOP, BASE, v * 2.0) : mix(BASE, BOTTOM, v * 2.0 - 1.0);
    paint(glyph, color, glyphTexel(glyph, glyph.at).rgb * gradient);
}
