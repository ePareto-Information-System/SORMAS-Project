/*******************************************************************************
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2018 Helmholtz-Zentrum für Infektionsforschung GmbH (HZI)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *******************************************************************************/
package de.symeda.sormas.api.sample;

import de.symeda.sormas.api.Disease;
import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.api.utils.Diseases;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

public enum PathogenTestType {

	@Diseases(value = {
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS }, hide = true)
	ANTIBODY_DETECTION,
	ANTIGEN_DETECTION,
	RAPID_TEST,
	@Diseases(value = {
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS }, hide = true)
	CULTURE,
	@Diseases(value = {
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION }, hide = true)
	HISTOPATHOLOGY,
	@Diseases(value = {
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION }, hide = true)
	ISOLATION,
	@Diseases(value = {
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION }, hide = true)
	IGM_SERUM_ANTIBODY,
	@Diseases(value = {
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION }, hide = true)
	IGG_SERUM_ANTIBODY,
	@Diseases(value = {
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION }, hide = true)
	IGA_SERUM_ANTIBODY,
	@Diseases(value = {
		Disease.CORONAVIRUS,
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION }, hide = true)
	INCUBATION_TIME,
	@Diseases(value = {
		Disease.CORONAVIRUS,
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION }, hide = true)
	INDIRECT_FLUORESCENT_ANTIBODY,
	@Diseases(value = {
		Disease.CORONAVIRUS,
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION }, hide = true)
	DIRECT_FLUORESCENT_ANTIBODY,
	@Diseases(value = {
		Disease.CORONAVIRUS,
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS }, hide = true)
	MICROSCOPY,
	@Diseases(value = {
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION }, hide = true)
	NEUTRALIZING_ANTIBODIES,
	@Diseases(value = {
			Disease.MONKEYPOX }, hide = true)
	PCR_RT_PCR,
	RT_PCR,
	@Diseases(value = {
		Disease.CORONAVIRUS,
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS }, hide = true)
	GRAM_STAIN,
	@Diseases(value = {
		Disease.CORONAVIRUS,
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION }, hide = true)
	LATEX_AGGLUTINATION,
	@Diseases(value = {
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION }, hide = true)
	CQ_VALUE_DETECTION,
	@Diseases(value = {
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS }, hide = true)
	SEQUENCING,
	@Diseases(value = {
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION }, hide = true)
	DNA_MICROARRAY,
	CYTOLOGY,
	LATEX,
	PCR,
	IMMUNO,
	RDT,
	@Diseases(value = {
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION }, hide = true)
	TMA,
	@Diseases(value = {
		Disease.TUBERCULOSIS })
	IGRA,
	@Diseases(value = {
		Disease.TUBERCULOSIS })
	TST,
	@Diseases(value = {
		Disease.TUBERCULOSIS })
	BEIJINGGENOTYPING,
	@Diseases(value = {
		Disease.TUBERCULOSIS })
	SPOLIGOTYPING,
	@Diseases(value = {
		Disease.TUBERCULOSIS })
	MIRU_PATTERN_CODE,
	@Diseases(value = {
		Disease.TUBERCULOSIS,
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION })
	ANTIBIOTIC_SUSCEPTIBILITY,
	@Diseases(value = {
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION })
	MULTILOCUS_SEQUENCE_TYPING,
	@Diseases(value = {
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION })
	SLIDE_AGGLUTINATION,
	@Diseases(value = {
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION })
	WHOLE_GENOME_SEQUENCING,
	@Diseases(value = {
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION })
	SEROGROUPING,
	OTHER;

	public static final List<PathogenTestType> DISEASE_TESTS = Arrays.asList(
			IGM_SERUM_ANTIBODY,
			IGG_SERUM_ANTIBODY,
			PCR_RT_PCR
	);

	public static List<PathogenTestType> getCholeraPathogenTests() {
		return  Arrays.asList(CULTURE, RDT, GRAM_STAIN, PCR_RT_PCR);
	}

	@Override
	public String toString() {
		return I18nProperties.getEnumCaption(this);
	}

	public static String toString(PathogenTestType value, String details) {
		if (value == null) {
			return "";
		}

		if (value == PathogenTestType.OTHER) {
			return DataHelper.toStringNullable(details);
		}

		return value.toString();
	}

	public static List<PathogenTestType> getMeaslesTestTypes() {
		return  Arrays.asList(IGM_SERUM_ANTIBODY, IGG_SERUM_ANTIBODY, PCR_RT_PCR);
	}

	public static List<PathogenTestType> getCSMTestTypes() {
		return  Arrays.asList(CYTOLOGY, GRAM_STAIN, LATEX, RDT, OTHER);
	}
	public static List<PathogenTestType> getILITestTypes() {
		return  Arrays.asList(PCR_RT_PCR, OTHER);
	}

	public static PathogenTestType[] getAHFTestTypes() {
		return new PathogenTestType[] {
				PCR,ANTIGEN_DETECTION, IGM_SERUM_ANTIBODY, IGG_SERUM_ANTIBODY, IMMUNO
		};
	}

}
