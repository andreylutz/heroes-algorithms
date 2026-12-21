package com.heroes_task.programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int startCell = toCellIndex(attackUnit.getxCoordinate(), attackUnit.getyCoordinate());
        int targetCell = toCellIndex(targetUnit.getxCoordinate(), targetUnit.getyCoordinate());

        boolean[] blocked = buildBlockedCells(existingUnitList);
        // Начало и цель допустимы, даже если они есть в existingUnitList.
        blocked[startCell] = false;
        blocked[targetCell] = false;

        // -1 означает, что клетка ещё не попала в очередь.
        int[] previous = new int[WIDTH * HEIGHT];
        Arrays.fill(previous, -1);
        previous[startCell] = startCell;

        int[] queue = new int[WIDTH * HEIGHT];
        int head = 0;
        int tail = 0;
        queue[tail++] = startCell;

        while (head < tail) {
            int currentCell = queue[head++];
            if (currentCell == targetCell) {
                return restorePath(startCell, targetCell, previous);
            }
            int x = currentCell % WIDTH;
            int y = currentCell / WIDTH;

            for (int dy = -1; dy <= 1; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    if (dx == 0 && dy == 0) {
                        continue;
                    }
                    int nextX = x + dx;
                    int nextY = y + dy;
                    if (!isInsideField(nextX, nextY)) {
                        continue;
                    }
                    int nextCell = toCellIndex(nextX, nextY);
                    if (blocked[nextCell] || previous[nextCell] != -1) {
                        continue;
                    }
                    previous[nextCell] = currentCell;
                    queue[tail++] = nextCell;
                }
            }
        }
        return List.of();
    }

    private boolean[] buildBlockedCells(List<Unit> units) {
        boolean[] blocked = new boolean[WIDTH * HEIGHT];
        for (Unit unit : units) {
            if (unit.isAlive()) {
                blocked[toCellIndex(unit.getxCoordinate(), unit.getyCoordinate())] = true;
            }
        }
        return blocked;
    }

    private boolean isInsideField(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    private int toCellIndex(int x, int y) {
        return y * WIDTH + x;
    }

    private List<Edge> restorePath(int startCell, int targetCell, int[] previous) {
        List<Edge> path = new ArrayList<>();
        int currentCell = targetCell;
        while (currentCell != startCell) {
            path.add(new Edge(currentCell % WIDTH, currentCell / WIDTH));
            currentCell = previous[currentCell];
        }
        path.add(new Edge(startCell % WIDTH, startCell / WIDTH));
        Collections.reverse(path);
        return path;
    }
}
