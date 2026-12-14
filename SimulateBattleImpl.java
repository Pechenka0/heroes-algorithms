package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog = (unit, target) ->
            System.out.printf("%s → %s%n", unit.getName(), target == null ? "—" : target.getName());

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        var order = Comparator.comparingInt(Unit::getBaseAttack).reversed();
        List<Unit> player = playerArmy.getUnits().stream().sorted(order).toList();
        List<Unit> computer = computerArmy.getUnits().stream().sorted(order).toList();
        while (player.stream().anyMatch(Unit::isAlive) && computer.stream().anyMatch(Unit::isAlive)) {
            var playerTurns = new ArrayDeque<>(player.stream().filter(Unit::isAlive).toList());
            var computerTurns = new ArrayDeque<>(computer.stream().filter(Unit::isAlive).toList());
            boolean changed = false;
            while (!playerTurns.isEmpty() || !computerTurns.isEmpty()) {
                changed |= takeTurn(playerTurns);
                if (computer.stream().noneMatch(Unit::isAlive)) return;
                changed |= takeTurn(computerTurns);
                if (player.stream().noneMatch(Unit::isAlive)) return;
            }
            if (!changed) return;
        }
    }

    private boolean takeTurn(ArrayDeque<Unit> turns) throws InterruptedException {
        while (!turns.isEmpty()) {
            Unit unit = turns.remove();
            if (!unit.isAlive() || unit.getProgram() == null) continue;
            Unit target = unit.getProgram().attack();
            printBattleLog.printBattleLog(unit, target);
            return target != null;
        }
        return false;
    }
}
