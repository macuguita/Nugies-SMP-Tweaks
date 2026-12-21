// Vertical violet gradient for the Moderator role tag
#define TOP rgbColor(162, 148, 239)
#define BOTTOM rgbColor(85, 67, 181)

void colorGlyph(inout Glyph glyph, inout vec4 color) {
    float v = clamp(glyph.at.y / max(glyph.size.y, 1.0), 0.0, 1.0);
    vec3 gradient = mix(TOP, BOTTOM, v);
    vec3 texel = glyphTexel(glyph, glyph.at).rgb;
    color.rgb = texel * (glyph.shadow ? gradient * 0.25 : gradient);
}
