package net.clouddeveloper.aws.samples.utility;

import static net.clouddeveloper.aws.samples.ConsoleCapture.capture;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.junit.jupiter.api.Test;

/** JsonReader reads the sample files in src/main/resources (tests run from the project folder). */
class JsonReaderTest {

	private final JsonReader reader = new JsonReader();

	@Test
	void readsTheGroup() throws Exception {
		AtomicReference<JSONObject> group = new AtomicReference<>();
		String out = capture(() -> group.set(reader.readGroups())).out();

		assertThat(group.get()).containsEntry("group", "Testers").containsEntry("description", "Testing Group");
		assertThat(out).contains("Testers", "Testing Group");
	}

	@Test
	void readsThePolicy() throws Exception {
		AtomicReference<JSONObject> policy = new AtomicReference<>();
		capture(() -> policy.set(reader.readPolicies()));

		assertThat(policy.get()).containsEntry("name", "dynamic_s3_policy");
		assertThat((String) policy.get().get("policy")).contains("\"s3:*\"");
	}

	@Test
	void readsTheRole() throws Exception {
		AtomicReference<JSONObject> role = new AtomicReference<>();
		capture(() -> role.set(reader.readRoles()));

		assertThat(role.get()).containsEntry("RoleName", "Testing");
		assertThat((String) role.get().get("AssumeRolePolicyDocument")).contains("sts:AssumeRole");
	}

	@Test
	void readsTheUser() throws Exception {
		AtomicReference<JSONObject> user = new AtomicReference<>();
		capture(() -> user.set(reader.readUsers()));

		assertThat(user.get()).containsEntry("username", "ceastwood").containsEntry("first", "Clint")
				.containsEntry("middle_initial", "D").containsEntry("last", "Eastwood");
	}

	@Test
	void readsTheDynamodbTableSchema() throws Exception {
		AtomicReference<JSONObject> schema = new AtomicReference<>();
		capture(() -> schema.set(reader.readDynamodbSchema()));

		List<?> attributes = (JSONArray) schema.get().get("AttributeDefinitions");
		assertThat(attributes).isNotEmpty()
				.anySatisfy(a -> assertThat((JSONObject) a).containsEntry("AttributeName", "city"));
	}

	@Test
	void mainPrintsTheSchema() throws Exception {
		assertThat(capture(() -> JsonReader.main(new String[0])).out()).contains("AttributeDefinitions");
	}
}
