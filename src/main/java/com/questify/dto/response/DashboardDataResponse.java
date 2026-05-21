package com.questify.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardDataResponse {

    private Long totalStudents;
    private Long studentsApplied;
    private Long upcomingExams;
    private Long pendingApprovals;
}
