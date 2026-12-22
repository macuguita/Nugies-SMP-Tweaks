// Metallic gradient for the Moderator role tag
#define TOP rgbColor(176, 167, 228)
#define BASE rgbColor(124, 108, 210)
#define BOTTOM rgbColor(102, 89, 172)

void colorGlyph(inout Glyph glyph, inout vec4 color) {
    if (color.a <= 0.1) return;

    float v = clamp(glyph.at.y / max(glyph.size.y, 1.0), 0.0, 1.0);
    vec3 gradient = v < 0.5 ? mix(TOP, BASE, v * 2.0) : mix(BASE, BOTTOM, v * 2.0 - 1.0);
    paint(glyph, color, glyphTexel(glyph, glyph.at).rgb * gradient);
}
