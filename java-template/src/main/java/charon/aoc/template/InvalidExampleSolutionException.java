package charon.aoc.template;

public class InvalidExampleSolutionException extends RuntimeException {

	private static final String MESSAGE_FORMAT = "Wrong solution for example %d in part %d. Expected '%s' but got '%s'.";

	public InvalidExampleSolutionException(final int part, final int exampleId, final String expectedSolution, final String actualSolution) {
		super(String.format(MESSAGE_FORMAT, exampleId, part, expectedSolution, actualSolution));
	}
}
