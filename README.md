# FixIT | Computer Hardware Ordering System

**A networked desktop application for computer hardware ordering and real-time inventory synchronization.**

![Java](https://img.shields.io/badge/Java-25-orange) ![Swing](https://img.shields.io/badge/GUI-Swing-blue) ![TCP/IP](https://img.shields.io/badge/Networking-TCP%2FIP-green) ![Maven](https://img.shields.io/badge/Build-Maven-red)

## Project Overview

FixIT is a university team project developed for IT328 at King Saud University. It explores how a centralized server can coordinate hardware orders and shared inventory while serving multiple desktop clients concurrently.

### Problem & Solution

Independent clients need a consistent view of available stock when placing or cancelling orders. FixIT addresses this through a TCP client-server architecture, centralized inventory management, concurrent client handlers and stock update broadcasts.

## Key Features

| Feature | Description |
| --- | --- |
| Client-server communication | TCP sockets and line-based messages |
| Concurrent connections | Separate handler threads for connected clients |
| Product catalog | Computer parts, networking equipment and accessories |
| Shopping cart | Product selection and order confirmation |
| Inventory synchronization | Shared stock updates across connected clients |
| Order management | Order history and cancellation with stock restoration |
| Desktop interface | Java Swing graphical user interface |

## System Architecture

```mermaid
flowchart LR
    A[Desktop Client A] <-->|TCP| S[Java Server]
    B[Desktop Client B] <-->|TCP| S
    S --> H[Concurrent Client Handlers]
    H --> I[Shared Inventory]
    H --> O[In-memory Orders]
```

The server listens on port 2355. The application uses a line-based protocol with commands such as CONNECT, GET_STOCK, ORDER, CANCEL and GET_ORDERS.

## Technical Stack

- Java and object-oriented programming
- Java Swing and NetBeans GUI forms
- TCP/IP socket programming
- Multithreading and synchronized inventory operations
- Maven

## Running Locally

The original project targets JDK 25. Open the Maven project in Apache NetBeans or build using Maven, with the original AbsoluteLayout dependency available under lib/.

1. Start the server using `com.mycompany.fixit.Server`.
2. Start the desktop client using `com.mycompany.fixit.ConnectFrame`.
3. Connect to the local server at 127.0.0.1.
4. Open additional clients to demonstrate shared inventory behavior.

Full Maven build and GUI execution have not been independently verified.

## Project Team

Developed collaboratively as an academic project at King Saud University.

- Dania Alduailij
- Danah Al-wafi
- Wafa Alobaidi
- Layal Alkthiry
- Zahra Alkubaish

## Academic Scope

FixIT is an educational prototype rather than a production commerce platform. Data is held in memory, and the application does not implement production-grade authentication, encryption or persistence. No open-source license is asserted.

## Repository Status

Documentation is published. The complete original application source and assets are pending upload.
