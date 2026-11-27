/*
 * Copyright (c) 2024 Villu Ruusmann
 */
package org.jpmml.model.visitors;

import java.lang.reflect.AnnotatedElement;
import java.util.Objects;

import org.dmg.pmml.Apply;
import org.dmg.pmml.MiningField;
import org.dmg.pmml.PMML;
import org.dmg.pmml.PMMLObject;
import org.dmg.pmml.Version;
import org.dmg.pmml.VisitorAction;
import org.jpmml.model.annotations.Added;
import org.jpmml.model.filters.ExportFilter;

/**
 * <p>
 * A Visitor that downgrades a class model object from the latest PMML schema version to some earlier one.
 * </p>
 *
 * <p>
 * The downgrade is only performed where semantic equivalence can be guaranteed.
 * The resulting class model object can and should be checked against the target PMML schema version using {@link VersionChecker}.
 * </p>
 *
 * <p>
 * For the most complete version downgrade, serialize the class model object to XML through {@link ExportFilter}.
 * </p>
 *
 * @see CheckingVersionDowngrader
 * @see ExportFilter
 */
public class VersionDowngrader extends VersionInspector {

	private Version version = null;


	public VersionDowngrader(Version version){
		this.version = Objects.requireNonNull(version);

		if(!version.isStandard()){
			throw new IllegalArgumentException();
		}
	}

	@Override
	public void handleAdded(PMMLObject object, AnnotatedElement element, Added added){
		Version version = added.value();

		if(version.isStandard() && version.compareTo(this.version) > 0){
			nullifyAdded(object, element, added);
		}
	}

	@Override
	public VisitorAction visit(Apply apply){
		Object defaultValue = apply.getDefaultValue();

		if(defaultValue != null){

			if(this.version.compareTo(Version.PMML_4_1) == 0){
				Object mapMissingTo = apply.getMapMissingTo();

				if(mapMissingTo == null){
					apply
						.setDefaultValue(null)
						.setMapMissingTo(defaultValue);
				}
			}
		}

		return super.visit(apply);
	}

	@Override
	public VisitorAction visit(MiningField miningField){
		MiningField.UsageType usageType = miningField.getUsageType();

		switch(usageType){
			case TARGET:
				if(this.version.compareTo(Version.PMML_4_1) <= 0){
					miningField.setUsageType(MiningField.UsageType.PREDICTED);
				}
				break;
			default:
				break;
		}

		return super.visit(miningField);
	}

	@Override
	public VisitorAction visit(PMML pmml){
		pmml.setVersion(this.version.getVersion());

		return super.visit(pmml);
	}

	public Version getVersion(){
		return this.version;
	}
}
