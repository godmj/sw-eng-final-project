package game;

import api.Combatant;
import characters.Archer;
import characters.Dragon;
import characters.Goblin;
import characters.Priest;
import characters.Warrior;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * 게임 실행 진입점. 파티(전사·궁수·사제)가 고블린 → 강한 고블린 → 드래곤 순으로 싸운다.
 * 시드를 인자로 주면 같은 난수로 재현할 수 있다. (예: java game.Main 42)
 */
public class Main {

    public static void main(String[] args) {
        long seed = args.length > 0 ? Long.parseLong(args[0]) : System.nanoTime();
        Random random = new Random(seed);
        PrintStream out = System.out;

        List<Combatant> players = new ArrayList<>();
        players.add(new Warrior());
        players.add(new Archer());
        players.add(new Priest());

        List<List<Combatant>> stages = new ArrayList<>();
        stages.add(listOf(new Goblin(150, 12, 12)));
        stages.add(listOf(new Goblin(300, 18, 12)));
        stages.add(listOf(new Dragon()));

        ConsolePrinter printer = new ConsolePrinter(out);
        ActionChooser playerChooser = new ConsoleChooser(new Scanner(System.in), out);
        ActionChooser enemyChooser = new SimpleEnemyAI(random);

        new Game(players, stages, playerChooser, enemyChooser, printer, random).run();
    }

    private static List<Combatant> listOf(Combatant c) {
        List<Combatant> list = new ArrayList<>();
        list.add(c);
        return list;
    }
}
