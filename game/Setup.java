package game;

import api.Combatant;
import characters.Archer;
import characters.Dragon;
import characters.Goblin;
import characters.Priest;
import characters.Warrior;

import java.util.ArrayList;
import java.util.List;

/** 파티와 스테이지를 한곳에서 만든다. 캐릭터 생성자가 바뀌면 여기만 고치면 된다. */
public class Setup {

    public static List<Combatant> party() {
        List<Combatant> players = new ArrayList<>();
        players.add(new Warrior());
        players.add(new Archer());
        players.add(new Priest());
        return players;
    }

    public static List<List<Combatant>> stages() {
        List<List<Combatant>> stages = new ArrayList<>();
        stages.add(one(new Goblin(150, 12, 12)));
        stages.add(one(new Goblin(300, 18, 12)));
        stages.add(one(new Dragon()));
        return stages;
    }

    private static List<Combatant> one(Combatant c) {
        List<Combatant> list = new ArrayList<>();
        list.add(c);
        return list;
    }
}
