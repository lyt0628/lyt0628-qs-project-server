package icu.lyt0628.image;


public record DefaultImage(
        int width,
        int height,
        Color[] pixels
) implements Image {

    public Color getPixel(int w, int h) {
        return pixels[w * height + h];
    }
}
