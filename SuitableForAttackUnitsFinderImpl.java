package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {
    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> targets = new ArrayList<>();
        int direction = isLeftArmyTarget ? -1 : 1;
        for (List<Unit> row : unitsByRow) {
            var occupied = new HashSet<Integer>();
            for (Unit unit : row) {
                if (unit != null && unit.isAlive()) occupied.add(unit.getyCoordinate());
            }
            for (Unit unit : row) {
                if (unit != null && unit.isAlive()
                        && !occupied.contains(unit.getyCoordinate() + direction)) {
                    targets.add(unit);
                }
            }
        }
        return targets;
    }
}
