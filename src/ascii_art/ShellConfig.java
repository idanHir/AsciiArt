package ascii_art;

/**
 * Defines the configuration constants used throughout the ASCIIArt program.
 */
public class ShellConfig {

    /**
     * The lower boundary of the ASCII character set that can be used (inclusive).
     * Represents the first printable ASCII character (' ').
     */
    public static final int LOWER_CHARSET_BOUND = 32;

    /**
     * The upper boundary of the ASCII character set that can be used (inclusive).
     * Represents the last printable ASCII character ('~').
     */
    public static final int UPPER_CHARSET_BOUND = 126;

    /**
     * The default set of characters used for generating ASCII art. 
     * This includes digits '0' through '9'.
     */
    public static final char[] DEFAULT_CHARSET = {'0', '1', '2', '3', '4',
            '5', '6', '7', '8', '9'};

    /**
     * The default resolution for the ASCII art. 
     */
    public static final int DEFAULT_RESOLUTION = 2;

    /**
     * The default font used for rendering text in ASCII art.
     */
    public static final String FONT = "Courier New";

    /**
     * The name of the HTML file where the algorithm's output will be saved.
     */
    public static final String OUT = "Out.html";

    /**
     * Error message for invalid format when adding character(s) to the charset.
     */
    public static final String ADD_FORMAT_ERROR = "Did not add due to" +
            " incorrect format.";

    /**
     * Error message for invalid format when removing character(s) from the charset.
     */
    public static final String REMOVE_FORMAT_ERROR = "Did not remove due" +
            " to incorrect format.";

    /**
     * Error message for invalid format when changing the resolution.
     */
    public static final String RESOLUTION_FORMAT_ERROR = "Did not change" +
            " resolution due to incorrect format.";

    /**
     * Error message for invalid format when changing the rounding method.
     */
    public static final String ROUND_FORMAT_ERROR = "Did not change" +
            " rounding method due to incorrect format.";

    /**
     * Error message for invalid format when changing the output method.
     */
    public static final String OUTPUT_FORMAT_ERROR = "Did not change" +
            " output method due to incorrect format.";

    /**
     * General error message for invalid command format.
     */
    public static final String GENERAL_FORMAT_ERR = "Did not execute" +
            " due to incorrect command.";

    /**
     * Error message indicating that the charset size is too small to generate ASCII art.
     */
    public static final String CHARSET_SIZE_ERROR = "Did not execute." +
            " Charset is too small.";

    /**
     * Message indicating the current resolution setting.
     */
    public static final String RESOLUTION_STATUS = "Resolution set to ";

    /**
     * Error message for attempting to set a resolution that exceeds the allowed boundaries.
     */
    public static final String RESOLUTION_BOUNDARY_ERR = "Did not change" +
            " resolution due to exceeding boundaries";

    /**
     * Command to increase the resolution of the ASCII art.
     */
    public static final String UP_COMMAND = "up";

    /**
     * Command to decrease the resolution of the ASCII art.
     */
    public static final String DOWN_COMMAND = "down";

    /**
     * Command to add character(s) to the charset.
     */
    public static final String ADD_COMMAND = "add";

    /**
     * Command to add all valid ASCII characters to the charset.
     */
    public static final String ADD_ALL_COMMAND = "all";

    /**
     * Command to add a space (' ') character to the charset.
     */
    public static final String ADD_SPACE_COMMAND = "space";

    /**
     * Command to remove character(s) from the charset.
     */
    public static final String REMOVE_COMMAND = "remove";

    /**
     * Command to set the rounding method to absolute rounding.
     */
    public static final String ABS_ROUNDING_COMMAND = "abs";

    /**
     * Command to set the output method to HTML file.
     */
    public static final String HTML_OUT_COMMAND = "html";

    /**
     * Command to set the output method to console output.
     */
    public static final String CONSOLE_OUT_COMMAND = "console";

    /**
     * Command to change the output method.
     */
    public static final String OUT_COMMAND = "output";

    /**
     * Command to change the resolution of the ASCII art.
     */
    public static final String RESOLUTION_COMMAND = "res";

    /**
     * Command to display the current charset.
     */
    public static final String CHAR_PRINT_COMMAND = "chars";

    /**
     * Command to change the rounding method used in calculations.
     */
    public static final String ROUNDING_COMMAND = "round";

    /**
     * Command to run the ASCII art generation algorithm.
     */
    public static final String RUN_ALGORITHM_COMMAND = "asciiArt";

    /**
     * Command to exit the ASCII art Shell program.
     */
    public static final String EXIT_ALGORITHM_COMMAND = "exit";

    /**
     * Signature displayed at the beginning of each console input line.
     */
    public static final String CONSOLE_SIGNATURE = ">>> ";

    /**
     * Command to set the rounding method to rounding up.
     */
    public static final String ROUND_UP_COMMAND = "up";

    /**
     * Command to set the rounding method to rounding down.
     */
    public static final String ROUND_DOWN_COMMAND = "down";
}