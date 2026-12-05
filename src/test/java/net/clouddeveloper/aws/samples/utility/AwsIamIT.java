package net.clouddeveloper.aws.samples.utility;

import static net.clouddeveloper.aws.samples.ConsoleCapture.capture;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import software.amazon.awssdk.services.iam.model.IamException;

/**
 * Runs the IAM utilities against Moto, an AWS emulator in Docker, so no real AWS account is touched. The AWS SDK's
 * standard aws.endpointUrlIam setting sends the utilities' IAM calls there.
 */
@Testcontainers
class AwsIamIT {

	@Container
	static final GenericContainer<?> MOTO = new GenericContainer<>("motoserver/moto:latest")
			.withExposedPorts(5000)
			.waitingFor(Wait.forHttp("/moto-api/").forStatusCode(200));

	@BeforeAll
	static void pointTheSdkAtMoto() {
		System.setProperty("aws.endpointUrlIam", "http://" + MOTO.getHost() + ":" + MOTO.getMappedPort(5000));
		System.setProperty("aws.accessKeyId", "testing");
		System.setProperty("aws.secretAccessKey", "testing");
	}

	private final AwsUserUtility users = new AwsUserUtility();
	private final AwsIAMUtility iam = new AwsIAMUtility();

	@Test
	void createsListsRenamesAndDeletesAUser() throws Exception {
		assertThat(capture(() -> users.createAWSUser("ada")).out()).contains("Successfully created user: ada");
		assertThat(capture(users::listAWSUsers).out()).contains("Retrieved user: ada");

		assertThat(capture(() -> users.updateAWSUser("ada", "ada.lovelace")).out())
				.contains("Successfully updated user to username ada.lovelace");
		assertThat(capture(() -> users.deleteAWSUser("ada.lovelace")).out())
				.contains("Successfully deleted IAM user ada.lovelace");

		assertThat(capture(users::listAWSUsers).out()).doesNotContain("ada");
	}

	@Test
	void mainListsUsers() throws Exception {
		capture(() -> users.createAWSUser("grace"));
		assertThat(capture(() -> AwsUserUtility.main(new String[0])).out()).contains("Retrieved user: grace");
		capture(() -> users.deleteAWSUser("grace"));
	}

	@Test
	void rejectsMissingUserNames() {
		assertThatThrownBy(() -> users.createAWSUser("")).isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("CreateUser <username>");
		assertThatThrownBy(() -> users.deleteAWSUser(null)).isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("DeleteUser <username>");
		assertThatThrownBy(() -> users.updateAWSUser("ada", null)).isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("UpdateUser <current-name> <new-name>");
	}

	@Test
	void deletingAnUnknownUserFails() {
		assertThatThrownBy(() -> users.deleteAWSUser("nobody")).isInstanceOf(IamException.class);
	}

	@Test
	void createsAndDeletesTheGroupFromGroupList() throws Exception {
		assertThat(capture(iam::createGroup).out()).contains("Successfully created group: Testers");
		assertThat(capture(() -> iam.deleteGroup("Testers")).out()).contains("Successfully deleted group");
	}

	@Test
	void createsTheRoleFromThePolicyFile() throws Exception {
		assertThat(capture(() -> AwsIAMUtility.main(new String[0])).out()).contains("Successfully create role");
	}
}
