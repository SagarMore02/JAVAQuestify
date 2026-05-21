package com.questify.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;

@Controller
public class PageController {

    @GetMapping("/")
    public void home(HttpServletResponse resp) throws IOException {
        resp.sendRedirect("/home.html");
    }

    @GetMapping("/t")
    public void home2(HttpServletResponse resp) throws IOException {
        resp.sendRedirect("/home2.html");
    }

    @GetMapping("/admin")
    public void adminLogin(HttpServletResponse resp) throws IOException {
        resp.sendRedirect("/AdminLogin.html");
    }

    @GetMapping("/applicantDash")
    public void applicantDash(HttpServletResponse resp) throws IOException {
        resp.sendRedirect("/ApplicantDash.html");
    }

    @GetMapping("/organ")
    public void organiDash(HttpServletResponse resp) throws IOException {
        resp.sendRedirect("/OrganizerDash.html");
    }

    @GetMapping("/ApproveStudent")
    public void approveStudent(HttpServletResponse resp) throws IOException {
        resp.sendRedirect("/ApproveStudent.html");
    }

    @GetMapping("/generattest")
    public void generateTest(HttpServletResponse resp) throws IOException {
        resp.sendRedirect("/ExamCreation.html");
    }

    @GetMapping("/getApplicantResult")
    public void getApplicantResultPage(HttpServletResponse resp) throws IOException {
        resp.sendRedirect("/ApplicantResults.html");
    }

    @GetMapping("/SetTest")
    public void setTest(HttpServletResponse resp) throws IOException {
        resp.sendRedirect("/SetTest.html");
    }

    @GetMapping("/Exam")
    public void examPage(HttpServletResponse resp) throws IOException {
        resp.sendRedirect("/AppliedExam.html");
    }

    @GetMapping("/api/exam")
    public void examsPage(HttpServletResponse resp) throws IOException {
        resp.sendRedirect("/Exams.html");
    }

    @GetMapping("/api/appgetexam")
    public void applyForExamPage(HttpServletResponse resp) throws IOException {
        resp.sendRedirect("/ApplyforExam.html");
    }

    // start_exam: redirect to exam.html (validation is done via /api/start-exam fetch call)
    @GetMapping("/start_exam")
    public void startExam(@RequestParam(value = "examID", required = false) Long examId,
                          HttpServletResponse resp) throws IOException {
        if (examId != null) {
            resp.sendRedirect("/exam.html?examId=" + examId);
        } else {
            resp.sendRedirect("/exam.html");
        }
    }

    @GetMapping("/UpcomingExam")
    public void upcomingExam(HttpServletResponse resp) throws IOException {
        resp.sendRedirect("/AppliedExam.html");
    }
}
