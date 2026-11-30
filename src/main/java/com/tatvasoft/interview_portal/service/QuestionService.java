package com.tatvasoft.interview_portal.service;

import com.tatvasoft.interview_portal.dto.PageResponse;
import com.tatvasoft.interview_portal.dto.category.CategoryResponse;
import com.tatvasoft.interview_portal.dto.question.QuestionRequest;
import com.tatvasoft.interview_portal.dto.question.QuestionResponse;
import com.tatvasoft.interview_portal.entity.Question;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface QuestionService {

    QuestionResponse addQuestion(QuestionRequest request);

    List<QuestionResponse> getAllQuestions();

    PageResponse<QuestionResponse> getQuestionsPaged(int page, int size, String search, String difficulty, Long categoryId, Boolean isActive);

    List<CategoryResponse> getAllCategories();

    QuestionResponse getQuestion(Long id);

    QuestionResponse updateQuestion(Long id, QuestionRequest request);

    void deleteQuestion(Long id);

    List<Question> uploadExcel(MultipartFile file);

    List<QuestionResponse> recommendQuestions(
            Long candidateId,
            Integer maxMinutes
    );
}