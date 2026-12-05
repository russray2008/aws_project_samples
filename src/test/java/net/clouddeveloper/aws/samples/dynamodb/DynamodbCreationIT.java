package net.clouddeveloper.aws.samples.dynamodb;

import static net.clouddeveloper.aws.samples.ConsoleCapture.capture;
import static org.assertj.core.api.Assertions.assertThat;

import net.clouddeveloper.aws.samples.ConsoleCapture.Output;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Runs the DynamoDB sample against DynamoDB Local in Docker, as the README does: create the Movies table, load
 * moviedata.json, then query and scan. The steps build on each other, so they run in order.
 */
@Testcontainers
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DynamodbCreationIT {

	private static final String REGION = "us-east-1";

	@Container
	static final GenericContainer<?> DYNAMODB = new GenericContainer<>("amazon/dynamodb-local")
			.withCommand("-jar", "DynamoDBLocal.jar", "-inMemory", "-sharedDb")
			.withExposedPorts(8000);

	private static String endpoint;

	private final DynamodbCreation sample = new DynamodbCreation();

	@BeforeAll
	static void credentials() {
		// DynamoDB Local accepts any credentials
		System.setProperty("aws.accessKeyId", "local");
		System.setProperty("aws.secretAccessKey", "local");
		endpoint = "http://" + DYNAMODB.getHost() + ":" + DYNAMODB.getMappedPort(8000);
	}

	@Test
	@Order(1)
	void createsTheMoviesTable() throws Exception {
		Output output = capture(() -> sample.createTable("Movies", endpoint, REGION));
		assertThat(output.out()).contains("Success.  Table status: ACTIVE");
	}

	@Test
	@Order(2)
	void reportsATableThatAlreadyExists() throws Exception {
		Output output = capture(() -> sample.createTable("Movies", endpoint, REGION));
		assertThat(output.err()).contains("Unable to create table", "Cannot create preexisting table");
	}

	@Test
	@Order(3)
	void loadsEveryMovie() throws Exception {
		Output output = capture(() -> sample.loadData("Movies", endpoint, REGION, "moviedata.json"));

		assertThat(output.err()).isEmpty();
		assertThat(output.out().lines().filter(l -> l.startsWith("PutItem succeeded"))).hasSize(4609);
	}

	@Test
	@Order(4)
	void queriesMoviesByYearAndTitle() throws Exception {
		Output output = capture(() -> sample.queryTable("Movies", endpoint, REGION));

		assertThat(output.err()).isEmpty();
		assertThat(output.out()).contains("1985: The Breakfast Club", "1985: Back to the Future");
		String from1992 = output.out().substring(output.out().indexOf("Movies from 1992"));
		assertThat(from1992.lines().filter(l -> l.startsWith("1992: "))).hasSize(28)
				.allSatisfy(l -> assertThat(l).contains("\"genres\"").doesNotContain("\"plot\""));
	}

	@Test
	@Order(5)
	void scansMoviesFromThe1950s() throws Exception {
		Output output = capture(() -> sample.scanTable("Movies", endpoint, REGION));

		assertThat(output.err()).isEmpty();
		assertThat(output.out().lines().filter(l -> l.contains("\"year\":195"))).hasSize(73);
	}

	@Test
	@Order(6)
	void reportsAMissingDataFile() throws Exception {
		Output output = capture(() -> sample.loadData("Movies", endpoint, REGION, "no-such-file.json"));
		assertThat(output.err()).contains("FileNotFoundException", "no-such-file.json");
	}

	@Test
	@Order(7)
	void reportsAMissingTable() throws Exception {
		Output query = capture(() -> sample.queryTable("NoSuchTable", endpoint, REGION));
		Output scan = capture(() -> sample.scanTable("NoSuchTable", endpoint, REGION));
		Output load = capture(() -> sample.loadData("NoSuchTable", endpoint, REGION, "moviedata.json"));

		assertThat(query.err()).contains("Unable to query movies from 1985", "Unable to query movies from 1992");
		assertThat(scan.err()).contains("Unable to scan the table");
		assertThat(load.err()).contains("Unable to add movie");
	}
}
