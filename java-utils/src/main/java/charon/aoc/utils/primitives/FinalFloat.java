package charon.aoc.utils.primitives;

import org.jetbrains.annotations.Contract;

import java.io.Serial;

public final class FinalFloat extends Number {
	@Serial
	private static final long serialVersionUID = 4761240226339838149L;

	private float m_value;

	public FinalFloat() {
	}

	public FinalFloat(final float value) {
		m_value = value;
	}

	@Contract(pure = true)
	public float get() {
		return m_value;
	}

	public float set(final float value) {
		m_value = value;
		return m_value;
	}

	public float add(final float increment) {
		m_value += increment;
		return m_value;
	}

	public float subtract(final float increment) {
		m_value -= increment;
		return m_value;
	}

	public float mult(final float multiplier) {
		m_value *= multiplier;
		return m_value;
	}

	public float divide(final float divisor) {
		m_value /= divisor;
		return m_value;
	}

	public float mod(final float modulo) {
		m_value %= modulo;
		return m_value;
	}

	public float maxOf(final float other) {
		if (other > m_value) m_value = other;
		return m_value;
	}

	public float minOf(final float other) {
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
		return m_value;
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
