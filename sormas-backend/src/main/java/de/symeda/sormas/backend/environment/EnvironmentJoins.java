package de.symeda.sormas.backend.environment;

import javax.persistence.criteria.From;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.JoinType;

import de.symeda.sormas.backend.common.QueryJoins;
import de.symeda.sormas.backend.environment.environmentsample.EnvironmentSample;
import de.symeda.sormas.backend.environment.environmentsample.EnvironmentSampleJoins;
import de.symeda.sormas.backend.event.Event;
import de.symeda.sormas.backend.infrastructure.community.Community;
import de.symeda.sormas.backend.infrastructure.country.Country;
import de.symeda.sormas.backend.infrastructure.district.District;
import de.symeda.sormas.backend.infrastructure.region.Region;
import de.symeda.sormas.backend.location.Location;
import de.symeda.sormas.backend.location.LocationJoins;
import de.symeda.sormas.backend.user.User;

public class EnvironmentJoins extends QueryJoins<SignalVerification> {

	private Join<SignalVerification, Location> location;
	private Join<SignalVerification, User> responsibleUser;
	private Join<SignalVerification, User> reportingUser;
	private From<?, EnvironmentSample> environmentSamples;
	private LocationJoins locationJoins;
	private EnvironmentSampleJoins environmentSampleJoins;
	private Join<SignalVerification, Event> events;

	public EnvironmentJoins(From<?, SignalVerification> root) {
		super(root);
	}

	public Join<SignalVerification, Location> getLocation() {
		return getOrCreate(location, SignalVerification.LOCATION, JoinType.LEFT, this::setLocation);
	}

	public void setLocation(Join<SignalVerification, Location> location) {
		this.location = location;
	}

	public LocationJoins getLocationJoins() {
		return getOrCreate(locationJoins, () -> new LocationJoins(getLocation()), this::setLocationJoins);
	}

	public void setLocationJoins(LocationJoins locationJoins) {
		this.locationJoins = locationJoins;
	}

	public Join<Location, Country> getCountry() {
		return getLocationJoins().getCountry();
	}

	public Join<Location, Region> getRegion() {
		return getLocationJoins().getRegion();
	}

	public Join<Location, District> getDistrict() {
		return getLocationJoins().getDistrict();
	}

	public Join<Location, Community> getCommunity() {
		return getLocationJoins().getCommunity();
	}

	public Join<SignalVerification, User> getReportingUser() {
		return getOrCreate(reportingUser, SignalVerification.REPORTING_USER, JoinType.LEFT, this::setReportingUser);
	}

	public void setReportingUser(Join<SignalVerification, User> reportingUser) {
		this.reportingUser = reportingUser;
	}

	public Join<SignalVerification, User> getResponsibleUser() {
		return getOrCreate(responsibleUser, SignalVerification.RESPONSIBLE_USER, JoinType.LEFT, this::setResponsibleUser);
	}

	private void setResponsibleUser(Join<SignalVerification, User> responsibleUser) {
		this.responsibleUser = responsibleUser;
	}

	public EnvironmentSampleJoins getEnvironmentSampleJoins() {
		return getOrCreate(environmentSampleJoins, () -> new EnvironmentSampleJoins(getEnvironmentSamples()), this::setEnvironmentSampleJoins);
	}

	private void setEnvironmentSampleJoins(EnvironmentSampleJoins environmentSampleJoins) {
		this.environmentSampleJoins = environmentSampleJoins;
	}

	public From<?, EnvironmentSample> getEnvironmentSamples() {
		if (environmentSamples == null) {
			setEnvironmentSamples(getRoot().join(SignalVerification.ENVIRONMENT_SAMPLES, JoinType.LEFT));
		}
		return environmentSamples;
	}

	private void setEnvironmentSamples(From<?, EnvironmentSample> environmentSamples) {
		this.environmentSamples = environmentSamples;
	}

	public Join<SignalVerification, Event> getEvents() {
		return getOrCreate(events, SignalVerification.EVENTS, JoinType.LEFT, this::setEvents);
	}

	public void setEvents(Join<SignalVerification, Event> events) {
		this.events = events;
	}
}
