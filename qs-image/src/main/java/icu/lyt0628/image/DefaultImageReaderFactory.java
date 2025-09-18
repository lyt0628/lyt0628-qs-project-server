package icu.lyt0628.image;

public class DefaultImageReaderFactory implements ImageReaderFactory{
    @Override
    public ImageReader create(ImageFormat format) {
        if(format == null){
            throw new IllegalArgumentException();
        }

        if(format == ImageFormat.RAW_PC_16)
        {
            return  new RAWPC16ImageReader();
        }

        throw new UnsupportedImageFormatException(format.name());
    }
}
