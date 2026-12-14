package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

public class GeneratePresetImpl implements GeneratePreset {
    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> types = new ArrayList<>(unitList);
        types.removeIf(unit -> unit.getCost() <= 0);
        types.sort(Comparator.comparingDouble((Unit u) -> (double) u.getBaseAttack() / u.getCost())
                .thenComparingDouble(u -> (double) u.getHealth() / u.getCost()).reversed());
        var counts = new HashMap<String, Integer>();
        List<Unit> units = new ArrayList<>();
        int remaining = maxPoints;
        for (Unit type : types) {
            int existing = counts.getOrDefault(type.getUnitType(), 0);
            int count = Math.min(11 - existing, Math.min(63 - units.size(), remaining / type.getCost()));
            for (int i = 0; i < count; i++) {
                int position = units.size();
                units.add(new Unit(type.getUnitType() + " " + (existing + i + 1),
                        type.getUnitType(), type.getHealth(), type.getBaseAttack(), type.getCost(),
                        type.getAttackType(), type.getAttackBonuses(), type.getDefenceBonuses(),
                        position / 21, position % 21));
                remaining -= type.getCost();
            }
            counts.put(type.getUnitType(), existing + count);
        }
        Army army = new Army(units);
        army.setPoints(maxPoints - remaining);
        return army;
    }
}
