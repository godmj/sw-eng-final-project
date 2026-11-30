package game;

import api.Combatant;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 브라우저에서 게임을 직접 플레이하는 로컬 서버. 게임 엔진은 그대로 쓰고 입출력만 웹으로 바꾼다.
 * 사용: java -cp out game.WebServer [포트] [docs 폴더]   →  http://localhost:8080
 *
 *  - POST /api/start   새 게임 시작
 *  - GET  /api/poll    새 이벤트와 지금 고를 수 있는 행동을 받아 간다
 *  - POST /api/choose  행동 선택 {"id":..,"type":"attack|defend|skill","skill":0,"target":"이름"}
 */
public class WebServer {

    private static class Session {
        ReplayRecorder recorder;
        WebChooser chooser;
        Thread thread;
        volatile boolean over;
    }

    private static Session current;
    private static Path docs;

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        docs = Paths.get(args.length > 1 ? args[1] : "docs");

        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/api/start", ex -> handle(ex, WebServer::start));
        server.createContext("/api/poll", ex -> handle(ex, WebServer::poll));
        server.createContext("/api/choose", ex -> handle(ex, WebServer::choose));
        server.createContext("/", WebServer::serveFile);
        server.start();
        System.out.println("게임 서버 시작: http://localhost:" + port + "  (끝내려면 Ctrl+C)");
    }

    private interface Handler {
        String run(HttpExchange ex) throws IOException;
    }

    private static void handle(HttpExchange ex, Handler h) throws IOException {
        String body;
        int code = 200;
        try {
            body = h.run(ex);
        } catch (RuntimeException e) {
            code = 500;
            body = "{\"error\":" + ReplayRecorder.q(String.valueOf(e.getMessage())) + "}";
        }
        send(ex, code, "application/json; charset=utf-8", body.getBytes(StandardCharsets.UTF_8));
    }

    private static synchronized String start(HttpExchange ex) {
        if (current != null && current.thread.isAlive()) {
            current.thread.interrupt();
        }
        final Session s = new Session();
        final Random random = new Random();
        final List<Combatant> players = Setup.party();
        s.recorder = new ReplayRecorder(players);
        s.chooser = new WebChooser();
        final ActionChooser enemyAi = new SimpleEnemyAI(random);
        s.thread = new Thread(() -> {
            try {
                new Game(players, Setup.stages(), s.chooser, enemyAi, s.recorder, random).run();
            } catch (RuntimeException e) {
                // 새 게임 시작 등으로 중단된 경우
            } finally {
                s.over = true;
            }
        }, "game");
        s.thread.setDaemon(true);
        current = s;
        s.thread.start();
        return "{\"ok\":true}";
    }

    private static synchronized String poll(HttpExchange ex) {
        Session s = current;
        if (s == null) return "{\"events\":[],\"next\":0,\"prompt\":null,\"over\":true}";
        int since = 0;
        String q = ex.getRequestURI().getQuery();
        if (q != null) {
            Matcher m = Pattern.compile("since=(\\d+)").matcher(q);
            if (m.find()) since = Integer.parseInt(m.group(1));
        }
        // 질문을 먼저 읽는다: 질문이 보이면 그 앞의 이벤트는 이미 모두 기록된 뒤다.
        String prompt = s.chooser.prompt();
        boolean over = s.over;
        String events = s.recorder.pollJson(since);
        return "{" + events + ",\"prompt\":" + (prompt == null ? "null" : prompt) + ",\"over\":" + over + "}";
    }

    private static synchronized String choose(HttpExchange ex) throws IOException {
        Session s = current;
        if (s == null) return "{\"ok\":false}";
        String body = new String(readAll(ex.getRequestBody()), StandardCharsets.UTF_8);
        int id = intOf(body, "id", -1);
        String type = strOf(body, "type");
        int skill = intOf(body, "skill", -1);
        String target = strOf(body, "target");
        boolean ok = type != null && s.chooser.submit(id, type, skill, target);
        return "{\"ok\":" + ok + "}";
    }

    private static int intOf(String json, String key, int def) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*(-?\\d+)").matcher(json);
        return m.find() ? Integer.parseInt(m.group(1)) : def;
    }

    private static String strOf(String json, String key) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(json);
        return m.find() ? m.group(1) : null;
    }

    private static void serveFile(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/") || path.isEmpty()) path = "/replay.html";
        Path file = docs.resolve(path.substring(1)).normalize();
        if (!file.startsWith(docs.normalize()) || !Files.isRegularFile(file)) {
            send(ex, 404, "text/plain; charset=utf-8", "not found".getBytes(StandardCharsets.UTF_8));
            return;
        }
        String type = path.endsWith(".html") ? "text/html; charset=utf-8"
                : path.endsWith(".js") ? "application/javascript; charset=utf-8"
                : path.endsWith(".svg") ? "image/svg+xml"
                : "application/octet-stream";
        send(ex, 200, type, Files.readAllBytes(file));
    }

    private static byte[] readAll(InputStream in) throws IOException {
        return in.readAllBytes();
    }

    private static void send(HttpExchange ex, int code, String type, byte[] data) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(code, data.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(data);
        }
    }
}
