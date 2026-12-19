// Soft gentle bobbing motion
#define HEIGHT 0.6
#define SPEED 0.55
#define SPREAD 0.08

void shapeGlyph(inout Glyph glyph) {
    glyph.at.y -= sin((glyph.time * SPEED - glyph.index * SPREAD) * 6.2831853) * HEIGHT;
}
