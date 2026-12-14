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

import java.util.Arrays;
import java.util.List;

import static de.symeda.sormas.api.Disease.*;
import static de.symeda.sormas.api.Disease.OTHER;

public enum SampleMaterial {
	@Diseases({
	NEW_INFLUENZA,
	 })
	NASOPHARYNGEAL_SWAB,
	@Diseases({
			NEW_INFLUENZA,
	})
	OROPHARYNGEAL_SWAB,
	@Diseases({
			NEW_INFLUENZA,
	})
	ORO_NASO,
	@Diseases(value = {
		RESPIRATORY_SYNCYTIAL_VIRUS,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	BLOOD,

	@Diseases(value = {
		MEASLES,
		RESPIRATORY_SYNCYTIAL_VIRUS,
		INVASIVE_PNEUMOCOCCAL_INFECTION,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	SERA,

	@Diseases(value = {
		CORONAVIRUS, MEASLES, RESPIRATORY_SYNCYTIAL_VIRUS, INVASIVE_MENINGOCOCCAL_INFECTION, INVASIVE_PNEUMOCOCCAL_INFECTION
	}, hide = true)
	STOOL,

	@Diseases(value = {
		MEASLES,
		INVASIVE_MENINGOCOCCAL_INFECTION,
		INVASIVE_PNEUMOCOCCAL_INFECTION,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	NASAL_SWAB,

	@Diseases(value = {
		INVASIVE_MENINGOCOCCAL_INFECTION,
		INVASIVE_PNEUMOCOCCAL_INFECTION,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	THROAT_SWAB,
//	NP_SWAB,
	@Diseases(value = {
		CORONAVIRUS,
		MEASLES,
		RESPIRATORY_SYNCYTIAL_VIRUS,
		INVASIVE_MENINGOCOCCAL_INFECTION,
		INVASIVE_PNEUMOCOCCAL_INFECTION,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	RECTAL_SWAB,

	@Diseases(value = {
		MEASLES,
		RESPIRATORY_SYNCYTIAL_VIRUS,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	CEREBROSPINAL_FLUID,

	@Diseases(value = {
		CORONAVIRUS,
		MEASLES,
		RESPIRATORY_SYNCYTIAL_VIRUS,
		INVASIVE_MENINGOCOCCAL_INFECTION,
		INVASIVE_PNEUMOCOCCAL_INFECTION,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	CRUST,

	@Diseases(value = {
		MEASLES,
		RESPIRATORY_SYNCYTIAL_VIRUS,
		INVASIVE_MENINGOCOCCAL_INFECTION,
		INVASIVE_PNEUMOCOCCAL_INFECTION,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	TISSUE,

	@Diseases(value = {
		CORONAVIRUS,
		RESPIRATORY_SYNCYTIAL_VIRUS,
		INVASIVE_MENINGOCOCCAL_INFECTION,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	URINE,

	@Diseases(value = {
		CORONAVIRUS,
		MEASLES,
		RESPIRATORY_SYNCYTIAL_VIRUS,
		INVASIVE_MENINGOCOCCAL_INFECTION,
		INVASIVE_PNEUMOCOCCAL_INFECTION,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	CORNEA_PM,

	@Diseases(value = {
		MEASLES,
		RESPIRATORY_SYNCYTIAL_VIRUS,
		INVASIVE_MENINGOCOCCAL_INFECTION,
		INVASIVE_PNEUMOCOCCAL_INFECTION,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	SALIVA,

	@Diseases(value = {
		CORONAVIRUS,
		MEASLES,
		RESPIRATORY_SYNCYTIAL_VIRUS,
		INVASIVE_MENINGOCOCCAL_INFECTION,
		INVASIVE_PNEUMOCOCCAL_INFECTION,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	URINE_PM,

	@Diseases(value = {
		CORONAVIRUS,
		MEASLES,
		RESPIRATORY_SYNCYTIAL_VIRUS,
		INVASIVE_MENINGOCOCCAL_INFECTION,
		INVASIVE_PNEUMOCOCCAL_INFECTION,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	NUCHAL_SKIN_BIOPSY,

	@Diseases(value = {
		MEASLES,
		RESPIRATORY_SYNCYTIAL_VIRUS,
		INVASIVE_MENINGOCOCCAL_INFECTION,
		INVASIVE_PNEUMOCOCCAL_INFECTION,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	SPUTUM,

	@Diseases(value = {
		MEASLES,
		RESPIRATORY_SYNCYTIAL_VIRUS,
		INVASIVE_MENINGOCOCCAL_INFECTION,
		INVASIVE_PNEUMOCOCCAL_INFECTION,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	ENDOTRACHEAL_ASPIRATE,

	@Diseases(value = {
		MEASLES,
		RESPIRATORY_SYNCYTIAL_VIRUS,
		INVASIVE_MENINGOCOCCAL_INFECTION,
		INVASIVE_PNEUMOCOCCAL_INFECTION,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	BRONCHOALVEOLAR_LAVAGE,

	@Diseases(value = {
		CORONAVIRUS,
		MEASLES,
		RESPIRATORY_SYNCYTIAL_VIRUS,
		INVASIVE_MENINGOCOCCAL_INFECTION,
		INVASIVE_PNEUMOCOCCAL_INFECTION,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	BRAIN_TISSUE,

	@Diseases(value = {
		MEASLES,
		RESPIRATORY_SYNCYTIAL_VIRUS,
		INVASIVE_MENINGOCOCCAL_INFECTION,
		INVASIVE_PNEUMOCOCCAL_INFECTION,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	ANTERIOR_NARES_SWAB,

	@Diseases(value = {
		MEASLES,
		RESPIRATORY_SYNCYTIAL_VIRUS,
		INVASIVE_MENINGOCOCCAL_INFECTION,
		INVASIVE_PNEUMOCOCCAL_INFECTION,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	OP_ASPIRATE,

	@Diseases(value = {
		MEASLES,
		INVASIVE_MENINGOCOCCAL_INFECTION,
		INVASIVE_PNEUMOCOCCAL_INFECTION,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	NP_ASPIRATE,

	@Diseases(value = {
		MEASLES,
		RESPIRATORY_SYNCYTIAL_VIRUS,
		INVASIVE_MENINGOCOCCAL_INFECTION,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	PLEURAL_FLUID,
	@Diseases(value = {
			MEASLES,
	}, hide = true)
	PLASMA,
	@Diseases(value = {
			MEASLES,
	}, hide = true)
	SERUM,
	@Diseases(value = {
			MEASLES,
	}, hide = true)
	POST_MORTEM_LIVER_SPECIMEN,
	@Diseases(value = {
	}, hide = true)
	GINGIVAL_FLUID,
	@Diseases(value = {
			MEASLES,
	}, hide = true)
	PLASMA_SERUM,
	@Diseases(value = {
			MEASLES,
	}, hide = true)
	ASPIRATE,
	@Diseases(value = {
			MEASLES,
	}, hide = true)
	PUS,
	@Diseases(value = {
			MEASLES,
	}, hide = true)
	BIOPSY,
	@Diseases(value = {
			MEASLES,
	}, hide = true)
	URETHRAL,
	@Diseases(value = {
			MEASLES,
	}, hide = true)
	FOOD_WATER,
	@Diseases(value = {
			MEASLES,
	}, hide = true)
	BLOOD_ANTI_COAGULANT,
	@Diseases(value = {
			MEASLES,
	}, hide = true)
	CARDIAC,
	@Diseases(value = {
			MEASLES,
	}, hide = true)
	SWAB,
	@Diseases(value = {
			MEASLES,
	}, hide = true)
	VOMITUS,
	@Diseases(value = {
			MEASLES,
	}, hide = true)
	WATER,
	@Diseases(value = {
			MEASLES,
	}, hide = true)
	FOOD_ITEM,
	@Diseases(value = {
			MEASLES,
	}, hide = true)
	BLOOD_SERUM,
	@Diseases(value = {
	}, hide = true)
	OTHER,
	@Diseases(value = {
		RESPIRATORY_SYNCYTIAL_VIRUS,
		INVASIVE_MENINGOCOCCAL_INFECTION,
		INVASIVE_PNEUMOCOCCAL_INFECTION,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	NP_SWAB,
	@Diseases(value = {
		CRYPTOSPORIDIOSIS }, hide = true)
	CLINICAL_SAMPLE,
	@Diseases(value = {
		INVASIVE_MENINGOCOCCAL_INFECTION,
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	PERITONEAL_FLUID,
	@Diseases(value = {
		GIARDIASIS,
		CRYPTOSPORIDIOSIS }, hide = true)
	SYNOVIAL_FLUID,

	@Diseases(value = {
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION,
		Disease.GIARDIASIS,
		Disease.CRYPTOSPORIDIOSIS }, hide = true)
	DRY_BLOOD,

	@Diseases(value = {
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.INVASIVE_PNEUMOCOCCAL_INFECTION,
		Disease.GIARDIASIS,
		Disease.CRYPTOSPORIDIOSIS }, hide = true)
	THROAT_ASPIRATE,

	@Diseases(value = {
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS })
	NASOPHARYNGEAL_LAVAGE,

	@Diseases(value = {
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.INVASIVE_MENINGOCOCCAL_INFECTION,
		Disease.GIARDIASIS,
		Disease.CRYPTOSPORIDIOSIS }, hide = true)
	AMNIOTIC_FLUID,

	@Diseases(value = {
		Disease.RESPIRATORY_SYNCYTIAL_VIRUS,
		Disease.GIARDIASIS,
		Disease.CRYPTOSPORIDIOSIS }, hide = true)
	EDTA_WHOLE_BLOOD,

	@Diseases(value = {
		Disease.CRYPTOSPORIDIOSIS })
	INTESTINAL_FLUID,

	@Diseases(value = {
		Disease.GIARDIASIS })
	DUODENUM_FLUID;

	//getYellowFeverMateriealTypes
	public static SampleMaterial[] getYellowFeverMateriealTypes() {
		return new SampleMaterial[] { SampleMaterial.BLOOD, SampleMaterial.SERUM, SampleMaterial.POST_MORTEM_LIVER_SPECIMEN };
	}

	//MEASELS Sample Types
	public static SampleMaterial[] getMeaselsMateriealTypes() {
		return new SampleMaterial[] { GINGIVAL_FLUID, THROAT_SWAB, URINE, NASAL_SWAB, BLOOD_SERUM, OTHER };
	}
	//IDSR
	public static SampleMaterial[] getMPoxTypes() {
		return new SampleMaterial[] { BLOOD, PLASMA, SERUM, ASPIRATE, CEREBROSPINAL_FLUID, PUS, SALIVA, BIOPSY, STOOL, URETHRAL, URINE, SPUTUM, FOOD_WATER };
	}

	public static SampleMaterial[] getNewInfluenzaType() {
		return new SampleMaterial[] { CRUST, SWAB, BLOOD };
	}


	@Override
	public String toString() {
		return I18nProperties.getEnumCaption(this);
	}

	public static SampleMaterial[] getCholeraMateriealTypes() {
		return new SampleMaterial[] { STOOL, VOMITUS, WATER, FOOD_ITEM, OTHER  };
	}


	public static String toString(SampleMaterial value, String details) {

		if (value == null) {
			return "";
		}

		if (value == SampleMaterial.OTHER) {
			return DataHelper.toStringNullable(details);
		}

		return value.toString();
	}
}
