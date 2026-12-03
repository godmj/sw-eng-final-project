package game;

import api.Combatant;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Random;

/**
 * 사람 입력 없이 한 판을 자동으로 돌려서 docs/replay-data.js 로 저장한다.
 * 저장한 뒤 docs/replay.html 을 브라우저로 열면 전투를 그래픽으로 볼 수 있다. (프리뷰용)
 * 사용: java -cp out game.ReplayMain [시드] [저장경로]
 */
public class ReplayMain {

    public static void main(String[] args) throws IOException {
        long seed = args.length > 0 ? Long.parseLong(args[0]) : 42;
        String path = args.length > 1 ? args[1] : "docs/replay-data.js";
        Random random = new Random(seed);

        List<Combatant> players = Setup.party();
        ReplayRecorder recorder = new ReplayRecorder(players);
        ActionChooser enemyAi = new SimpleEnemyAI(random);
        ActionChooser party = new AutoPlayer(random);   // 프리뷰용: 힐·버프·스킬을 골고루 쓰는 자동 플레이
        boolean cleared = new Game(players, Setup.stages(), party, enemyAi, recorder, random).run();

        Files.write(Paths.get(path), recorder.toScript(seed).getBytes(StandardCharsets.UTF_8));
        System.out.println("저장 완료: " + path + " (시드 " + seed + ", " + (cleared ? "클리어" : "패배") + ")");
    }
}
