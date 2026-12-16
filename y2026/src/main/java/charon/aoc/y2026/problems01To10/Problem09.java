package charon.aoc.y2026.problems01To10;

import charon.aoc.template.Problem;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import org.jetbrains.annotations.NotNull;

import java.util.List;

import static charon.aoc.utils.MathUtils.*;

public class Problem09 extends Problem {
	private static final int UNKNOWN = -1;

	private static final int TOP 	= 0b1000;
	private static final int BOTTOM = 0b0100;
	private static final int RIGHT 	= 0b0010;
	private static final int LEFT 	= 0b0001;

	private static final int[] DIRECTIONS = {TOP, BOTTOM, RIGHT, LEFT};

	private static final int OBSTACLE		= 0;
	private static final int VERTICAL		= TOP | BOTTOM;
	private static final int HORIZONTAL		= RIGHT | LEFT;
	private static final int BOTTOM_RIGHT	= BOTTOM | RIGHT;
	private static final int BOTTOM_LEFT	= BOTTOM | LEFT;
	private static final int TOP_RIGHT		= TOP | RIGHT;
	private static final int TOP_LEFT		= TOP | LEFT;

	private Grid m_grid;

	@Override
	protected void parse(final @NotNull List<String> lines) {
		final int height = lines.size();
		final int width = lines.getFirst().length();
		final int[][] gridArray = new int[height][width];
		int obstaclesCount = 0;
		for (int y = 0; y < height; y++) {
			final String line = lines.get(y);
			gridArray[y] = new int[width];
			for (int x = 0; x < width; x++) {
				final int c = fromChar(line.charAt(x));
				gridArray[y][x] = c;
				if (c == OBSTACLE) obstaclesCount++;
			}
		}
		m_grid = new Grid(gridArray, height, width, obstaclesCount);
	}

	@Override
	protected @NotNull Object solvePart1() {
		fillAllKnowns();
		return m_grid.getPrintTime();
	}

	@Override
	protected String @NotNull [] getPart1ExampleSolutions() {
		return new String[] {"290521", "1853455"};
	}

	@Override
	protected @NotNull Object solvePart2() {
		final LongArrayList unknowns = new LongArrayList();
		for (int y = 0; y < m_grid.height; y++) {
			for (int x = 0; x < m_grid.width; x++) {
				if (m_grid.grid[y][x] == UNKNOWN) {
					unknowns.add(longFromTwoInts(x, y));
				}
			}
		}


		fillGrid(unknowns, 0);
		return m_grid.getPrintTime();
	}

	@Override
	protected String @NotNull [] getPart2ExampleSolutions() {
		return new String[] {"662985", "2663193"};
	}

	private record Grid(int[][] grid, int height, int width, int obstaclesCount) {
		private int getTotalFillableCells() {
			return width * height - obstaclesCount;
		}

		private long getPrintTime() {
			long totalTime = 0;

			for (int y = 0; y < height; y++) {
				for (int x = 0; x < width; x++) {
					totalTime += getBaseTime(grid[y][x]) * (1L + y + 1000L * x);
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
	}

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

	private LongList fillAllKnowns() {
		final LongList updatedPoints = new LongArrayList(200);
		while (true) {
			boolean found = false;
			for (int y = 0; y < m_grid.height; y++) {
				final int[] row = m_grid.grid[y];
				for (int x = 0; x < m_grid.width; x++) {
					if (row[x] != UNKNOWN) continue;

					final ConnectionData data = getConnections(y, x);
					if (Integer.bitCount(data.knownConnections) == 2) {
						m_grid.grid[y][x] = data.knownConnections;
						found = true;
						updatedPoints.add(longFromTwoInts(x, y));
						break;
					} else if (Integer.bitCount(data.connections) == 2) {
						m_grid.grid[y][x] = data.connections;
						found = true;
						updatedPoints.add(longFromTwoInts(x, y));
						break;
					}
				}
			}

			if (!found) break;
		}

		return updatedPoints;
	}

	private record ConnectionData(int connections, int knownConnections) {}

	private ConnectionData getConnections(final int y, final int x) {
		int connections = 0;
		int knownConnections = 0;

		if (y > 0 && hasConnection(m_grid.grid[y - 1][x], BOTTOM)) {
			connections |= TOP;
			knownConnections |= (m_grid.grid[y - 1][x] == UNKNOWN ? 0 : TOP);
		}
		if (y < m_grid.height - 1 && hasConnection(m_grid.grid[y + 1][x], TOP)) {
			connections |= BOTTOM;
			knownConnections |= (m_grid.grid[y + 1][x] == UNKNOWN ? 0 : BOTTOM);
		}
		if (x > 0 && hasConnection(m_grid.grid[y][x - 1], RIGHT)) {
			connections |= LEFT;
			knownConnections |= (m_grid.grid[y][x - 1] == UNKNOWN ? 0 : LEFT);
		}
		if (x < m_grid.width - 1 && hasConnection(m_grid.grid[y][x + 1], LEFT)) {
			connections |= RIGHT;
			knownConnections |= (m_grid.grid[y][x + 1] == UNKNOWN ? 0 : RIGHT);
		}

		return new ConnectionData(connections, knownConnections);
	}

	private static boolean hasConnection(final int connections, final int directionMask) {
		return (connections & directionMask) > 0;
	}

	private boolean fillGrid(final LongArrayList unknowns, final int cursor) {
		long point = 0;
		int x = Integer.MAX_VALUE;
		int y = Integer.MAX_VALUE;
		for (int i = cursor, size = unknowns.size(); i < size; i++) {
			point = unknowns.getLong(i);
			final int px = firstIntFromLong(point);
			final int py = secondIntFromLong(point);
			if (m_grid.grid[py][px] == UNKNOWN) {
				x = px;
				y = py;
				break;
			}
		}

		if (x == Integer.MAX_VALUE) {
			return true;
		}

		final PossibleConnections connections = getPossibleConnections(x, y);
		final int necessaryCount = Integer.bitCount(connections.necessary);
		if (necessaryCount > 2) {
			return false;
		} else if (necessaryCount == 2) {
			m_grid.grid[y][x] = connections.necessary;
			final LongList updatedPoints = fillAllKnowns();
			updatedPoints.add(point);

			if (hasNoLoops(updatedPoints) && fillGrid(unknowns, cursor + 1)) {
				return true;
			}

			setAllPointsToUnknown(updatedPoints);
			return false;
		} else if (necessaryCount == 1) {
			final int necessary = connections.necessary;
			final int possible = connections.possible;

			for (int i = 0; i < DIRECTIONS.length; i++) {
				if (hasConnection(possible, DIRECTIONS[i])) {
					m_grid.grid[y][x] = necessary | DIRECTIONS[i];
					final LongList updatedPoints = fillAllKnowns();
					updatedPoints.add(point);

					if (hasNoLoops(updatedPoints) && fillGrid(unknowns, cursor + 1)) {
						return true;
					}

					setAllPointsToUnknown(updatedPoints);
				}
			}

			return false;
		} else {
			throw new IllegalStateException("No necessary connections on " + x + ", " + y);
		}
	}

	private void setAllPointsToUnknown(final LongList updatedPoints) {
		for (int i = 0, size = updatedPoints.size(); i < size; i++) {
			final long point = updatedPoints.getLong(i);
			final int x = firstIntFromLong(point);
			final int y = secondIntFromLong(point);
			m_grid.grid[y][x] = UNKNOWN;
		}
	}

	private record PossibleConnections(int necessary, int possible) {}

	private PossibleConnections getPossibleConnections(final int x, final int y) {
		int necessary = 0;
		int possible = 0;

		if (y > 0 && hasConnection(m_grid.grid[y - 1][x], BOTTOM)) {
			if (m_grid.grid[y - 1][x] == UNKNOWN) possible |= TOP;
			else necessary |= TOP;
		}
		if (y < m_grid.height - 1 && hasConnection(m_grid.grid[y + 1][x], TOP)) {
			if (m_grid.grid[y + 1][x] == UNKNOWN) possible |= BOTTOM;
			else necessary |= BOTTOM;
		}
		if (x > 0 && hasConnection(m_grid.grid[y][x - 1], RIGHT)) {
			if (m_grid.grid[y][x - 1] == UNKNOWN) possible |= LEFT;
			else necessary |= LEFT;
		}
		if (x < m_grid.width - 1 && hasConnection(m_grid.grid[y][x + 1], LEFT)) {
			if (m_grid.grid[y][x + 1] == UNKNOWN) possible |= RIGHT;
			else necessary |= RIGHT;
		}

		return new PossibleConnections(necessary, possible);
	}

	// region ===== LOOPS

	private boolean hasNoLoops(final LongList updatedPoints) {
		for (int i = 0, size = updatedPoints.size(); i < size; i++) {
			final long point = updatedPoints.getLong(i);
			final int x = firstIntFromLong(point);
			final int y = secondIntFromLong(point);

			if (isInLoop(x, y)) return false;
		}

		return true;
	}

	private boolean isInLoop(final int startX, final int startY) {
		int x = startX;
		int y = startY;
		int direction = getAnyDirection(x, y);
		int steps = 0;
		while (true) {
			steps++;
			final int c = m_grid.grid[y][x];
			if (c == UNKNOWN) break;

			final int dx = getDeltaX(c, direction);
			final int dy = getDeltaY(c, direction);

			x += dx;
			y += dy;
			direction = getNextDirection(dx, dy);

			if (x == startX && y == startY) {
				return steps < m_grid.getTotalFillableCells();
			}
		}

		return false;
	}

	private int getAnyDirection(final int x, final int y) {
		return switch (m_grid.grid[y][x]) {
			case VERTICAL, BOTTOM_RIGHT, BOTTOM_LEFT -> BOTTOM;
			case TOP_RIGHT, TOP_LEFT -> TOP;
			case HORIZONTAL -> LEFT;
			default -> throw new IllegalArgumentException("Unknown start state");
		};
	}

	private static int getNextDirection(final int dx, final int dy) {
		if (dx > 0) return LEFT;
		else if (dx < 0) return RIGHT;
		else if (dy > 0) return TOP;
		else return BOTTOM;
	}

	private static int getDeltaX(final int c, final int direction) {
		return switch (c) {
			case OBSTACLE -> throw new IllegalStateException("coming on to an obstacle!");
			case UNKNOWN -> Integer.MAX_VALUE;
			case VERTICAL -> 0;
			case HORIZONTAL -> direction == LEFT ? 1 : -1;
			case BOTTOM_RIGHT -> direction == BOTTOM ? 1 : 0;
			case BOTTOM_LEFT -> direction == BOTTOM ? -1 : 0;
			case TOP_RIGHT -> direction == TOP ? 1 : 0;
			case TOP_LEFT -> direction == TOP ? -1 : 0;
			default -> throw new IllegalArgumentException("Unknown connections: " + c);
		};
	}

	private static int getDeltaY(final int c, final int direction) {
		return switch (c) {
			case OBSTACLE -> throw new IllegalStateException("coming on to an obstacle!");
			case UNKNOWN -> Integer.MAX_VALUE;
			case VERTICAL -> direction == TOP ? 1 : -1;
			case HORIZONTAL -> 0;
			case BOTTOM_RIGHT, BOTTOM_LEFT -> direction == BOTTOM ? 0 : 1;
			case TOP_RIGHT, TOP_LEFT -> direction == TOP ? 0 : -1;
			default -> throw new IllegalArgumentException("Unknown connections: " + c);
		};
	}

	// endregion

	static void main() {
		new Problem09().run();
	}
}
