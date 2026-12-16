package charon.aoc.y2026.problems01To10;

import charon.aoc.utils.FileUtils;
import it.unimi.dsi.fastutil.chars.CharArrayList;
import it.unimi.dsi.fastutil.chars.CharList;

import java.util.List;

public class Problem08 {
	private static final long OFFSET = 100_000_000_000_000L;

	static void main() {
		final List<String> lines = FileUtils.readProblemInput(8);

		final String seed = lines.getFirst().split(": ")[1];
		final int start = Integer.parseInt(lines.get(1).split(": ")[1]);
		final int length = Integer.parseInt(lines.get(2).split(": ")[1]);

		// Part 1
		{
			final CharList chars = new CharArrayList(start + length);
			seed.chars().forEach(c -> chars.add((char) c));

			int n = 0;
			while (chars.size() < start + length) {
				for (int i = 2 * n; i >= n; i--) {
					chars.add(chars.getChar(i));
				}
				n++;
			}

			final char[] password = new char[length];
			for (int i = 0; i < length; i++) {
				password[i] = chars.getChar(start - 1 + i);
			}
			System.out.println(new String(password));
		}

		// Part 2
		{
			final char[] chars = new char[length];
			final int seedLength = seed.length();
			final long startPosition = OFFSET + start;
			for (int i = 0; i < length; i++) {
				final int originalPosition = getOriginalPosition(startPosition - 1 + i, seedLength);
				chars[i] = seed.charAt(originalPosition);
			}
			System.out.println(new String(chars));
		}
	}

	private static int getOriginalPosition(final long startPosition, final int seedLength) {
		long position = startPosition;
		while (position >= seedLength) {
			final int iteration = getIteration(position, seedLength);
			final long iterationStartIndex = seedLength + ((long) iteration * (iteration - 1)) / 2L;
			position = 2L * iteration - 2L - (position - iterationStartIndex);
		}

		if (position < 0) {
			throw new IllegalStateException("Original position found to be negative for " + startPosition);
		}

		return Math.toIntExact(position);
	}

	private static int getIteration(final long position, final int seedLength) {
		return (int) Math.ceil((Math.sqrt(8 * (position + 1 - seedLength) + 1) - 1) / 2);
	}

}
