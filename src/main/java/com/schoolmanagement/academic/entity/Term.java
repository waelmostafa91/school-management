package com.schoolmanagement.academic.entity;

import com.schoolmanagement.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDate;
import java.util.UUID;

/**
 * A term (for example {@code Term 1}) within a single academic year. Terms
 * divide the school year into assessment periods and are scoped to exactly one
 * academic year via the {@code academic_year_id} foreign key.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(
        name = "term",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_term_year_name", columnNames = {"academic_year_id", "name"}),
                @UniqueConstraint(name = "uq_term_year_order", columnNames = {"academic_year_id", "term_order"})
        }
)
@SQLRestriction("deleted_at is null")
public class Term extends AuditableEntity {

    @Column(name = "academic_year_id", nullable = false, updatable = false)
    private UUID academicYearId;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "term_order", nullable = false)
    private int order;
}
