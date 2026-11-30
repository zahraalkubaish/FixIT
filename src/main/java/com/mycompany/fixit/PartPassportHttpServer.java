package com.mycompany.fixit;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/** LAN demo endpoint. Public response contains batch data only, never customer details. */
public final class PartPassportHttpServer {
    private final HttpServer server;
    public PartPassportHttpServer(PartPassportStore store, int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/passport/", exchange -> handle(exchange, store));
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r, "fixit-passport-http"); t.setDaemon(true); return t;
        }));
    }
    public void start() { server.start(); }
    public void stop() { server.stop(1); }
    private void handle(HttpExchange exchange, PartPassportStore store) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            send(exchange, 405, "Method not allowed"); return;
        }
        String code = exchange.getRequestURI().getPath().substring("/passport/".length());
        if (code.isBlank() || code.contains("/")) { send(exchange, 404, "Passport not found"); return; }
        Optional<PartPassportStore.PublicPassport> found = store.publicPassport(code);
        if (found.isEmpty()) { send(exchange, 404, "Passport not found"); return; }
        PartPassportStore.PublicPassport data = found.get();
        PartBatch b = data.batch();
        StringBuilder html = new StringBuilder("""
                <!doctype html><html lang="en"><meta charset="utf-8">
                <meta name="viewport" content="width=device-width,initial-scale=1">
                <title>FixIT Part Passport</title>
                <style>body{font:16px Arial;background:#EBF1F6;color:#243447;margin:0;padding:24px}
                main{max-width:680px;margin:30px auto;background:white;padding:28px;border-radius:16px}
                h1{margin:0;color:#243447}.tag{display:inline-block;background:#F5A623;padding:7px 12px;border-radius:20px;font-weight:bold}
                dt{color:#667788;font-size:12px;margin-top:18px}dd{margin:5px 0;font-weight:600}
                li{margin:10px 0;padding:12px;background:#f5f7f9;border-radius:8px}
                .warning{background:#fff0ed;color:#9b2c20;padding:12px;border-radius:8px;font-weight:bold}
                footer{margin-top:24px;color:#667788;font-size:12px}</style><main>
                <div class="tag">FIXIT • PART PASSPORT</div><h1>""")
                .append(escape(b.productName())).append("</h1><p>Batch ")
                .append(escape(b.batchCode())).append("</p>");
        if (b.blocked()) html.append("<p class='warning'>BLOCKED / QUARANTINED — DO NOT INSTALL OR USE THIS BATCH.</p>");
        else if (data.tests().stream().anyMatch(t -> t.status() == PartTest.Status.FAIL))
            html.append("<p class='warning'>A FAILED TEST IS RECORDED FOR THIS BATCH — DO NOT INSTALL OR USE.</p>");
        html.append("<dl><dt>Source</dt><dd>")
                .append(b.sourceType()).append("</dd><dt>Quality grade</dt><dd>")
                .append(b.qualityTier()).append("</dd><dt>Warranty</dt><dd>")
                .append(b.warrantyDays()).append(" days</dd><dt>Source evidence</dt><dd>")
                .append(b.sourceEvidenceReference().isBlank() ? "Not provided" : "Reference recorded (details kept private)")
                .append("</dd></dl><h2>Recorded tests</h2><ul>");
        if (data.tests().isEmpty()) html.append("<li>Not tested / no test records available</li>");
        for (PartTest t : data.tests()) html.append("<li><b>").append(escape(t.testType())).append("</b> — ")
                .append(t.status()).append("<br>Expected: ").append(escape(t.expectedCriteria()))
                .append("<br>Measured: ").append(escape(t.measuredValue().isBlank() ? "Not recorded" : t.measuredValue() + " " + t.unit()))
                .append("<br>Recorded: ").append(t.testedAt()).append("</li>");
        html.append("</ul><footer>Test records reflect information entered into FixIT. A recorded PASS is not a guarantee of future performance. No customer identity or repair notes are published.</footer></main></html>");
        send(exchange, 200, html.toString());
    }
    private static String escape(String s) {
        return s == null ? "" : s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");
    }
    private static void send(HttpExchange ex, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        ex.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(status, bytes.length);
        try (var out = ex.getResponseBody()) { out.write(bytes); }
    }
}