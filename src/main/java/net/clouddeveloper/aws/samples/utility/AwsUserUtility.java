package net.clouddeveloper.aws.samples.utility;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.iam.IamClient;
import software.amazon.awssdk.services.iam.model.CreateUserResponse;
import software.amazon.awssdk.services.iam.model.DeleteConflictException;
import software.amazon.awssdk.services.iam.model.User;

public class AwsUserUtility {

	// IAM is a global service
	private static IamClient buildClient() {
		return IamClient.builder().region(Region.AWS_GLOBAL).build();
	}


	public void createAWSUser(String name) {

		final String USAGE = "To run this example, supply a username\n" + "Ex: CreateUser <username>\n";

		if (null == name || name.isEmpty()) {
			System.out.println(USAGE);
			System.exit(1);
		}

		try (IamClient iam = buildClient()) {

			CreateUserResponse response = iam.createUser(r -> r.userName(name));

			System.out.println("Successfully created user: " + response.user().userName());
		}
	}




	public void deleteAWSUser(String name) {

		final String USAGE = "To run this example, supply a username\n" + "Ex: DeleteUser <username>\n";

		if (null == name || name.isEmpty()) {
			System.out.println(USAGE);
			System.exit(1);
		}

		try (IamClient iam = buildClient()) {
			iam.deleteUser(r -> r.userName(name));
		} catch (DeleteConflictException e) {
			System.out.println("Unable to delete user. Verify user is not" + " associated with any resources");
			throw e;
		}

		System.out.println("Successfully deleted IAM user " + name);
	}




	public void updateAWSUser(String existingName, String newName) {

		final String USAGE = "To run this example, supply the current username and a new\n" + "username. Ex:\n\n"
				+ "UpdateUser <current-name> <new-name>\n";

		if (existingName == null || newName == null) {
			System.out.println(USAGE);
			System.exit(1);
		}

		try (IamClient iam = buildClient()) {

			iam.updateUser(r -> r.userName(existingName).newUserName(newName));

			System.out.printf("Successfully updated user to username %s%n", newName);
		}
	}





	public void listAWSUsers() {

		try (IamClient iam = buildClient()) {

			// The paginator requests further pages for as long as the response is truncated
			for (User user : iam.listUsersPaginator().users()) {
				System.out.format("Retrieved user: %s%n", user.userName());
			}
		}
	}



	public static void main(String[] args) {

		AwsUserUtility userUtility = new AwsUserUtility();
		userUtility.listAWSUsers();

	}

}
