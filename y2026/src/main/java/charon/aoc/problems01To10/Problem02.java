package charon.aoc.problems01To10;

import charon.aoc.FileUtils;
import it.unimi.dsi.fastutil.chars.Char2IntOpenHashMap;

import java.util.stream.Collectors;

public class Problem02 {

	private static final Char2IntOpenHashMap ENCODING = new Char2IntOpenHashMap();
	static {
		ENCODING.put('r', 0);
		ENCODING.put('o', 1);
		ENCODING.put('y', 2);
		ENCODING.put('g', 3);
		ENCODING.put('b', 4);
		ENCODING.put('v', 5);
	}
	private static final char START = 'r';

	static void main() {
		final String program = FileUtils.readProblemInput(2).getFirst();

		// Part 1
		System.out.println(getTotalDistance(program));

		// Part 2
		final String bestProgram = program.chars().mapToObj(n -> (char) n).sorted((c1, c2) -> {
			final int n1 = ENCODING.get((char) c1);
			final int n2 = ENCODING.get((char) c2);
			if (n1 == 0) return n2 == 0 ? 0 : -1;
			if (n2 == 0) return 1;
			return -Integer.compare(n1, n2);
		}).map(String::valueOf).collect(Collectors.joining());
		System.out.println(getTotalDistance(bestProgram));
	}

	private static int getTotalDistance(final String program) {
		int position = ENCODING.get(START);
		int totalDistance = 0;
		for (int i = 0; i < program.length(); i++) {
			final int newPosition = ENCODING.get(program.charAt(i));
			if (position < newPosition) {
				totalDistance += (newPosition - position);
			} else {
				totalDistance += (6 - (position - newPosition));
			}
			position = newPosition;
		}
		return totalDistance;
	}
}
