package game;

import api.Combatant;
import characters.Archer;
import characters.Dragon;
import characters.Goblin;
import characters.Priest;
import characters.Warrior;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 사람 입력 없이 한 판을 자동으로 돌려서 docs/replay-data.js 로 저장한다.
 * 저장한 뒤 docs/replay.html 을 브라우저로 열면 전투를 그래픽으로 볼 수 있다.
 * 사용: java -cp out game.ReplayMain [시드] [저장경로]
 */
public class ReplayMain {

    public static void main(String[] args) throws IOException {
        long seed = args.length > 0 ? Long.parseLong(args[0]) : 42;
        String path = args.length > 1 ? args[1] : "docs/replay-data.js";
        Random random = new Random(seed);

        List<Combatant> players = new ArrayList<>();
        players.add(new Warrior());
        players.add(new Archer());
        players.add(new Priest());

        List<List<Combatant>> stages = new ArrayList<>();
        stages.add(one(new Goblin(150, 12, 12)));
        stages.add(one(new Goblin(300, 18, 12)));
        stages.add(one(new Dragon()));

        ReplayRecorder recorder = new ReplayRecorder(players);
        ActionChooser auto = new SimpleEnemyAI(random);   // 플레이어도 자동 선택(스킬 있으면 스킬, 없으면 공격)
        boolean cleared = new Game(players, stages, auto, auto, recorder, random).run();

        Files.write(Paths.get(path), recorder.toScript(seed).getBytes(StandardCharsets.UTF_8));
        System.out.println("저장 완료: " + path + " (시드 " + seed + ", " + (cleared ? "클리어" : "패배") + ")");
    }

    private static List<Combatant> one(Combatant c) {
        List<Combatant> list = new ArrayList<>();
        list.add(c);
        return list;
    }
}
