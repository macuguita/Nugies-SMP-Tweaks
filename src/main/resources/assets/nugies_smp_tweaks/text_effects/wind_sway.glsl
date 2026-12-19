// Smooth breeze sway
#define SWAY_X 0.65
#define SWAY_Y 0.3
#define SPEED 0.65
#define SPREAD 0.09

void shapeGlyph(inout Glyph glyph) {
    float phase = (glyph.time * SPEED - glyph.index * SPREAD) * 6.2831853;
    glyph.at.x -= sin(phase) * SWAY_X;
    glyph.at.y -= cos(phase) * SWAY_Y;
}
