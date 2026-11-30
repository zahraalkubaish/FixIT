# FixIT — Critical Technical Audit & Upgrade Plan

**Repository:** `zahraalkubaish/FixIT`  
**Baseline reviewed:** `main` (2026-11-30)  
**Application type:** Java Swing desktop client + TCP socket server  
**Build:** Maven; configured for Java 25  
**Review scope:** README, `pom.xml`, `Server`, `ClientHandler`, `Inventory`, `Item`, `Order`, `Cart`, `ConnectFrame`, `BrowseFrame`, `CartFrame`, `OrderHistoryFrame`.

## Executive assessment

FixIT is a useful academic client/server prototype with a clear shared-inventory scenario, but it is not yet a production-ready repair-tools commerce application. The strongest next step is not a wholesale technology rewrite. It is to preserve the Java/Swing + TCP learning objective while making the domain, interface, transaction rules, security boundaries, build, and test coverage substantially more reliable.

The current catalog contains nine sample computer/networking/accessory products. It does not yet implement repair-service tickets, diagnostics, supplier management, or a true administrative inventory workflow. Those should be treated as deliberate product-scope decisions rather than implied existing capabilities.

## Critical findings

| Severity | Finding | Evidence / impact | Recommended correction |
|---|---|---|---|
| Critical | Order ownership trusts a client-supplied username | `ClientHandler.handleOrder` parses `orderingUser` from the request body rather than binding the order to the authenticated connection username | Derive ownership from the connection session; reject mismatched legacy usernames |
| Critical | Cancellation trusts a client-supplied username | `handleCancel` accepts `cancellingUser` from the wire and looks up that user's orders | Bind cancellation to the connection username and authorize the target order server-side |
| High | Duplicate product lines can overstate order quantities | Each duplicate line is validated against the same pre-decrement stock; later decrement return values are ignored | Aggregate duplicate product lines before validation and decrement |
| High | Cancellation is not atomic | Two handlers can observe a confirmed order before either marks it cancelled and both restore stock | Synchronize the order state transition and stock restoration as one operation |
| High | Per-user order lists are mutable `ArrayList` values inside a concurrent map | The map protects key operations, not concurrent mutation/iteration of each list | Use a concurrency-safe per-user collection or explicit per-user locking |
| High | Login is a username reservation, not authentication | No password, credential verification, or trusted account identity exists | Label honestly as demo identity in the academic version; add real server-side authentication only with an agreed account model |
| High | Server has no persistence | Inventory and orders live in memory and disappear on restart | Add a persistence layer and safe startup/shutdown behavior |
| Medium | Server accepts unbounded client threads | One new thread is created for each accepted connection | Use a bounded executor and reject/close excess connections safely |
| Medium | Wire format relies on unescaped delimiters | Product names and order fields are split on `|`, `;`, and `,` | Introduce a versioned, validated message format or escaping |
| Medium | Client endpoint is hardcoded to localhost | `ConnectFrame.SERVER_IP` is fixed to `127.0.0.1`, which prevents normal multi-machine LAN demos without code edits | Load host/port from configuration and expose connection status |
| Medium | Order history window exits the whole application | `OrderHistoryFrame` uses `EXIT_ON_CLOSE` despite being a secondary window | Use `DISPOSE_ON_CLOSE` |
| Medium | UI and domain logic are tightly coupled | Product rendering is a name-based switch over nine fixed products | Move to data-driven product cards and a reusable catalog model |
| Medium | Product/button labels are inconsistent | Several action names do not match the displayed product identity | Normalize product names and action labels |
| Medium | Maven depends on a NetBeans-generated local AbsoluteLayout repository | The POM points at a temporary file repository and an unknown binary coordinate | Verify actual usage and bundled artifact; replace with a reproducible dependency or remove only if unused |
| Medium | Full build has not been demonstrated | README itself states Maven/GUI execution has not been independently verified | Add reproducible build and CI checks before claiming compilation success |

## Product and UX opportunities

1. **Application shell:** consistent navigation, clear page hierarchy, responsive resizing, status area, empty/loading/error states.
2. **Dashboard:** inventory summary, low-stock alerts, recent orders, best-selling items, and quick actions.
3. **Catalog:** data-driven product cards, search, category/availability filters, product details, consistent imagery and pricing.
4. **Cart and checkout:** quantity editing, stock-aware validation, totals, duplicate prevention, confirmation state, and actionable errors.
5. **Orders:** detailed order view, explicit status, timestamps, cancellation eligibility, and refresh behavior.
6. **Inventory operations:** low-stock thresholds, stock adjustment history, and an administrator-only workflow if admin identity/roles are introduced.
7. **Connection experience:** configurable host/port, connection diagnostics, timeout handling, reconnection guidance, and clean disconnect.
8. **Optional product extensions:** favorites, reviews, suppliers, reporting, and service/repair tickets. Prioritize only where they support the stated repair-tools shop use case.

## Engineering and quality gates

- Preserve the existing academic stack unless a measured limitation justifies a change.
- Do not claim production security while identity is only a username.
- Keep Swing component access on the Event Dispatch Thread; keep network and other blocking work off it.
- Validate all client-controlled values on the server.
- Make stock/order/cancellation transitions atomic.
- Add tests for duplicate order lines, insufficient stock, cross-user access, repeated cancellation, disconnect cleanup, and concurrent last-item orders.
- Make Maven dependency resolution reproducible on a clean machine.
- Verify compilation with the declared supported JDK and run automated tests before reporting a successful build.
- Assess accessibility using relevant WCAG 2.2 principles, adapted to a desktop UI (keyboard operation, focus visibility, labels, contrast, scalable layout).

## Research references

- OWASP ASVS 5.0.0: https://asvs.owasp.org/
- OWASP Secure Code Review Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Secure_Code_Review_Cheat_Sheet.html
- OWASP Secure Coding Practices: https://owasp.org/www-project-secure-coding-practices-quick-reference-guide/
- W3C WCAG 2.2: https://www.w3.org/TR/WCAG22/
- Oracle Swing threading policy / SwingWorker: https://docs.oracle.com/en/java/javase/25/docs/api/java.desktop/javax/swing/package-summary.html
- Maven compiler release configuration: https://maven.apache.org/plugins/maven-compiler-plugin/examples/set-compiler-release.html

## Recommended delivery order

**P0 — Correctness and safety:** server-side ownership, atomic order/cancel operations, duplicate-line aggregation, safe concurrency, window lifecycle.  
**P1 — Build and testability:** reproducible Maven dependency resolution, automated tests, CI build.  
**P2 — Product experience:** modern application shell, data-driven catalog, improved cart/order screens, connection configuration.  
**P3 — Business capabilities:** inventory administration, reports, supplier records, and optional repair-service workflow.

This document is an evidence-based review of the files inspected. Items marked as unverified require an actual build/runtime test; no successful compilation or live GUI test is claimed here.
