package ascii_art;
import ascii_output.AsciiOutput;
import ascii_output.ConsoleAsciiOutput;
import ascii_output.HtmlAsciiOutput;
import image.Image;
import image_char_matching.SubImgCharMatcher;
import java.io.IOException;

/**
 * A class that is in charge of running the ASCII algorithm based on the user's input.
 */
public class Shell {
    private int resolution;
    private AsciiOutput output;
    private String currStrategy = ShellConfig.ABS_ROUNDING_COMMAND;
    private final SubImgCharMatcher matcher;

    /**
     * Creates a Shell instance
     */
    public Shell() {
        this.resolution = ShellConfig.DEFAULT_RESOLUTION;
        matcher = new SubImgCharMatcher(ShellConfig.DEFAULT_CHARSET);
        output = new ConsoleAsciiOutput();
    }

    private void printCharset() {
        // Uses a print method of SubImgCharMatcher to print the chars
        System.out.println(matcher);
    }

    // Enters chars into the charset in a certain range
    private void changeCharsInCharset(int lower, int higher, String state) {
        for (int i = lower; i <= higher; i++) {
            char c = (char) i;
            if (isLetterInLegalRange(c) && state.equals(ShellConfig.ADD_COMMAND)) {
                matcher.addChar(c);
            }
            if (isLetterInCharset(c) && isLetterInLegalRange(c) && state.equals(ShellConfig.REMOVE_COMMAND)) {
                matcher.removeChar(c);
            }
        }
    }

    // To be used each time that we're supposed to add a letter
    private boolean isLetterInCharset(char c) {
        return matcher.contains(c);
    }

    private boolean isLetterInLegalRange(char c) {
        return ((int) c >= ShellConfig.LOWER_CHARSET_BOUND) && ((int) c <= ShellConfig.UPPER_CHARSET_BOUND);
    }

    private void resolutionHandling(String secondCommand, int maximumResolution,
                                    int minimumResolution) throws InvalidUserInputException {
        if(secondCommand == null) return;
        switch (secondCommand) {
            case ShellConfig.UP_COMMAND:
                if (resolution * 2 <= maximumResolution) {
                    resolution = (resolution * 2);
                    System.out.println(ShellConfig.RESOLUTION_STATUS + resolution);
                    break;
                }
                // if we reached the maximum resolution, throw an error.
                throw new InvalidUserInputException(ShellConfig.RESOLUTION_BOUNDARY_ERR);
            case ShellConfig.DOWN_COMMAND:
                if (this.resolution / 2 >= minimumResolution) {
                    resolution = (resolution / 2);
                    System.out.println(ShellConfig.RESOLUTION_STATUS + resolution);
                    break;
                }
                // if we reached the minimum resolution, throw an error.
                throw new InvalidUserInputException(ShellConfig.RESOLUTION_BOUNDARY_ERR);
            default:
                // if there wasn't a valid second argument, throw an error.
                throw new InvalidUserInputException(ShellConfig.RESOLUTION_FORMAT_ERROR);
        }
    }

    private void roundHandling(String secondCommand) throws InvalidUserInputException {
        switch (secondCommand) {
            case ShellConfig.ROUND_UP_COMMAND:
            case ShellConfig.ROUND_DOWN_COMMAND:
            case ShellConfig.ABS_ROUNDING_COMMAND:
                currStrategy = secondCommand;
                break;
            default:
                // if the user didn't supply the correct second argument.
                throw new InvalidUserInputException(ShellConfig.ROUND_FORMAT_ERROR);
        }
    }

    private void outputHandling(String secondCommand) throws InvalidUserInputException {
        switch (secondCommand) {
            case ShellConfig.HTML_OUT_COMMAND:
                this.output = new HtmlAsciiOutput(ShellConfig.OUT, ShellConfig.FONT);
                break;
            case ShellConfig.CONSOLE_OUT_COMMAND:
                this.output = new ConsoleAsciiOutput();
                break;
            default:
                // if the user didn't supply the correct second argument.
                throw new InvalidUserInputException(ShellConfig.OUTPUT_FORMAT_ERROR);
        }
    }

    private void runAsciiAlgorithm(String imageName, Image image) {
        AsciiArtAlgorithm algorithm = new AsciiArtAlgorithm(imageName, this.resolution,
                this.currStrategy, matcher, image);
        this.output.out(algorithm.run());
    }

    private void handleRoundAndOutput(String firstCommand, String secondCommand)
            throws InvalidUserInputException {
        if (firstCommand.equals(ShellConfig.ROUNDING_COMMAND)) {
            roundHandling(secondCommand);
        } else {
            outputHandling(secondCommand);
        }
    }

    private void checkSecondCommand(String firstCommand, String secondCommand)
            throws InvalidUserInputException{
        if(secondCommand == null) {
            switch (firstCommand) {
                case ShellConfig.RESOLUTION_COMMAND:
                    System.out.println(ShellConfig.RESOLUTION_STATUS + resolution);
                    break;
                case ShellConfig.ROUNDING_COMMAND:
                case ShellConfig.OUT_COMMAND:
                    throw new InvalidUserInputException(firstCommand.equals(ShellConfig.ROUNDING_COMMAND)
                            ? ShellConfig.ROUND_FORMAT_ERROR : ShellConfig.OUTPUT_FORMAT_ERROR);
            }
        }
    }

    private void runMainSwitch(String firstCommand, String secondCommand,
                               int maximumResolution, int minimumResolution,
                               String imageName, Image image) {
        switch (firstCommand) {
            case ShellConfig.CHAR_PRINT_COMMAND:
                printCharset();
                break;
            case ShellConfig.ADD_COMMAND:
            case ShellConfig.REMOVE_COMMAND:
                try {
                    handleAddOrRemove(firstCommand, secondCommand,
                            firstCommand.equals(ShellConfig.ADD_COMMAND)
                            ? ShellConfig.ADD_FORMAT_ERROR : ShellConfig.REMOVE_FORMAT_ERROR);
                } catch (InvalidUserInputException e) {
                    // We reach this point if there is only one argument "add"
                    System.out.println(e.getMessage());
                    break;
                }
                break;
            case ShellConfig.RESOLUTION_COMMAND:
                try {
                    checkSecondCommand(firstCommand, secondCommand);
                    resolutionHandling(secondCommand, maximumResolution, minimumResolution);
                } catch (InvalidUserInputException e) {
                    System.out.println(e.getMessage());
                }
                break;
            case ShellConfig.ROUNDING_COMMAND:
            case ShellConfig.OUT_COMMAND:
                try {
                    checkSecondCommand(firstCommand, secondCommand);
                    // We reach this point if we received a second argument
                    handleRoundAndOutput(firstCommand, secondCommand);
                } catch (InvalidUserInputException e) {
                    System.out.println(e.getMessage());
                }
                break;
            case ShellConfig.RUN_ALGORITHM_COMMAND:
                try {
                    if (matcher.getSize() < 2) {
                        throw new InvalidUserInputException(ShellConfig.CHARSET_SIZE_ERROR);
                    }
                    // We reach this part if we can run the algorithm
                    runAsciiAlgorithm(imageName, image);
                    break;
                } catch (InvalidUserInputException e) {
                    System.out.println(e.getMessage());
                }
                break;
            default:
                try {
                    throw new InvalidUserInputException(ShellConfig.GENERAL_FORMAT_ERR);
                } catch (InvalidUserInputException e) {
                    System.out.println(e.getMessage());
                }
        }
    }

    private void runLoop(int maximumResolution, int minimumResolution,
                         String imageName, Image image) {
        while (true) {
            System.out.print(ShellConfig.CONSOLE_SIGNATURE);
            String userInput = KeyboardInput.readLine();
            if (ShellConfig.EXIT_ALGORITHM_COMMAND.equals(userInput)) break;
            String[] commands = userInput.split(" ");
            String firstCommand = commands[0];
            String secondCommand = commands.length > 1 ? commands[1] : null;
            runMainSwitch(firstCommand, secondCommand, maximumResolution,
                    minimumResolution, imageName, image);
        }
    }


    /**
     * The method in charge of handling the event loop.
     * @param imageName Path to the user's requested image.
     */
    public void run(String imageName) {
        Image image;
        try {
            image = new Image(imageName);

        } catch (IOException e) {
            return;
        }
        int maximumResolution = image.getWidth();
        int minimumResolution = Math.max(1, image.getWidth() / image.getHeight());
        runLoop(maximumResolution, minimumResolution, imageName, image);
    }

    private void handleAddOrRemove(String firstCommand, String secondCommand,
                                   String message) throws InvalidUserInputException {
        if (secondCommand == null || secondCommand.isEmpty()) {
            throw new InvalidUserInputException(message);
        }
        // We reach this point if there are at least 2 arguments
        switch (secondCommand) {
            case ShellConfig.ADD_ALL_COMMAND:
                changeCharsInCharset(ShellConfig.LOWER_CHARSET_BOUND,
                        ShellConfig.UPPER_CHARSET_BOUND, firstCommand);
                break;
            case ShellConfig.ADD_SPACE_COMMAND:
                changeCharsInCharset('_', '_', firstCommand);
                break;
        }
        if (secondCommand.contains("-")) {
            String[] elements = secondCommand.split("-");
            try {
                if (elements.length != 2) {
                    throw new InvalidUserInputException(message);
                }
                // We reach this point if there are two elements.
                String firstElement = elements[0];
                String secondElement = elements[1];
                if (firstElement.length() != 1 || secondElement.length() != 1) {
                    throw new InvalidUserInputException(message);
                }
                // We reach this point if there wasn't more than one letter
                // in the first element nor the second.
                int firstElementVal = firstElement.charAt(0);
                int secondElementVal = secondElement.charAt(0);
                if (firstElementVal <= secondElementVal) {
                    changeCharsInCharset(firstElementVal, secondElementVal, firstCommand);
                } else {
                    changeCharsInCharset(secondElementVal, firstElementVal, firstCommand);
                }
            } catch (InvalidUserInputException e) {
                /* We reach this point if either there were more
                 than two elements or if one the elements
                 had more than one letter. */
                System.out.println(e.getMessage());
            }
        }
        // We reach this point if we have a command that doesn't match the above
        if (secondCommand.length() == 1) {
            changeCharsInCharset(secondCommand.charAt(0), secondCommand.charAt(0), firstCommand);
        }
    }

    /**
     * The main function of the program.
     * @param args  The user's input.
     */
    public static void main(String[] args) {
        Shell shell = new Shell();
        String path = args[0];
        shell.run(path);
    }
}
