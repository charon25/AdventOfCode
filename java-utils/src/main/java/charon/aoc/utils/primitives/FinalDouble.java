package charon.aoc.utils.primitives;

import org.jetbrains.annotations.Contract;

import java.io.Serial;

public final class FinalDouble extends Number {
	@Serial
	private static final long serialVersionUID = -901017749638198914L;

	private double m_value;

	public FinalDouble() {
	}

	public FinalDouble(final double value) {
		m_value = value;
	}

	@Contract(pure = true)
	public double get() {
		return m_value;
	}

	public double set(final double value) {
		m_value = value;
		return m_value;
	}

	public double add(final double increment) {
		m_value += increment;
		return m_value;
	}

	public double subtract(final double increment) {
		m_value -= increment;
		return m_value;
	}

	public double mult(final double multiplier) {
		m_value *= multiplier;
		return m_value;
	}

	public double divide(final double divisor) {
		m_value /= divisor;
		return m_value;
	}

	public double mod(final double modulo) {
		m_value %= modulo;
		return m_value;
	}

	public double maxOf(final double other) {
		if (other > m_value) m_value = other;
		return m_value;
	}

	public double minOf(final double other) {
		if (other < m_value) m_value = other;
		return m_value;
	}

	@Override
	public int intValue() {
		return (int) m_value;
	}

	@Override
	public long longValue() {
		return (long) m_value;
	}

	@Override
	public float floatValue() {
		return (float) m_value;
	}

	@Override
	public double doubleValue() {
		return m_value;
	}

	@Override
	public String toString() {
		return String.valueOf(m_value);
	}
}
