package charon.aoc.problems01To10;

import charon.aoc.FileUtils;
import charon.aoc.Point;
import it.unimi.dsi.fastutil.ints.*;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public class Problem06 {

	private static final Point TARGET_P1 = new Point(47, 30);
	private static final Point TARGET_P2 = new Point(29, 59);
	private static final int TARGET = 2026;

	static void main() {
		final List<String> lines = FileUtils.readProblemInput(6);

		final Int2ObjectArrayMap<IntOpenHashSet> connections = new Int2ObjectArrayMap<>();
		for (final String line : lines) {
			final String[] parts = line.split("-");
			final int main = Integer.parseInt(parts[0]);
			final IntOpenHashSet mainConnections = connections.computeIfAbsent(main, _ -> new IntOpenHashSet());
			for (final String p : parts[1].split(",")) {
				final int other = Integer.parseInt(p);
				mainConnections.add(other);
				connections.computeIfAbsent(other, _ -> new IntOpenHashSet()).add(main);
			}
		}

		final Graph graph = new Graph(connections);

		final int[][] grid = new int[graph.m_size][graph.m_size];

		final int firstCorner = graph.m_corners.getInt(0);
		grid[0][0] = firstCorner;

		final int[] edge = IntStream.range(1, 4)
				.mapToObj(n -> graph.connectCornerToCorner(firstCorner, graph.m_corners.getInt(n)))
				.filter(Optional::isPresent)
				.map(Optional::get)
				.findFirst()
				.orElseThrow(() -> new IllegalStateException("Could not find path from one corner to another"));

		System.arraycopy(edge, 0, grid[0], 1, edge.length);

		graph.fillUpGrid(grid);

		// Part 1
		System.out.println(grid[graph.getCenter()][graph.getCenter()]);

		// Part 2
		Point p1 = null;
		Point p2 = null;
		Point pTarget = null;

		for (int y = 0; y < graph.m_size; y++) {
			for (int x = 0; x < graph.m_size; x++) {
				final int light = grid[y][x];
				if (light == 1) p1 = new Point(x, y);
				if (light == 2) p2 = new Point(x, y);
				if (light == TARGET) pTarget = new Point(x, y);
			}
		}

		if (p1 == null || p2 == null || pTarget == null) {
			throw new IllegalStateException("Could not find lights with ID 1, 2 or " + TARGET);
		}

		final Rotation rotation = findRotation(p1, p2, TARGET_P1, TARGET_P2);
		final Point offset = findOffset(p1, TARGET_P1, rotation, graph.m_size);

		final Point orientedTarget = rotation.rotate(pTarget, graph.m_size).add(offset);
		System.out.printf("%d,%d%n", orientedTarget.getX(), orientedTarget.getY());
	}

	@NotNull
	private static Rotation findRotation(final Point p1, final Point p2, final Point targetP1, final Point targetP2) {
		final int dx = p1.getX() - p2.getX();
		final int tdx = targetP1.getX() - targetP2.getX();
		final int tdy = targetP1.getY() - targetP2.getY();
		if (dx == tdx) return Rotation.NONE;
		if (dx == -tdx) return Rotation.HALF;
		if (dx == tdy) return Rotation.QUARTER;
		if (dx == -tdy) return Rotation.THREE_QUARTERS;
		throw new IllegalStateException("Could not find matching rotation");
	}

	@NotNull
	private static Point findOffset(final Point p, final Point target, final Rotation rotation, final int size) {
		final Point rotated = rotation.rotate(p, size);
		return target.difference(rotated);
	}

	private static class Graph {

		private final @NotNull Int2ObjectArrayMap<IntOpenHashSet> m_graph;
		private final int m_size;

		private final @NotNull IntArrayList m_corners;
		private final @NotNull IntOpenHashSet m_interiors;

		private Graph(@NotNull final Int2ObjectArrayMap<IntOpenHashSet> graph) {
			m_graph = graph;
			m_size = (int) Math.sqrt(graph.size());

			m_corners = new IntArrayList(4);
			m_interiors = new IntOpenHashSet((m_size - 2) * (m_size - 2));
			for (final Int2ObjectMap.Entry<IntOpenHashSet> e : graph.int2ObjectEntrySet()) {
				final int connectionsCount = e.getValue().size();
				if (connectionsCount == 2) m_corners.add(e.getIntKey());
				if (connectionsCount == 4) m_interiors.add(e.getIntKey());
			}
		}

		private int getCenter() {
			return (m_size - 1) / 2;
		}

		private Optional<int[]> connectCornerToCorner(final int source, final int target) {
			final int[] sourceConnections = m_graph.get(source).toIntArray();
			return connectCornerToCornerByEdge(source, target, sourceConnections[0])
					.or(() -> connectCornerToCornerByEdge(source, target, sourceConnections[1]));
		}

		private Optional<int[]> connectCornerToCornerByEdge(final int source, final int target, final int startEdge) {
			final int[] lights = new int[m_size - 1];
			int i = 0;

			int previous = source;
			int edge = startEdge;
			while (true) {
				lights[i] = edge;
				i++;

				if (edge == target) {
					return Optional.of(lights);
				}

				final IntOpenHashSet edgeConnections = m_graph.get(edge);
				if (edgeConnections.size() == 2) return Optional.empty();

				for (final IntIterator it = edgeConnections.iterator(); it.hasNext(); ) {
					final int neighbor = it.nextInt();
					if (neighbor == previous) continue;
					if (m_interiors.contains(neighbor)) continue;
					previous = edge;
					edge = neighbor;
					break;
				}
			}
		}

		private void fillUpGrid(final int[][] grid) {
			m_graph.get(grid[0][0]).intStream().filter(n -> n != grid[0][1]).forEach(n -> grid[1][0] = n);

			for (int y = 1; y < m_size; y++) {
				for (int x = 0; x < m_size; x++) {
					if (x == 0) {
						for (final IntIterator it = m_graph.get(grid[y - 1][x]).iterator(); it.hasNext(); ) {
							final int light = it.nextInt();
							if (grid[y - 1][x + 1] == light) continue;
							if (y > 1 && grid[y - 2][x] == light) continue;
							grid[y][x] = light;
						}
					} else {
						grid[y][x] = findCommonNeighbor(grid[y - 1][x], grid[y][x - 1], grid[y - 1][x - 1]);
					}
				}
			}
		}

		private int findCommonNeighbor(final int light1, final int light2, final int except) {
			final IntOpenHashSet connections1 = m_graph.get(light1);
			final IntOpenHashSet connections2 = m_graph.get(light2);
			for (final IntIterator it = connections1.iterator(); it.hasNext(); ) {
				final int light = it.nextInt();
				if (light == except) continue;

				if (connections2.contains(light)) {
					return light;
				}
			}

			throw new IllegalStateException(light1 + " and " + light2 + " do not share a neighbor");
		}
	}

	private enum Rotation {
		NONE, QUARTER, HALF, THREE_QUARTERS;

		private Point rotate(final Point p, final int size) {
			return switch (this) {
				case NONE -> p;
				case QUARTER -> new Point(size - 1 - p.getY(), p.getX());
				case HALF -> new Point(size - 1 - p.getX(), size - 1 - p.getY());
				case THREE_QUARTERS -> new Point(p.getY(), size - 1 - p.getX());
			};
		}
	}
}
