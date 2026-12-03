package game;

import api.Combatant;
import api.SkillInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** 사람이 할 법한 합리적 플레이: 힐·버프를 쓰고, 스킬을 쿨다운마다 쓰고, 위험하면 방어한다. */
public class AutoPlayer implements ActionChooser {
    private final Random rnd;
    public AutoPlayer(Random rnd) { this.rnd = rnd; }

    private static int find(List<SkillInfo> sk, String name) {
        for (int i = 0; i < sk.size(); i++)
            if (sk.get(i).getName().replace(" ", "").equals(name) && sk.get(i).isUsable()) return i;
        return -1;
    }

    private static List<Combatant> alive(List<Combatant> l) {
        List<Combatant> r = new ArrayList<>();
        for (Combatant c : l) if (c.isAlive()) r.add(c);
        return r;
    }

    private static double ratio(Combatant c) { return (double) c.getHp() / c.getMaxHp(); }

    @Override
    public Decision choose(Combatant actor, List<Combatant> allies, List<Combatant> enemies) {
        List<Combatant> foes = alive(enemies);
        List<Combatant> mates = alive(allies);
        Combatant foe = foes.get(0);
        List<SkillInfo> sk = actor.getSkills();
        String n = actor.getName();
        if (n.equals("사제")) {
            Combatant weakest = mates.get(0);
            for (Combatant c : mates) if (ratio(c) < ratio(weakest)) weakest = c;
            int h = find(sk, "힐");
            if (h >= 0 && ratio(weakest) < 0.65) return Decision.skill(h, weakest);
            int db = find(sk, "방어버프");
            if (db >= 0) { for (Combatant c : mates) if (c.getName().equals("전사")) return Decision.skill(db, c); }
            int ab = find(sk, "공격버프");
            if (ab >= 0) { for (Combatant c : mates) if (c.getName().equals("궁수")) return Decision.skill(ab, c); }
            return Decision.attack(foe);
        }
        if (n.equals("전사")) {
            int w = find(sk, "무기막기");
            if (w >= 0 && ratio(actor) < 0.5) return Decision.skill(w, actor);
            int k = find(sk, "강타");
            if (k >= 0) return Decision.skill(k, foe);
            return Decision.attack(foe);
        }
        if (n.equals("궁수")) {
            for (String s2 : new String[]{"조준사격", "독화살", "연사"}) {
                int i = find(sk, s2);
                if (i >= 0) return Decision.skill(i, foe);
            }
            return Decision.attack(foe);
        }
        return Decision.attack(foe);
    }
}
