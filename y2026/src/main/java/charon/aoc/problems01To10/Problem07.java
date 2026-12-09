package charon.aoc.problems01To10;

import charon.aoc.FileUtils;
import charon.aoc.Point;
import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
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

		final List<double[]> xMatrix = new ArrayList<>();
		final List<double[]> yMatrix = new ArrayList<>();
		final int columns = allLocations.size() + 1;

		coordinates.forEach((location, point) -> {
			final double[] xEquation = new double[columns];
			xEquation[indexes.get(location)] = 1;
			xEquation[columns - 1] = point.getX();
			xMatrix.add(xEquation);

			final double[] yEquation = new double[columns];
			yEquation[indexes.get(location)] = 1;
			yEquation[columns - 1] = point.getY();
			yMatrix.add(yEquation);
		});

		final Map<Translation, String> uniqueTranslations = new HashMap<>();
		translations.forEach((location, locTranslations) -> locTranslations.forEach(translation -> {
			final String previous = uniqueTranslations.get(translation);
			if (previous == null) {
				uniqueTranslations.put(translation, location);
			} else {
				xMatrix.add(getEqualityEquation(indexes, location, previous, columns));
				yMatrix.add(getEqualityEquation(indexes, location, previous, columns));
			}
		}));

		translations.forEach((location, locTranslations) -> locTranslations.forEach(translation -> {
			if (!uniqueTranslations.get(translation).equals(location)) return;

			final double[] xEquation = new double[columns];
			xEquation[indexes.get(location)] = 1;
			xEquation[indexes.get(translation.source)] = -1;
			xEquation[columns - 1] = translation.dx;
			xMatrix.add(xEquation);

			final double[] yEquation = new double[columns];
			yEquation[indexes.get(location)] = 1;
			yEquation[indexes.get(translation.source)] = -1;
			yEquation[columns - 1] = translation.dy;
			yMatrix.add(yEquation);
		}));

		final Map<MidPoint, String> uniqueMidPoint = new HashMap<>();
		midPoints.forEach((location, locMidPoints) -> locMidPoints.forEach(midPoint -> {
			final String previous = uniqueMidPoint.get(midPoint);
			if (previous == null) {
				uniqueMidPoint.put(midPoint, location);
			} else {
				xMatrix.add(getEqualityEquation(indexes, location, previous, columns));
				yMatrix.add(getEqualityEquation(indexes, location, previous, columns));
			}
		}));
		midPoints.forEach((location, locMidPoints) -> locMidPoints.forEach(midPoint -> {
			if (!uniqueMidPoint.get(midPoint).equals(location)) return;

			xMatrix.add(midPoint.getEquation(indexes, location, columns));
			yMatrix.add(midPoint.getEquation(indexes, location, columns));
		}));

		final int rows = xMatrix.size();

		performGaussianElimination(xMatrix, rows, columns);
		performGaussianElimination(yMatrix, rows, columns);

		final double[] x = new double[columns - 1];
		performBackSubstitution(xMatrix, x, rows, columns);
		final double[] y = new double[columns - 1];
		performBackSubstitution(yMatrix, y, rows, columns);

		final int xIndex = indexes.get("X");
		return new Point(Math.toIntExact(Math.round(x[xIndex])), Math.toIntExact(Math.round(y[xIndex])));
	}

	@NotNull
	private static Map<String, Integer> createIndexes(final Set<String> allLocations) {
		final Map<String, Integer> indexes = new HashMap<>(allLocations.size());

		int index = 0;
		for (final String location : allLocations) {
			indexes.put(location, index);
			index++;
		}

		return indexes;
	}

	private static double[] getEqualityEquation(final Map<String, Integer> indexes, final String loc1, final String loc2, final int columns) {
		final double[] equation = new double[columns];
		equation[indexes.get(loc1)] = 1;
		equation[indexes.get(loc2)] = -1;
		return equation;
	}

	private static void performGaussianElimination(final List<double[]> matrix, final int rows, final int columns) {
		// Taken from https://en.wikipedia.org/wiki/Gaussian_elimination#Pseudocode
		int row = 0;
		int col = 0;

		while (row < rows && col < columns) {
			int yMax = 0;
			{
				double maxAbsValue = -1;
				for (int y = row; y < rows; y++) {
					final double abs = Math.abs(matrix.get(y)[col]);
					if (abs > maxAbsValue) {
						maxAbsValue = abs;
						yMax = y;
					}
				}
			}

			if (matrix.get(yMax)[col] == 0) {
				col++;
				continue;
			}

			final double[] temp = matrix.get(row).clone();
			System.arraycopy(matrix.get(yMax), 0, matrix.get(row), 0, columns);
			System.arraycopy(temp, 0, matrix.get(yMax), 0, columns);
			for (int y = row + 1; y < rows; y++) {
				final double f = matrix.get(y)[col] / matrix.get(row)[col];
				matrix.get(y)[col] = 0;
				for (int x = col + 1; x < columns; x++) {
					matrix.get(y)[x] -= matrix.get(row)[x] * f;
				}
			}

			row++;
			col++;
		}
	}

	private static void performBackSubstitution(final List<double[]> matrix, final double[] vars, final int rows, final int columns) {
		for (int y = rows - 1; y >= 0; y--) {
			final double[] row = matrix.get(y);
			int x = -1;
			for (int j = 0; j < columns - 1; j++) {
				if (row[j] != 0) {
					x = j;
					break;
				}
			}
			if (x == -1) {
				throw new IllegalStateException("Row " + y + " do not have non-zero value");
			}

			double sum = 0;
			for (int j = x + 1; j < columns - 1; j++) {
				sum += vars[j] * row[j];
			}

			vars[x] = (row[columns - 1] - sum) / row[x];
		}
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
