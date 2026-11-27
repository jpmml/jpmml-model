/*
 * Copyright (c) 2024 Villu Ruusmann
 */
package org.jpmml.model;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

import org.dmg.pmml.PMML;
import org.dmg.pmml.Version;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PMMLOutputStreamTest {

	@Test
	public void marshal() throws Exception {
		PMML pmml = new PMML();

		assertThrows(IllegalArgumentException.class, () -> marshal(pmml, Version.XPMML));

		String string = marshal(pmml, Version.PMML_4_4);

		assertTrue(string.contains(Version.PMML_4_4.getNamespaceURI()));
		assertFalse(string.contains(Version.PMML_4_3.getNamespaceURI()));

		string = marshal(pmml, Version.PMML_4_3);

		assertFalse(string.contains(Version.PMML_4_4.getNamespaceURI()));
		assertTrue(string.contains(Version.PMML_4_3.getNamespaceURI()));
	}

	@Test
	public void write() throws Exception {
		String declaration = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>";
		String processingInstruction = "<?xml-stylesheet href=\"a>b.xsl\"?>";
		String comment = "<!-- a > b -->";
		String doctype = "<!DOCTYPE PMML [<!ENTITY a \"b\">]>";

		String prolog = declaration + "\n" + processingInstruction + "\n" + comment + "\n" + doctype + "\n";

		assertEquals(prolog, write(prolog, Version.PMML_4_3));

		String extension = "<test:X-Test xmlns:test=\"http://localhost/test\"/>";

		assertEquals(extension, write(extension, Version.PMML_4_3));
		assertEquals(prolog + extension, write(prolog + extension, Version.PMML_4_3));

		String pmml44 = createPMML(Version.PMML_4_4);
		String pmml43 = createPMML(Version.PMML_4_3);

		assertEquals(pmml43, write(pmml44, Version.PMML_4_3));
		assertEquals(prolog + pmml43, write(prolog + pmml44, Version.PMML_4_3));

		assertEquals(pmml43, write(pmml43, Version.PMML_3_2));
		assertEquals(prolog + pmml43, write(prolog + pmml43, Version.PMML_3_2));
	}

	static
	private String marshal(PMML pmml, Version version) throws Exception {
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();

		try(OutputStream os = new PMMLOutputStream(buffer, version)){
			Serializer serializer = new JAXBSerializer();

			serializer.serialize(pmml, os);
		}

		return buffer.toString("UTF-8");
	}

	static
	private String write(String string, Version version) throws Exception {
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();

		try(OutputStream os = new PMMLOutputStream(buffer, version)){
			os.write(string.getBytes("UTF-8"));
		}

		return buffer.toString("UTF-8");
	}

	static
	private String createPMML(Version version){
		return "<PMML copyright=\"a > b\" xmlns=\"" + version.getNamespaceURI() + "\"/>";
	}
}
