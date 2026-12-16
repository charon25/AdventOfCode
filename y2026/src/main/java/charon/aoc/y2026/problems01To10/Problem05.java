package charon.aoc.y2026.problems01To10;

import charon.aoc.utils.FileUtils;
import charon.aoc.utils.MathUtils;
import it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import org.jetbrains.annotations.NotNull;

import java.util.List;

import static java.lang.Math.toIntExact;

public class Problem05 {
	static void main() {
		final List<String> lines = FileUtils.readProblemInput(5);

		final String[] strButtons = lines.getFirst().split(" ");

		final Button[] buttons = new Button[strButtons.length];
		for (int i = 0; i < strButtons.length; i++) {
			buttons[i] = Button.fromString(strButtons[i]);
		}

		// Part 1
		final IntOpenHashSet found = new IntOpenHashSet((int) MathUtils.pow(buttons.length, 3));
		for (int i = -1; i < buttons.length; i++) {
			for (int j = -1; j < buttons.length; j++) {
				for (int k = -1; k < buttons.length; k++) {
					int value = 0;
					if (i >= 0) value = buttons[i].apply(value);
					if (j >= 0) value = buttons[j].apply(value);
					if (k >= 0) value = buttons[k].apply(value);
					found.add(value);
				}
			}
		}

		System.out.println(found.intStream().sum());

		// Part 2
		final IntArrayFIFOQueue queue = new IntArrayFIFOQueue();
		queue.enqueue(0);
		final IntOpenHashSet visited = new IntOpenHashSet();

		while (!queue.isEmpty()) {
			final int u = queue.dequeueInt();

			for (final Button button : buttons) {
				final int v = button.apply(u);
				if (visited.contains(v)) continue;
				queue.enqueue(v);
				visited.add(v);
			}
		}

		System.out.println(visited.intStream().sum());
	}

	private enum Operation {
		PUSH, MULTIPLY, DIVIDE, REPLACE, OCTAL
	}
	private record Button(Operation operation, int param1, int param2) {

		private static final int MAX_FOR_OCTAL = toIntExact(MathUtils.pow(8, 4));

		private Button(final Operation operation) {
			this(operation, 0, 0);
		}

		private Button(final Operation operation, final int param1) {
			this(operation, param1, 0);
		}

		@NotNull
		private static Button fromString(final String string) {
			if ("[oct]".equals(string)) {
				return new Button(Operation.OCTAL);
			} else if ("[bksp]".equals(string)) {
				return new Button(Operation.DIVIDE, 10);
			} else if (string.startsWith("[*")) {
				return new Button(Operation.MULTIPLY, Character.getNumericValue(string.charAt(2)));
			} else if (string.startsWith("[/")) {
				return new Button(Operation.DIVIDE, Character.getNumericValue(string.charAt(2)));
			} else if (string.charAt(2) == '-') {
				return new Button(Operation.REPLACE, Character.getNumericValue(string.charAt(1)), Character.getNumericValue(string.charAt(4)));
			} else {
				return new Button(Operation.PUSH, Character.getNumericValue(string.charAt(1)));
			}
		}

		private int apply(final int value) {
			return switch (operation) {
				case PUSH -> {
					if (value >= 1_000) yield value;
					yield 10 * value + param1;
				}
				case MULTIPLY -> {
					final int result = value * param1;
					yield result < 10_000 ? result : value;
				}
				case DIVIDE -> value / param1;
				case REPLACE -> {
					if (value == 0) {
						yield param1 == 0 ? param2 : 0;
					}
					int replaced = 0;
					int v = value;
					int power = 1;
					while (v > 0) {
						int d = v % 10;
						if (d == param1) d = param2;
						replaced = power * d + replaced;
						power *= 10;
						v /= 10;
					}
					yield replaced;
				}
				case OCTAL -> {
					if (value >= MAX_FOR_OCTAL) yield value;

					int octal = 0;
					int v = value;
					int power = 1;
					while (v > 0) {
						final int d = v % 8;
						octal = power * d + octal;
						power *= 10;
						v /= 8;
					}
					yield octal;
				}
			};
		}
	}
}
