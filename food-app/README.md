# Run
docker compose up -d                                   # RabbitMQ
cd restaurant-service && mvn spring-boot:run           # :8081
cd orders-service && mvn spring-boot:run               # :8082

curl -X POST "localhost:8082/orders?customer=sara&item=pizza"   # 120.0
curl -X PUT  "localhost:8081/menu/price?item=pizza&price=150"
curl -X POST "localhost:8082/orders?customer=sara&item=pizza"   # 150.0
