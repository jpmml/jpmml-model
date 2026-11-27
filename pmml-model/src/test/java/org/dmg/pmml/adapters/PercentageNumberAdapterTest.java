/*
 * Copyright (c) 2026 Villu Ruusmann
 */
package org.dmg.pmml.adapters;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PercentageNumberAdapterTest {

	@Test
	public void unmarshal(){
		NumberAdapter adapter = new PercentageNumberAdapter();

		assertThrows(IllegalArgumentException.class, () -> adapter.unmarshal("-0.1"));

		assertEquals(-0d, adapter.unmarshal("-0.0"));
		assertEquals(0d, adapter.unmarshal("0.0"));
		assertEquals(100d, adapter.unmarshal("100.0"));

		assertThrows(IllegalArgumentException.class, () -> adapter.unmarshal("100.1"));
	}
}