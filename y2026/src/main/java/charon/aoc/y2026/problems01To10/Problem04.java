package charon.aoc.y2026.problems01To10;

import charon.aoc.utils.FileUtils;
import it.unimi.dsi.fastutil.chars.Char2IntOpenHashMap;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class Problem04 {

	private static final int WILDCARD = 0;

	private static final Char2IntOpenHashMap CODES = new Char2IntOpenHashMap();
	static {
		CODES.put('?', WILDCARD);
		CODES.put('r', 1);
		CODES.put('o', 2);
		CODES.put('y', 3);
		CODES.put('g', 4);
		CODES.put('b', 5);
		CODES.put('v', 6);
	}

	static void main() {
		final List<String> lines = FileUtils.readProblemInput(4);

		// Part 1
		int totalInstructions = 0;
		for (final String line : lines) {
			final int[] barcode = getBarcode(line);

			totalInstructions += computeRequiredInstructions(barcode);
		}

		System.out.println(totalInstructions);

		// Part 2
		final int[] fullBarcode = getBarcode(String.join("", lines));
		System.out.println(computeRequiredInstructions(fullBarcode));
	}

	private static int @NotNull [] getBarcode(final String line) {
		final int[] barcode = new int[line.length()];
		for (int i = 0; i < barcode.length; i++) {
			barcode[i] = CODES.get(line.charAt(i));
		}
		return barcode;
	}

	private static int computeRequiredInstructions(final int[] barcode) {
		final int length = barcode.length;
		for (int l = 1; l < length; l++) {
			final int[] instructions = new int[l];
			boolean ok = true;
			final int count = Math.ceilDiv(length, l);
			for (int i = 0; i < count; i++) {
				final int offset = i * l;
				for (int k = 0; k < l; k++) {
					final int c = offset + k < length ? barcode[offset + k] : WILDCARD;
					if (c == WILDCARD) continue;

					if (instructions[k] == WILDCARD || instructions[k] == c) {
						instructions[k] = c;
					} else {
						ok = false;
						break;
					}
				}
			}

			if (ok) return l;
		}

		return length;
	}
}
