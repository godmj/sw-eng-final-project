package game;

import api.Combatant;

import java.io.PrintStream;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * 콘솔 게임 실행 진입점. 파티(전사·궁수·사제)가 고블린 → 강한 고블린 → 드래곤 순으로 싸운다.
 * 시드를 인자로 주면 같은 난수로 재현할 수 있다. (예: java game.Main 42)
 */
public class Main {

    public static void main(String[] args) {
        long seed = args.length > 0 ? Long.parseLong(args[0]) : System.nanoTime();
        Random random = new Random(seed);
        PrintStream out = System.out;

        List<Combatant> players = Setup.party();
        ConsolePrinter printer = new ConsolePrinter(out);
        ActionChooser playerChooser = new ConsoleChooser(new Scanner(System.in), out);
        ActionChooser enemyChooser = new SimpleEnemyAI(random);

        new Game(players, Setup.stages(), playerChooser, enemyChooser, printer, random).run();
    }
}
