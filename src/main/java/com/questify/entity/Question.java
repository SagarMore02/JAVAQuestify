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
    name = "question_master",
    uniqueConstraints = @UniqueConstraint(columnNames = {"questionID", "examID"})
)
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "questionID")
    private Long questionID;

    @Column(name = "examID")
    private Long examID;

    @Column(name = "questiontype")
    private String questiontype;

    @Column(name = "question", length = 70)
    private String question;

    @Column(name = "optionA", length = 40)
    private String optionA;

    @Column(name = "optionB", length = 40)
    private String optionB;

    @Column(name = "optionC", length = 40)
    private String optionC;

    @Column(name = "optionD", length = 40)
    private String optionD;

    @Column(name = "optionE", length = 40)
    private String optionE;

    @Column(name = "optionF", length = 40)
    private String optionF;

    @Enumerated(EnumType.STRING)
    @Column(name = "answer_key")
    private AnswerOption answerKey;

    @Column(name = "question_marks")
    private Integer questionMarks;

    @Column(name = "timestamp", insertable = false, updatable = false)
    private LocalDateTime timestamp;
}
