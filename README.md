#  Bank Ledger: High-Concurrency Financial Ledger

**Bank Ledger** is a double-entry accounting engine built to handle financial transactions with strict **ACID compliance**.

Unlike standard CRUD applications, this project solves the **"Lost Update"** problem in high-frequency trading environments. It implements **Pessimistic Locking (`SELECT ... FOR UPDATE`)** in PostgreSQL to guarantee data consistency, ensuring that even if 100 concurrent threads attempt to withdraw funds simultaneously, zero race conditions occur.

---

##  Tech Stack
* **Language:** Java 21 (Spring Boot 3.2)
* **Database:** PostgreSQL 16 (Dockerized)
* **Concurrency Control:** Pessimistic Locking (Row-Level DB Locks)
* **Testing:** JUnit 5 (Multi-threaded Concurrency Stress Tests)

---

##  The Engineering Challenge

### The Problem: Race Conditions
In a naive banking app, if two users transfer $100 from Account A at the exact same millisecond:
1.  Thread 1 reads Balance $1000.
2.  Thread 2 reads Balance $1000.
3.  Thread 1 writes $900.
4.  Thread 2 writes $900.
**Result:** Account A lost $100, but two transfers occurred. The bank lost money.

### The Solution: Pessimistic Locking
Bank Ledger uses the database to serialize access to specific rows.
```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT a FROM Account a WHERE a.id = :id")
Optional<Account> findByIdWithLock(@Param("id") Long id);


To Test:
docker-compose up -d
mvn spring-boot:run

Create Alice:
curl -X POST "http://localhost:8086/api/ledger/account?owner=Alice&initialBalance=1000"

Create Bob:
curl -X POST "http://localhost:8086/api/ledger/account?owner=Bob&initialBalance=0"

Transfer from Alice to Bob:
curl -X POST "http://localhost:8086/api/ledger/transfer?from=1&to=2&amount=100"

Verify Balances:
curl "http://localhost:8086/api/ledger/account/1"
curl "http://localhost:8086/api/ledger/account/2"