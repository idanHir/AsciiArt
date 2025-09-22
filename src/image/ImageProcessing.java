package image;
import ascii_art.ShellConfig;

import java.awt.*;

/**
 * The class supports different initialization paths, either with a specific
 * resolution or using a default one. It allows creating sub images from an image,
 * add padding to the image and calculate the brightness of a given image. This
 * flexibility facilitates usage in diverse scenarios where different levels of
 * detail and processing quality are required.
 */
public class ImageProcessing {
    private final Image img;
    private final int resolution;

    /**
     * Constructor in instance of ImageProcessing with given resolution and image
     *
     * @param resolution The resolution to use for image processing.
     * @param img        The image to be processed.
     */
    public ImageProcessing(int resolution, Image img) {
        this.resolution = resolution;
        this.img = img;
    }

    /**
     * Create an instance of ImageProcessing with given image and set default resolution
     *
     * @param img The image to be processed at the default resolution.
     */
    public ImageProcessing(Image img) {
        this.resolution = ShellConfig.DEFAULT_RESOLUTION;
        this.img = img;
    }

    // Rounds the given integer to the closest power of 2.
    private int roundClosestPower(int x) {
        return (int) Math.pow(2, Math.ceil(Math.log(x) / Math.log(2)));
    }


    private Color calcPixelColor(int newWidth, int newHeight, int widthAdditionPerSide,
                                 int heightAdditionPerSide, int i, int j, Color[][] newPixelArr) {
        // if the pixel is out of original image borders:
        if (i < heightAdditionPerSide || i >= (newHeight - heightAdditionPerSide) ||
                j < widthAdditionPerSide || j >= (newWidth - widthAdditionPerSide)) {
            return newPixelArr[i][j] = Color.WHITE;
        }
        // if the pixel is within the borders of the original image:
        return newPixelArr[i][j] = this.img.getPixel(j - widthAdditionPerSide,
                i - heightAdditionPerSide);
    }

    /**
     * A function that receives an image, adjusts it's size to be a nxn image, s.t the
     * constant n is a power of 2. The pixels that were added are colored white.
     * @return An adjust image.
     */
    public Image padding() {
        int newWidth = roundClosestPower(this.img.getWidth());
        int newHeight = roundClosestPower(this.img.getHeight());
        int widthAdditionPerSide = (newWidth - this.img.getWidth()) / 2;
        int heightAdditionPerSide = (newHeight - this.img.getHeight()) / 2;
        Color[][] newPixelArr = new Color[newHeight][newWidth];

        // create new image with bigger resolution
        for (int i = 0; i < newHeight; i++) {
            for (int j = 0; j < newWidth; j++) {
                newPixelArr[i][j] = calcPixelColor(newWidth, newHeight,
                        widthAdditionPerSide, heightAdditionPerSide, i, j, newPixelArr);
            }
        }

        // create a new image by the calculated new colors array
        return new Image(newPixelArr, newWidth, newHeight);
    }

    /**
     * Extracts a sub-image from the given image based on the starting row and column,
     * and the dimensions of the sub-image.
     * @param image The original image
     * @param startRow The starting row in the original image for the sub-image
     * @param startCol The starting column in the original image for the sub-image
     * @param subHeight The height of the sub-image
     * @param subWidth The width of the sub-image
     * @return A new Image object representing the sub-image
     */
    private Image extractSubImage(Image image, int startRow, int startCol, int subHeight, int subWidth) {
        Color[][] subArray = new Color[subHeight][subWidth];

        for (int i = 0; i < subHeight; i++) {
            for (int j = 0; j < subWidth; j++) {
                // Map the local sub-array indices to the corresponding original image indices
                subArray[i][j] = image.getPixel(j + startCol, i + startRow);
            }
        }
        return new Image(subArray, subWidth, subHeight);
    }

    /**
     * Splits the given image into a grid of smaller sub-images based on the resolution.
     * @param image The original image
     * @return A 2D array of Image objects representing the sub-images
     */
    public Image[][] getSubImage(Image image) {
        // Calculate the height and width of each sub-image
        int subHeight = image.getHeight()/ resolution;
        int subWidth = image.getWidth() / resolution;
        Image[][] subArrays = new Image[resolution][resolution];

        for (int i = 0; i < resolution; i++) {
            for (int j = 0; j < resolution; j++) {
                // Extract a sub-image for the current grid cell
                subArrays[i][j] = extractSubImage(image, i*subHeight, j*subWidth, subHeight, subWidth);
            }
        }
        return subArrays;
    }

    /**
     * Calculates the average brightness of the given image.
     * Brightness is determined given formula
     * @param image The input image for which brightness is to be calculated.
     * @return The average brightness of the image, normalized between 0 and 255.
     */
    public double calcImageBrightness(Image image) {
        double brightnessSum  = 0;
        for (int i = 0; i < image.getHeight(); i++) {
            for (int j = 0; j < image.getWidth(); j++) {
                Color colorPixel = image.getPixel(j, i);

                // Calculate the brightness contribution of this pixel using the luminance formula
                double brightness = colorPixel.getRed() * 0.2126 +
                        colorPixel.getGreen() * 0.7152 +
                        colorPixel.getBlue() * 0.0722;

                brightnessSum += brightness;
            }
        }

        // Normalize by the total number of pixels
        double totalPixels = image.getHeight() * image.getWidth();
        return brightnessSum / (totalPixels * 255);
    }
}