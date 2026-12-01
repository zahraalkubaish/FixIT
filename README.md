<div align="center">
  <img src="src/main/resources/com/mycompany/fixit/images/fixit_logo_login.png" alt="FixIT logo" width="180">

  <h1>FixIT</h1>
  <p><strong>Smart Sockets. Seamless Support.</strong></p>
  <p>A desktop repair-supply and support platform connecting computer components, repair tools, guided maintenance, and traceable part records.</p>

  <img src="https://img.shields.io/badge/Java-17%2B-orange" alt="Java 17 or later">
  <img src="https://img.shields.io/badge/GUI-Java%20Swing-blue" alt="Java Swing">
  <img src="https://img.shields.io/badge/Networking-TCP%2FIP-00796B" alt="TCP/IP">
  <img src="https://img.shields.io/badge/Build-Maven-C71A36" alt="Maven">
  <img src="https://github.com/zahraalkubaish/FixIT/actions/workflows/maven.yml/badge.svg" alt="Java CI">
</div>

---

## About FixIT

FixIT is a collaborative academic project developed at **King Saud University** for **IT328 – Networking**. It brings together a computer-parts and repair-tools storefront with practical repair guidance and a client-server system.

Users can explore products, prepare for common maintenance tasks, add recommended kits to a shopping cart, place and manage orders, submit repair-service requests, and inspect traceability information for tracked repair-part batches.

At its core, FixIT demonstrates how a Java desktop application can communicate with a centralized server, coordinate multiple clients, and keep shared inventory operations synchronized.

## What makes FixIT different?

FixIT connects the shopping experience with the repair process instead of treating them as separate tasks.

- **Learn, then prepare:** Repair Guides explain selected maintenance workflows and connect each guide to a relevant kit of products already in the catalog.
- **Trace parts by batch:** Part Passport records source classification, quality grade, warranty, test history, and repair links for tracked batches.
- **Move from issue to service request:** Users can submit a repair request and review requests associated with their current demo display name.
- **Shop through a live server connection:** Multiple desktop clients work with shared server-side inventory and receive stock updates.

## Key features

### 1. Product storefront

- Browse computer parts, networking products, accessories, and repair tools.
- Search the catalog and filter products by category.
- View product cards with pricing, stock availability, and product imagery.
- Add products to a cart with quantity and stock validation.

### 2. Repair Tools

A dedicated catalog category brings practical maintenance and troubleshooting equipment together, including:

- Precision screwdriver kits and opening tools
- Anti-static wrist straps and ESD repair mats
- Magnetic parts trays
- Digital multimeters
- RJ45 crimping tools and network cable testers
- Thermal paste and compressed-air dusters

### 3. Repair Guides & recommended kits

The Repair Guides section provides practical, step-by-step preparation for selected tasks. Each guide includes:

- A difficulty level and estimated duration
- A short explanation and ordered steps
- A task-specific safety note
- A recommended kit linked to products in the FixIT inventory
- An **Add recommended kit to cart** action that adds available matching items directly to the user's cart

Current guide topics include SSD upgrades, cooling and airflow maintenance, Ethernet cable preparation and testing, and basic external power checks.

### 4. Part Passport — batch traceability

Part Passport gives each tracked repair-part batch its own record, separate from the general retail product listing.

- Create a batch with a batch code, product name, supplier, source type, quality grade, evidence reference, and warranty duration.
- Record test criteria, optional measured values, results, and notes.
- Review a batch's recorded test history.
- Block or quarantine a batch with a recorded reason.
- Generate a random passport code and QR code for the batch.
- Link an eligible repair ticket to a batch and record a post-installation test.
- Review repair links associated with the connected demo display name.

Installation is guarded by recorded test outcomes: a batch needs at least one **PASS** result and must have no **FAIL** results. Blocked batches cannot be installed.

#### QR passport viewer

The server can publish a limited Part Passport page over a small HTTP endpoint on port **2356** by default. The QR code opens the batch's passport page from a phone or browser on a network that can reach the server.

The page is designed to show batch and test information without publishing customer identity, repair-ticket IDs, supplier names, raw source-evidence references, or private repair notes. This is a **local-network demonstration feature**, not a publicly hosted website. Do not expose the endpoint directly to the public internet.

### 5. Repair Service

- Submit a request with the device model, issue description, and priority.
- View repair requests associated with the current demo display name.
- Track the request information returned by the server.

### 6. Cart and order management

- Add items and adjust quantities.
- Validate requested quantities against available stock.
- Review order totals before submission.
- View order history and submit cancellation requests.
- Restore inventory when an eligible cancellation is processed.

### 7. Client-server networking

- TCP socket communication between desktop clients and the server.
- Multiple concurrent client connections handled by a bounded thread pool.
- Shared server-side inventory.
- Stock updates broadcast to connected clients.
- Server-side checks for order ownership and inventory operations.

## How it works

```mermaid
flowchart LR
    A[Desktop Client A] <-->|TCP| S[FixIT Server]
    B[Desktop Client B] <-->|TCP| S
    S --> P[Bounded Client Pool]
    P --> H[Client Handlers]
    H --> I[Shared Inventory]
    H --> O[Order Processing]
    H --> R[Repair Requests]
    H --> PP[Part Passport Store]
    I --> U[Stock Updates]
    U --> A
    U --> B
    PP --> W[HTTP QR Passport Viewer]
```

The desktop application communicates with the FixIT server over TCP. The server accepts client connections, processes requests, coordinates shared inventory and order operations, and manages repair and Part Passport workflows. A separate HTTP viewer serves the limited QR passport page.

## Technology stack

| Area | Technology |
| --- | --- |
| Programming language | Java 17+ |
| Desktop interface | Java Swing |
| Client-server communication | TCP sockets |
| QR code generation | ZXing |
| HTTP passport viewer | Java built-in HTTP server |
| Concurrency | Java concurrency utilities |
| Build and dependency management | Apache Maven |
| Automated tests | JUnit Jupiter |

## Run the project locally

### Requirements

- JDK 17 or later
- Apache Maven 3.9+
- An IDE such as IntelliJ IDEA, Eclipse, or Apache NetBeans (optional)

### 1. Clone the repository

```bash
git clone https://github.com/zahraalkubaish/FixIT.git
cd FixIT
```

### 2. Build and run tests

```bash
mvn clean verify
```

### 3. Start the server

```bash
mvn -Dexec.mainClass=com.mycompany.fixit.Server exec:java
```

The server listens on TCP port **2355** by default. The Part Passport HTTP viewer uses port **2356** by default.

### 4. Start a desktop client

In a second terminal:

```bash
mvn -Dexec.mainClass=com.mycompany.fixit.ConnectFrame exec:java
```

The client connects to `127.0.0.1:2355` by default. To connect to a server on another machine, set the host and port on the connection screen, or pass:

```bash
mvn -Dfixit.server.host=192.168.1.10 -Dfixit.server.port=2355 \\
    -Dexec.mainClass=com.mycompany.fixit.ConnectFrame exec:java
```

Replace the example address with the server computer's LAN IP and allow the required ports through its firewall.

### Optional: one-click local launcher

The repository also includes `com.mycompany.fixit.FixITApp`, which starts the local server and then opens the desktop connection screen against localhost. Run it from your IDE or use:

```bash
mvn -Dexec.mainClass=com.mycompany.fixit.FixITApp exec:java
```

## Repository structure

```text
FixIT/
├── src/
│   ├── main/
│   │   ├── java/com/mycompany/fixit/
│   │   │   ├── Server.java
│   │   │   ├── ClientHandler.java
│   │   │   ├── ConnectFrame.java
│   │   │   ├── ProfessionalBrowseFrame.java
│   │   │   ├── RepairGuidesFrame.java
│   │   │   ├── RepairGuideCatalog.java
│   │   │   ├── PartPassportFrame.java
│   │   │   ├── PartPassportHttpServer.java
│   │   │   ├── Cart.java
│   │   │   ├── Order.java
│   │   │   └── Inventory.java
│   │   └── resources/
│   │       └── com/mycompany/fixit/images/
│   └── test/
├── docs/
│   └── TECHNICAL_AUDIT.md
├── .github/
│   └── workflows/
└── pom.xml
```

## Project scope & important limitations

FixIT is an **educational prototype**, not a production commerce or repair platform.

- The current connection flow uses a display name; it does not provide verified account authentication.
- Repair-request ownership and some repair-history access are scoped to that demo display name, which is not a secure identity.
- Inventory and order history are held in memory and reset when the server stops.
- Part Passport batch records are persisted locally by the application, but this does not make the overall system a production-grade transactional platform.
- The TCP protocol is not encrypted.
- The QR passport viewer is intended for a trusted local-network demonstration only.
- Catalog prices and stock quantities are sample data, not live supplier quotes or guaranteed availability.
- The application does not process real payments.

Production use would require authenticated accounts, encrypted transport, persistent transactional storage, stronger authorization, operational monitoring, and a full security review. Do not use real customer credentials or payment information.

## Project team

Developed collaboratively at **King Saud University**.

- Dania Alduailij
- Danah Al-wafi
- Wafa Alobaidi
- Layal Alkthiry
- Zahra Alkubaish

## Academic context

**Course:** IT328 — Networking  
**Institution:** King Saud University

The project demonstrates desktop application development, TCP client-server communication, concurrent connections, shared inventory synchronization, and integrated repair-support workflows.
