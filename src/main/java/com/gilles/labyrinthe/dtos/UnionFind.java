package com.gilles.labyrinthe.dtos;

import com.gilles.labyrinthe.labyrinthe.entities.LabyrintheTile;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
public class UnionFind {
    private Map<LabyrintheTile, LabyrintheTile> parent = new HashMap<>();

    public void makeSet(LabyrintheTile x) {
        parent.put(x, x);
    }

    public LabyrintheTile find(LabyrintheTile tile) {
        if (parent.get(tile) != tile) {
            parent.put(tile, find(parent.get(tile))); // compression de chemin
        }
        return parent.get(tile);
    }

    public void union(LabyrintheTile x, LabyrintheTile y) {
        LabyrintheTile rootX = find(x);
        LabyrintheTile rootY = find(y);
        if (rootX != rootY) {
            parent.put(rootX, rootY);
        }
    }
}
