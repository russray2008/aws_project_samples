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

## Tests

```
./mvnw verify
```

Docker must be running. Nothing touches a real AWS account:

- **`JsonReaderTest`** reads every sample JSON file.
- **`DynamodbCreationIT`** runs the whole DynamoDB sample against DynamoDB Local in Docker: create the table, load all 4,609 movies, query and scan, plus the error cases.
- **`AwsIamIT`** runs the IAM utilities against [Moto](https://github.com/getmoto/moto), an AWS emulator in Docker. The AWS SDK's standard `aws.endpointUrlIam` setting sends their calls there. It covers users (create, list, rename, delete), the group and the role.

JaCoCo fails the build below 80% of lines or 70% of branches. The report is `target/site/jacoco/index.html`. `DynamodbOperations` and `DynamodbCreateTable` are left out: they are unfinished placeholders whose methods are empty or return `null`.

GitHub Actions runs the same build on every push and pull request.

## Stopping

```
docker compose down       # keep the data
docker compose down -v    # also delete the data
```
