package com.heroes_task.programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class SimulateBattleImpl implements SimulateBattle {
    private static final Comparator<Unit> ATTACK_DESCENDING =
            Comparator.comparingInt(Unit::getBaseAttack).reversed();

    private PrintBattleLog printBattleLog; // Клиент назначает логгер через рефлексию.

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        LinkedHashSet<Unit> playerUnits = getAliveUnits(playerArmy);
        LinkedHashSet<Unit> computerUnits = getAliveUnits(computerArmy);

        while (!playerUnits.isEmpty() && !computerUnits.isEmpty()) {
            playRound(playerUnits, computerUnits);
        }
    }

    private void playRound(Set<Unit> playerUnits, Set<Unit> computerUnits) throws InterruptedException {
        LinkedHashSet<Unit> playerTurns = createTurnOrder(playerUnits);
        LinkedHashSet<Unit> computerTurns = createTurnOrder(computerUnits);

        while (!playerTurns.isEmpty() || !computerTurns.isEmpty()) {
            playTurn(playerTurns, computerUnits, computerTurns);
            if (computerUnits.isEmpty()) {
                return;
            }
            playTurn(computerTurns, playerUnits, playerTurns);
            if (playerUnits.isEmpty()) {
                return;
            }
        }
    }

    private void playTurn(Set<Unit> turns, Set<Unit> enemyUnits, Set<Unit> enemyTurns)
            throws InterruptedException {
        if (turns.isEmpty()) {
            return;
        }
        if (Thread.interrupted()) {
            throw new InterruptedException("Battle interrupted");
        }

        Iterator<Unit> iterator = turns.iterator();
        Unit attacker = iterator.next();
        iterator.remove();

        Unit target = attacker.getProgram().attack();
        printBattleLog.printBattleLog(attacker, target);
        if (target != null && !target.isAlive()) {
            enemyUnits.remove(target);
            enemyTurns.remove(target);
        }
    }

    private LinkedHashSet<Unit> getAliveUnits(Army army) {
        LinkedHashSet<Unit> units = new LinkedHashSet<>();
        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()) {
                units.add(unit);
            }
        }
        return units;
    }

    private LinkedHashSet<Unit> createTurnOrder(Set<Unit> units) {
        List<Unit> sortedUnits = new ArrayList<>(units);
        sortedUnits.sort(ATTACK_DESCENDING);
        // Сохраняем порядок и можем сразу удалить погибшего до его хода.
        return new LinkedHashSet<>(sortedUnits);
    }
}
