package com.tatvasoft.interview_portal.service.impl;

import com.tatvasoft.interview_portal.dto.PageResponse;
import com.tatvasoft.interview_portal.dto.ai.MultiQuestionEvaluationResult;
import com.tatvasoft.interview_portal.dto.ai.QuestionEvaluationResult;
import com.tatvasoft.interview_portal.dto.candidate.CandidateEvaluationResponse;
import com.tatvasoft.interview_portal.dto.candidate.CandidateRequest;
import com.tatvasoft.interview_portal.dto.candidate.CandidateResponse;
import com.tatvasoft.interview_portal.dto.question.QuestionUploadDto;
import com.tatvasoft.interview_portal.entity.*;
import com.tatvasoft.interview_portal.enums.ActionPerformed;
import com.tatvasoft.interview_portal.exception.ResourceNotFoundException;
import com.tatvasoft.interview_portal.repository.*;
import com.tatvasoft.interview_portal.service.CandidateService;
import com.tatvasoft.interview_portal.util.SecurityUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import static com.tatvasoft.interview_portal.util.ExceptionUtil.buildErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CandidateServiceImpl implements CandidateService {

    private final CandidateRepository candidateRepository;
    private final CandidateHistoryRepository candidateHistoryRepository;
    private final AssessmentRepository assessmentRepository;
    private final UserRepository userRepository;
    private final SubmissionRepository submissionRepository;
    private final QuestionsRepository questionsRepository;
    private final AssessmentQuestionRepository assessmentQuestionRepository;
    private final CandidateSolutionRepository candidateSolutionRepository;
    private final QuestionSolutionRepository questionSolutionRepository;

    public CandidateServiceImpl(CandidateRepository candidateRepository, CandidateHistoryRepository candidateHistoryRepository, UserRepository userRepository, SubmissionRepository submissionRepository, AssessmentRepository assessmentRepository, QuestionsRepository questionsRepository, AssessmentQuestionRepository assessmentQuestionRepository, CandidateSolutionRepository candidateSolutionRepository, QuestionSolutionRepository questionSolutionRepository) {
        this.candidateRepository = candidateRepository;
        this.candidateHistoryRepository = candidateHistoryRepository;
        this.userRepository = userRepository;
        this.submissionRepository = submissionRepository;
        this.assessmentRepository = assessmentRepository;
        this.questionsRepository = questionsRepository;
        this.assessmentQuestionRepository = assessmentQuestionRepository;
        this.candidateSolutionRepository = candidateSolutionRepository;
        this.questionSolutionRepository = questionSolutionRepository;
    }

    @Override
    public CandidateResponse create(CandidateRequest request) {

        if (candidateRepository.existsByEmail(request.getEmail())) {
            buildErrorResponse(
                    HttpStatus.BAD_REQUEST,
                    "Candidate already exists"
            );
        }

        String username = SecurityUtil.getCurrentUsername();

        User currentUser = userRepository.findByUsernameAndIsDeletedFalse(username).orElseThrow(() -> new RuntimeException("Logged in user not found"));

        Candidate candidate = new Candidate();

        candidate.setFirstName(request.getFirstName());
        candidate.setLastName(request.getLastName());
        candidate.setEmail(request.getEmail());
        candidate.setExperience(request.getExperience());
        candidate.setDesignation(request.getDesignation());
        candidate.setIsActive(request.getIsActive());

        candidate.setCreatedAt(LocalDateTime.now());
        candidate.setCreatedBy(currentUser.getId());

        Candidate saved = candidateRepository.save(candidate);

        return map(saved);
    }

    @Override
    public List<CandidateResponse> getAll() {

        return candidateRepository.findAll().stream().map(this::map).collect(Collectors.toList());
    }

    @Override
    public PageResponse<CandidateResponse> getCandidatesPaged(int page, int size, String search) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<Candidate> candidatePage = candidateRepository.findCandidatesPaged(
                search != null && !search.trim().isEmpty() ? search.trim() : null,
                pageable
        );
        List<CandidateResponse> content = candidatePage.getContent().stream()
                .map(this::map)
                .collect(Collectors.toList());
        return PageResponse.from(candidatePage, content);
    }

    @Override
    public CandidateResponse getById(Long id) {

        Candidate candidate = candidateRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Candidate not found"));

        return map(candidate);
    }

    @Override
    public CandidateResponse update(Long id, CandidateRequest request) {

        Candidate candidate = candidateRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Candidate not found"));

        if (candidateRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new RuntimeException("Candidate email already exists");
        }

        String username = SecurityUtil.getCurrentUsername();

        User currentUser = userRepository.findByUsernameAndIsDeletedFalse(username).orElseThrow(() -> new RuntimeException("Logged in user not found"));

        candidate.setFirstName(request.getFirstName());
        candidate.setLastName(request.getLastName());
        candidate.setEmail(request.getEmail());
        candidate.setExperience(request.getExperience());
        candidate.setDesignation(request.getDesignation());
        candidate.setIsActive(request.getIsActive());
        candidate.setUpdatedAt(LocalDateTime.now());
        candidate.setUpdatedBy(currentUser.getId());

        Candidate updated = candidateRepository.save(candidate);

        return map(updated);
    }

    @Override
    @Transactional
    public void delete(Long id, String comment) {

        Candidate candidate = candidateRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Candidate not found"));

        String username = SecurityUtil.getCurrentUsername();
        User currentUser = userRepository.findByUsernameAndIsDeletedFalse(username).orElseThrow(() -> new RuntimeException("Logged in user not found"));

        Assessment latestAssessment = candidate.getAssessments().stream()
                .filter(assessment -> assessment.getCompletedAt() != null)
                .max(Comparator.comparing(Assessment::getCompletedAt))
                .orElse(null);

        Submission submission = null;
        LocalDateTime lastAppearedAt = null;

        if(latestAssessment != null){
            lastAppearedAt = latestAssessment.getCompletedAt();
            submission = latestAssessment.getSubmissions();
        }

        CandidateHistory candidateHistory = CandidateHistory.builder()
                .candidateId(candidate.getId())
                .firstName(candidate.getFirstName())
                .lastName(candidate.getLastName())
                .email(candidate.getEmail())
                .experience(candidate.getExperience())
                .designation(candidate.getDesignation())
                .isActive(candidate.getIsActive())
                .createdAt(candidate.getCreatedAt())
                .createdBy(candidate.getCreatedBy())
                .updatedAt(candidate.getUpdatedAt())
                .updatedBy(candidate.getUpdatedBy())
                .comment(comment)
                .lastAppearedAt(lastAppearedAt)
                .deletedAt(LocalDateTime.now())
                .deletedBy(currentUser.getId())
                .result(submission != null ? submission.getOutput(): null)
                .aiScore(submission != null ? submission.getAiScore(): null)
                .actionPerformed(ActionPerformed.DELETE)
                .build();

        candidateRepository.delete(candidate);
        candidateRepository.flush();

        boolean candidateExists = candidateRepository.existsById(id);

        if (candidateExists) {
            throw new IllegalStateException(
                    "Candidate deletion failed. History was not saved.");
        }
        candidateHistoryRepository.saveAndFlush(candidateHistory);
    }

    private CandidateResponse map(Candidate candidate) {

        return new CandidateResponse(candidate.getId(), candidate.getFirstName(), candidate.getLastName(), candidate.getEmail(), candidate.getExperience(), candidate.getDesignation(), candidate.getIsActive());
    }

    @Override
    public CandidateEvaluationResponse getCandidateEvaluation(Long candidateId) {

        Assessment assessment = assessmentRepository.findByCandidateIdAndIsActiveTrue(candidateId).orElseThrow(() -> new ResourceNotFoundException("Active assessment not found for candidate"));

        CandidateEvaluationResponse response = new CandidateEvaluationResponse();

        response.setAssessmentId(assessment.getId());

        response.setAssessmentTitle(assessment.getTitle());

        Submission submission = submissionRepository.findByAssessmentId(assessment.getId()).orElse(null);

        if (submission != null) {

            response.setIsEvaluated(true);

            response.setEvaluation(buildEvaluationResult(assessment.getId()));

            return response;
        }

        response.setIsEvaluated(false);

        List<QuestionUploadDto> questions = loadQuestions((Math.toIntExact(assessment.getId())));

        response.setQuestions(questions);

        return response;
    }

    private MultiQuestionEvaluationResult buildEvaluationResult(Long assessmentId) {

        MultiQuestionEvaluationResult result = new MultiQuestionEvaluationResult();

        Submission submission = submissionRepository.findByAssessmentId(assessmentId).orElse(null);

        List<CandidateSolution> solutions = candidateSolutionRepository.findBySubmissionId(submission.getId());

        List<QuestionEvaluationResult> evaluations = new ArrayList<>();

        int questionNumber = 1;

        for (CandidateSolution s : solutions) {

            QuestionEvaluationResult q =
                    new QuestionEvaluationResult();

            Question question =
                    questionsRepository
                            .findById(s.getQuestionId())
                            .orElse(null);

            q.setQuestionId(s.getQuestionId());

            q.setQuestionNumber(questionNumber++);

            if (question != null) {

                q.setQuestionTopic(
                        question.getTitle()
                );
            }

            q.setCandidateCode(
                    s.getSolution()
            );

            q.setScore(
                    s.getAiScore()
            );

            q.setFeedback(
                    s.getAiFeedback()
            );

            q.setTimeComplexity(
                    s.getTimeComplexity()
            );

            q.setSpaceComplexity(
                    s.getSpaceComplexity()
            );

            q.setOptimizedCode(
                    s.getOptimizedCode()
            );

            q.setMissedEdgeCases(
                    parseList(
                            s.getMissedEdgeCases()
                    )
            );

            q.setSecurityIssues(
                    parseList(
                            s.getSecurityIssues()
                    )
            );

            evaluations.add(q);
        }

        result.setIsSuccess(true);

        result.setEvaluations(evaluations);

        result.setTotalQuestions(evaluations.size());

        result.setOverallScore((int) submission.getAiScore());

        return result;
    }
    private List<String> parseList(String value) {

        if (value == null || value.isBlank()) {
            return Collections.emptyList();
        }

        return Arrays.stream(
                        value
                                .replace("[", "")
                                .replace("]", "")
                                .split(",")
                )
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
    private List<QuestionUploadDto> loadQuestions(Integer assessmentId) {

        List<AssessmentQuestion> links = assessmentQuestionRepository.findByAssessmentId(assessmentId);

        List<QuestionUploadDto> questions = new ArrayList<>();

        for (AssessmentQuestion link : links) {

            Question question = questionsRepository.findById(Long.valueOf(link.getQuestionId())).orElseThrow();

            QuestionUploadDto dto = new QuestionUploadDto();

            dto.setQuestionId(question.getId());

            dto.setQuestionTitle(question.getTitle());

            dto.setQuestionDescription(question.getDescription());
            QuestionSolution solution = questionSolutionRepository.findByQuestionIdAndIsActiveTrue(question.getId()).orElse(null);

            if (solution != null) {

                dto.setSolutionFileId(solution.getId());

                dto.setSolutionFileName(question.getTitle().replace(" ", ""));
            }

            questions.add(dto);
        }

        return questions;
    }
}