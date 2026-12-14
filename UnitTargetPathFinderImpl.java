package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        if (!inside(attackUnit.getxCoordinate(), attackUnit.getyCoordinate())
                || !inside(targetUnit.getxCoordinate(), targetUnit.getyCoordinate())) return List.of();

        int start = index(attackUnit.getxCoordinate(), attackUnit.getyCoordinate());
        int target = index(targetUnit.getxCoordinate(), targetUnit.getyCoordinate());
        boolean[] occupied = new boolean[WIDTH * HEIGHT];
        for (Unit unit : existingUnitList) {
            int x = unit.getxCoordinate();
            int y = unit.getyCoordinate();
            if (unit.isAlive() && inside(x, y)) occupied[index(x, y)] = true;
        }
        occupied[target] = false;
        int[] previous = new int[WIDTH * HEIGHT];
        Arrays.fill(previous, -1);
        previous[start] = start;
        var queue = new ArrayDeque<Integer>();
        queue.add(start);
        while (!queue.isEmpty() && previous[target] == -1) {
            int cell = queue.remove();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    int x = cell / HEIGHT + dx;
                    int y = cell % HEIGHT + dy;
                    if (!inside(x, y)) continue;
                    int next = index(x, y);
                    if (!occupied[next] && previous[next] == -1) {
                        previous[next] = cell;
                        queue.add(next);
                    }
                }
            }
        }
        if (previous[target] == -1) return List.of();
        List<Edge> path = new ArrayList<>();
        for (int cell = target; ; cell = previous[cell]) {
            path.add(new Edge(cell / HEIGHT, cell % HEIGHT));
            if (cell == start) break;
        }
        Collections.reverse(path);
        return path;
    }

    private static boolean inside(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    private static int index(int x, int y) {
        return x * HEIGHT + y;
    }
}
