package com.midtrans.java;

import com.midtrans.Config;
import com.midtrans.httpclient.IrisApi;
import com.sun.net.httpserver.HttpServer;
import org.json.JSONObject;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("junit5")
public class IrisApiFacilitatorBalanceTest {

    @Test
    void getFacilitatorBalanceRequestsExpectedPath() throws Exception {
        AtomicReference<String> requestPath = new AtomicReference<>();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            requestPath.set(exchange.getRequestURI().getPath());
            byte[] body = "{\"balance\":\"100000.00\"}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.start();
        try {
            String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort() + "/api/v1/";
            Config config = new Config("test-server-key", "test-client-key", false) {
                @Override
                public String getIrisApiURL() {
                    return baseUrl;
                }
            };

            JSONObject result = IrisApi.getFacilitatorBalance("acc123", config);

            assertEquals("100000.00", result.getString("balance"));
            assertEquals("/api/v1/bank_accounts/acc123/balance", requestPath.get());
        } finally {
            server.stop(0);
        }
    }
}
