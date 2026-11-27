/*
 * Copyright (c) 2024 Villu Ruusmann
 */
package org.jpmml.model.visitors;

import java.lang.reflect.AnnotatedElement;

import org.dmg.pmml.PMMLObject;
import org.dmg.pmml.Version;
import org.jpmml.model.annotations.Added;
import org.jpmml.model.filters.ExportFilter;

/**
 * <p>
 * A Visitor that standardizes a class model object by reducing vendor extension markup.
 * </p>
 *
 * @see ExportFilter
 */
public class VersionStandardizer extends VersionInspector {

	@Override
	public void handleAdded(PMMLObject object, AnnotatedElement element, Added added){
		Version version = added.value();

		if(!version.isStandard()){
			nullifyAdded(object, element, added);
		}
	}
}