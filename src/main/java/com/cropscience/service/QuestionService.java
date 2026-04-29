package com.cropscience.service;

import com.cropscience.entity.Question;
import com.cropscience.entity.QuestionLike;
import com.cropscience.repository.QuestionLikeRepository;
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
public class QuestionService {
    
    private final QuestionRepository questionRepository;
    private final QuestionLikeRepository questionLikeRepository;
    
    private static final java.util.Set<String> ADMIN_USER_IDS = java.util.Set.of("admin", "administrator", "superuser");
    
    public Optional<Question> getQuestionById(Long id) {
        return questionRepository.findById(id);
    }
    
    public List<Question> getAllQuestions() {
        return questionRepository.findByIsResolvedOrderByCreatedAtDesc(false);
    }
    
    public List<Question> getResolvedQuestions() {
        return questionRepository.findByIsResolvedOrderByCreatedAtDesc(true);
    }
    
    public List<Question> getQuestionsByType(Question.QuestionType type) {
        return questionRepository.findByTypeOrderByCreatedAtDesc(type);
    }
    
    public List<Question> getQuestionsByUser(String userId) {
        return questionRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    public List<Question> getHotQuestions() {
        return questionRepository.findTop10ByOrderByViewCountDesc();
    }
    
    public List<Question> searchQuestions(String keyword) {
        return questionRepository.searchByKeyword(keyword);
    }
    
    @Transactional
    public Question createQuestion(Question question) {
        return questionRepository.save(question);
    }
    
    @Transactional
    public void incrementViewCount(Long questionId) {
        questionRepository.incrementViewCount(questionId);
    }
    
    @Transactional
    public boolean toggleLike(Long questionId, String userId) {
        Optional<Question> questionOpt = questionRepository.findById(questionId);
        if (questionOpt.isEmpty()) {
            return false;
        }
        
        Question question = questionOpt.get();
        
        try {
            QuestionLike like = new QuestionLike();
            like.setQuestion(question);
            like.setUserId(userId);
            questionLikeRepository.save(like);
            questionRepository.incrementLikeCount(questionId);
            return true;
        } catch (DataIntegrityViolationException e) {
            Optional<QuestionLike> existingLike = questionLikeRepository.findByUserIdAndQuestion(userId, question);
            if (existingLike.isPresent()) {
                questionLikeRepository.delete(existingLike.get());
                questionRepository.decrementLikeCount(questionId);
                return false;
            }
            return false;
        }
    }
    
    public boolean isLiked(Long questionId, String userId) {
        return questionLikeRepository.existsByUserIdAndQuestionId(userId, questionId);
    }
    
    @Transactional
    public boolean markAsResolved(Long questionId, String userId) {
        Optional<Question> questionOpt = questionRepository.findById(questionId);
        if (questionOpt.isEmpty()) {
            return false;
        }
        
        Question question = questionOpt.get();
        
        if (question.getUserId().equals(userId) || isAdminUser(userId)) {
            questionRepository.markAsResolved(questionId);
            return true;
        }
        
        return false;
    }
    
    private boolean isAdminUser(String userId) {
        return userId != null && ADMIN_USER_IDS.contains(userId.toLowerCase());
    }
    
    @Transactional
    public void deleteQuestion(Long questionId, String userId) {
        Optional<Question> questionOpt = questionRepository.findById(questionId);
        if (questionOpt.isPresent()) {
            Question question = questionOpt.get();
            if (question.getUserId().equals(userId) || isAdminUser(userId)) {
                questionRepository.delete(question);
            }
        }
    }
}
