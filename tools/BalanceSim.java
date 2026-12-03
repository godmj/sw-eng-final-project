import api.*;
import game.*;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.*;

/**
 * 밸런스 측정 도구: 자동 플레이(플레이어도 SimpleEnemyAI로 행동)를 N판 돌려 통계를 출력한다.
 * 실행: run-sim.bat (또는 java -cp out BalanceSim) [판 수] [시작 시드]
 * 파티가 고르는 행동은 무작위(스킬이 있으면 섞어 씀)라서 "최소 실력"에 가까운 기준선이다.
 */
public class BalanceSim {

    /** 통계 수집용 출력기: 화면에는 아무것도 찍지 않는다. */
    static class Stats extends ConsolePrinter {
        int stage = 0, stageRounds = 0;
        final Map<String, Integer> actions = new TreeMap<>();
        final int[] stageWins = new int[8], stageTries = new int[8], roundSum = new int[8];
        final int[] stageEndHp = new int[8];
        List<Combatant> party;

        Stats() { super(new PrintStream(OutputStream.nullOutputStream())); }

        @Override public void printStageStart(int s, int total, List<Combatant> e) { stage = s; }
        @Override public void onAction(ActionResult r) {
            actions.merge(r.getActorName() + ":" + r.getActionName(), 1, Integer::sum);
        }
        @Override public void onBattleEnd(BattleOutcome o, int rounds) {
            stageTries[stage]++; roundSum[stage] += rounds;
            if (o == BattleOutcome.PLAYER_WIN) {
                stageWins[stage]++;
                for (Combatant c : party) stageEndHp[stage] += c.getHp();
            }
        }
    }

    public static void main(String[] a) {
        int n = a.length > 0 ? Integer.parseInt(a[0]) : 300;
        int seed0 = a.length > 1 ? Integer.parseInt(a[1]) : 0;
        boolean smart = a.length > 2 && a[2].equals("smart");
        System.out.println("플레이어 방식: " + (smart ? "합리적(힐·버프·스킬 사용)" : "단순(공격 스킬만, 방어·힐·버프 안 씀)"));
        int win = 0;
        Stats st = new Stats();
        for (int s = seed0; s < seed0 + n; s++) {
            Random r = new Random(s);
            List<Combatant> party = Setup.party();
            st.party = party;
            ActionChooser ai = new SimpleEnemyAI(r);
            ActionChooser pl = smart ? new AutoPlayer(r) : ai;
            if (new Game(party, Setup.stages(), pl, ai, st, r).run()) win++;
        }
        System.out.printf("전체 클리어율: %d/%d (%.1f%%)%n", win, n, 100.0 * win / n);
        for (int i = 1; i < st.stageTries.length; i++) {
            if (st.stageTries[i] == 0) continue;
            System.out.printf("스테이지 %d: 도달 %d판, 승리 %d판 (%.1f%%), 평균 %.1f라운드, 승리 시 파티 남은 HP 합 평균 %.0f%n",
                    i, st.stageTries[i], st.stageWins[i], 100.0 * st.stageWins[i] / st.stageTries[i],
                    (double) st.roundSum[i] / st.stageTries[i],
                    st.stageWins[i] == 0 ? 0.0 : (double) st.stageEndHp[i] / st.stageWins[i]);
        }
        System.out.println("행동 사용 횟수(판당 평균):");
        st.actions.forEach((k, v) -> System.out.printf("  %-14s %.1f%n", k, (double) v / n));
        System.out.println("목표 클리어율(제안): 40~60% — 너무 쉬우면 방어·스킬 선택의 의미가 사라진다");
    }
}
