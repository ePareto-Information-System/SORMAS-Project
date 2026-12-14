/*
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2022 Helmholtz-Zentrum für Infektionsforschung GmbH (HZI)
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package de.symeda.sormas.rest;

import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import de.symeda.sormas.api.user.UserRight;

public class UserRightMappingTest {
	// These rights have no REST deployment mapping in the tested Ghana 1.87.1 baseline.
	// Preserve that access configuration until the affected workflows are reviewed.
	private static final Set<String> GHANA_UNMAPPED_RIGHTS = Set.of(
		"USER_AUTHENTICATE",
		"CASE_MANAGEMENT_ACCESS",
		"SAMPLE_EDIT_PATHOGEN_TEST_REFRERRED_TO",
		"DASHBOARD_SURVEILLANCE_ACCESS",
		"DASHBOARD_CONTACT_ACCESS",
		"DASHBOARD_CAMPAIGNS_ACCESS");

	private static String[] expectedMappings(String... ghanaBaselineMappings) {
		List<String> expected = Arrays.stream(UserRight.values())
			.map(UserRight::name)
			.filter(right -> !GHANA_UNMAPPED_RIGHTS.contains(right))
			.collect(Collectors.toCollection(ArrayList::new));
		expected.addAll(Arrays.asList(ghanaBaselineMappings));
		return expected.toArray(new String[0]);
	}

	@Test
	public void testUserRightsInWebXml() throws ParserConfigurationException, IOException, SAXException {
		String[] expectedRoles = expectedMappings("HOSPITAL_SUPERVISOR", "CASE_OFFICER", "BAG_USER", "LAB_USER", "EXTERNAL_LAB_USER");

		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		dbf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);

		// parse XML file
		DocumentBuilder db = dbf.newDocumentBuilder();
		Document doc = db.parse(new File("src/main/webapp/WEB-INF/web.xml"));

		// optional, but recommended
		// http://stackoverflow.com/questions/13786607/normalization-in-dom-parsing-with-java-how-does-it-work
		doc.getDocumentElement().normalize();

		NodeList roleTags = doc.getElementsByTagName("security-role");

		List<String> roleNamesInXml = new ArrayList<>(roleTags.getLength());
		for (int i = 0; i < roleTags.getLength(); i++) {
			Node tag = roleTags.item(i);
			Element roleNameTag = (Element) ((Element) tag).getElementsByTagName("role-name").item(0);

			roleNamesInXml.add(roleNameTag.getTextContent());
		}

		MatcherAssert.assertThat(roleNamesInXml, Matchers.containsInAnyOrder(expectedRoles));
	}

	@Test
	public void testUserRightsInGlassfishWebXml() throws ParserConfigurationException, IOException, SAXException {
		String[] expectedRoles = expectedMappings("USER", "HOSPITAL_SUPERVISOR", "COMMUNITY_INFORMANT", "LAB_USER", "EXTERNAL_LAB_USER");
		String[] expectedGroups = expectedMappings("SURVEILLANCE_OFFICER", "HOSPITAL_SUPERVISOR", "COMMUNITY_INFORMANT", "LAB_USER", "EXTERNAL_LAB_USER");

		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		dbf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);

		// parse XML file
		DocumentBuilder db = dbf.newDocumentBuilder();
		db.setEntityResolver((publicId, systemId) -> new InputSource(new StringReader("")));
		Document doc = db.parse(new File("src/main/webapp/WEB-INF/glassfish-web.xml"));

		// optional, but recommended
		// http://stackoverflow.com/questions/13786607/normalization-in-dom-parsing-with-java-how-does-it-work
		doc.getDocumentElement().normalize();

		NodeList roleTags = doc.getElementsByTagName("security-role-mapping");

		List<String> roleNamesInXml = new ArrayList<>(roleTags.getLength());
		List<String> groupNamesInXml = new ArrayList<>(roleTags.getLength());
		for (int i = 0; i < roleTags.getLength(); i++) {
			Node tag = roleTags.item(i);
			Element roleNameTag = (Element) ((Element) tag).getElementsByTagName("role-name").item(0);
			roleNamesInXml.add(roleNameTag.getTextContent());

			Element groupNameTag = (Element) ((Element) tag).getElementsByTagName("group-name").item(0);
			groupNamesInXml.add(groupNameTag.getTextContent());
		}

		MatcherAssert.assertThat(roleNamesInXml, Matchers.containsInAnyOrder(expectedRoles));
		MatcherAssert.assertThat(groupNamesInXml, Matchers.containsInAnyOrder(expectedGroups));
	}
}
