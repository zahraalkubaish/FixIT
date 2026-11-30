<div align="center">
  <img src="src/main/resources/com/mycompany/fixit/images/fixit_logo_login.png" alt="FixIT logo" width="190">

  <h1>FixIT</h1>
  <p><strong>Repair Tools & Computer Components Store</strong></p>
  <p>A Java desktop storefront with a TCP client-server architecture and synchronized inventory.</p>

  <img src="https://img.shields.io/badge/Java-17%2B-orange" alt="Java 17 or later">
  <img src="https://img.shields.io/badge/GUI-Java%20Swing-blue" alt="Java Swing">
  <img src="https://img.shields.io/badge/Networking-TCP%2FIP-00796B" alt="TCP/IP">
  <img src="https://img.shields.io/badge/Build-Maven-C71A36" alt="Maven">
  <img src="https://github.com/zahraalkubaish/FixIT/actions/workflows/maven.yml/badge.svg" alt="Java CI">
</div>

## Overview

FixIT is a collaborative academic project developed at King Saud University for IT328. It provides a desktop shopping experience for computer parts, networking essentials, everyday accessories, and dedicated repair and maintenance tools. Multiple clients connect to a centralized Java server to browse a shared catalog, place orders, and receive stock updates.

The project demonstrates Java Swing, TCP socket communication, multithreading, object-oriented design, and concurrent inventory operations.

## What it includes

- **Premium desktop experience:** redesigned welcome screen and storefront with a dark navy/gold brand system, editorial hero, searchable catalog, active category navigation, refined product cards, and subtle motion.
- **Repair-tool catalog:** precision screwdriver kits, ESD protection, opening tools, multimeters, cable testers, crimping tools, thermal paste, and more.
- **Live inventory:** stock levels are synchronized from the server and reflected in the storefront and cart.
- **Shopping cart:** quantity-aware cart with stock validation, live cart count, non-blocking add-to-cart feedback, and order totals.
- **Order history:** view previous orders and submit cancellation requests.
- **Server connection:** configurable server host and port.
- **Concurrent server:** bounded client-handler pool and shared inventory.
- **Safer order processing:** server-side ownership checks, duplicate-line aggregation, and atomic cancellation/stock restoration.
- **Automated tests:** core cart, inventory, and order behavior.

## Repair service requests

Customers can now submit a repair request from the storefront using **Repair service**. Each request records the device model, issue summary, priority, creation time, and status. The server stores requests in `data/repair-tickets.tsv` and returns only the tickets associated with the display name registered on the current connection.

The new additive TCP commands are:
- `TICKET_CREATE:<encoded-device>|<encoded-issue>|<encoded-priority>`
- `GET_TICKETS`

Ticket ownership is scoped to the active display-name session. Since the current connection flow does not verify account identity, this is a classroom/demo workflow rather than secure customer-account authorization.

## Technology

| Area | Technology |
| --- | --- |
| Language | Java 17+ |
| Desktop UI | Java Swing |
| Networking | TCP sockets |
| Concurrency | Java concurrency utilities |
| Build | Apache Maven |
| Tests | JUnit Jupiter |

## Architecture

```mermaid
flowchart LR
    A[Desktop Client A] <-->|TCP| S[FixIT Server]
    B[Desktop Client B] <-->|TCP| S
    S --> P[Bounded Client Pool]
    P --> H[Client Handlers]
    H --> I[Shared Inventory]
    H --> O[In-memory Order History]
    I --> U[Stock Broadcasts]
    U --> A
    U --> B
```

The server listens on TCP port **2355** by default. Clients register a display username, then use the line-based protocol to request stock, place orders, cancel orders, and retrieve order history.

## Run locally

### Requirements

- JDK 17 or later
- Apache Maven 3.9+
- An IDE such as IntelliJ IDEA, Eclipse, or Apache NetBeans (optional)

### Build and test

```bash
mvn clean verify
```

### Start the server

```bash
mvn -Dexec.mainClass=com.mycompany.fixit.Server exec:java
```

Alternatively, run `com.mycompany.fixit.Server` from your IDE.

### Start a desktop client

```bash
mvn -Dexec.mainClass=com.mycompany.fixit.ConnectFrame exec:java
```

Alternatively, run `com.mycompany.fixit.ConnectFrame` from your IDE.

The client defaults to `127.0.0.1:2355`. To connect to a server on another machine, set the host and port in the connection screen, or use:

```bash
mvn -Dfixit.server.host=192.168.1.10 -Dfixit.server.port=2355 \
    -Dexec.mainClass=com.mycompany.fixit.ConnectFrame exec:java
```

Replace the example address with the server machine's LAN IP. Ensure the server machine's firewall permits inbound TCP traffic on the configured port.

## Repository structure

```text
FixIT/
├── src/main/java/com/mycompany/fixit/
│   ├── Server.java
│   ├── ClientHandler.java
│   ├── ProfessionalBrowseFrame.java
│   ├── ConnectFrame.java
│   ├── Inventory.java
│   ├── Item.java
│   ├── Order.java
│   ├── Cart.java
│   ├── CartFrame.java
│   └── OrderHistoryFrame.java
├── src/main/resources/       # Logo and product images
├── src/test/java/            # Automated unit tests
├── docs/TECHNICAL_AUDIT.md   # Review findings and upgrade roadmap
├── .github/workflows/        # Maven CI
└── pom.xml
```

## Demo catalog data

The product names, prices, and stock quantities seeded in the current inventory are demonstration data, not verified supplier quotes or live stock. Replace them with approved catalog data before any real sales use. Existing product images are reused where available; newly added repair-tool samples use category fallback artwork until product-specific images are supplied.

## Security and project scope

FixIT is an educational prototype, not a production commerce platform. The current connection flow uses a display username rather than verified account credentials. Inventory and order history are held in memory and reset when the server stops. The TCP protocol is not encrypted, and there is no production payment processing or administrator identity system.

Do not expose the server to the public internet or use real customer credentials or payment data. Production use would require authenticated accounts, encrypted transport, persistent transactional storage, role-based administration, operational monitoring, and a security review.

## Project team

Developed collaboratively at **King Saud University**.

- Dania Alduailij
- Danah Al-wafi
- Wafa Alobaidi
- Layal Alkthiry
- Zahra Alkubaish

## Academic context

IT328 — Networking. The application is designed to demonstrate client-server communication, concurrent clients, and shared inventory synchronization.
