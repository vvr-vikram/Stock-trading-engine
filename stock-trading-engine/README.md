# Advanced Spring Boot Assignment – Stock Trading Order Engine

This project is a backend trading engine for a stock trading platform. It receives buy and sell orders, matches them based on price-time priority, executes trades, and maintains an order book.

## Features
- **User Management**: Register users and manage balances.
- **Stock Listing**: List available Indian stocks (e.g., RELIANCE, TCS).
- **Order Placement**: Place Buy and Sell orders.
- **Order Matching**:
  - Matches orders based on **Price Priority**.
  - If prices are equal, matches based on **Time Priority (FIFO)**.
  - Supports **Partial Order Matching**.
- **Order Cancellation**: Cancel open or partially filled orders.
- **Market Depth**: View the current order book (Buy/Sell queues).
- **Trade History**: View recent executed trades for a stock.
- **Concurrency**: Ensures thread-safe execution of the matching engine using synchronized blocks per stock symbol and transactional boundaries.

## Technology Stack
- **Java 17**
- **Spring Boot 3.2.5**
- **Spring Data JPA / Hibernate**
- **MySQL Database**
- **Swagger / OpenAPI 3** (via `springdoc-openapi`)
- **Lombok**
- **Maven**

## Project Architecture
The project follows a standard multi-tier architecture:
- `Controller`: REST APIs with OpenAPI documentation.
- `Service`: Business logic and transaction management (`UserService`, `OrderService`, `OrderMatchingService`).
- `Repository`: Spring Data JPA interfaces for database operations.
- `Entity`: JPA entities mapping to MySQL tables.
- `DTO`: Data Transfer Objects for API request/response payloads.

## Database Design
The application connects to a MySQL database named `trading_engine`.
Hibernate auto-ddl (`spring.jpa.hibernate.ddl-auto=update`) creates the tables automatically on startup.
- `users`: Stores user info and balances.
- `stocks`: Stores listed companies.
- `trade_orders`: Stores all buy/sell orders and their status (OPEN, PARTIAL, FILLED, CANCELLED).
- `trades`: Stores all successfully matched and executed trades.

## Getting Started

### Prerequisites
- JDK 17+
- MySQL Server (running locally on port 3306)
- Maven

### Setup
1. Create a MySQL database (or let Spring Boot create it if your MySQL user has privileges):
   ```sql
   CREATE DATABASE IF NOT EXISTS trading_engine;
   ```
2. Open `src/main/resources/application.properties` and update the database credentials if necessary. The default is:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=root
   ```
3. Run the application from your IDE (Eclipse, IntelliJ) by running the `TradingApplication.java` main class, or via Maven:
   ```sh
   ./mvnw spring-boot:run
   ```

### Initial Data
When the application starts, it runs `data.sql` to populate the `stocks` table with Indian stock symbols (RELIANCE, TCS, INFY, HDFCBANK, TATAMOTORS).

## API Documentation
The APIs are fully documented using Swagger. Once the application is running, navigate to:
- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI JSON**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

## Postman Collection
A Postman collection is included in the root directory (`Stock_Trading_Engine.postman_collection.json`).
Import it into Postman to test the complete workflow:
1. Register two users.
2. List available stocks.
3. Place a BUY order for User 1.
4. Place a SELL order for User 2.
5. Check the Order Book.
6. Check Recent Trades to see the execution.

## Order Matching Logic Explanation
The core logic resides in `OrderMatchingService.java`.
- **BUY Orders**: Attempt to match with the lowest available SELL orders. We query SELL orders where `price <= buy_price`, ordered by lowest price first, then oldest first.
- **SELL Orders**: Attempt to match with the highest available BUY orders. We query BUY orders where `price >= sell_price`, ordered by highest price first, then oldest first.
- If a match is found, trade execution subtracts the quantity from `remaining_quantity` of both orders.
- If the quantity becomes 0, the order status changes to `FILLED`. Otherwise, it becomes `PARTIAL`.
- Balances are updated automatically (buyer loses funds, seller gains funds).
