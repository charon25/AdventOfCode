package charon.aoc.utils.primitives;

import org.jetbrains.annotations.Contract;

import java.io.Serial;
import java.io.Serializable;

public final class FinalBoolean implements Serializable {
	@Serial
	private static final long serialVersionUID = -938303339565219370L;

	private boolean m_value;

	public FinalBoolean() {
	}

	public FinalBoolean(final boolean value) {
		m_value = value;
	}

	@Contract(pure = true)
	public boolean get() {
		return m_value;
	}

	public boolean set(final boolean value) {
		m_value = value;
		return m_value;
	}

	public boolean and(final boolean b) {
		m_value = m_value && b;
		return m_value;
	}

	public boolean or(final boolean b) {
		m_value = m_value || b;
		return m_value;
	}

	public boolean xor(final boolean b) {
		m_value ^= b;
		return m_value;
	}

	@Override
	public String toString() {
		return String.valueOf(m_value);
	}
}
