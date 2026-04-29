package com.cropscience.controller;

import com.cropscience.entity.Answer;
import com.cropscience.entity.Question;
import com.cropscience.service.AnswerService;
import com.cropscience.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/community")
@RequiredArgsConstructor
public class CommunityController {
    
    private final QuestionService questionService;
    private final AnswerService answerService;
    
    @GetMapping
    public String listQuestions(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Boolean resolved,
            @RequestParam(required = false) String keyword,
            Model model) {
        
        List<Question> questions;
        
        if (keyword != null && !keyword.isEmpty()) {
            questions = questionService.searchQuestions(keyword);
        } else if (type != null && !type.isEmpty()) {
            try {
                Question.QuestionType questionType = Question.QuestionType.valueOf(type.toUpperCase());
                questions = questionService.getQuestionsByType(questionType);
            } catch (IllegalArgumentException e) {
                questions = questionService.getAllQuestions();
            }
        } else if (resolved != null) {
            if (resolved) {
                questions = questionService.getResolvedQuestions();
            } else {
                questions = questionService.getAllQuestions();
            }
        } else {
            questions = questionService.getAllQuestions();
        }
        
        List<Question> hotQuestions = questionService.getHotQuestions();
        
        model.addAttribute("questions", questions);
        model.addAttribute("hotQuestions", hotQuestions);
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedResolved", resolved);
        model.addAttribute("keyword", keyword);
        model.addAttribute("questionTypes", Question.QuestionType.values());
        
        return "community/list";
    }
    
    @GetMapping("/question/{id}")
    public String questionDetail(@PathVariable Long id, Model model) {
        Optional<Question> questionOpt = questionService.getQuestionById(id);
        if (questionOpt.isEmpty()) {
            return "redirect:/community";
        }
        
        Question question = questionOpt.get();
        questionService.incrementViewCount(id);
        
        List<Answer> answers = answerService.getAnswersByQuestionId(id);
        List<Question> hotQuestions = questionService.getHotQuestions();
        
        model.addAttribute("question", question);
        model.addAttribute("answers", answers);
        model.addAttribute("hotQuestions", hotQuestions);
        
        return "community/detail";
    }
    
    @GetMapping("/ask")
    public String showAskForm(Model model) {
        model.addAttribute("question", new Question());
        model.addAttribute("questionTypes", Question.QuestionType.values());
        return "community/ask";
    }
    
    @PostMapping("/ask")
    public String submitQuestion(
            @ModelAttribute Question question,
            @RequestParam(defaultValue = "anonymous") String userId,
            @RequestParam(defaultValue = "匿名用户") String userName) {
        
        question.setUserId(userId);
        question.setUserName(userName);
        Question savedQuestion = questionService.createQuestion(question);
        
        return "redirect:/community/question/" + savedQuestion.getId();
    }
    
    @PostMapping("/question/{questionId}/answer")
    @ResponseBody
    public Map<String, Object> submitAnswer(
            @PathVariable Long questionId,
            @RequestParam String content,
            @RequestParam(defaultValue = "anonymous") String userId,
            @RequestParam(defaultValue = "匿名用户") String userName) {
        
        Map<String, Object> result = new HashMap<>();
        
        Answer answer = new Answer();
        answer.setContent(content);
        answer.setUserId(userId);
        answer.setUserName(userName);
        
        Answer savedAnswer = answerService.createAnswer(answer, questionId);
        
        if (savedAnswer != null) {
            result.put("success", true);
            result.put("answerId", savedAnswer.getId());
        } else {
            result.put("success", false);
            result.put("message", "问题不存在");
        }
        
        return result;
    }
    
    @PostMapping("/question/{id}/like")
    @ResponseBody
    public Map<String, Object> toggleQuestionLike(
            @PathVariable Long id,
            @RequestParam(defaultValue = "anonymous") String userId) {
        
        Map<String, Object> result = new HashMap<>();
        boolean isLiked = questionService.toggleLike(id, userId);
        
        result.put("success", true);
        result.put("isLiked", isLiked);
        
        return result;
    }
    
    @PostMapping("/answer/{id}/like")
    @ResponseBody
    public Map<String, Object> toggleAnswerLike(
            @PathVariable Long id,
            @RequestParam(defaultValue = "anonymous") String userId) {
        
        Map<String, Object> result = new HashMap<>();
        boolean isLiked = answerService.toggleLike(id, userId);
        
        result.put("success", true);
        result.put("isLiked", isLiked);
        
        return result;
    }
    
    @PostMapping("/answer/{answerId}/accept")
    @ResponseBody
    public Map<String, Object> acceptAnswer(
            @PathVariable Long answerId,
            @RequestParam Long questionId,
            @RequestParam(defaultValue = "anonymous") String userId) {
        
        Map<String, Object> result = new HashMap<>();
        boolean success = answerService.acceptAnswer(answerId, questionId, userId);
        
        result.put("success", success);
        
        return result;
    }
}
