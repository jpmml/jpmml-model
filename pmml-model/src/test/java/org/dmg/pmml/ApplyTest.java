/*
 * Copyright (c) 2014 Villu Ruusmann
 */
package org.dmg.pmml;

import org.jpmml.model.DOMUtil;
import org.jpmml.model.SchemaUpdateTest;
import org.jpmml.model.resources.ResourceUtil;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Node;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ApplyTest extends SchemaUpdateTest {

	@Test
	public void transform() throws Exception {
		byte[] original = ResourceUtil.getByteArray(ApplyTest.class);

		checkApply(original, "x-" + PMMLFunctions.CONCAT, "", null);

		byte[] latest = upgradeToLatest(original);

		checkApply(latest, PMMLFunctions.CONCAT, null, "");

		byte[] latestToOriginal = downgrade(latest, Version.PMML_4_1);

		checkApply(latestToOriginal, "x-" + PMMLFunctions.CONCAT, "", null);
	}

	@Test
	public void transformFunction() throws Exception {
		byte[] latest = ("<Apply xmlns=\"" + Version.PMML_4_4.getNamespaceURI() + "\" function=\"" + PMMLFunctions.ATAN2 + "\"/>").getBytes("UTF-8");

		checkFunction(latest, PMMLFunctions.ATAN2);

		byte[] latestToPMML44 = downgrade(latest, Version.PMML_4_4);

		checkFunction(latestToPMML44, "x-" + PMMLFunctions.ATAN2);
	}

	static
	private void checkApply(byte[] bytes, String function, String mapMissingTo, String defaultValue) throws Exception {
		Node node = DOMUtil.selectNode(bytes, "/:PMML/:TransformationDictionary/:DerivedField/:Apply");

		assertEquals(function, DOMUtil.getAttributeValue(node, "function"));

		assertEquals(mapMissingTo, DOMUtil.getAttributeValue(node, "mapMissingTo"));
		assertEquals(defaultValue, DOMUtil.getAttributeValue(node, "defaultValue"));
	}

	static
	private void checkFunction(byte[] bytes, String function) throws Exception {
		Node node = DOMUtil.selectNode(bytes, "/:Apply");

		assertEquals(function, DOMUtil.getAttributeValue(node, "function"));
	}
}
