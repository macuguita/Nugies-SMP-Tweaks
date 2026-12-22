// Metallic gradient for the Founder role tag
#define TOP rgbColor(255, 192, 220)
#define BASE rgbColor(255, 150, 197)
#define BOTTOM rgbColor(209, 123, 162)

void colorGlyph(inout Glyph glyph, inout vec4 color) {
    if (color.a <= 0.1) return;

    float v = clamp(glyph.at.y / max(glyph.size.y, 1.0), 0.0, 1.0);
    vec3 gradient = v < 0.5 ? mix(TOP, BASE, v * 2.0) : mix(BASE, BOTTOM, v * 2.0 - 1.0);
    paint(glyph, color, glyphTexel(glyph, glyph.at).rgb * gradient);
}
