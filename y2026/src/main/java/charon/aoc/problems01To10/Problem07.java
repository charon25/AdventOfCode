package charon.aoc.problems01To10;

import charon.aoc.FileUtils;
import charon.aoc.Point;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Problem07 {

	private static final Pattern LOCATION_PATTERN = Pattern.compile("[A-Z]+");
	private static final Pattern COORDINATES_PATTERN = Pattern.compile("([A-Z]+) is at ([+-]?\\d+),([+-]?\\d+)");
	private static final Pattern TRANSLATION_PATTERN = Pattern.compile("([A-Z]+) is ([+-]?\\d+),([+-]?\\d+) from ([A-Z]+)");
	private static final Pattern MIDPOINT_PATTERN = Pattern.compile("([A-Z]+) is between ([A-Z]+) and ([A-Z]+)");

	static void main() {
		final List<String> lines = FileUtils.readProblemInput(7);

		final Set<String> allLocations = new HashSet<>();
		final Map<String, Point> coordinates = new HashMap<>();
		final Map<String, ArrayList<Translation>> translations = new HashMap<>();
		final Map<String, ArrayList<MidPoint>> midPoints = new HashMap<>();
		for (final String line : lines) {
			{
				final Matcher matcher = LOCATION_PATTERN.matcher(line);
				while (matcher.find()) allLocations.add(matcher.group(0));
			}
			{
				final Matcher matcher = COORDINATES_PATTERN.matcher(line);
				if (matcher.matches()) {
					final String location = matcher.group(1);
					final int x = Integer.parseInt(matcher.group(2));
					final int y = Integer.parseInt(matcher.group(3));
					coordinates.put(location, new Point(x, y));
					continue;
				}
			}
			{
				final Matcher matcher = TRANSLATION_PATTERN.matcher(line);
				if (matcher.matches()) {
					final String location = matcher.group(1);
					final int dx = Integer.parseInt(matcher.group(2));
					final int dy = Integer.parseInt(matcher.group(3));
					final String source = matcher.group(4);
					translations.computeIfAbsent(location, _ -> new ArrayList<>(5)).add(new Translation(source, dx, dy));
					continue;
				}
			}
			{
				final Matcher matcher = MIDPOINT_PATTERN.matcher(line);
				if (matcher.matches()) {
					final String location = matcher.group(1);
					final String source1 = matcher.group(2);
					final String source2 = matcher.group(3);
					midPoints.computeIfAbsent(location, _ -> new ArrayList<>(5)).add(new MidPoint(source1, source2));
					continue;
				}
			}
		}

		// Part 1
		final Point shovelPosition = findPosition(coordinates, translations, midPoints, "SHOVEL");
		System.out.println(shovelPosition.toCompactString());

		// Part 2
		final Point xPosition = solvePart2(allLocations, coordinates, translations, midPoints);
		System.out.println(xPosition.toCompactString());
		if (!xPosition.equals(new Point(10292, 14807))) {
			throw new IllegalStateException("");
		}
	}

	private static Point findPosition(final Map<String, Point> coordinates, final Map<String, ArrayList<Translation>> translations,
									  final Map<String, ArrayList<MidPoint>> midPoints, final String target) {
		{
			final Point point = coordinates.get(target);
			if (point != null) return point;
		}

		{
			final ArrayList<Translation> locTranslations = translations.get(target);
			if (locTranslations != null) {
				final Translation translation = locTranslations.getFirst();
				final Point sourcePoint = findPosition(coordinates, translations, midPoints, translation.source);
				return sourcePoint.add(translation.dx, translation.dy);
			}
		}

		{
			final ArrayList<MidPoint> locMidPoints = midPoints.get(target);
			if (locMidPoints != null) {
				final MidPoint midPoint = locMidPoints.getFirst();
				final Point source1Point = findPosition(coordinates, translations, midPoints, midPoint.source1);
				final Point source2Point = findPosition(coordinates, translations, midPoints, midPoint.source2);
				return new Point((source1Point.getX() + source2Point.getX()) / 2, (source1Point.getY() + source2Point.getY()) / 2);
			}
		}

		throw new IllegalStateException("Could not find data for " + target);
	}

	private static Point solvePart2(final Set<String> allLocations, final Map<String, Point> coordinates,
									final Map<String, ArrayList<Translation>> translations, final Map<String, ArrayList<MidPoint>> midPoints) {
		final Map<String, Integer> indexes = createIndexes(allLocations);

		final List<double[]> xMatrixList = new ArrayList<>();
		final List<double[]> yMatrixList = new ArrayList<>();
		final int columns = allLocations.size() + 1;

		coordinates.forEach((location, point) -> {
			final double[] xEquation = new double[columns];
			xEquation[indexes.get(location)] = 1;
			xEquation[columns - 1] = point.getX();
			xMatrixList.add(xEquation);

			final double[] yEquation = new double[columns];
			yEquation[indexes.get(location)] = 1;
			yEquation[columns - 1] = point.getY();
			yMatrixList.add(yEquation);
		});

		final Map<Translation, String> uniqueTranslations = new HashMap<>();
		translations.forEach((location, locTranslations) -> locTranslations.forEach(translation -> {
			final String previous = uniqueTranslations.get(translation);
			if (previous == null) {
				uniqueTranslations.put(translation, location);
			} else {
				xMatrixList.add(getEqualityEquation(indexes, location, previous, columns));
				yMatrixList.add(getEqualityEquation(indexes, location, previous, columns));
			}
		}));

		translations.forEach((location, locTranslations) -> locTranslations.forEach(translation -> {
			if (!uniqueTranslations.get(translation).equals(location)) return;

			final double[] xEquation = new double[columns];
			xEquation[indexes.get(location)] = 1;
			xEquation[indexes.get(translation.source)] = -1;
			xEquation[columns - 1] = translation.dx;
			xMatrixList.add(xEquation);

			final double[] yEquation = new double[columns];
			yEquation[indexes.get(location)] = 1;
			yEquation[indexes.get(translation.source)] = -1;
			yEquation[columns - 1] = translation.dy;
			yMatrixList.add(yEquation);
		}));

		final Map<MidPoint, String> uniqueMidPoint = new HashMap<>();
		midPoints.forEach((location, locMidPoints) -> locMidPoints.forEach(midPoint -> {
			final String previous = uniqueMidPoint.get(midPoint);
			if (previous == null) {
				uniqueMidPoint.put(midPoint, location);
			} else {
				xMatrixList.add(getEqualityEquation(indexes, location, previous, columns));
				yMatrixList.add(getEqualityEquation(indexes, location, previous, columns));
			}
		}));
		midPoints.forEach((location, locMidPoints) -> locMidPoints.forEach(midPoint -> {
			if (!uniqueMidPoint.get(midPoint).equals(location)) return;

			xMatrixList.add(midPoint.getEquation(indexes, location, columns));
			yMatrixList.add(midPoint.getEquation(indexes, location, columns));
		}));

		final int rows = xMatrixList.size();
		final double[][] xMatrix = new double[rows][columns];
		final double[][] yMatrix = new double[rows][columns];
		for (int i = 0; i < rows; i++) {
			xMatrix[i] = xMatrixList.get(i);
			yMatrix[i] = yMatrixList.get(i);
		}

		performGaussianElimination(xMatrix, rows, columns);
		performGaussianElimination(yMatrix, rows, columns);

		return new Point(getLastVar(xMatrix[rows - 1]), getLastVar(yMatrix[rows - 1]));
	}

	@NotNull
	private static Map<String, Integer> createIndexes(final Set<String> locations) {
		final Map<String, Integer> indexes = new HashMap<>(locations.size());

		int index = 0;
		for (final String location : locations) {
			if ("X".equals(location)) continue;
			indexes.put(location, index);
			index++;
		}
		indexes.put("X", index);

		return indexes;
	}

	private static double[] getEqualityEquation(final Map<String, Integer> indexes, final String loc1, final String loc2, final int columns) {
		final double[] equation = new double[columns];
		equation[indexes.get(loc1)] = 1;
		equation[indexes.get(loc2)] = -1;
		return equation;
	}

	private static void performGaussianElimination(final double[][] matrix, final int rows, final int columns) {
		// Taken from https://en.wikipedia.org/wiki/Gaussian_elimination#Pseudocode
		int row = 0;
		int col = 0;

		while (row < rows && col < columns) {
			int yMax = 0;
			{
				double maxAbsValue = -1;
				for (int y = row; y < rows; y++) {
					final double abs = Math.abs(matrix[y][col]);
					if (abs > maxAbsValue) {
						maxAbsValue = abs;
						yMax = y;
					}
				}
			}

			if (matrix[yMax][col] == 0) {
				col++;
				continue;
			}

			final double[] temp = matrix[row];
			matrix[row] = matrix[yMax];
			matrix[yMax] = temp;
			for (int y = row + 1; y < rows; y++) {
				final double f = matrix[y][col] / matrix[row][col];
				matrix[y][col] = 0;
				for (int x = col + 1; x < columns; x++) {
					matrix[y][x] -= matrix[row][x] * f;
				}
			}

			row++;
			col++;
		}
	}

	private static int getLastVar(final double[] row) {
		return Math.toIntExact(Math.round(row[row.length - 1] / row[row.length - 2]));
	}

	private record Translation(String source, int dx, int dy) {}
	private record MidPoint(String source1, String source2) {

		private double[] getEquation(final Map<String, Integer> indexes, final String location, final int columns) {
			final double[] equation = new double[columns];
			equation[indexes.get(location)] = 2;
			equation[indexes.get(source1)] = -1;
			equation[indexes.get(source2)] = -1;
			return equation;
		}

	}
}
