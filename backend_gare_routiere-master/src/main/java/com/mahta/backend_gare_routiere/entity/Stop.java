package com.mahta.backend_gare_routiere.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "stops")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Stop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String city;

    private int orderIndex;

    private LocalDateTime scheduledTime;

    private LocalDateTime actualTime;

    @ManyToOne
    @JoinColumn(name = "trip_id")
    private Trip trip;
}