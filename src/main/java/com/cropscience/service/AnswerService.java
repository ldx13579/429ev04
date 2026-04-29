package com.cropscience.service;

import com.cropscience.entity.Answer;
import com.cropscience.entity.AnswerLike;
import com.cropscience.entity.Question;
import com.cropscience.repository.AnswerLikeRepository;
import com.cropscience.repository.AnswerRepository;
import com.cropscience.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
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
        boolean isLiked = answerLikeRepository.existsByUserIdAndAnswer(userId, answer);
        
        if (isLiked) {
            answerLikeRepository.deleteByUserIdAndAnswer(userId, answer);
            answerRepository.decrementLikeCount(answerId);
            return false;
        } else {
            AnswerLike like = new AnswerLike();
            like.setAnswer(answer);
            like.setUserId(userId);
            answerLikeRepository.save(like);
            answerRepository.incrementLikeCount(answerId);
            return true;
        }
    }
    
    public boolean isLiked(Long answerId, String userId) {
        return answerLikeRepository.existsByUserIdAndAnswerId(userId, answerId);
    }
    
    @Transactional
    public boolean acceptAnswer(Long answerId, Long questionId, String userId) {
        Optional<Question> questionOpt = questionRepository.findById(questionId);
        if (questionOpt.isEmpty()) {
            return false;
        }
        
        Question question = questionOpt.get();
        if (!question.getUserId().equals(userId)) {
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
            if (answer.getUserId().equals(userId)) {
                Long questionId = answer.getQuestion().getId();
                answerRepository.delete(answer);
                questionRepository.decrementAnswerCount(questionId);
            }
        }
    }
}
