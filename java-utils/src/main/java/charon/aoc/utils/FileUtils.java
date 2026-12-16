package charon.aoc.utils;

import org.jetbrains.annotations.NotNull;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class FileUtils {
	private FileUtils() {
	}

	public static List<String> readProblemInput(final int problemId) {
		final String problemFileName = String.format("problem%02d.txt", problemId);
		return readLines(problemFileName, () -> new FileNotFoundException("Could not find input file for problem " + problemId));
	}

	public static List<String> readProblemExample(final int problemId, final int exampleId) {
		final String exampleFileName = String.format("example%02d-%d.txt", problemId, exampleId);
		return readLines(exampleFileName, () -> new FileNotFoundException("Could not find example file " + exampleId + " for problem " + problemId));
	}

	private static @NotNull List<String> readLines(final String fileName, final Supplier<FileNotFoundException> fileNotFound) {
		try (final InputStream resource = FileUtils.class.getClassLoader().getResourceAsStream(fileName)) {
			if (resource == null) {
				throw fileNotFound.get();
			}

			final BufferedReader reader = new BufferedReader(new InputStreamReader(resource));
			final List<String> lines = new ArrayList<>();
			String line;

			while ((line = reader.readLine()) != null) {
				lines.add(line);
			}

			return lines;
		} catch (final IOException e) {
			throw new RuntimeException(e);
		}
	}
}
