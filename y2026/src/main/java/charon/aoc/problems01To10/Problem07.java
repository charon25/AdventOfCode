package charon.aoc.problems01To10;

import charon.aoc.FileUtils;
import charon.aoc.Point;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.objects.Object2DoubleArrayMap;
import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import it.unimi.dsi.fastutil.objects.ObjectSet;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Problem07 {

	private static final Pattern COORDINATES_PATTERN = Pattern.compile("([A-Z]+) is at ([+-]?\\d+),([+-]?\\d+)");
	private static final Pattern TRANSLATION_PATTERN = Pattern.compile("([A-Z]+) is ([+-]?\\d+),([+-]?\\d+) from ([A-Z]+)");
	private static final Pattern MIDPOINT_PATTERN = Pattern.compile("([A-Z]+) is between ([A-Z]+) and ([A-Z]+)");

	static void main() {
		final List<String> lines = FileUtils.readProblemInput(7);

		final Pattern locationPattern = Pattern.compile("[A-Z]+");

		final Map<String, List<String>> linesByLocation = new HashMap<>();
		final Map<String, List<String>> locationsByLine = new HashMap<>();
		for (final String line : lines) {
			final Matcher matcher = locationPattern.matcher(line);
			final ArrayList<String> lineLocations = new ArrayList<>();
			locationsByLine.put(line, lineLocations);
			while (matcher.find()) {
				final String location = matcher.group(0);
				linesByLocation.computeIfAbsent(location, _ -> new ArrayList<>(4)).add(line);
				lineLocations.add(location);
			}
		}

		while (true) {
			final ArrayList<String> locations = new ArrayList<>(linesByLocation.keySet());
			boolean removed = false;
			for (final String location : locations) {
				if ("SHOVEL".equals(location) || "X".equals(location)) continue;

				if (linesByLocation.get(location).size() == 1) {
					removed = true;
					final String line = linesByLocation.remove(location).getFirst();
					final List<String> lineLocations = locationsByLine.remove(line);
					lineLocations.remove(location);
					for (final String other : lineLocations) {
						linesByLocation.get(other).remove(line);
					}
				}
			}

			if (!removed) break;
		}

		final Map<String, Point> coordinates = new HashMap<>();
		final Map<String, ArrayList<Translation>> translations = new HashMap<>();
		final Map<String, ArrayList<MidPoint>> midPoints = new HashMap<>();
		for (final String line : locationsByLine.keySet()) {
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
		final Point xPosition = solvePart2(coordinates, translations, midPoints);
		System.out.println(xPosition.toCompactString());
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

	private static Point solvePart2(final Map<String, Point> coordinates, final Map<String, ArrayList<Translation>> translations,
									final Map<String, ArrayList<MidPoint>> midPoints) {
		final Function<String, ArrayList<XYEquation>> listCreator = _ -> new ArrayList<>(6);

		HashMap<String, Point> knownLocations = new HashMap<>(coordinates);

		final HashSet<XYEquation> equations = new HashSet<>(translations.size() + midPoints.size());
		final Map<String, ArrayList<XYEquation>> equationsMap = new HashMap<>(translations.size() + midPoints.size());

		final Map<Translation, String> uniqueTranslations = new HashMap<>();
		translations.forEach((location, locTranslations) -> locTranslations.forEach(translation -> {
			final String previous = uniqueTranslations.get(translation);
			if (previous == null) {
				uniqueTranslations.put(translation, location);
			} else {
				final XYEquation equation = new XYEquation(location, previous);
				equationsMap.computeIfAbsent(location, listCreator).add(equation);
				equationsMap.computeIfAbsent(previous, listCreator).add(equation);
				equations.add(equation);
			}
		}));

		translations.forEach((location, locTranslations) -> locTranslations.forEach(translation -> {
			if (!uniqueTranslations.get(translation).equals(location)) return;

			final XYEquation equation = new XYEquation(location, translation);
			equationsMap.computeIfAbsent(location, listCreator).add(equation);
			equationsMap.computeIfAbsent(translation.source, listCreator).add(equation);
			equations.add(equation);
		}));

		final Map<MidPoint, String> uniqueMidPoint = new HashMap<>();
		midPoints.forEach((location, locMidPoints) -> locMidPoints.forEach(midPoint -> {
			final String previous = uniqueMidPoint.get(midPoint);
			if (previous == null) {
				uniqueMidPoint.put(midPoint, location);
			} else {
				final XYEquation equation = new XYEquation(location, previous);
				equationsMap.computeIfAbsent(location, listCreator).add(equation);
				equationsMap.computeIfAbsent(previous, listCreator).add(equation);
				equations.add(equation);
			}
		}));
		midPoints.forEach((location, locMidPoints) -> locMidPoints.forEach(midPoint -> {
			if (!uniqueMidPoint.get(midPoint).equals(location)) return;

			final XYEquation equation = new XYEquation(location, midPoint);
			equationsMap.computeIfAbsent(location, listCreator).add(equation);
			equationsMap.computeIfAbsent(midPoint.source1, listCreator).add(equation);
			equationsMap.computeIfAbsent(midPoint.source2, listCreator).add(equation);
			equations.add(equation);
		}));

		coordinates.forEach((location, point) -> {
//			equations.add(new XYEquation(location, point));
		});

		while (true) {
			final Iterator<Map.Entry<String, Point>> it = knownLocations.entrySet().iterator();
			final HashMap<String, Point> newKnownLocations = new HashMap<>();
			while (it.hasNext()) {
				final Map.Entry<String, Point> e = it.next();
				final String location = e.getKey();
				final Point position = e.getValue();

				final ArrayList<XYEquation> locationEquations = equationsMap.remove(location);
				if (locationEquations == null) {
					it.remove();
					continue;
				}

				for (final XYEquation equation : locationEquations) {
					equation.reduce(location, position);
					if (equation.isSolved()) {
						final String l = equation.getKnownLocation();
						newKnownLocations.put(l, equation.getValue());
						equationsMap.get(l).remove(equation);
						equations.remove(equation);
					}
				}
			}

			knownLocations = newKnownLocations;
			if (knownLocations.isEmpty()) break;
		}

//		while (true) {
//			final String[] array = equationsMap.keySet().toArray(new String[0]);
//			boolean removed = false;
//			for (final String s : array) {
//				if ("X".equals(s)) continue;
//				final ArrayList<XYEquation> equs = equationsMap.get(s);
//				if (equs != null && equs.size() == 1) {
//					final XYEquation equation = equs.getFirst();
//					equations.remove(equation);
//					removed = true;
//					for (final String string : equation.m_x.m_coefficients.keySet()) {
//						final ArrayList<XYEquation> xyEquations = equationsMap.get(string);
//						if (xyEquations == null) continue;
//
//						xyEquations.remove(equation);
//						if (xyEquations.isEmpty()) equationsMap.remove(string);
//					}
//				}
//			}
//
//			break;
//		}

		final HashSet<String> relevantLocations = new HashSet<>();
		relevantLocations.add("X");
		while (true) {
			final int before = relevantLocations.size();
			for (final XYEquation equation : equations) {
				final ObjectSet<String> locations = equation.m_x.m_coefficients.keySet();
				for (final String s : locations) {
					if (relevantLocations.contains(s)) {
						relevantLocations.addAll(locations);
						break;
					}
				}
			}

			if (relevantLocations.size() == before) break;
		}

		final ArrayList<String> locationsList = new ArrayList<>(relevantLocations);
		for (int k1 = 0, size = locationsList.size(); k1 < size; k1++) {
			final String loc1 = locationsList.get(k1);
			for (int k2 = k1 + 1; k2 < size; k2++) {
				final String loc2 = locationsList.get(k2);
				final double factor = getColinearFactor(equations, loc1, loc2);
				if (Double.isNaN(factor)) continue;
				if ("X".equals(loc1) || "X".equals(loc2)) {
					throw new IllegalStateException("X is colinear to another location!");
				}

				for (final XYEquation equation : equationsMap.get(loc1)) {
					final double coeffX = equation.m_x.m_coefficients.removeDouble(loc1);
					equation.m_x.m_coefficients.removeDouble(loc2);
					equation.m_x.m_coefficients.put(loc1 + '|' + loc2, coeffX * factor);
					final double coeffY = equation.m_y.m_coefficients.removeDouble(loc1);
					equation.m_y.m_coefficients.removeDouble(loc2);
					equation.m_y.m_coefficients.put(loc1 + '|' + loc2, coeffY * factor);
				}
			}
		}

		final Object2IntArrayMap<String> indexes = new Object2IntArrayMap<>();
		final ArrayList<String> reversedIndex = new ArrayList<>(equations.size());
		final ArrayList<XYEquation> relevantEquations = new ArrayList<>(relevantLocations.size());
		{
			int index = 0;
			for (final XYEquation equation : equations) {
				final ObjectSet<String> locations = equation.m_x.m_coefficients.keySet();
//				if (!relevantLocations.containsAll(locations)) continue;

				relevantEquations.add(equation);
				for (final String location : locations) {
					if (indexes.containsKey(location)) continue;
					indexes.put(location, index);
					reversedIndex.add(location);
					index++;
				}
			}
		}

		final int rows = relevantEquations.size();
		final int columns = indexes.size() + 1;
		final double[][][] matrices = new double[2][rows][columns];
		{
			int r = 0;
			for (final XYEquation equation : relevantEquations) {
				{
					final double[] xRow = new double[columns];
					equation.m_x.m_coefficients.forEach((location, coefficient) -> {
						final int index = indexes.getInt(location);
						xRow[index] = coefficient;
					});
					xRow[columns - 1] = equation.m_x.m_constant;
					matrices[0][r] = xRow;
				}
				{
					final double[] yRow = new double[columns];
					equation.m_y.m_coefficients.forEach((location, coefficient) -> {
						final int index = indexes.getInt(location);
						yRow[index] = coefficient;
					});
					yRow[columns - 1] = equation.m_y.m_constant;
					matrices[1][r] = yRow;
				}
				r++;
			}
		}

		performGaussianElimination(matrices[0], rows, columns);
		performGaussianElimination(matrices[1], rows, columns);

		final double[] x = new double[columns - 1];
		performBackSubstitution(matrices[0], x, rows, columns);
		final double[] y = new double[columns - 1];
		performBackSubstitution(matrices[1], y, rows, columns);

		final int xIndex = indexes.getInt("X");
		return new Point(Math.toIntExact(Math.round(x[xIndex])), Math.toIntExact(Math.round(y[xIndex])));
	}

	private static double getColinearFactor(final HashSet<XYEquation> equations, final String loc1, final String loc2) {
		boolean first = true;
		double ratio = Double.NaN;
		for (final XYEquation equation : equations) {
			final double v1 = equation.m_x.m_coefficients.getOrDefault(loc1, 0);
			final double v2 = equation.m_x.m_coefficients.getOrDefault(loc2, 0);

			if (v1 == 0 && v2 == 0) continue;

			if (v1 == 0 && v2 != 0) return Double.NaN;
			if (v1 != 0 && v2 == 0) return Double.NaN;

			if (first) {
				ratio = v2 / v1;
				first = false;
			} else if (v2 / v1 != ratio) {
				return Double.NaN;
			}
		}

		return ratio;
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

	private static boolean areColumnColinear(final double[][] matrices, final int c1, final int c2) {
		boolean first = true;
		double ratio = 0;
		for (int r = 0; r < matrices.length; r++) {
			final double v1 = matrices[r][c1];
			final double v2 = matrices[r][c2];

			if (v1 == 0 && v2 == 0) continue;

			if (v1 == 0 && v2 != 0) return false;
			if (v1 != 0 && v2 == 0) return false;

			if (first) {
				ratio = v2 / v1;
				first = false;
			} else if (v2 / v1 != ratio) {
				return false;
			}
		}

		return true;
	}

	private static void performBackSubstitution(final double[][] matrix, final double[] vars, final int rows, final int columns) {
		for (int y = rows - 1; y >= 0; y--) {
			final double[] row = matrix[y];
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
	private record MidPoint(String source1, String source2) {}

	private static class Equation {
		private final Object2DoubleArrayMap<String> m_coefficients = new Object2DoubleArrayMap<>(3);
		private double m_constant;

		private void reduce(final String location, final int value) {
			final double coefficient = m_coefficients.removeDouble(location);
			m_constant -= value * coefficient;
		}

		private double getValue() {
			final double coefficient = m_coefficients.values().iterator().nextDouble();
			return m_constant / coefficient;
		}
	}

	private static class XYEquation {
		private final Equation m_x;
		private final Equation m_y;

		private XYEquation(final String location, final Translation translation) {
			m_x = new Equation();
			m_x.m_coefficients.put(location, 1);
			m_x.m_coefficients.put(translation.source, -1);
			m_x.m_constant = translation.dx;

			m_y = new Equation();
			m_y.m_coefficients.put(location, 1);
			m_y.m_coefficients.put(translation.source, -1);
			m_y.m_constant = translation.dy;
		}

		private XYEquation(final String location, final MidPoint midPoint) {
			m_x = new Equation();
			m_x.m_coefficients.put(location, 2);
			m_x.m_coefficients.put(midPoint.source1, -1);
			m_x.m_coefficients.put(midPoint.source2, -1);
			m_x.m_constant = 0;

			m_y = new Equation();
			m_y.m_coefficients.put(location, 2);
			m_y.m_coefficients.put(midPoint.source1, -1);
			m_y.m_coefficients.put(midPoint.source2, -1);
			m_y.m_constant = 0;
		}

		private XYEquation(final String location, final Point point) {
			m_x = new Equation();
			m_x.m_coefficients.put(location, 1);
			m_x.m_constant = point.getX();

			m_y = new Equation();
			m_y.m_coefficients.put(location, 1);
			m_y.m_constant = point.getY();
		}

		private XYEquation(final String loc1, final String loc2) {
			m_x = new Equation();
			m_x.m_coefficients.put(loc1, 1);
			m_x.m_coefficients.put(loc2, -1);
			m_x.m_constant = 0;

			m_y = new Equation();
			m_y.m_coefficients.put(loc1, 1);
			m_y.m_coefficients.put(loc2, -1);
			m_y.m_constant = 0;
		}

		private XYEquation(final Equation x, final Equation y) {
			m_x = x;
			m_y = y;
		}

		private void reduce(final String location, final Point position) {
			m_x.reduce(location, position.getX());
			m_y.reduce(location, position.getY());
		}

		private boolean isSolved() {
			return m_x.m_coefficients.size() == 1;
		}

		private String getKnownLocation() {
			return m_x.m_coefficients.keySet().iterator().next();
		}

		private Point getValue() {
			return new Point(Math.toIntExact(Math.round(m_x.getValue())), Math.toIntExact(Math.round(m_y.getValue())));
		}

		@Override
		public String toString() {
			final StringBuilder sb = new StringBuilder();

			m_x.m_coefficients.forEach((location, coefficient) -> sb.append(coefficient).append(' ').append(location).append(" + "));
			sb.deleteCharAt(sb.length() - 1);
			sb.deleteCharAt(sb.length() - 1);
			sb.deleteCharAt(sb.length() - 1);
			sb.append(" = ").append(m_x.m_constant);

			return sb.toString();
		}
	}
}
