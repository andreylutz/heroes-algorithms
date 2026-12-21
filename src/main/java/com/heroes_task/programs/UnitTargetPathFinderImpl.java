package com.heroes_task.programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;
    private static final int[][] DIRECTIONS = {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1}
    };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        for (Unit unit : existingUnitList) {
            if (unit.isAlive()) {
                blocked[unit.getxCoordinate()][unit.getyCoordinate()] = true;
            }
        }
        // Начало и цель допустимы, даже если они есть в existingUnitList.
        blocked[startX][startY] = false;
        blocked[targetX][targetY] = false;

        boolean[][] visited = new boolean[WIDTH][HEIGHT];
        Edge[][] previous = new Edge[WIDTH][HEIGHT];
        Queue<Edge> queue = new ArrayDeque<>();
        queue.add(new Edge(startX, startY));
        visited[startX][startY] = true;

        while (!queue.isEmpty()) {
            Edge current = queue.remove();
            int x = current.getX();
            int y = current.getY();
            if (x == targetX && y == targetY) {
                return restorePath(current, previous);
            }

            for (int[] direction : DIRECTIONS) {
                int nextX = x + direction[0];
                int nextY = y + direction[1];
                if (nextX < 0 || nextX >= WIDTH || nextY < 0 || nextY >= HEIGHT) {
                    continue;
                }
                if (blocked[nextX][nextY] || visited[nextX][nextY]) {
                    continue;
                }
                visited[nextX][nextY] = true;
                previous[nextX][nextY] = current;
                queue.add(new Edge(nextX, nextY));
            }
        }
        return List.of();
    }

    private List<Edge> restorePath(Edge end, Edge[][] previous) {
        List<Edge> path = new ArrayList<>();
        Edge current = end;
        while (current != null) {
            path.add(current);
            current = previous[current.getX()][current.getY()];
        }
        Collections.reverse(path);
        return path;
    }
}
