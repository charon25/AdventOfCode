package charon.aoc.template.base;

import charon.aoc.template.Problem;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ProblemTemplate extends Problem {

	@Override
	protected void parse(final @NotNull List<String> lines) {

	}

	@Override
	protected @NotNull Object solvePart1() {
		return 0;
	}

	@Override
	protected @NotNull Object solvePart2() {
		return 0;
	}

	static void main() {
		new ProblemTemplate().run();
	}
}
