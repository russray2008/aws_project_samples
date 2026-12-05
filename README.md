# aws_project_samples

Small, self-contained Java programs for learning the AWS SDK for Java: working with **Amazon DynamoDB** and with **AWS IAM** (users, groups and roles). Each class has a `main` method and can be run on its own.

The DynamoDB samples run against **DynamoDB Local** in Docker, so they need no AWS account and cost nothing.

## What's inside

| Class | What it shows |
|---|---|
| `dynamodb.DynamodbCreation` | Creates a `Movies` table (partition key `year`, sort key `title`), loads about 4,600 movies from `moviedata.json`, then runs a query (movies from 1985), a filtered query (1992, titles A–L) and a scan |
| `dynamodb.DynamodbOperations` | Table operations such as deleting a table |
| `utility.DynamodbCreateTable` | Builds a table definition from the JSON schema in `resources/dynamodb/cities_data_schema.json` |
| `utility.AwsUserUtility` | Creates, renames, deletes and lists IAM users |
| `utility.AwsIAMUtility` | Creates and deletes IAM groups and roles |
| `utility.JsonReader` | Reads the sample JSON files in `src/main/resources` |

Sample data lives in `src/main/resources`: movie and city data for DynamoDB, and example users, groups, roles and an S3 policy for IAM.

## Requirements

- Java 27 and Maven
- Docker, for the DynamoDB samples

Built on AWS SDK for Java v2 (2.60), Jackson 2 and json-simple.

## Running the DynamoDB samples

Start DynamoDB Local (container `aws_project_samples`, port 8000; its data is kept in a Docker volume):

```
docker compose up -d
```

Then run a sample. DynamoDB Local accepts any credentials:

```
AWS_ACCESS_KEY_ID=local AWS_SECRET_ACCESS_KEY=local \
  mvn compile exec:java -Dexec.mainClass=net.clouddeveloper.aws.samples.dynamodb.DynamodbCreation
```

In Eclipse, use the run configuration **DynamodbCreation (local DynamoDB)** in `launch/`.

## Running the IAM samples

> **Caution:** these act on a **real AWS account** and can create users, groups and roles there.

They use your normal AWS credentials (`~/.aws` profile or environment variables). `AwsUserUtility` only lists users as written; `AwsIAMUtility` creates a role. In Eclipse, use **AwsUserUtility (AWS account)** in `launch/`.

## Stopping

```
docker compose down       # keep the data
docker compose down -v    # also delete the data
```
