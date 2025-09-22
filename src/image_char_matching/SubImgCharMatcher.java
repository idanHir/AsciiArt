package image_char_matching;

import ascii_art.ShellConfig;

import java.util.*;

/**
 * Represents a matcher for characters based on image brightness.
 * It uses a set of characters and maps each character to a brightness value.
 * The class provides functionality to find a character from a given brightness,
 * handling normalization of brightness values and caching for efficient lookup.
 */
public class SubImgCharMatcher {
    private final TreeMap<Double, Character> brightnessToCharMap = new TreeMap<>();
    private final TreeMap<Double, Character> normalizedBrightnessToCharMap = new TreeMap<>();
    private final TreeSet<Character> rawCharSet = new TreeSet<>();
    private final static TreeMap<Character, Double> charToBrightnessCache = new TreeMap<>();
    private final static TreeMap<Double, Character> imageBrightnessToCharCache = new TreeMap<>();
    private String strategy = "";

    /**
     * Constructor that initializes the character brightness mappings using a given character set.
     *
     * @param charSet An array of characters used to map each to a brightness value.
     */
    public SubImgCharMatcher(char[] charSet) {
        initializeBrightnessMaps(charSet);
    }

    /**
     * Initializes the brightness maps with a given character set.
     */
    private void initializeBrightnessMaps(char[] charSet) {
        for (char c : charSet) {
            double brightness = getCharBrightness(c);

            // Check if this brightness has already been mapped to a character
            // or if the current character has a smaller ASCII value than the one already mapped
            if (!brightnessToCharMap.containsKey(brightness) ||
                    (brightnessToCharMap.containsKey(brightness) &&
                            brightnessToCharMap.get(brightness) > c)) {
                brightnessToCharMap.put(brightness, c);
            }
            rawCharSet.add(c);
        }
        normalizeBrightnessValues(); // Normalize brightness values
    }

    // calculate brightness value for a given char
    private double getCharBrightness(char c) {
        if (!charToBrightnessCache.containsKey(c)) {
            double brightness = calcCharBrightness(CharConverter.convertToBoolArray(c));
            charToBrightnessCache.put(c, brightness);
            return brightness;
        }
        return charToBrightnessCache.get(c);
    }

    /**
     * Normalizes the brightness values to the range [0,1].
     */
    private void normalizeBrightnessValues() {
        if (brightnessToCharMap.isEmpty()) {
            return;
        }
        double maxBrightness = brightnessToCharMap.lastEntry().getKey();
        double minBrightness = brightnessToCharMap.firstEntry().getKey();

        for (Map.Entry<Double, Character> entry : brightnessToCharMap.entrySet()) {
            double adjustedBrightness = (entry.getKey() - minBrightness) / (maxBrightness - minBrightness);
            normalizedBrightnessToCharMap.put(adjustedBrightness, entry.getValue());
        }
    }

    /**
     * Calculates the brightness based on the proportion of 'true' values in a boolean array.
     */
    private double calcCharBrightness(boolean[][] booleanCharArray) {
        int trueCount = 0;
        for (boolean[] booleans : booleanCharArray) {
            for (int j = 0; j < booleanCharArray[0].length; j++) {
                // Increment the counter if the current cell is true
                if (booleans[j])
                    trueCount++;
            }
        }
        int pixelNum = booleanCharArray.length * booleanCharArray[0].length;
        return (double) trueCount / pixelNum;
    }

    // Determines the closest matching character based on the given brightness.
    private char getClosestMatch(double brightness, Double floorKey, Double ceilingKey) {
        // Handle edge cases where only one bound exists
        if (floorKey == null) {
            return normalizedBrightnessToCharMap.get(ceilingKey);
        } else if (ceilingKey == null) {
            return normalizedBrightnessToCharMap.get(floorKey);
        }

        // Apply strategy if specified
        if (ShellConfig.ROUND_UP_COMMAND.equals(strategy)) {
            return normalizedBrightnessToCharMap.get(ceilingKey);
        } else if (ShellConfig.ROUND_DOWN_COMMAND.equals(strategy)) {
            return normalizedBrightnessToCharMap.get(floorKey);
        }

        // Default behavior: return the closest match
        double floorDiff = Math.abs(floorKey - brightness);
        double ceilingDiff = Math.abs(ceilingKey - brightness);
        return floorDiff < ceilingDiff ?
                normalizedBrightnessToCharMap.get(floorKey) :
                normalizedBrightnessToCharMap.get(ceilingKey);
    }

    /**
     * Retrieves the character best matching the given image brightness
     *
     * @param brightness The brightness value of the image for which the matching character is needed.
     * @return The character that best matches the specified brightness.
     */
    public char getCharByImageBrightness(double brightness) {
        // Check if the result is already cached
        if (imageBrightnessToCharCache.containsKey(brightness)) {
            return imageBrightnessToCharCache.get(brightness);
        }

        // Find the closest keys for the given brightness
        Double floorKey = normalizedBrightnessToCharMap.floorKey(brightness);
        Double ceilingKey = normalizedBrightnessToCharMap.ceilingKey(brightness);

        char result = getClosestMatch(brightness, floorKey, ceilingKey);
        imageBrightnessToCharCache.put(brightness, result);
        return result;
    }

    /**
     * Clears and resets all maps to ensure data consistency.
     */
    private void resetMaps() {
        normalizedBrightnessToCharMap.clear();
        imageBrightnessToCharCache.clear();
    }

    /**
     * add a character to the brightness mappings and updates all related data structures.
     *
     * @param c The character to add to the brightness mappings.
     */
    public void addChar(char c) {
        // Always add to rawCharSet first
        rawCharSet.add(c);
        
        // remove the value from brightnessToCharMap
        double brightness = getCharBrightness(c);

        // update the char map in case the char is not in it,
        // or the new ascii char is smaller than the existing one
        if (!brightnessToCharMap.containsKey(brightness) ||
                brightnessToCharMap.get(brightness) > c) {
            brightnessToCharMap.put(brightness, c);

            // update the maps just in case of changes in the char set
            resetMaps();
            normalizeBrightnessValues();
        }
    }

    /**
     * Removes a character from the brightness mappings and updates all related data structures.
     *
     * @param c The character to remove from the brightness mappings.
     */
    public void removeChar(char c) {
        for (Map.Entry<Double, Character> entry : brightnessToCharMap.entrySet()) {
            if (entry.getValue().equals(c)) {
                Double keyToRemove = entry.getKey();
                brightnessToCharMap.remove(keyToRemove);
                break; // stop when the value is found
            }
        }

        // reset the maps
        rawCharSet.remove(c);
        resetMaps();
        normalizeBrightnessValues();
    }

    /**
     * Create string representation of the current set of characters.
     *
     * @return A formatted string of all characters contained in the raw character set.
     */
    @Override
    public String toString() {
        StringBuilder resString = new StringBuilder();
        for (char c : rawCharSet) {
            resString.append(c).append(" ");
        }
        return resString.toString();
    }

    /**
     * Sets the matching strategy to be used when determining the closest brightness match.
     *
     * @param strategy The strategy identifier, which can be "up" for ceiling or "down" for floor matches.
     */
    public void setStrategy(String strategy) {
        this.strategy = strategy;
    }

    /**
     * Checks if a specific character is present in the raw character set.
     *
     * @param target The character to check for presence.
     * @return true if the character is present, false otherwise.
     */
    public boolean contains(char target) {
        return rawCharSet.contains(target);
    }

    /**
     * Retrieves the size of the raw character set.
     *
     * @return The number of unique characters in the set.
     */
    public int getSize() {
        return rawCharSet.size();
    }
}