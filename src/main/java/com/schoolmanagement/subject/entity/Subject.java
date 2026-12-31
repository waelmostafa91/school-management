package com.schoolmanagement.subject.entity;

import com.schoolmanagement.common.entity.AuditableEntity;
import com.schoolmanagement.gradelevel.entity.GradeLevel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLRestriction;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * A teachable subject (for example Mathematics, English, Science, Arabic) assigned
 * to one or more {@link GradeLevel}s.
 */
@Entity
@Table(
        name = "subject",
        uniqueConstraints = @UniqueConstraint(name = "uq_subject_code", columnNames = "code")
)
@SQLRestriction("deleted_at is null")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Subject extends AuditableEntity {

    @Column(name = "code", nullable = false, length = 10)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @ManyToMany
    @JoinTable(
            name = "subject_grade_level",
            joinColumns = @JoinColumn(name = "subject_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "grade_level_id", referencedColumnName = "id")
    )
    private Set<GradeLevel> gradeLevels = new HashSet<>();

    public Subject(UUID id, String code, String name) {
        this.id = id;
        this.code = code;
        this.name = name;
    }
}
