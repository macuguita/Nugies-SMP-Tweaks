// Vertical blue gradient for the Co-Owner role tag
#define TOP rgbColor(163, 185, 247)
#define BOTTOM rgbColor(89, 120, 207)

void colorGlyph(inout Glyph glyph, inout vec4 color) {
    float v = clamp(glyph.at.y / max(glyph.size.y, 1.0), 0.0, 1.0);
    vec3 gradient = mix(TOP, BOTTOM, v);
    vec3 texel = glyphTexel(glyph, glyph.at).rgb;
    color.rgb = texel * (glyph.shadow ? gradient * 0.25 : gradient);
}
