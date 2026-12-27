package com.schoolmanagement.people.entity;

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
 * A {@link com.schoolmanagement.people.entity.Teacher} is an employee of the
 * school who teaches subjects, is assigned lessons, receives a Salary, and may
 * take Teacher Leave.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(
        name = "teacher",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_teacher_user", columnNames = "user_id"),
                @UniqueConstraint(name = "uq_teacher_employee_id", columnNames = "employee_id")
        }
)
@SQLRestriction("deleted_at is null")
public class Teacher extends AuditableEntity {

    @Column(name = "user_id", unique = true, nullable = true)
    private UUID userId;

    @Column(name = "employee_id", length = 50)
    private String employeeId;

    @Column(name = "hire_date")
    private LocalDate hireDate;
}
