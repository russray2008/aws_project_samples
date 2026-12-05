package net.clouddeveloper.aws.samples.utility;

import org.json.simple.JSONObject;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.iam.IamClient;
import software.amazon.awssdk.services.iam.model.CreateGroupResponse;
import software.amazon.awssdk.services.iam.model.CreateRoleResponse;
import software.amazon.awssdk.services.iam.model.DeleteGroupResponse;

public class AwsIAMUtility {

	 // IAM is a global service
	 private static IamClient buildClient() {
		 return IamClient.builder().region(Region.AWS_GLOBAL).build();
	 }

	 public void createGroup() {

		 JsonReader reader = new JsonReader();
		 JSONObject jsonObject = reader.readGroups();

		 String groupName = (String) jsonObject.get("group");

		 try (IamClient client = buildClient()) {
			 CreateGroupResponse response = client.createGroup(r -> r.groupName(groupName));
			 System.out.println("Successfully created group: " + response.group().groupName());
		 }

	 }

	 public void updateGroup() {

	 }

	 public void deleteGroup(String groupName) {

		 try (IamClient client = buildClient()) {
			 DeleteGroupResponse response = client.deleteGroup(r -> r.groupName(groupName));
			 System.out.println("Successfully deleted group: " + response.toString());
		 }
	 }

     public void createRole() {

		 JsonReader reader = new JsonReader();
		 JSONObject jsonObject = reader.readPolicies();
		 String name = (String) jsonObject.get("name");
		 String policy = (String) jsonObject.get("policy");
		 String description = (String) jsonObject.get("description");

		 try (IamClient client = buildClient()) {
			 CreateRoleResponse response = client.createRole(r -> r.roleName(name)
					 .description(description)
					 .assumeRolePolicyDocument(policy));

			 System.out.println("Successfully create role: " + response.toString());
		 }
	 }

	 public void updateRole() {

	 }

	 public void deleteRole() {

	 }


	 public static void main(String[] args) {

			AwsIAMUtility iamUtility = new AwsIAMUtility();
			//iamUtility.createGroup();
			//iamUtility.deleteGroup("Testers");
			iamUtility.createRole();

		}

}
