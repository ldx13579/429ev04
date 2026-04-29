package com.cropscience.service;

import com.cropscience.entity.Question;
import com.cropscience.entity.QuestionLike;
import com.cropscience.repository.QuestionLikeRepository;
import com.cropscience.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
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
        boolean isLiked = questionLikeRepository.existsByUserIdAndQuestion(userId, question);
        
        if (isLiked) {
            questionLikeRepository.deleteByUserIdAndQuestion(userId, question);
            questionRepository.decrementLikeCount(questionId);
            return false;
        } else {
            QuestionLike like = new QuestionLike();
            like.setQuestion(question);
            like.setUserId(userId);
            questionLikeRepository.save(like);
            questionRepository.incrementLikeCount(questionId);
            return true;
        }
    }
    
    public boolean isLiked(Long questionId, String userId) {
        return questionLikeRepository.existsByUserIdAndQuestionId(userId, questionId);
    }
    
    @Transactional
    public void markAsResolved(Long questionId) {
        questionRepository.markAsResolved(questionId);
    }
    
    @Transactional
    public void deleteQuestion(Long questionId, String userId) {
        Optional<Question> questionOpt = questionRepository.findById(questionId);
        if (questionOpt.isPresent()) {
            Question question = questionOpt.get();
            if (question.getUserId().equals(userId)) {
                questionRepository.delete(question);
            }
        }
    }
}
