package com.coworkhub.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "equipment")
@Getter
@Setter
@NoArgsConstructor
public class Equipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80) // RN-11
    private String name;

    // Lado inverso del N ↔ N: el dueño es Room.equipment
    @ManyToMany(mappedBy = "equipment", fetch = FetchType.LAZY)
    private Set<Room> rooms = new HashSet<>();
}