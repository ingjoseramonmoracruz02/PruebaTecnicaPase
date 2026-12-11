package com.ramon.ordenes.entities;

import com.ramon.commons.enums.FileType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ASSIGNMENT_FILES")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignmentFile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "ID", length = 36, nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ASSIGNMENT_ID", nullable = false)
    private OrderAssignment assignment;

    @Enumerated(EnumType.STRING)
    @Column(name = "FILE_TYPE", length = 10, nullable = false)
    private FileType fileType;

    @Column(name = "ORIGINAL_NAME", length = 255, nullable = false)
    private String originalName;

    @Column(name = "CONTENT_TYPE", length = 100, nullable = false)
    private String contentType;

    @Column(name = "STORAGE_PATH", length = 500, nullable = false)
    private String storagePath;

    @Column(name = "SIZE_BYTES", nullable = false)
    private long sizeBytes;

    @CreationTimestamp
    @Column(name = "UPLOADED_AT", nullable = false, updatable = false)
    private LocalDateTime uploadedAt;
}