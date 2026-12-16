package charon.aoc.template;

import charon.aoc.utils.FileUtils;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static charon.aoc.utils.IterUtils.EMPTY_ARRAY;

public abstract class Problem {

	private final int m_problemId;

	protected Problem() {
		m_problemId = Utils.getProblemId(getClass());
	}

	public void run() {
		runExamples();
		solveProblem();
	}

	private void runExamples() {
		System.out.println("===== Examples");

		final String[] part1ExampleSolutions = getPart1ExampleSolutions();
		final String[] part2ExampleSolutions = getPart2ExampleSolutions();
		final int examplesCount = Math.max(part1ExampleSolutions.length, part2ExampleSolutions.length);
		for (int i = 0; i < examplesCount; i++) {
			final int exampleId = i + 1;

			System.out.println("Solving example " + exampleId + "...");

			// Part 1
			boolean parsed = false;
			String expectedSolution;
			if (i < part1ExampleSolutions.length && (expectedSolution = part1ExampleSolutions[i]) != null) {
				parsed = true;
				final List<String> examplesLines = FileUtils.readProblemExample(m_problemId, exampleId);
				parse(examplesLines);

				final Object solution = solvePart1();
				final String stringSolution = Objects.toString(solution);
				if (!expectedSolution.equals(stringSolution)) {
					throw new InvalidExampleSolutionException(1, exampleId, expectedSolution, stringSolution);
				}

				System.out.println("Part 1 OK: " + solution);
			}

			// Part 2
			if (i < part2ExampleSolutions.length && (expectedSolution = part2ExampleSolutions[i]) != null) {
				if (!parsed) {
					final List<String> examplesLines = FileUtils.readProblemExample(m_problemId, exampleId);
					parse(examplesLines);
				}

				final Object solution = solvePart2();
				final String stringSolution = Objects.toString(solution);
				if (!expectedSolution.equals(stringSolution)) {
					throw new InvalidExampleSolutionException(2, exampleId, expectedSolution, stringSolution);
				}

				System.out.println("Part 2 OK: " + solution);
			}
		}

		System.out.println();
	}

	private void solveProblem() {
		System.out.println("===== Problem");
		final List<String> lines = FileUtils.readProblemInput(m_problemId);

		parse(lines);

		// Part 1
		{
			final Object solution = solvePart1();
			System.out.println("\nPart 1 solution:\n" + solution);
			getPart1Solution().ifPresent(expectedSolution -> {
				final String stringSolution = Objects.toString(solution);
				if (!expectedSolution.equals(stringSolution)) {
					throw new InvalidSolutionException(1, expectedSolution, stringSolution);
				}
			});
		}

		// Part 2
		{
			final Object solution = solvePart2();
			System.out.println("\nPart 2 solution:\n" + solution);
			getPart2Solution().ifPresent(expectedSolution -> {
				final String stringSolution = Objects.toString(solution);
				if (!expectedSolution.equals(stringSolution)) {
					throw new InvalidSolutionException(2, expectedSolution, stringSolution);
				}
			});
		}
	}

	protected abstract void parse(final @NotNull List<String> lines);

	protected abstract @NotNull Object solvePart1();

	protected String @NotNull [] getPart1ExampleSolutions() {
		return EMPTY_ARRAY;
	}

	protected Optional<String> getPart1Solution() {
		return Optional.empty();
	}

	protected abstract @NotNull Object solvePart2();

	protected String @NotNull [] getPart2ExampleSolutions() {
		return EMPTY_ARRAY;
	}

	protected Optional<String> getPart2Solution() {
		return Optional.empty();
	}

	@Override
	public String toString() {
		return "Problem " + m_problemId;
	}
}
