package com.cropscience.service;

import com.cropscience.entity.*;
import com.cropscience.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuizService {
    
    private final QuizRepository quizRepository;
    private final UserScoreRepository userScoreRepository;
    private final UserQuizRecordRepository userQuizRecordRepository;
    private final BadgeRepository badgeRepository;
    private final WallpaperRepository wallpaperRepository;
    private final UserBadgeRepository userBadgeRepository;
    private final UserWallpaperRepository userWallpaperRepository;
    
    public Optional<Quiz> getRandomQuiz() {
        return quizRepository.findRandomActiveQuiz();
    }
    
    public Optional<Quiz> getRandomQuizByDifficulty(Quiz.QuizDifficulty difficulty) {
        return quizRepository.findRandomActiveQuizByDifficulty(difficulty.name());
    }
    
    public List<Quiz> getRandomQuizzes(int count) {
        return quizRepository.findRandomActiveQuizzes(count);
    }
    
    public Optional<Quiz> getQuizById(Long id) {
        return quizRepository.findById(id);
    }
    
    @Transactional
    public QuizResult submitAnswer(Long quizId, Integer selectedOptionIndex, String userId) {
        Optional<Quiz> quizOpt = quizRepository.findById(quizId);
        if (quizOpt.isEmpty()) {
            return new QuizResult(false, 0, "题目不存在", false);
        }
        
        Quiz quiz = quizOpt.get();
        boolean isCorrect = selectedOptionIndex.equals(quiz.getCorrectOptionIndex());
        int points = isCorrect ? quiz.getPoints() : 0;
        
        UserQuizRecord record = new UserQuizRecord();
        record.setQuiz(quiz);
        record.setUserId(userId);
        record.setSelectedOptionIndex(selectedOptionIndex);
        record.setIsCorrect(isCorrect);
        record.setEarnedPoints(points);
        userQuizRecordRepository.save(record);
        
        if (!userScoreRepository.existsByUserId(userId)) {
            UserScore newScore = new UserScore();
            newScore.setUserId(userId);
            userScoreRepository.save(newScore);
        }
        
        UserScore userScore = userScoreRepository.findByUserId(userId).orElseThrow();
        int currentConsecutive = userScore.getConsecutiveCorrect();
        
        userScoreRepository.incrementQuizzesCompleted(userId);
        
        if (isCorrect) {
            userScoreRepository.addPoints(userId, points);
            userScoreRepository.incrementCorrectAnswers(userId);
            
            int newConsecutive = currentConsecutive + 1;
            if (newConsecutive > userScore.getMaxConsecutiveCorrect()) {
                userScoreRepository.updateMaxConsecutiveCorrect(userId, newConsecutive);
            }
            
            checkAndAwardBadges(userId);
            
            return new QuizResult(true, points, "回答正确！获得 " + points + " 积分", true);
        } else {
            userScoreRepository.incrementIncorrectAnswers(userId);
            return new QuizResult(false, 0, "回答错误，再接再厉！", false);
        }
    }
    
    private void checkAndAwardBadges(String userId) {
        UserScore userScore = userScoreRepository.findByUserId(userId).orElseThrow();
        
        List<Badge> eligibleBadges = badgeRepository.findEligibleBadges(
            userScore.getCurrentScore(),
            userScore.getQuizzesCompleted(),
            userScore.getMaxConsecutiveCorrect()
        );
        
        for (Badge badge : eligibleBadges) {
            if (!userBadgeRepository.existsByUserIdAndBadgeId(userId, badge.getId())) {
                UserBadge userBadge = new UserBadge();
                userBadge.setUserId(userId);
                userBadge.setBadge(badge);
                userBadgeRepository.save(userBadge);
            }
        }
    }
    
    public Optional<UserScore> getUserScore(String userId) {
        return userScoreRepository.findByUserId(userId);
    }
    
    public List<Badge> getAllBadges() {
        return badgeRepository.findByIsActiveTrueOrderBySortOrderAsc();
    }
    
    public List<UserBadge> getUserBadges(String userId) {
        return userBadgeRepository.findByUserIdOrderByEarnedAtDesc(userId);
    }
    
    public List<Wallpaper> getAllWallpapers() {
        return wallpaperRepository.findByIsActiveTrueOrderBySortOrderAsc();
    }
    
    public List<Wallpaper> getUnlockedWallpapers(int score) {
        return wallpaperRepository.findUnlockedWallpapers(score);
    }
    
    public List<Wallpaper> getLockedWallpapers(int score) {
        return wallpaperRepository.findLockedWallpapers(score);
    }
    
    @Transactional
    public boolean unlockWallpaper(Long wallpaperId, String userId) {
        Optional<Wallpaper> wallpaperOpt = wallpaperRepository.findById(wallpaperId);
        if (wallpaperOpt.isEmpty()) {
            return false;
        }
        
        Wallpaper wallpaper = wallpaperOpt.get();
        UserScore userScore = userScoreRepository.findByUserId(userId).orElse(null);
        
        if (userScore == null) {
            return false;
        }
        
        int requiredScore = wallpaper.getRequiredScore() != null ? wallpaper.getRequiredScore() : 0;
        if (userScore.getCurrentScore() < requiredScore) {
            return false;
        }
        
        if (userWallpaperRepository.existsByUserIdAndWallpaperId(userId, wallpaperId)) {
            return true;
        }
        
        UserWallpaper userWallpaper = new UserWallpaper();
        userWallpaper.setUserId(userId);
        userWallpaper.setWallpaper(wallpaper);
        userWallpaperRepository.save(userWallpaper);
        
        return true;
    }
    
    public static class QuizResult {
        private final boolean success;
        private final int points;
        private final String message;
        private final boolean correct;
        
        public QuizResult(boolean success, int points, String message, boolean correct) {
            this.success = success;
            this.points = points;
            this.message = message;
            this.correct = correct;
        }
        
        public boolean isSuccess() { return success; }
        public int getPoints() { return points; }
        public String getMessage() { return message; }
        public boolean isCorrect() { return correct; }
    }
}
