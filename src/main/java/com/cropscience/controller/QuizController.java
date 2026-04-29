package com.cropscience.controller;

import com.cropscience.entity.*;
import com.cropscience.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/quiz")
@RequiredArgsConstructor
public class QuizController {
    
    private final QuizService quizService;
    
    private static final String DEFAULT_USER_ID = "anonymous";
    
    @GetMapping
    public String quizIndex(Model model) {
        List<Badge> badges = quizService.getAllBadges();
        List<Wallpaper> wallpapers = quizService.getAllWallpapers();
        
        Optional<UserScore> userScoreOpt = quizService.getUserScore(DEFAULT_USER_ID);
        if (userScoreOpt.isPresent()) {
            model.addAttribute("userScore", userScoreOpt.get());
            model.addAttribute("userBadges", quizService.getUserBadges(DEFAULT_USER_ID));
        }
        
        model.addAttribute("badges", badges);
        model.addAttribute("wallpapers", wallpapers);
        model.addAttribute("difficulties", Quiz.QuizDifficulty.values());
        
        return "quiz/index";
    }
    
    @GetMapping("/play")
    public String playQuiz(
            @RequestParam(required = false) String difficulty,
            Model model) {
        
        Quiz quiz;
        if (difficulty != null && !difficulty.isEmpty()) {
            try {
                Quiz.QuizDifficulty quizDifficulty = Quiz.QuizDifficulty.valueOf(difficulty.toUpperCase());
                Optional<Quiz> quizOpt = quizService.getRandomQuizByDifficulty(quizDifficulty);
                quiz = quizOpt.orElse(null);
            } catch (IllegalArgumentException e) {
                quiz = quizService.getRandomQuiz().orElse(null);
            }
        } else {
            quiz = quizService.getRandomQuiz().orElse(null);
        }
        
        if (quiz == null) {
            model.addAttribute("message", "暂无可用题目，请稍后再试");
            return "quiz/no-quiz";
        }
        
        Optional<UserScore> userScoreOpt = quizService.getUserScore(DEFAULT_USER_ID);
        if (userScoreOpt.isPresent()) {
            model.addAttribute("userScore", userScoreOpt.get());
        }
        
        model.addAttribute("quiz", quiz);
        model.addAttribute("options", quiz.getOptions());
        
        return "quiz/play";
    }
    
    @PostMapping("/submit")
    @ResponseBody
    public Map<String, Object> submitAnswer(
            @RequestParam Long quizId,
            @RequestParam Integer selectedOption,
            @RequestParam(defaultValue = "anonymous") String userId) {
        
        Map<String, Object> result = new HashMap<>();
        
        Optional<Quiz> quizOpt = quizService.getQuizById(quizId);
        if (quizOpt.isEmpty()) {
            result.put("success", false);
            result.put("message", "题目不存在");
            return result;
        }
        
        Quiz quiz = quizOpt.get();
        QuizService.QuizResult quizResult = quizService.submitAnswer(quizId, selectedOption, userId);
        
        result.put("success", quizResult.isSuccess());
        result.put("correct", quizResult.isCorrect());
        result.put("points", quizResult.getPoints());
        result.put("message", quizResult.getMessage());
        result.put("correctOption", quiz.getCorrectOptionIndex());
        result.put("explanation", quiz.getExplanation());
        
        Optional<UserScore> userScoreOpt = quizService.getUserScore(userId);
        userScoreOpt.ifPresent(userScore -> result.put("currentScore", userScore.getCurrentScore()));
        
        return result;
    }
    
    @GetMapping("/badges")
    public String badges(Model model) {
        List<Badge> badges = quizService.getAllBadges();
        List<UserBadge> userBadges = quizService.getUserBadges(DEFAULT_USER_ID);
        
        model.addAttribute("badges", badges);
        model.addAttribute("userBadges", userBadges);
        
        return "quiz/badges";
    }
    
    @GetMapping("/wallpapers")
    public String wallpapers(Model model) {
        List<Wallpaper> allWallpapers = quizService.getAllWallpapers();
        
        Optional<UserScore> userScoreOpt = quizService.getUserScore(DEFAULT_USER_ID);
        int currentScore = 0;
        if (userScoreOpt.isPresent()) {
            currentScore = userScoreOpt.get().getCurrentScore();
            model.addAttribute("userScore", userScoreOpt.get());
        }
        
        List<Wallpaper> unlocked = quizService.getUnlockedWallpapers(currentScore);
        List<Wallpaper> locked = quizService.getLockedWallpapers(currentScore);
        
        model.addAttribute("allWallpapers", allWallpapers);
        model.addAttribute("unlockedWallpapers", unlocked);
        model.addAttribute("lockedWallpapers", locked);
        model.addAttribute("currentScore", currentScore);
        
        return "quiz/wallpapers";
    }
    
    @PostMapping("/wallpaper/{id}/unlock")
    @ResponseBody
    public Map<String, Object> unlockWallpaper(
            @PathVariable Long id,
            @RequestParam(defaultValue = "anonymous") String userId) {
        
        Map<String, Object> result = new HashMap<>();
        boolean success = quizService.unlockWallpaper(id, userId);
        
        result.put("success", success);
        
        if (success) {
            result.put("message", "壁纸解锁成功！");
        } else {
            result.put("message", "积分不足，无法解锁");
        }
        
        return result;
    }
    
    @GetMapping("/score")
    @ResponseBody
    public Map<String, Object> getScore(@RequestParam(defaultValue = "anonymous") String userId) {
        
        Map<String, Object> result = new HashMap<>();
        
        Optional<UserScore> userScoreOpt = quizService.getUserScore(userId);
        if (userScoreOpt.isPresent()) {
            UserScore score = userScoreOpt.get();
            result.put("success", true);
            result.put("currentScore", score.getCurrentScore());
            result.put("totalScore", score.getTotalScore());
            result.put("quizzesCompleted", score.getQuizzesCompleted());
            result.put("correctAnswers", score.getCorrectAnswers());
            result.put("incorrectAnswers", score.getIncorrectAnswers());
            result.put("consecutiveCorrect", score.getConsecutiveCorrect());
            result.put("maxConsecutiveCorrect", score.getMaxConsecutiveCorrect());
        } else {
            result.put("success", false);
            result.put("message", "暂无积分数据");
        }
        
        return result;
    }
}
