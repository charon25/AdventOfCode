package charon.aoc.utils.primitives;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.Serial;
import java.io.Serializable;

public final class FinalString implements Serializable {
	@Serial
	private static final long serialVersionUID = -8955078144857658687L;

	private @NotNull String m_value;

	public FinalString() {
		this("");
	}

	@Contract("null -> fail")
	public FinalString(final String value) {
		if (value == null) {
			throw new IllegalArgumentException("FinalString cannot be null, use FinalObject<String> instead");
		}
		m_value = value;
	}

	@Contract(pure = true)
	@NotNull
	public String get() {
		return m_value;
	}

	@NotNull
	@Contract("null -> fail")
	public String set(final String value) {
		if (value == null) {
			throw new IllegalArgumentException("FinalString cannot be null, use FinalObject<String> instead");
		}

		m_value = value;
		return m_value;
	}

	public String concat(final @Nullable String string) {
		m_value += string;
		return m_value;
	}

	@Override
	@NotNull
	public String toString() {
		return m_value;
	}
}
