package game;

import api.ActionResult;
import api.Combatant;
import api.StatusEffect;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * 전투 진행을 화면에 그리는 대신 JSON 이벤트 목록으로 기록한다.
 * 기록은 docs/replay.html 에서 그래픽으로 볼 수 있고, 웹 서버(WebServer)는 이 기록을 실시간으로 내려보낸다.
 * 이벤트마다 파티·적의 HP 상태를 함께 저장한다. 게임 스레드와 서버 스레드가 같이 쓰므로 동기화한다.
 */
public class ReplayRecorder extends ConsolePrinter {

    private final List<Combatant> players;
    private List<Combatant> enemies = new ArrayList<>();
    private final List<String> events = new ArrayList<>();

    public ReplayRecorder(List<Combatant> players) {
        super(new PrintStream(OutputStream.nullOutputStream()));
        this.players = players;
    }

    private synchronized void add(String body) {
        events.add("{" + body + ",\"state\":" + state() + "}");
    }

    private String state() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Combatant c : players) { sb.append(first ? "" : ",").append(snap(c, "P")); first = false; }
        for (Combatant c : enemies) { sb.append(first ? "" : ",").append(snap(c, "E")); first = false; }
        return sb.append("]").toString();
    }

    private static String snap(Combatant c, String side) {
        return "{\"name\":" + q(c.getName()) + ",\"side\":\"" + side + "\",\"hp\":" + c.getHp()
                + ",\"max\":" + c.getMaxHp() + ",\"alive\":" + c.isAlive() + "}";
    }

    static String q(String s) {
        if (s == null) return "null";
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    @Override
    public void printStageStart(int stage, int total, List<Combatant> enemies) {
        this.enemies = enemies;
        add("\"type\":\"stage\",\"stage\":" + stage + ",\"total\":" + total);
    }

    @Override
    public void printMessage(String msg) {
        // 별도 이벤트가 있어서 문구는 기록하지 않는다.
    }

    @Override
    public void printGameEnd(boolean cleared) {
        add("\"type\":\"gameover\",\"cleared\":" + cleared);
    }

    @Override
    public void onRoundStart(int round) {
        add("\"type\":\"round\",\"round\":" + round);
    }

    @Override
    public void onTurnStart(Combatant actor) {
        add("\"type\":\"turn\",\"actor\":" + q(actor.getName()));
    }

    @Override
    public void onAction(ActionResult r) {
        String eff = r.getAppliedEffect() == null ? "null" : q(r.getAppliedEffect().getName());
        add("\"type\":\"action\",\"actor\":" + q(r.getActorName()) + ",\"target\":" + q(r.getTargetName())
                + ",\"action\":" + q(r.getActionName()) + ",\"amount\":" + r.getAmount()
                + ",\"heal\":" + r.isHeal() + ",\"hit\":" + r.isHit() + ",\"crit\":" + r.isCritical()
                + ",\"effect\":" + eff);
    }

    @Override
    public void onEffectDamage(Combatant victim, StatusEffect effect, int dealt) {
        add("\"type\":\"effect\",\"target\":" + q(victim.getName()) + ",\"effect\":" + q(effect.getName())
                + ",\"amount\":" + dealt);
    }

    @Override
    public void onEffectExpired(Combatant owner, StatusEffect effect) {
        add("\"type\":\"expire\",\"target\":" + q(owner.getName()) + ",\"effect\":" + q(effect.getName()));
    }

    @Override
    public void onDeath(Combatant dead) {
        add("\"type\":\"death\",\"target\":" + q(dead.getName()));
    }

    @Override
    public void onBattleEnd(BattleOutcome outcome, int rounds) {
        add("\"type\":\"end\",\"outcome\":\"" + outcome + "\",\"rounds\":" + rounds);
    }

    /** since번째 이후 이벤트를 JSON 조각("events":[...],"next":N)으로 돌려준다. */
    public synchronized String pollJson(int since) {
        StringBuilder sb = new StringBuilder("\"events\":[");
        for (int i = Math.max(0, since); i < events.size(); i++) {
            if (i > since) sb.append(",");
            sb.append(events.get(i));
        }
        return sb.append("],\"next\":").append(events.size()).toString();
    }

    /** 브라우저에서 <script src>로 바로 읽을 수 있는 JS 형태로 내보낸다. */
    public synchronized String toScript(long seed) {
        return "window.REPLAY = {\"seed\":" + seed + ",\"events\":[\n" + String.join(",\n", events) + "\n]};\n";
    }
}
