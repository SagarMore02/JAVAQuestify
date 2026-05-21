package com.questify.controller;

import com.questify.dto.request.*;
import com.questify.dto.response.MessageResponse;
import com.questify.dto.response.QuestionEditResponse;
import com.questify.entity.Exam;
import com.questify.entity.Question;
import com.questify.enums.AnswerOption;
import com.questify.exception.BadRequestException;
import com.questify.service.ExamService;
import com.questify.service.QuestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;
    private final ExamService examService;

    @PostMapping("/addQuestion")
    public ResponseEntity<Map<String, Object>> addQuestion(@Valid @RequestBody AddQuestionRequest request) {
        Exam exam = examService.findById(request.getExamId());
        int currentTotal = examService.sumQuestionMarks(exam.getExamID());
        int newTotal = currentTotal + request.getQuestionMarks();

        if (newTotal > exam.getTotalMarks()) {
            throw new BadRequestException("Adding this question would exceed total marks.");
        }

        Question q = new Question();
        q.setExamID(request.getExamId());
        q.setQuestion(request.getQuestion());
        q.setQuestionMarks(request.getQuestionMarks());
        q.setQuestiontype("MCQ");

        List<String> opts = request.getOptions();
        q.setOptionA(getOpt(opts, 0));
        q.setOptionB(getOpt(opts, 1));
        q.setOptionC(getOpt(opts, 2));
        q.setOptionD(getOpt(opts, 3));
        q.setOptionE(getOpt(opts, 4));
        q.setOptionF(getOpt(opts, 5));
        q.setAnswerKey(AnswerOption.valueOf(request.getCorrectOpt()));

        questionService.save(q);

        boolean triggerSetTest = (newTotal == exam.getTotalMarks());
        return ResponseEntity.ok(Map.of(
                "message", "Question added successfully!",
                "triggerSetTest", triggerSetTest
        ));
    }

    @PostMapping("/updateQuestion")
    public ResponseEntity<Map<String, Object>> updateQuestion(@Valid @RequestBody UpdateQuestionRequest request) {
        Exam exam = examService.findById(request.getExamId());

        Question existing = null;
        try {
            existing = questionService.findById(request.getQuestionId());
        } catch (Exception ignored) {}

        Question q;
        if (existing == null) {
            q = new Question();
            q.setExamID(request.getExamId());
            q.setQuestiontype("MCQ");
        } else {
            q = existing;
        }

        q.setQuestion(request.getUpdatedQuestion());
        q.setQuestionMarks(request.getTotalMarks());
        List<String> opts = request.getOptions();
        if (opts != null) {
            q.setOptionA(getOpt(opts, 0));
            q.setOptionB(getOpt(opts, 1));
            q.setOptionC(getOpt(opts, 2));
            q.setOptionD(getOpt(opts, 3));
            q.setOptionE(getOpt(opts, 4));
            q.setOptionF(getOpt(opts, 5));
        }
        q.setAnswerKey(AnswerOption.valueOf(request.getCorrectOption()));
        questionService.save(q);

        int newTotal = examService.sumQuestionMarks(exam.getExamID());
        // Update exam total marks to reflect question sum
        exam.setTotalMarks(newTotal);
        examService.save(exam);

        String msg = (newTotal == exam.getTotalMarks()) ? "Cool" : "NotCool";
        return ResponseEntity.ok(Map.of(
                "message", msg,
                "totmks", newTotal,
                "passingMarks", exam.getPassingMarks()
        ));
    }

    @PostMapping("/deleteQuestion")
    public ResponseEntity<MessageResponse> deleteQuestion(@Valid @RequestBody DeleteQuestionRequest request) {
        questionService.delete(request.getQuestionId());
        return ResponseEntity.ok(new MessageResponse("Question deleted successfully"));
    }

    @PostMapping("/get-my-questions")
    public ResponseEntity<Map<String, Object>> getMyQuestions(@RequestBody Map<String, Long> body) {
        Long examId = body.get("examId");
        Exam exam = examService.findById(examId);
        List<Question> questions = questionService.findByExamId(examId);

        if (questions.isEmpty()) {
            throw new BadRequestException("No questions found for this exam.");
        }

        List<QuestionEditResponse> qList = questions.stream().map(q -> QuestionEditResponse.builder()
                .id(q.getQuestionID())
                .question(q.getQuestion())
                .answer(q.getAnswerKey() != null ? q.getAnswerKey().name() : null)
                .options(Arrays.asList(q.getOptionA(), q.getOptionB(), q.getOptionC(),
                        q.getOptionD(), q.getOptionE(), q.getOptionF()))
                .totalMarks(q.getQuestionMarks())
                .build()
        ).toList();

        return ResponseEntity.ok(Map.of(
                "examId", examId,
                "questions", qList,
                "exam_end_time", exam.getExamEndTime() != null ? exam.getExamEndTime().toString() : ""
        ));
    }

    @PostMapping("/updatePassingMarks")
    public ResponseEntity<MessageResponse> updatePassingMarks(@Valid @RequestBody UpdatePassingMarksRequest request) {
        questionService.updatePassingMarks(request.getExamId(), request.getPassingMarks());
        return ResponseEntity.ok(new MessageResponse("Passing marks updated successfully!"));
    }

    private String getOpt(List<String> opts, int i) {
        return (opts != null && i < opts.size()) ? opts.get(i) : null;
    }
}
