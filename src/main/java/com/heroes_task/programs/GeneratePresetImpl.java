package com.heroes_task.programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GeneratePresetImpl implements GeneratePreset {
    private static final int MAX_UNITS_PER_TYPE = 11;
    private static final int DEPLOYMENT_WIDTH = 3;
    private static final int FIELD_HEIGHT = 21;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> sortedTypes = new ArrayList<>(unitList);
        sortedTypes.sort(this::compareByEfficiency);

        List<Unit> units = new ArrayList<>();
        Map<String, Integer> countsByType = new HashMap<>();
        int totalPoints = 0;

        for (Unit template : sortedTypes) {
            int count = countsByType.getOrDefault(template.getUnitType(), 0);
            while (count < MAX_UNITS_PER_TYPE
                    && template.getCost() <= maxPoints - totalPoints
                    && units.size() < DEPLOYMENT_WIDTH * FIELD_HEIGHT) {
                Unit unit = createUnit(template, units.size());
                units.add(unit);
                totalPoints += unit.getCost();
                count++;
            }
            countsByType.put(template.getUnitType(), count);
        }

        Army army = new Army(units);
        army.setPoints(totalPoints);
        return army;
    }

    private int compareByEfficiency(Unit first, Unit second) {
        // Сравниваем отношения без деления и округления.
        int attackOrder = Long.compare(
                (long) second.getBaseAttack() * first.getCost(),
                (long) first.getBaseAttack() * second.getCost());
        if (attackOrder != 0) {
            return attackOrder;
        }
        return Long.compare(
                (long) second.getHealth() * first.getCost(),
                (long) first.getHealth() * second.getCost());
    }

    private Unit createUnit(Unit template, int position) {
        return new Unit(
                template.getName() + " " + (position + 1),
                template.getUnitType(),
                template.getHealth(),
                template.getBaseAttack(),
                template.getCost(),
                template.getAttackType(),
                new HashMap<>(template.getAttackBonuses()),
                new HashMap<>(template.getDefenceBonuses()),
                position % DEPLOYMENT_WIDTH,
                position / DEPLOYMENT_WIDTH);
    }
}
