/*
 * Copyright (c) 2026 Villu Ruusmann
 */
package org.jpmml.model.visitors;

import org.dmg.pmml.Apply;
import org.dmg.pmml.MiningField;
import org.dmg.pmml.PMMLFunctions;
import org.dmg.pmml.PMMLObject;
import org.dmg.pmml.TargetValue;
import org.dmg.pmml.Version;
import org.dmg.pmml.time_series.TrendExpoSmooth;
import org.jpmml.model.UnsupportedAttributeException;
import org.jpmml.model.UnsupportedElementException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CheckingVersionDowngraderTest {

	@Test
	public void downgradeApply(){
		Apply apply = new Apply(PMMLFunctions.ADD)
			.setDefaultValue(0)
			.setMapMissingTo(null);

		apply = downgrade(apply, Version.PMML_4_1);

		assertNull(apply.getDefaultValue());
		assertEquals(0, apply.getMapMissingTo());

		apply = new Apply(PMMLFunctions.ADD)
			.setDefaultValue(0)
			.setMapMissingTo(-999);

		apply = downgrade(apply, Version.PMML_4_2);

		assertEquals(0, apply.getDefaultValue());
		assertEquals(-999, apply.getMapMissingTo());

		Apply pmml42Apply = apply;

		assertThrows(UnsupportedAttributeException.class, () -> downgrade(pmml42Apply, Version.PMML_4_1));
	}

	@Test
	public void downgradeMiningField(){
		MiningField miningField = new MiningField("y")
			.setUsageType(MiningField.UsageType.TARGET);

		miningField = downgrade(miningField, Version.PMML_4_1);

		assertEquals(MiningField.UsageType.PREDICTED, miningField.getUsageType());

		miningField = new MiningField("x")
			.setInvalidValueReplacement(0);

		miningField = downgrade(miningField, Version.PMML_4_4);

		assertEquals(0, miningField.getInvalidValueReplacement());

		MiningField pmml44MiningField = miningField;

		assertThrows(UnsupportedAttributeException.class, () -> downgrade(pmml44MiningField, Version.PMML_4_3));
	}

	@Test
	public void downgradeTargetValue(){
		TargetValue targetValue = new TargetValue()
			.setValue(1)
			.setDisplayValue("one");

		targetValue = downgrade(targetValue, Version.PMML_3_2);

		assertEquals(1, targetValue.getValue());
		assertEquals("one", targetValue.getDisplayValue());

		TargetValue pmml32TargetValue = targetValue;

		assertThrows(UnsupportedAttributeException.class, () -> downgrade(pmml32TargetValue, Version.PMML_3_1));
	}

	@Test
	public void downgradeTrendExpoSmooth(){
		TrendExpoSmooth trendExpoSmooth = new TrendExpoSmooth()
			.setSmoothedValue(0d);

		trendExpoSmooth = downgrade(trendExpoSmooth, Version.PMML_4_1);

		TrendExpoSmooth pmml41TrendExpoSmooth = trendExpoSmooth;

		assertThrows(UnsupportedElementException.class, () -> downgrade(pmml41TrendExpoSmooth, Version.PMML_4_0));
	}

	static
	private <E extends PMMLObject> E downgrade(E object, Version version){
		CheckingVersionDowngrader inspector = new CheckingVersionDowngrader(version);
		inspector.applyTo(object);

		return object;
	}
}
