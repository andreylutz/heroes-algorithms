package com.heroes_task.programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Set<Integer>> occupiedYByRow = new ArrayList<>();
        for (List<Unit> row : unitsByRow) {
            Set<Integer> occupiedY = new HashSet<>();
            for (Unit unit : row) {
                if (unit.isAlive()) {
                    occupiedY.add(unit.getyCoordinate());
                }
            }
            occupiedYByRow.add(occupiedY);
        }

        List<Unit> suitableUnits = new ArrayList<>();
        // Ряды идут по x: у левой армии сосед справа, у правой — слева.
        int neighborOffset = isLeftArmyTarget ? 1 : -1;

        for (int rowIndex = 0; rowIndex < unitsByRow.size(); rowIndex++) {
            int neighborRowIndex = rowIndex + neighborOffset;
            Set<Integer> blockingY = Set.of();
            if (neighborRowIndex >= 0 && neighborRowIndex < unitsByRow.size()) {
                blockingY = occupiedYByRow.get(neighborRowIndex);
            }

            for (Unit unit : unitsByRow.get(rowIndex)) {
                if (unit.isAlive() && !blockingY.contains(unit.getyCoordinate())) {
                    suitableUnits.add(unit);
                }
            }
        }
        return suitableUnits;
    }
}
