# Food Delivery – Microservices

A customer orders a dish; the price comes from the restaurant menu.
The old single `FoodApp.java` is split into two small Spring Boot services.

```
                 GET /menu/price
 order-service  ------------------>  menu-service
  (Orders team)                      (Restaurant team)
  owns: orders                       owns: menu + prices
  port 8082                          port 8081
```

## Why this design

| Requirement | How it is met |
|---|---|
| Two teams | One service (and one folder / pipeline) per team |
| Independent releases | Separate `pom.xml`, Dockerfile and jar; they only talk over HTTP |
| 30x capacity on Friday, ordering only | Scale `order-service` replicas alone; `menu-service` stays at 1 |
| Each team owns its data | Menu prices live only in `menu-service`; orders live only in `order-service`. Orders never read the menu's data directly, only call its API |

## Run locally

```bash
docker compose up --build
```

Or without Docker (two terminals, Java 17 + Maven):

```bash
cd menu-service  && mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
cd order-service && mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8082
```

## Try it

```bash
curl "localhost:8081/menu/price?item=pizza"                           # 120.0
curl -X POST "localhost:8082/orders?customer=ahmed&item=pizza"        # Order for pizza costs 120.0 EGP
curl -X POST "localhost:8082/orders?customer=ahmed&item=sushi"        # 404 not on the menu
curl -X PUT  "localhost:8081/menu/price?item=pizza&price=130"         # Restaurant team changes a price
curl "localhost:8082/orders"                                          # list orders
```

The public endpoints are the same as the old app, so clients don't change.

## Friday scaling

Each service is its own container image, so scaling is a deploy-time setting:
run more replicas of `order-service` behind a load balancer (for example
`replicas: 30` in Kubernetes) and leave `menu-service` alone.

## Known simplifications

- Data is in memory and resets on restart. Each service would get its own database
  (e.g. one Postgres DB per service) in a real deployment. With several order replicas,
  that database is also what makes the orders shared.
- No authentication on `PUT /menu/price`.
- No retries or circuit breaker if the menu service is down (the order service returns 503).
