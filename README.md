# Currency exchange microservices

A Spring Boot and Spring Cloud learning project based on the in28Minutes
microservices examples. The [exchange service](currency-exchange-service)
looks up a rate for an ordered currency pair. The [conversion service](currency-conversion-service)
uses that rate to calculate an amount.

## Try the exchange service

The service loads [sample rates](currency-exchange-service/src/main/resources/data.sql)
into an in-memory H2 database. It has a USD to INR rate of 65.00. The reverse
pair has no entry, so the API returns **404 Not Found** for INR to USD.

From the repository root, use JDK 17 and the included Maven wrapper.
The build runs two HTTP tests. The first build needs access to Maven Central.

```sh
cd currency-exchange-service
./mvnw package
java -jar target/currency-exchange-service-0.0.1-SNAPSHOT.jar \
  --server.address=127.0.0.1 --server.port=8000 \
  --spring.cloud.config.enabled=false --eureka.client.enabled=false
```

This starts just the exchange service on localhost. The flags disable the
Config Server and Eureka clients for this run.

In a second terminal, request the seeded rate and then reverse the currencies.

```sh
curl -sS -w '\nHTTP %{http_code}\n' http://127.0.0.1:8000/currency-exchange/from/USD/to/INR
curl -sS -o /dev/null -w 'HTTP %{http_code}\n' http://127.0.0.1:8000/currency-exchange/from/INR/to/USD
```

Expected output with the bundled data

```text
{"id":10001,"from":"USD","to":"INR","conversionMultiple":65.00,"environment":"8000"}
HTTP 200
HTTP 404
```

The `environment` field identifies the server port. Press Ctrl+C in the first
terminal to stop the service.
