package de.symeda.sormas.backend.user;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import de.symeda.sormas.api.i18n.I18nProperties;
import de.symeda.sormas.api.i18n.Validations;
import de.symeda.sormas.api.user.DefaultUserRole;
import de.symeda.sormas.api.user.JurisdictionLevel;
import de.symeda.sormas.api.user.UserRight;
import de.symeda.sormas.api.user.UserRoleDto;
import de.symeda.sormas.api.utils.ValidationRuntimeException;
import de.symeda.sormas.backend.AbstractBeanTest;

public class UserRoleFacadeEjbTest extends AbstractBeanTest {

	@Test
	public void testAdminKeepsEbsDashboardWithRequiredViewRight() {
		UserRoleDto role = DefaultUserRole.ADMIN.toUserRole();
		role.setCaption("Admin EBS validation test");
		assertTrue(role.getUserRights().contains(UserRight.DASHBOARD_EBS_VIEW));
		assertTrue(role.getUserRights().contains(UserRight.EBS_VIEW));
		getUserRoleFacade().saveUserRole(role);
	}

	@Test
	public void testHospitalSupervisorKeepsBulkArchiveWithoutEventEdit() {
		UserRoleDto role = DefaultUserRole.HOSPITAL_SUPERVISOR.toUserRole();
		role.setCaption("Hospital supervisor bulk archive validation test");
		assertTrue(role.getUserRights().contains(UserRight.PERFORM_BULK_OPERATIONS_EVENT));
		assertTrue(role.getUserRights().contains(UserRight.EVENT_ARCHIVE));
		assertFalse(role.getUserRights().contains(UserRight.EVENT_EDIT));
		UserRoleDto saved = getUserRoleFacade().saveUserRole(role);
		assertFalse(saved.getUserRights().contains(UserRight.EVENT_EDIT));
	}

	@Test
	public void testBulkEventDependencyExceptionDoesNotApplyToCustomRole() {
		UserRoleDto role = DefaultUserRole.HOSPITAL_SUPERVISOR.toUserRole();
		role.setCaption("Custom bulk archive validation test");
		role.setLinkedDefaultUserRole(null);
		assertThrows(ValidationRuntimeException.class, () -> getUserRoleFacade().saveUserRole(role));
	}

	@Test
	public void testChangeJurisdictionOfAssignedUserRole() {

		UserRoleDto userRole = UserRoleDto.build();
		userRole.setJurisdictionLevel(JurisdictionLevel.NATION);
		userRole.setCaption("Test user role");
		userRole = getUserRoleFacade().saveUserRole(userRole);

		creator.createUser(creator.createRDCF(), userRole.toReference());

		userRole.setJurisdictionLevel(JurisdictionLevel.COMMUNITY);
		UserRoleDto finalUserRole = userRole;
		assertThrowsWithMessage(
			ValidationRuntimeException.class,
			I18nProperties.getValidationError(Validations.jurisdictionChangeUserAssignment),
			() -> getUserRoleFacade().saveUserRole(finalUserRole));
	}
}
