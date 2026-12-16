package charon.aoc.utils.primitives;

import org.jetbrains.annotations.Contract;

import java.io.Serial;

public final class FinalShort extends Number {
	@Serial
	private static final long serialVersionUID = -7270147902121356179L;

	private short m_value;

	public FinalShort() {
	}

	public FinalShort(final short value) {
		m_value = value;
	}

	@Contract(pure = true)
	public short get() {
		return m_value;
	}

	public void set(final short value) {
		m_value = value;
	}

	public short increment() {
		m_value++;
		return m_value;
	}

	public short getAndIncrement() {
		final short value = m_value;
		m_value++;
		return value;
	}

	public short decrement() {
		m_value--;
		return m_value;
	}

	public short getAndDecrement() {
		final short value = m_value;
		m_value--;
		return value;
	}

	public short add(final short increment) {
		m_value += increment;
		return m_value;
	}

	public short subtract(final short increment) {
		m_value -= increment;
		return m_value;
	}

	public short mult(final short multiplier) {
		m_value *= multiplier;
		return m_value;
	}

	public short divide(final short divisor) {
		m_value /= divisor;
		return m_value;
	}

	public short mod(final short modulo) {
		m_value %= modulo;
		return m_value;
	}

	public short maxOf(final short other) {
		if (other > m_value) m_value = other;
		return m_value;
	}

	public short minOf(final short other) {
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
