package net.clouddeveloper.aws.samples.dynamodb;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

public class DynamodbOperations {

	static DynamoDbClient client = DynamoDbClient.create();

    //public static String tableName = "Issues";

	public static void createTable() {

	}
	public static void addIndex(String index) {

	}
	public static void queryIndex(String indexName) {

	}

	public static void deleteTable(String tableName) {

	}


	 public static void loadData() {

	 }



	 public static void putItem(String issueId,  String title, String description, String createDate,
			 				   String lastUpdateDate, String dueDate, Integer priority, String status) {

     }



	public static void main(String[] args) {
		// TODO Auto-generated method stub

	}

}
