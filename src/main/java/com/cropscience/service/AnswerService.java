package com.cropscience.service;

import com.cropscience.entity.Answer;
import com.cropscience.entity.AnswerLike;
import com.cropscience.entity.Question;
import com.cropscience.repository.AnswerLikeRepository;
import com.cropscience.repository.AnswerRepository;
import com.cropscience.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnswerService {
    
    private final AnswerRepository answerRepository;
    private final AnswerLikeRepository answerLikeRepository;
    private final QuestionRepository questionRepository;
    
    private static final java.util.Set<String> ADMIN_USER_IDS = java.util.Set.of("admin", "administrator", "superuser");
    
    public Optional<Answer> getAnswerById(Long id) {
        return answerRepository.findById(id);
    }
    
    public List<Answer> getAnswersByQuestionId(Long questionId) {
        return answerRepository.findByQuestionIdOrdered(questionId);
    }
    
    public List<Answer> getAnswersByUser(String userId) {
        return answerRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    @Transactional
    public Answer createAnswer(Answer answer, Long questionId) {
        Optional<Question> questionOpt = questionRepository.findById(questionId);
        if (questionOpt.isEmpty()) {
            return null;
        }
        answer.setQuestion(questionOpt.get());
        Answer savedAnswer = answerRepository.save(answer);
        questionRepository.incrementAnswerCount(questionId);
        return savedAnswer;
    }
    
    @Transactional
    public boolean toggleLike(Long answerId, String userId) {
        Optional<Answer> answerOpt = answerRepository.findById(answerId);
        if (answerOpt.isEmpty()) {
            return false;
        }
        
        Answer answer = answerOpt.get();
        
        try {
            AnswerLike like = new AnswerLike();
            like.setAnswer(answer);
            like.setUserId(userId);
            answerLikeRepository.save(like);
            answerRepository.incrementLikeCount(answerId);
            return true;
        } catch (DataIntegrityViolationException e) {
            Optional<AnswerLike> existingLike = answerLikeRepository.findByUserIdAndAnswer(userId, answer);
            if (existingLike.isPresent()) {
                answerLikeRepository.delete(existingLike.get());
                answerRepository.decrementLikeCount(answerId);
                return false;
            }
            return false;
        }
    }
    
    public boolean isLiked(Long answerId, String userId) {
        return answerLikeRepository.existsByUserIdAndAnswerId(userId, answerId);
    }
    
    private boolean isAdminUser(String userId) {
        return userId != null && ADMIN_USER_IDS.contains(userId.toLowerCase());
    }
    
    @Transactional
    public boolean acceptAnswer(Long answerId, Long questionId, String userId) {
        Optional<Question> questionOpt = questionRepository.findById(questionId);
        if (questionOpt.isEmpty()) {
            return false;
        }
        
        Question question = questionOpt.get();
        if (!question.getUserId().equals(userId) && !isAdminUser(userId)) {
            return false;
        }
        
        List<Answer> existingAnswers = answerRepository.findByQuestionIdOrdered(questionId);
        for (Answer a : existingAnswers) {
            if (a.getIsAccepted()) {
                answerRepository.unmarkAsAccepted(a.getId());
            }
        }
        
        answerRepository.markAsAccepted(answerId);
        questionRepository.markAsResolved(questionId);
        return true;
    }
    
    @Transactional
    public void deleteAnswer(Long answerId, String userId) {
        Optional<Answer> answerOpt = answerRepository.findById(answerId);
        if (answerOpt.isPresent()) {
            Answer answer = answerOpt.get();
            if (answer.getUserId().equals(userId) || isAdminUser(userId)) {
                Long questionId = answer.getQuestion().getId();
                answerRepository.delete(answer);
                questionRepository.decrementAnswerCount(questionId);
            }
        }
    }
}
