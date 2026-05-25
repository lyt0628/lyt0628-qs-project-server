package icu.lyt0628.image;

/**
 * The Image that project used.
 */
public interface Image {
    int width();

    int height();

    Color[] pixels();

    Color getPixel(int w, int h);
}
