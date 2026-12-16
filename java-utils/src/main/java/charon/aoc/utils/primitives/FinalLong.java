package charon.aoc.utils.primitives;

import org.jetbrains.annotations.Contract;

import java.io.Serial;

public final class FinalLong extends Number {
	@Serial
	private static final long serialVersionUID = 4540818864492112337L;

	private long m_value;

	public FinalLong() {
	}

	public FinalLong(final long value) {
		m_value = value;
	}

	@Contract(pure = true)
	public long get() {
		return m_value;
	}

	public void set(final long value) {
		m_value = value;
	}

	public long increment() {
		m_value++;
		return m_value;
	}

	public long getAndIncrement() {
		final long value = m_value;
		m_value++;
		return value;
	}

	public long decrement() {
		m_value--;
		return m_value;
	}

	public long getAndDecrement() {
		final long value = m_value;
		m_value--;
		return value;
	}

	public long add(final long increment) {
		m_value += increment;
		return m_value;
	}

	public long subtract(final long increment) {
		m_value -= increment;
		return m_value;
	}

	public long mult(final long multiplier) {
		m_value *= multiplier;
		return m_value;
	}

	public long divide(final long divisor) {
		m_value /= divisor;
		return m_value;
	}

	public long mod(final long modulo) {
		m_value %= modulo;
		return m_value;
	}

	public long maxOf(final long other) {
		if (other > m_value) m_value = other;
		return m_value;
	}

	public long minOf(final long other) {
		if (other < m_value) m_value = other;
		return m_value;
	}

	@Override
	public int intValue() {
		return (int) m_value;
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
