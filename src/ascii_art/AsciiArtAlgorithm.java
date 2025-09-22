package ascii_art;
import image.Image;
import image.ImageProcessing;
import image_char_matching.SubImgCharMatcher;

/**
 * This class implements an algorithm to convert images into ASCII art representations.
 * It supports varying resolutions and strategies for character matching based on image brightness.
 * The algorithm can cache brightness calculations to optimize subsequent runs with the same parameters.
 */
public class AsciiArtAlgorithm {
    private final String filePath;
    private final int resolution;
    private final Image image;
    private final SubImgCharMatcher matcher;
    private static SnapShot snapShot = null;

    // save information of the last run
        private record SnapShot(int resolution, String filename, double[][] imageBrightnessCache) {

        public double getImageBrightness(int x, int y) {
                return imageBrightnessCache[x][y];
            }

            public void setImageBrightness(int x, int y, double imageBrightness) {
                imageBrightnessCache[x][y] = imageBrightness;
            }
        }

    /**
     * Constructs an AsciiArtAlgorithm with specified parameters.
     * @param path The file path of the image.
     * @param resolution The resolution for the ASCII art (defines the grid size).
     * @param strategy The strategy used for character matching in the SubImgCharMatcher.
     * @param matcher The SubImgCharMatcher instance to use for character brightness matching.
     * @param image The Image object to process.
     */
    public AsciiArtAlgorithm(String path, int resolution, String strategy,
                             SubImgCharMatcher matcher, Image image){
        this.filePath = path;
        this.image = image;
        this.resolution = resolution;
        this.matcher = matcher;
        setStrategy(strategy);
    }

    /**
     * Executes the ASCII art conversion algorithm.
     * @return A 2D character array representing the ASCII art of the image.
     */
    public char[][] run(){
        boolean useCache = true;

        // Check if caching is applicable or if re-calculation is needed
        if (snapShot == null || !snapShot.filename().equals(filePath)
                || snapShot.resolution() != resolution) {
            useCache = false;
            snapShot = new SnapShot(resolution, filePath, new double[resolution][resolution]);
        }

        Image[][] subImages = processImage(this.image);

        return convertToAscii(subImages, useCache);
    }

    // Processes the image into sub-images and add padding based on the current resolution.
    private Image[][] processImage(Image img) {
        ImageProcessing processor = new ImageProcessing(resolution, img);
        return processor.getSubImage(processor.padding());
    }

    // Converts sub-images to ASCII characters based on their brightness.
    private char[][] convertToAscii(Image[][] subImages, boolean useCache) {
        if (subImages == null) {
            System.out.println("Sub-image processing failed.");
            return null;
        }

        char[][] newImage = new char[resolution][resolution];

        for (int i = 0; i < resolution; i++) {
            for (int j = 0; j < resolution; j++) {
                Image subImage = subImages[i][j];

                double brightness;
                if (useCache){
                    brightness = snapShot.getImageBrightness(i,j);
                }
                else{
                    brightness = new ImageProcessing(subImage).calcImageBrightness(subImage);
                    snapShot.setImageBrightness(i, j, brightness);
                }

                char asciiChar = matcher.getCharByImageBrightness(brightness);
                newImage[i][j] = asciiChar;
            }
        }

        return newImage;
    }

    /**
     * Sets the matching strategy for character selection.
     * @param strategy The strategy to set (e.g., "up", "down").
     */
    public void setStrategy(String strategy) {
        this.matcher.setStrategy(strategy);
    }
}