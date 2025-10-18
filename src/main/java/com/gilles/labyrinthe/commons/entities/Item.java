package com.gilles.labyrinthe.commons.entities;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.MappedSuperclass;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@MappedSuperclass
public class Item extends BaseEntity {
    @Column(name = "pos_col")
    private int col;
    @Column(name = "pos_row")
    private int row;

    @Column(name = "resource_type")
    @Enumerated(EnumType.STRING)
    private ResourceType type;


    @Getter
    @AllArgsConstructor
    public enum ResourceType {
        CHEESE("CHEESE"),
        WATER("WATER");
        private final String value;

        public static ResourceType fromValue(String value) {
            for (ResourceType resourceType : ResourceType.values()) {
                if (resourceType.getValue().equals(value)) {
                    return resourceType;
                }
            }
            return null;
        }

        @Override
        public String toString() {
            return value;
        }

    }

}
