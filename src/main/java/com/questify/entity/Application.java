package com.questify.entity;

import com.questify.enums.AppStatus;
import com.questify.enums.AttendanceStatus;
import com.questify.enums.FeeStatus;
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
    name = "application_master",
    uniqueConstraints = @UniqueConstraint(columnNames = {"examID", "applicationID"})
)
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PersonalID")
    private Long personalID;

    @Column(name = "applicationID")
    private Long applicationID;

    @Column(name = "examID")
    private Long examID;

    @Column(name = "adhaarcard", length = 14)
    private String adhaarcard;

    @Enumerated(EnumType.STRING)
    @Column(name = "feesstatus")
    private FeeStatus feesstatus;

    @Column(name = "tokenid", length = 30)
    private String tokenid;

    @Enumerated(EnumType.STRING)
    @Column(name = "appstatus")
    private AppStatus appstatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "attendance")
    private AttendanceStatus attendance;

    @Column(name = "marks", columnDefinition = "INT DEFAULT 0")
    private Integer marks;

    @Column(name = "timestamp", insertable = false, updatable = false)
    private LocalDateTime timestamp;
}
