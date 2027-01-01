package il.home.salon;

import static il.home.salon.All.eq;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

final class WebTest {
    private WebTest() {}

    static void run() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            server.createContext("/", e -> {
                String path = e.getRequestURI().getPath();
                byte[] b = "שלום".getBytes(StandardCharsets.UTF_8);
                if (path.equals("/moved")) e.getResponseHeaders().add("Location", "/good");
                e.sendResponseHeaders(path.equals("/good") ? 200 : path.equals("/moved") ? 302 : 404, b.length);
                e.getResponseBody().write(b);
                e.close();
            });
            server.start();
            try {
                String at = "http://127.0.0.1:" + server.getAddress().getPort();
                eq("text", "שלום", read(at + "/good", 100));
                eq("missing", "status 404", read(at + "/none", 100));
                eq("sent elsewhere", "status 302", read(at + "/moved", 100));
                eq("too long", "reply too long", read(at + "/good", 7));
            } finally {
                server.stop(0);
            }
        } catch (IOException e) {
            eq("server", null, e);
        }
    }

    private static String read(String url, int longest) {
        try {
            return new Web().read(url, longest);
        } catch (IOException e) {
            return e.getMessage();
        }
    }
}
