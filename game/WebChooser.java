package game;

import api.Combatant;
import api.SkillInfo;
import api.TargetType;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * 브라우저에서 들어온 선택을 플레이어 행동으로 바꾼다. (ConsoleChooser의 웹 버전)
 * 엔진은 choose()에서 선택이 올 때까지 기다리고, 브라우저는 prompt()로 지금 고를 수 있는 것을 받아 간다.
 */
public class WebChooser implements ActionChooser {

    private static class Choice {
        final String type;
        final int skill;
        final String target;
        Choice(String type, int skill, String target) {
            this.type = type;
            this.skill = skill;
            this.target = target;
        }
    }

    private final BlockingQueue<Choice> inbox = new LinkedBlockingQueue<>();
    private volatile String prompt;
    private volatile int promptId = 0;

    /** 브라우저가 고를 수 있는 것을 JSON으로. 지금 고를 차례가 아니면 null. */
    public String prompt() {
        return prompt;
    }

    /** 브라우저가 고른 값을 넣는다. id가 지금 질문과 다르면 무시한다. */
    public boolean submit(int id, String type, int skill, String target) {
        if (prompt == null || id != promptId) return false;
        inbox.offer(new Choice(type, skill, target));
        return true;
    }

    @Override
    public Decision choose(Combatant actor, List<Combatant> allies, List<Combatant> enemies) {
        List<Combatant> aliveEnemies = ConsoleChooser.aliveOf(enemies);
        List<Combatant> aliveAllies = ConsoleChooser.aliveOf(allies);
        inbox.clear();
        promptId++;
        prompt = buildPrompt(actor, aliveAllies, aliveEnemies);
        try {
            while (true) {
                Choice c = inbox.take();
                Decision d = toDecision(c, actor, aliveAllies, aliveEnemies);
                if (d != null) {
                    prompt = null;
                    return d;
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            prompt = null;
            throw new IllegalStateException("게임이 중단되었습니다.");
        }
    }

    private String buildPrompt(Combatant actor, List<Combatant> allies, List<Combatant> enemies) {
        StringBuilder sb = new StringBuilder("{\"id\":").append(promptId)
                .append(",\"actor\":").append(ReplayRecorder.q(actor.getName()));
        sb.append(",\"enemies\":").append(names(enemies)).append(",\"allies\":").append(names(allies));
        sb.append(",\"skills\":[");
        List<SkillInfo> skills = actor.getSkills();
        for (int i = 0; i < skills.size(); i++) {
            SkillInfo s = skills.get(i);
            if (i > 0) sb.append(",");
            sb.append("{\"name\":").append(ReplayRecorder.q(s.getName()))
              .append(",\"usable\":").append(s.isUsable())
              .append(",\"target\":\"").append(s.getTargetType()).append("\"}");
        }
        return sb.append("]}").toString();
    }

    private static String names(List<Combatant> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(ReplayRecorder.q(list.get(i).getName()));
        }
        return sb.append("]").toString();
    }

    private static Combatant find(List<Combatant> list, String name) {
        for (Combatant c : list) {
            if (c.getName().equals(name)) return c;
        }
        return null;
    }

    /** 올바른 선택이면 Decision, 아니면 null(다시 기다린다). */
    private static Decision toDecision(Choice c, Combatant actor, List<Combatant> allies, List<Combatant> enemies) {
        if ("defend".equals(c.type)) {
            return Decision.defend();
        }
        if ("attack".equals(c.type)) {
            Combatant t = find(enemies, c.target);
            return t == null ? null : Decision.attack(t);
        }
        if ("skill".equals(c.type)) {
            List<SkillInfo> skills = actor.getSkills();
            if (c.skill < 0 || c.skill >= skills.size() || !skills.get(c.skill).isUsable()) return null;
            TargetType tt = skills.get(c.skill).getTargetType();
            Combatant t;
            if (tt == TargetType.SELF) t = actor;
            else if (tt == TargetType.ALLY) t = find(allies, c.target);
            else t = find(enemies, c.target);
            return t == null ? null : Decision.skill(c.skill, t);
        }
        return null;
    }
}
