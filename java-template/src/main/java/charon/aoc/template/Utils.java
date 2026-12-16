package charon.aoc.template;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Utils {
	private Utils() {}

	private static final Pattern PATTERN = Pattern.compile("(\\d+)");

	public static int getProblemId(final Class<? extends Problem> problemClass) {
		final Matcher matcher = PATTERN.matcher(problemClass.getSimpleName());
		if (!matcher.find()) {
			throw new IllegalStateException("Problem class name do not contain its ID");
		}

		try {
			return Integer.parseInt(matcher.group(1));
		} catch (final NumberFormatException _) {
			throw new IllegalStateException("Problem class name contain invalid number");
		}
	}
}
