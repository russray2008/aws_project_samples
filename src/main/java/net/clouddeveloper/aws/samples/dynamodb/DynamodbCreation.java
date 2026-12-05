package net.clouddeveloper.aws.samples.dynamodb;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import software.amazon.awssdk.enhanced.dynamodb.AttributeConverterProvider;
import software.amazon.awssdk.enhanced.dynamodb.document.EnhancedDocument;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.QueryResponse;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;
import software.amazon.awssdk.services.dynamodb.model.ScanResponse;
import software.amazon.awssdk.services.dynamodb.model.TableDescription;
import software.amazon.awssdk.services.dynamodb.waiters.DynamoDbWaiter;

public class DynamodbCreation {

	private static DynamoDbClient buildClient(String end_point, String aws_region) {
		return DynamoDbClient.builder()
				.endpointOverride(URI.create(end_point))
				.region(Region.of(aws_region))
				.build();
	}

	private static AttributeValue number(int value) {
		return AttributeValue.fromN(Integer.toString(value));
	}

	private static AttributeValue string(String value) {
		return AttributeValue.fromS(value);
	}

	public void createTable(String table_name, String end_point, String aws_region) {

		// String tableName = "Movies";
		// String end_point = ""http://localhost:8000";
		// String aws_region = "us-east-1";

		try (DynamoDbClient client = buildClient(end_point, aws_region);
				DynamoDbWaiter waiter = client.waiter()) {
			System.out.println("Attempting to create table; please wait...");
			client.createTable(r -> r.tableName(table_name)
					.keySchema(
							KeySchemaElement.builder().attributeName("year").keyType(KeyType.HASH).build(), // Partition key
							KeySchemaElement.builder().attributeName("title").keyType(KeyType.RANGE).build()) // Sort key
					.attributeDefinitions(
							AttributeDefinition.builder().attributeName("year").attributeType(ScalarAttributeType.N).build(),
							AttributeDefinition.builder().attributeName("title").attributeType(ScalarAttributeType.S).build())
					.provisionedThroughput(p -> p.readCapacityUnits(10L).writeCapacityUnits(10L)));

			TableDescription table = waiter.waitUntilTableExists(r -> r.tableName(table_name))
					.matched().response().orElseThrow().table();

			System.out.println("Success.  Table status: " + table.tableStatus());

		} catch (Exception e) {
			System.err.println("Unable to create table: ");
			System.err.println(e.getMessage());
		}

	}

	public void loadData(String table_name, String end_point, String aws_region, String file_name) {

		Path resourceDirectory = Paths.get("src", "main", "resources", "dynamodb");

		JsonNode rootNode;
		try {
			rootNode = new ObjectMapper().readTree(Paths.get(resourceDirectory + "/" + file_name).toFile());
		} catch (IOException e1) {
			e1.printStackTrace();
			return;
		}

		try (DynamoDbClient client = buildClient(end_point, aws_region)) {

			for (JsonNode currentNode : rootNode) {

				int year = currentNode.path("year").asInt();
				String title = currentNode.path("title").asText();

				try {
					// EnhancedDocument turns the nested "info" JSON into a DynamoDB map attribute
					EnhancedDocument item = EnhancedDocument.builder()
							.attributeConverterProviders(AttributeConverterProvider.defaultProvider())
							.putNumber("year", year)
							.putString("title", title)
							.putJson("info", currentNode.path("info").toString())
							.build();

					client.putItem(r -> r.tableName(table_name).item(item.toMap()));
					System.out.println("PutItem succeeded: " + year + " " + title);

				} catch (Exception e) {
					System.err.println("Unable to add movie: " + year + " " + title);
					System.err.println(e.getMessage());
					break;
				}
			}
		}
	}

	public void queryTable(String table_name, String end_point, String aws_region) {

		try (DynamoDbClient client = buildClient(end_point, aws_region)) {

			Map<String, String> nameMap = Map.of("#yr", "year");

			try {
				System.out.println("Movies from 1985");
				QueryResponse items = client.query(r -> r.tableName(table_name)
						.keyConditionExpression("#yr = :yyyy")
						.expressionAttributeNames(nameMap)
						.expressionAttributeValues(Map.of(":yyyy", number(1985))));

				for (Map<String, AttributeValue> item : items.items()) {
					System.out.println(item.get("year").n() + ": " + item.get("title").s());
				}

			} catch (Exception e) {
				System.err.println("Unable to query movies from 1985");
				System.err.println(e.getMessage());
			}

			try {
				System.out.println("Movies from 1992 - titles A-L, with genres and lead actor");
				QueryResponse items = client.query(r -> r.tableName(table_name)
						.projectionExpression("#yr, title, info.genres, info.actors[0]")
						.keyConditionExpression("#yr = :yyyy and title between :letter1 and :letter2")
						.expressionAttributeNames(nameMap)
						.expressionAttributeValues(Map.of(
								":yyyy", number(1992),
								":letter1", string("A"),
								":letter2", string("L"))));

				for (Map<String, AttributeValue> item : items.items()) {
					String info = item.containsKey("info")
							? EnhancedDocument.fromAttributeValueMap(item.get("info").m()).toJson()
							: "{}";
					System.out.println(item.get("year").n() + ": " + item.get("title").s() + " " + info);
				}

			} catch (Exception e) {
				System.err.println("Unable to query movies from 1992:");
				System.err.println(e.getMessage());
			}
		}
	}



	public void scanTable(String table_name, String end_point, String aws_region) {

		try (DynamoDbClient client = buildClient(end_point, aws_region)) {

			// scanPaginator follows LastEvaluatedKey, as the v1 ItemCollection did
			for (ScanResponse page : client.scanPaginator(r -> r.tableName(table_name)
					.projectionExpression("#yr, title, info.rating")
					.filterExpression("#yr between :start_yr and :end_yr")
					.expressionAttributeNames(Map.of("#yr", "year"))
					.expressionAttributeValues(Map.of(":start_yr", number(1950), ":end_yr", number(1959))))) {

				for (Map<String, AttributeValue> item : page.items()) {
					System.out.println(EnhancedDocument.fromAttributeValueMap(item).toJson());
				}
			}

		} catch (Exception e) {
			System.err.println("Unable to scan the table:");
			System.err.println(e.getMessage());
		}
	}

	public static void main(String[] args) throws Exception {

		DynamodbCreation dynamodbCreate = new DynamodbCreation();
		dynamodbCreate.createTable("Movies", "http://localhost:8000", "us-east-1");
		dynamodbCreate.loadData("Movies", "http://localhost:8000", "us-east-1", "/moviedata.json");
		dynamodbCreate.queryTable("Movies", "http://localhost:8000", "us-east-1");
		dynamodbCreate.scanTable("Movies", "http://localhost:8000", "us-east-1");
	}

}
