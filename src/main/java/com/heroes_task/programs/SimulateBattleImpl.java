package com.heroes_task.programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;

public class SimulateBattleImpl implements SimulateBattle {
    private static final Comparator<Unit> ATTACK_DESCENDING =
            Comparator.comparingInt(Unit::getBaseAttack).reversed();

    private PrintBattleLog printBattleLog; // Клиент назначает логгер через рефлексию.

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        Queue<Unit> playerUnits = getAliveUnits(playerArmy);
        Queue<Unit> computerUnits = getAliveUnits(computerArmy);

        while (!playerUnits.isEmpty() && !computerUnits.isEmpty()) {
            Queue<Unit> playerTurns = createTurnOrder(playerUnits);
            Queue<Unit> computerTurns = createTurnOrder(computerUnits);
            boolean playerTurn = true;

            while (!playerTurns.isEmpty() || !computerTurns.isEmpty()) {
                Queue<Unit> turns = playerTurn ? playerTurns : computerTurns;
                playerTurn = !playerTurn;
                if (!hasLivingUnit(turns)) {
                    continue;
                }

                attack(turns.remove());
                if (!hasLivingUnit(playerUnits) || !hasLivingUnit(computerUnits)) {
                    return;
                }
            }

            playerUnits.removeIf(unit -> !unit.isAlive());
            computerUnits.removeIf(unit -> !unit.isAlive());
        }
    }

    private void attack(Unit attacker) throws InterruptedException {
        if (Thread.interrupted()) {
            throw new InterruptedException("Battle interrupted");
        }
        Unit target = attacker.getProgram().attack();
        printBattleLog.printBattleLog(attacker, target);
    }

    private boolean hasLivingUnit(Queue<Unit> units) {
        // За один удар могут погибнуть несколько бойцов. Достаточно найти первого живого.
        while (!units.isEmpty() && !units.element().isAlive()) {
            units.remove();
        }
        return !units.isEmpty();
    }

    private Queue<Unit> getAliveUnits(Army army) {
        Queue<Unit> units = new ArrayDeque<>();
        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()) {
                units.add(unit);
            }
        }
        return units;
    }

    private Queue<Unit> createTurnOrder(Queue<Unit> units) {
        List<Unit> sortedUnits = new ArrayList<>(units);
        sortedUnits.sort(ATTACK_DESCENDING);
        return new ArrayDeque<>(sortedUnits);
    }
}
