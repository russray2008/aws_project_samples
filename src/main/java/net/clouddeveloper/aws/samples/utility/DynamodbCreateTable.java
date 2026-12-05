package net.clouddeveloper.aws.samples.utility;

import java.util.List;

import org.json.simple.JSONObject;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.CreateTableRequest;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.LocalSecondaryIndex;
import software.amazon.awssdk.services.dynamodb.model.ProvisionedThroughput;
import software.amazon.awssdk.services.dynamodb.model.TableDescription;

public class DynamodbCreateTable {

	private JSONObject tableDefinition = null;

	static DynamoDbClient client = DynamoDbClient.create();

    /**
     *
     */
    public DynamodbCreateTable() {}


    /**
     *
     * @param schemaDefinition
     */
	public DynamodbCreateTable(JSONObject schemaDefinition) {
		this.tableDefinition = schemaDefinition;
	}



	/**
	 *
	 * @param tableDefinition
	 * @param type
	 * @return software.amazon.awssdk.services.dynamodb.model.TableDescription
	 */
	public TableDescription createDynamodbTable(JSONObject tableDefinition, CREATION_TYPE type) {

		TableDescription table = null;
		this.tableDefinition = tableDefinition;

		if (type.equals(CREATION_TYPE.BASIC)){
			table = createDynamodbBasicTable();

		}else if (type.equals(CREATION_TYPE.DETAIL)){
		    table = createDynamodbDetailTable();

		}else{

		}

		return table;
	}


	/**
	 * Entry point into Class
	 * @param type
	 * @return software.amazon.awssdk.services.dynamodb.model.TableDescription
	 */
	public TableDescription createDynamodbTable(CREATION_TYPE type) {
		TableDescription table = null;

		if (type.equals(CREATION_TYPE.BASIC)){
			table = createDynamodbBasicTable();

		}else if (type.equals(CREATION_TYPE.DETAIL)){
		    table = createDynamodbDetailTable();

		}else {

		}

		return table;
	}





	private TableDescription createDynamodbBasicTable() {
		//minimum required
		CreateTableRequest req = createDynamodbRequest();
		return client.createTable(req).tableDescription();
	}



	private TableDescription createDynamodbDetailTable() {

		List<KeySchemaElement> keySchemaList = createSchemaList();
		List<AttributeDefinition> attributeList = createAttributes();
		ProvisionedThroughput provisionedThroughput = createProvisionedThroughtput();
		String tableName = createTableName();
		return client.createTable(r -> r.tableName(tableName)
				.keySchema(keySchemaList)
				.attributeDefinitions(attributeList)
				.provisionedThroughput(provisionedThroughput))
				.tableDescription();
	}




	private CreateTableRequest createDynamodbRequest() {
		//minimum required
		return null;
	}




	private String createTableName() {
		//get from JSON object
		return null;
	}



	private CreateTableRequest createDynamodbTableRequest() {
		//adding indexes

		return CreateTableRequest.builder()
				.attributeDefinitions(createAttributes())
				.keySchema(createSchemaList())
				.provisionedThroughput(createProvisionedThroughtput())
				.localSecondaryIndexes(createLocalSecondaryIndex())
				.build();
	}


	private List<LocalSecondaryIndex> createLocalSecondaryIndex() {

		return null;
	}



	private List<KeySchemaElement> createSchemaList() {

		return null;
	}




	private List<AttributeDefinition> createAttributes() {

		return null;
	}




	private ProvisionedThroughput createProvisionedThroughtput() {

		return null;
	}




	public JSONObject getTableDefinition() {

		return tableDefinition;
	}




	public void setTableDefinition(JSONObject tableDefinition) {
		this.tableDefinition = tableDefinition;
	}




	public enum CREATION_TYPE {
	    BASIC, DETAIL
	}
}
