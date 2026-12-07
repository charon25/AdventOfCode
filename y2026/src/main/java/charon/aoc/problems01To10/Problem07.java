package charon.aoc.problems01To10;

import charon.aoc.FileUtils;
import charon.aoc.Point;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Problem07 {

	private static final Pattern COORDINATES_PATTERN = Pattern.compile("([A-Z]+) is at ([+-]?\\d+),([+-]?\\d+)");
	private static final Pattern TRANSLATION_PATTERN = Pattern.compile("([A-Z]+) is ([+-]?\\d+),([+-]?\\d+) from ([A-Z]+)");
	private static final Pattern MIDPOINT_PATTERN = Pattern.compile("([A-Z]+) is between ([A-Z]+) and ([A-Z]+)");

	static void main() {
		final List<String> lines = FileUtils.readProblemInput(7);

		final Map<String, Point> coordinates = new HashMap<>();
		final Map<String, Translation> translations = new HashMap<>();
		final Map<String, MidPoint> midPoints = new HashMap<>();
		for (final String line : lines) {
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
					translations.put(location, new Translation(source, dx, dy));
					continue;
				}
			}
			{
				final Matcher matcher = MIDPOINT_PATTERN.matcher(line);
				if (matcher.matches()) {
					final String location = matcher.group(1);
					final String source1 = matcher.group(2);
					final String source2 = matcher.group(3);
					midPoints.put(location, new MidPoint(source1, source2));
					continue;
				}
			}
		}

		// Part 1
		final Point shovelPosition = findPosition(coordinates, translations, midPoints, "SHOVEL");
		System.out.println(shovelPosition.toCompactString());
	}

	private static Point findPosition(final Map<String, Point> coordinates, final Map<String, Translation> translations,
									  final Map<String, MidPoint> midPoints, final String target) {
		{
			final Point point = coordinates.get(target);
			if (point != null) return point;
		}

		{
			final Translation translation = translations.get(target);
			if (translation != null) {
				final Point sourcePoint = findPosition(coordinates, translations, midPoints, translation.source);
				return sourcePoint.add(translation.dx, translation.dy);
			}
		}

		{
			final MidPoint midPoint = midPoints.get(target);
			if (midPoint != null) {
				final Point source1Point = findPosition(coordinates, translations, midPoints, midPoint.source1);
				final Point source2Point = findPosition(coordinates, translations, midPoints, midPoint.source2);
				return new Point((source1Point.getX() + source2Point.getX()) / 2, (source1Point.getY() + source2Point.getY()) / 2);
			}
		}

		throw new IllegalStateException("Could not find data for " + target);
	}

	private record Translation(String source, int dx, int dy) {}
	private record MidPoint(String source1, String source2) {}
}
