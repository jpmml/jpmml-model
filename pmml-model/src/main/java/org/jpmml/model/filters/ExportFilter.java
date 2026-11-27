/*
 * Copyright (c) 2014 Villu Ruusmann
 */
package org.jpmml.model.filters;

import java.util.Objects;

import org.dmg.pmml.Version;
import org.dmg.pmml.VersionUtil;
import org.xml.sax.Attributes;
import org.xml.sax.XMLReader;

/**
 * <p>
 * A SAX filter that translates PMML schema version 4.4 documents to PMML schema version 3.X and 4.X documents.
 * </p>
 */
public class ExportFilter extends PMMLFilter {

	public ExportFilter(Version target){
		super(target);
	}

	public ExportFilter(XMLReader reader, Version target){
		super(reader, target);
	}

	@Override
	public String filterLocalName(String localName){
		Version target = getTarget();

		if(Objects.equals("Trend_ExpoSmooth", localName)){

			if(target.compareTo(Version.PMML_4_0) == 0){
				return "Trend";
			}
		}

		return localName;
	}

	@Override
	public Attributes filterAttributes(String localName, Attributes attributes){
		Version target = getTarget();

		if(Objects.equals("Apply", localName)){

			if(target.compareTo(Version.PMML_4_1) == 0){

				if(hasAttribute(attributes, "defaultValue")){

					if(hasAttribute(attributes, "mapMissingTo")){
						throw new IllegalStateException();
					}

					attributes = renameAttribute(attributes, "defaultValue", "mapMissingTo");
				}
			} // End if

			if(target.compareTo(Version.PMML_4_3) <= 0){
				String function = getAttribute(attributes, "function");

				Version functionVersion = VersionUtil.getVersion(function);
				if(functionVersion != null && functionVersion.compareTo(target) > 0){
					attributes = setAttribute(attributes, "function", "x-" + function);
				}
			}
		} else

		if(Objects.equals("MiningField", localName)){

			if(target.compareTo(Version.PMML_4_1) <= 0){
				String usageType = getAttribute(attributes, "usageType");

				if(usageType != null){

					switch(usageType){
						case "target":
							{
								attributes = setAttribute(attributes, "usageType", "predicted");
							}
							break;
						default:
							break;
					}
				}
			} // End if

			if(target.compareTo(Version.PMML_4_3) <= 0){
				String missingValueTreatment = getAttribute(attributes, "missingValueTreatment");
				String invalidValueTreatment = getAttribute(attributes, "invalidValueTreatment");

				attributes = renameAttribute(attributes, "invalidValueReplacement", "x-invalidValueReplacement");

				if(missingValueTreatment != null){

					switch(missingValueTreatment){
						case "returnInvalid":
							{
								attributes = setAttribute(attributes, "missingValueTreatment", "x-" + missingValueTreatment);
							}
							break;
						default:
							break;
					}
				} // End if

				if(invalidValueTreatment != null){

					switch(invalidValueTreatment){
						case "asValue":
							{
								attributes = setAttribute(attributes, "invalidValueTreatment", "asIs");
							}
							break;
						default:
							break;
					}
				}
			}
		} else

		if(Objects.equals("PMML", localName)){

			if(hasAttribute(attributes, "x-baseVersion")){
				attributes = removeAttribute(attributes, "x-baseVersion");
			}

			attributes = setAttribute(attributes, "version", target.getVersion());
		} else

		if(Objects.equals("Segmentation", localName)){

			if(target.compareTo(Version.PMML_4_3) <= 0){
				String multipleModelMethod = getAttribute(attributes, "multipleModelMethod");

				attributes = renameAttribute(attributes, "missingPredictionTreatment", "x-missingPredictionTreatment");
				attributes = renameAttribute(attributes, "missingThreshold", "x-missingThreshold");

				if(multipleModelMethod != null){

					switch(multipleModelMethod){
						case "weightedMedian":
						case "weightedSum":
							{
								attributes = setAttribute(attributes, "multipleModelMethod", "x-" + multipleModelMethod);
							}
							break;
						default:
							break;
					}
				}
			}
		} else

		if(Objects.equals("TargetValue", localName)){

			if(target.compareTo(Version.PMML_3_1) <= 0){

				if(hasAttribute(attributes, "displayValue")){

					if(hasAttribute(attributes, "rawDataValue")){
						throw new IllegalStateException();
					}

					attributes = renameAttribute(attributes, "displayValue", "rawDataValue");
				}
			}
		}

		return attributes;
	}
}