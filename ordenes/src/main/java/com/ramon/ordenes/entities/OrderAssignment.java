package com.ramon.ordenes.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "ORDER_ASSIGNMENTS")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "ID", length = 36, nullable = false, updatable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ORDER_ID", nullable = false, unique = true)
    private Order order;

    // Sin relación JPA: el conductor vive en otro microservicio
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "DRIVER_ID", length = 36, nullable = false)
    private UUID driverId;

    @CreationTimestamp
    @Column(name = "ASSIGNED_AT", nullable = false, updatable = false)
    private LocalDateTime assignedAt;

    @Builder.Default
    @OneToMany(mappedBy = "assignment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AssignmentFile> files = new ArrayList<>();

    public void agregarArchivo(AssignmentFile archivo) {
        files.add(archivo);
    }
}