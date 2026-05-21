package com.questify.entity;

import com.questify.enums.AnswerOption;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
    name = "attempt_master",
    uniqueConstraints = @UniqueConstraint(columnNames = {"examID", "questionID", "applicationID"})
)
public class Attempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "attemptID")
    private Long attemptID;

    @Column(name = "examID")
    private Long examID;

    @Column(name = "questionID")
    private Long questionID;

    @Column(name = "applicationID")
    private Long applicationID;

    @Enumerated(EnumType.STRING)
    @Column(name = "selected_option")
    private AnswerOption selectedOption;

    @Column(name = "timestamp", insertable = false, updatable = false)
    private LocalDateTime timestamp;
}
