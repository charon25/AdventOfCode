package charon.aoc.utils.primitives;

import org.jetbrains.annotations.Contract;

import java.io.Serial;

public final class FinalByte extends Number {
	@Serial
	private static final long serialVersionUID = -8341715773506793693L;

	private byte m_value;

	public FinalByte() {
	}

	public FinalByte(final byte value) {
		m_value = value;
	}

	@Contract(pure = true)
	public byte get() {
		return m_value;
	}

	public void set(final byte value) {
		m_value = value;
	}

	public byte increment() {
		m_value++;
		return m_value;
	}

	public byte getAndIncrement() {
		final byte value = m_value;
		m_value++;
		return value;
	}

	public byte decrement() {
		m_value--;
		return m_value;
	}

	public byte getAndDecrement() {
		final byte value = m_value;
		m_value--;
		return value;
	}

	public byte add(final byte increment) {
		m_value += increment;
		return m_value;
	}

	public byte subtract(final byte increment) {
		m_value -= increment;
		return m_value;
	}

	public byte mult(final byte multiplier) {
		m_value *= multiplier;
		return m_value;
	}

	public byte divide(final byte divisor) {
		m_value /= divisor;
		return m_value;
	}

	public byte mod(final byte modulo) {
		m_value %= modulo;
		return m_value;
	}

	public byte maxOf(final byte other) {
		if (other > m_value) m_value = other;
		return m_value;
	}

	public byte minOf(final byte other) {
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
