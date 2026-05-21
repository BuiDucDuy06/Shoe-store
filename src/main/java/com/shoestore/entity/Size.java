package com.shoestore.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "size")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Size {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String value;
}
