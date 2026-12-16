package charon.aoc.utils.primitives;

import org.jetbrains.annotations.Contract;

import java.io.Serial;
import java.io.Serializable;

public final class FinalChar implements Serializable {
	@Serial
	private static final long serialVersionUID = -2650481458108160738L;

	private char m_value;

	public FinalChar() {
	}

	public FinalChar(final char value) {
		m_value = value;
	}

	@Contract(pure = true)
	public char get() {
		return m_value;
	}

	public char set(final char value) {
		m_value = value;
		return m_value;
	}

	@Override
	public String toString() {
		return String.valueOf(m_value);
	}
}
