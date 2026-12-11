package com.ramon.conductores.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Entity
@Table(name = "DRIVERS")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "ID", length = 36, nullable = false, updatable = false)
    private UUID id;

    @Column(name = "NAME", length = 100, nullable = false)
    private String name;

    @Column(name = "LICENSE_NUMBER", length = 50, nullable = false, unique = true)
    private String licenseNumber;

    @Builder.Default
    @Column(name = "ACTIVE", nullable = false)
    private boolean active = true;
}