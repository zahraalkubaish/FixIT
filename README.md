# FixIT — Network-Based Computer Parts Ordering System

![Java](https://img.shields.io/badge/Java-25-orange) ![Swing](https://img.shields.io/badge/GUI-Java%20Swing-blue) ![TCP](https://img.shields.io/badge/Networking-TCP%2FIP-green) ![Maven](https://img.shields.io/badge/Build-Maven-red)

A multithreaded Java client-server desktop application for browsing computer hardware, managing shopping carts, placing and cancelling orders, and synchronizing inventory across connected clients in real time.

## Overview

FixIT is an academic team project developed for IT328 at King Saud University (2026). It demonstrates socket programming, concurrent client handling, object-oriented design and graphical user interface development through a computer hardware ordering system.

## Features

- Username-based connection and duplicate active username checks.
- Product catalog with hardware images and stock information.
- Shopping cart and order confirmation.
- Server-side inventory checks and updates.
- Order history and cancellation with stock restoration.
- Stock updates broadcast to connected clients.
- Java Swing desktop interface.

## Architecture

```mermaid
flowchart LR
    A[Java Swing Client A] <-->|TCP| S[Multithreaded Server]
    B[Java Swing Client B] <-->|TCP| S
    S --> H[Client Handlers]
    H --> I[Shared Inventory]
    H --> O[In-memory Order History]
```

The server listens on TCP port `2355` and starts a handler thread for each accepted connection. Clients exchange UTF-8, line-based messages, including `CONNECT`, `GET_STOCK`, `ORDER`, `CANCEL`, and `GET_ORDERS`.

## Technology Stack

Java 25 (original Maven configuration), Java Swing, TCP sockets, multithreading, Maven, NetBeans GUI forms, and object-oriented programming.

## Getting Started

1. Install JDK 25 and Apache Maven, or open the Maven project in Apache NetBeans.
2. Build from the project root with `mvn package`. The original project includes a local AbsoluteLayout JAR dependency under `lib/`.
3. Run `com.mycompany.fixit.Server` first.
4. Run `com.mycompany.fixit.ConnectFrame` to open the client interface. Start additional clients to explore multi-client behavior.
5. The default server address is `127.0.0.1`. For a controlled LAN demonstration, adjust `SERVER_IP` in `ConnectFrame.java` to the server address.

The original Maven dependency configuration is retained. If dependency resolution fails, configure the bundled AbsoluteLayout JAR in your IDE. Build instructions have not been verified with JDK 25 and Maven in the preparation environment.

## Repository Structure (planned)

```text
FixIT/
├── src/main/java/com/mycompany/fixit/  # Java classes and GUI forms
├── src/main/resources/                # GUI and product images
├── lib/                               # Original AbsoluteLayout dependency
├── images/                            # Original image assets
├── pom.xml                            # Maven configuration
├── .gitignore
└── README.md
```

## Project Team

- Dania Alduailij
- Danah Al-wafi
- Wafa Alobaidi
- Layal Alkthiry
- Zahra Alkubaish

## Academic Scope

This is an educational prototype, not a production e-commerce service. Inventory and order history are held in memory; the protocol does not provide production-grade authentication, authorization, encryption, or persistence. Run only in a trusted demonstration environment.

No open-source license is asserted for the team's code or bundled assets. Confirm team and third-party asset permissions before public redistribution.

**Repository status:** Source files and assets are pending upload.
