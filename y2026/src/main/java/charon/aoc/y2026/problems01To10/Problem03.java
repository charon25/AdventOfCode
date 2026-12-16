package charon.aoc.y2026.problems01To10;

import charon.aoc.utils.FileUtils;

import java.util.List;

public class Problem03 {

	private static final char TREE = '#';

	static void main() {
		final List<String> lines = FileUtils.readProblemInput(3);

		final int height = lines.size();
		final int width = lines.getFirst().length();
		final boolean[][] grid = new boolean[height][];
		for (int y = 0; y < height; y++) {
			grid[y] = new boolean[width];
			final String row = lines.get(y);
			for (int x = 0; x < width; x++) {
				if (row.charAt(x) == TREE) {
					grid[y][x] = true;
				}
			}
		}

		// Part 1
		{
			int squares = 0;
			for (int y = 0; y < height - 1; y++) {
				for (int x = 0; x < width - 1; x++) {
					if (!grid[y][x]) continue;

					squares += countAlignedSquares(grid, width, height, x, y);
				}
			}

			System.out.println(squares);
		}

		// Part 2
		{
			int squares = 0;
			for (int y = 0; y < height - 1; y++) {
				for (int x = 0; x < width - 1; x++) {
					if (!grid[y][x]) continue;

					squares += countRotatedSquares(grid, width, height, x, y);
				}
			}

			System.out.println(squares);
		}
	}

	private static int countAlignedSquares(final boolean[][] grid, final int width, final int height, final int x, final int y) {
		int squares = 0;
		for (int xp = x + 1; xp < width; xp++) {
			if (!grid[y][xp]) continue;

			final int size = xp - x;
			if (y + size >= height) continue;

			if (grid[y + size][x] && grid[y + size][xp]) {
				squares++;
			}
		}

		return squares;
	}

	private static int countRotatedSquares(final boolean[][] grid, final int width, final int height, final int x, final int y) {
		int squares = 0;
		for (int yp = y; yp < height; yp++) {
			final int dy = yp - y;

			for (int xp = x + 1; xp < width; xp++) {
				if (!grid[yp][xp]) continue;

				final int dx = xp - x;
				if (y + dx >= height || x - dy < 0) continue;
				if (yp + dx >= height || xp - dy < 0) continue;

				if (grid[y + dx][x - dy] && grid[yp + dx][xp - dy]) {
					squares++;
				}
			}
		}

		return squares;
	}
}
