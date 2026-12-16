package charon.aoc.y2026.problems01To10;

import charon.aoc.utils.FileUtils;
import it.unimi.dsi.fastutil.ints.Int2IntArrayMap;
import it.unimi.dsi.fastutil.ints.Int2IntMap;

import java.util.Comparator;
import java.util.List;

public class Problem01 {
	static void main() {
		final List<String> lines = FileUtils.readProblemInput(1);

		final int[] ids = lines.stream().mapToInt(Integer::parseInt).toArray();

		final Int2IntArrayMap count = new Int2IntArrayMap();
		for (final int id : ids) {
			count.merge(id, 1, Integer::sum);
		}

		final int[] mostCommons = count.int2IntEntrySet().stream()
				.sorted(Comparator.comparingInt(Int2IntMap.Entry::getIntValue))
				.mapToInt(Int2IntMap.Entry::getIntKey)
				.toArray();

		// Part 1
		final int l = mostCommons.length;
		System.out.println(mostCommons[l - 1] * mostCommons[l - 2] * mostCommons[l - 3]);

		// Part 2
		System.out.println(mostCommons[0] * mostCommons[1] * mostCommons[2]);
	}
}
