<div align="center">
  <img src="src/main/resources/com/mycompany/fixit/images/fixit_logo_login.png" alt="FixIT logo" width="240">

  <h1>FixIT</h1>
  <p><strong>Computer Hardware Ordering System</strong></p>
  <p>A networked desktop application for concurrent ordering and real-time inventory synchronization.</p>

  <img src="https://img.shields.io/badge/Java-25-orange" alt="Java 25">
  <img src="https://img.shields.io/badge/GUI-Swing-blue" alt="Java Swing">
  <img src="https://img.shields.io/badge/Networking-TCP%2FIP-00796B" alt="TCP/IP">
  <img src="https://img.shields.io/badge/Build-Maven-C71A36" alt="Maven">
</div>

## Overview

FixIT is a collaborative academic project developed for IT328 at King Saud University. It demonstrates how multiple desktop clients can interact with a centralized server to browse computer hardware, manage orders and maintain a shared view of inventory.

## Problem & Solution

When several clients place or cancel orders concurrently, stock information must remain consistent. FixIT addresses this challenge using TCP socket communication, dedicated client-handler threads, centralized inventory operations and stock update broadcasts.

## Key Features

| Feature | Description |
| --- | --- |
| Client-server communication | TCP sockets and a line-based application protocol |
| Concurrent connections | Separate handler threads for connected clients |
| Product catalog | Hardware and accessory browsing with product images |
| Shopping cart | Product selection and order confirmation |
| Inventory synchronization | Stock updates distributed to connected clients |
| Order management | Order history and cancellation with stock restoration |
| Desktop experience | Java Swing graphical interfaces |

## System Architecture

```mermaid
flowchart LR
    A[Desktop Client A] <-->|TCP| S[Java Server]
    B[Desktop Client B] <-->|TCP| S
    S --> H[Client Handler Threads]
    H --> I[Shared Inventory]
    H --> O[In-memory Order History]
```

The server listens on TCP port 2355. The application uses a line-based protocol with commands such as CONNECT, GET_STOCK, ORDER, CANCEL and GET_ORDERS.

## Technology Stack

Java · Java Swing · TCP/IP · Socket Programming · Multithreading · OOP · Maven · NetBeans GUI Forms

## Repository Structure

```text
FixIT/
├── src/main/java/com/mycompany/fixit/
│   ├── Server.java
│   ├── ClientHandler.java
│   ├── Inventory.java
│   ├── Item.java
│   ├── Order.java
│   ├── Cart.java
│   └── Desktop frames and NetBeans forms
├── src/main/resources/   # Application logos and product images
├── lib/                  # Original AbsoluteLayout dependency
├── images/               # Original image assets
├── pom.xml
├── .gitignore
└── README.md
```

## Getting Started

The original Maven configuration targets JDK 25. Install JDK 25 and Maven, or open the Maven project in Apache NetBeans. If the original AbsoluteLayout dependency cannot be resolved, configure the bundled JAR under `lib/` in your IDE.

1. Run `com.mycompany.fixit.Server` first.
2. Run `com.mycompany.fixit.ConnectFrame` to launch the desktop client.
3. Connect to the local server at `127.0.0.1`.
4. Launch additional clients to explore shared inventory updates.

The source and resources are included. Full Maven build and GUI execution have not been independently verified.

## Project Team

Developed collaboratively at **King Saud University** as part of **IT328**.

| Team Members |
| --- |
| Dania Alduailij |
| Danah Al-wafi |
| Wafa Alobaidi |
| Layal Alkthiry |
| Zahra Alkubaish |

## Academic Scope

FixIT is an educational prototype, not a production commerce platform. Inventory and orders are held in memory; the application does not provide production-grade authentication, encryption or persistence. Use it in a trusted demonstration environment. No open-source license is asserted for the team’s code or bundled assets.
