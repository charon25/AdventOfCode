package charon.aoc.problems01To10;

import charon.aoc.FileUtils;

import java.util.List;

public class Problem09 {
	private static final int UNKNOWN = -1;

	private static final int TOP_MASK		= 0b1000;
	private static final int BOTTOM_MASK	= 0b0100;
	private static final int RIGHT_MASK		= 0b0010;
	private static final int LEFT_MASK		= 0b0001;

	private static final int OBSTACLE		= 0;
	private static final int VERTICAL		= TOP_MASK 		| BOTTOM_MASK;
	private static final int HORIZONTAL		= RIGHT_MASK 	| LEFT_MASK;
	private static final int BOTTOM_RIGHT	= BOTTOM_MASK 	| RIGHT_MASK;
	private static final int BOTTOM_LEFT	= BOTTOM_MASK 	| LEFT_MASK;
	private static final int TOP_RIGHT		= TOP_MASK 		| RIGHT_MASK;
	private static final int TOP_LEFT		= TOP_MASK 		| LEFT_MASK;

	static void main() {
		final List<String> lines = FileUtils.readProblemInput(9);

		final int height = lines.size();
		final int width = lines.getFirst().length();
		final Grid grid = new Grid(new int[height][width], height, width);
		for (int y = 0; y < height; y++) {
			final String line = lines.get(y);
			grid.grid[y] = new int[width];
			for (int x = 0; x < width; x++) {
				grid.grid[y][x] = fromChar(line.charAt(x));
			}
		}

		// Part 1
		while (true) {
			boolean found = false;
			for (int y = 0; y < height; y++) {
				final int[] row = grid.grid[y];
				for (int x = 0; x < width; x++) {
					if (row[x] != UNKNOWN) continue;

					final ConnectionData data = getPossibleConnections(grid, y, x);
					if (Integer.bitCount(data.knownConnections) == 2) {
						grid.grid[y][x] = data.knownConnections;
						found = true;
						break;
					} else if (Integer.bitCount(data.connections) == 2) {
						grid.grid[y][x] = data.connections;
						found = true;
						break;
					}
				}
			}

			if (!found) break;
		}

		System.out.println(getPrintTime(grid));
	}

	private record Grid(int[][] grid, int height, int width) {}

	private static int fromChar(final char c) {
		return switch (c) {
			case '#' -> OBSTACLE;
			case '.' -> UNKNOWN;
			case '|' -> VERTICAL;
			case '-' -> HORIZONTAL;
			case 'F' -> BOTTOM_RIGHT;
			case '7' -> BOTTOM_LEFT;
			case 'L' -> TOP_RIGHT;
			case 'J' -> TOP_LEFT;
			default -> throw new IllegalArgumentException("Unknown char: " + c);
		};
	}

	private static ConnectionData getPossibleConnections(final Grid grid, final int y, final int x) {
		int connections = 0;
		int knownConnections = 0;

		if (y > 0 && hasConnection(grid.grid[y - 1][x], BOTTOM_MASK)) {
			connections |= TOP_MASK;
			knownConnections |= (grid.grid[y - 1][x] == UNKNOWN ? 0 : TOP_MASK);
		}
		if (y < grid.height - 1 && hasConnection(grid.grid[y + 1][x], TOP_MASK)) {
			connections |= BOTTOM_MASK;
			knownConnections |= (grid.grid[y + 1][x] == UNKNOWN ? 0 : BOTTOM_MASK);
		}
		if (x > 0 && hasConnection(grid.grid[y][x - 1], RIGHT_MASK)) {
			connections |= LEFT_MASK;
			knownConnections |= (grid.grid[y][x - 1] == UNKNOWN ? 0 : LEFT_MASK);
		}
		if (x < grid.width - 1 && hasConnection(grid.grid[y][x + 1], LEFT_MASK)) {
			connections |= RIGHT_MASK;
			knownConnections |= (grid.grid[y][x + 1] == UNKNOWN ? 0 : RIGHT_MASK);
		}

		return new ConnectionData(connections, knownConnections);
	}

	private static boolean hasConnection(final int connections, final int directionMask) {
		return (connections & directionMask) > 0;
	}

	private record ConnectionData(int connections, int knownConnections) {}

	private static long getPrintTime(final Grid grid) {
		long totalTime = 0;

		for (int y = 0; y < grid.height; y++) {
			for (int x = 0; x < grid.width; x++) {
				totalTime += getBaseTime(grid.grid[y][x]) * (1L + y + 1000L * x);
			}
		}

		return totalTime;
	}

	private static int getBaseTime(final int c) {
		return switch (c) {
			case OBSTACLE, UNKNOWN -> 0;
			case VERTICAL -> 2;
			case HORIZONTAL -> 3;
			case BOTTOM_RIGHT -> 5;
			case BOTTOM_LEFT -> 7;
			case TOP_RIGHT -> 11;
			case TOP_LEFT -> 13;
			default -> throw new IllegalArgumentException("Unknown connections: " + c);
		};
	}

	private static char toChar(final int c) {
		return switch (c) {
			case OBSTACLE -> '#';
			case UNKNOWN -> '.';
			case VERTICAL -> '|';
			case HORIZONTAL -> '-';
			case BOTTOM_RIGHT -> 'F';
			case BOTTOM_LEFT -> '7';
			case TOP_RIGHT -> 'L';
			case TOP_LEFT -> 'J';
			default -> throw new IllegalArgumentException("Unknown connections: " + c);
		};
	}
}
