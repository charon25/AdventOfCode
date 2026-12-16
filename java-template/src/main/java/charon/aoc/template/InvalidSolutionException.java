package charon.aoc.template;

public class InvalidSolutionException extends RuntimeException {

	private static final String MESSAGE_FORMAT = "Wrong solution for part %d. Expected '%s' but got '%s'.";

	public InvalidSolutionException(final int part, final String expectedSolution, final String actualSolution) {
		super(String.format(MESSAGE_FORMAT, part, expectedSolution, actualSolution));
	}
}
