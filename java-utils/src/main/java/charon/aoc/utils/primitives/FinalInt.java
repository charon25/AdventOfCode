package charon.aoc.utils.primitives;

import org.jetbrains.annotations.Contract;

import java.io.Serial;

public final class FinalInt extends Number {
	@Serial
	private static final long serialVersionUID = 5032775914372829532L;

	private int m_value;

	public FinalInt() {
	}

	public FinalInt(final int value) {
		m_value = value;
	}

	@Contract(pure = true)
	public int get() {
		return m_value;
	}

	public int set(final int value) {
		m_value = value;
		return m_value;
	}

	public int increment() {
		m_value++;
		return m_value;
	}

	public int getAndIncrement() {
		final int value = m_value;
		m_value++;
		return value;
	}

	public int decrement() {
		m_value--;
		return m_value;
	}

	public int getAndDecrement() {
		final int value = m_value;
		m_value--;
		return value;
	}

	public int add(final int increment) {
		m_value += increment;
		return m_value;
	}

	public int subtract(final int increment) {
		m_value -= increment;
		return m_value;
	}

	public int mult(final int multiplier) {
		m_value *= multiplier;
		return m_value;
	}

	public int divide(final int divisor) {
		m_value /= divisor;
		return m_value;
	}

	public int mod(final int modulo) {
		m_value %= modulo;
		return m_value;
	}

	public int maxOf(final int other) {
		if (other > m_value) m_value = other;
		return m_value;
	}

	public int minOf(final int other) {
		if (other < m_value) m_value = other;
		return m_value;
	}

	@Override
	public int intValue() {
		return m_value;
	}

	@Override
	public long longValue() {
		return m_value;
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
