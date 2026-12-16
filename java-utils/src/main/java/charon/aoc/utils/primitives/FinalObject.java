package charon.aoc.utils.primitives;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;

import java.io.Serial;
import java.io.Serializable;

public final class FinalObject<T> implements Serializable {
	@Serial
	private static final long serialVersionUID = -7083049094761113748L;

	private @Nullable T m_value;

	public FinalObject() {
	}

	public FinalObject(final @Nullable T value) {
		m_value = value;
	}

	@Contract(pure = true)
	public @Nullable T get() {
		return m_value;
	}

	@Nullable
	@Contract("null -> null;!null -> !null")
	public T set(final @Nullable T value) {
		m_value = value;
		return m_value;
	}

	@Override
	public String toString() {
		return String.valueOf(m_value);
	}
}
