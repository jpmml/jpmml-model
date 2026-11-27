/*
 * Copyright (c) 2026 Villu Ruusmann
 */
package org.jpmml.model.visitors;

import java.util.List;

import org.dmg.pmml.Version;
import org.dmg.pmml.Visitable;
import org.jpmml.model.MarkupException;

/**
 * <p>
 * A Visitor that downgrades first, and checks second.
 * </p>
 *
 * <p>
 * If the downgraded class model object does not conform to the target PMML schema version, then the first problematic PMML element or attribute is reported by throwing a {@link MarkupException}.
 * The full list of exceptions is available via {@link #getVersionChecker()}.
 * </p>
 *
 * @see VersionChecker
 */
public class CheckingVersionDowngrader extends VersionDowngrader implements Resettable {

	private VersionChecker versionChecker = null;


	public CheckingVersionDowngrader(Version version){
		super(version);
	}

	@Override
	public void reset(){
		this.versionChecker = null;
	}

	@Override
	public void applyTo(Visitable visitable){
		super.applyTo(visitable);

		Version version = getVersion();

		VersionChecker versionChecker = new VersionChecker(version);
		versionChecker.applyTo(visitable);

		setVersionChecker(versionChecker);

		List<MarkupException> exceptions = versionChecker.getExceptions();
		if(!exceptions.isEmpty()){
			throw exceptions.get(0);
		}
	}

	public VersionChecker getVersionChecker(){

		if(this.versionChecker == null){
			throw new IllegalStateException();
		}

		return this.versionChecker;
	}

	private void setVersionChecker(VersionChecker versionChecker){

		if(this.versionChecker != null){
			throw new IllegalStateException();
		}

		this.versionChecker = versionChecker;
	}
}
