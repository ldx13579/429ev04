package com.cropscience.service;

import net.sourceforge.pinyin4j.PinyinHelper;
import net.sourceforge.pinyin4j.format.HanyuPinyinCaseType;
import net.sourceforge.pinyin4j.format.HanyuPinyinOutputFormat;
import net.sourceforge.pinyin4j.format.HanyuPinyinToneType;
import net.sourceforge.pinyin4j.format.HanyuPinyinVCharType;
import net.sourceforge.pinyin4j.format.exception.BadHanyuPinyinOutputFormatCombination;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class PinyinService {
    
    private final HanyuPinyinOutputFormat format;
    
    public PinyinService() {
        format = new HanyuPinyinOutputFormat();
        format.setCaseType(HanyuPinyinCaseType.LOWERCASE);
        format.setToneType(HanyuPinyinToneType.WITHOUT_TONE);
        format.setVCharType(HanyuPinyinVCharType.WITH_V);
    }
    
    public String getPinyin(String chinese) {
        return getPrimaryPinyin(chinese);
    }
    
    public String getFirstLetter(String chinese) {
        return getPrimaryFirstLetter(chinese);
    }
    
    public String getPrimaryPinyin(String chinese) {
        if (chinese == null || chinese.isEmpty()) {
            return "";
        }
        
        StringBuilder pinyin = new StringBuilder();
        char[] chars = chinese.toCharArray();
        
        for (char c : chars) {
            if (isChineseChar(c)) {
                try {
                    String[] pinyinArray = PinyinHelper.toHanyuPinyinStringArray(c, format);
                    if (pinyinArray != null && pinyinArray.length > 0) {
                        pinyin.append(pinyinArray[0]);
                    }
                } catch (BadHanyuPinyinOutputFormatCombination e) {
                    pinyin.append(c);
                }
            } else {
                pinyin.append(c);
            }
        }
        
        return pinyin.toString();
    }
    
    public String getPrimaryFirstLetter(String chinese) {
        if (chinese == null || chinese.isEmpty()) {
            return "";
        }
        
        StringBuilder firstLetters = new StringBuilder();
        char[] chars = chinese.toCharArray();
        
        for (char c : chars) {
            if (isChineseChar(c)) {
                try {
                    String[] pinyinArray = PinyinHelper.toHanyuPinyinStringArray(c, format);
                    if (pinyinArray != null && pinyinArray.length > 0) {
                        firstLetters.append(Character.toUpperCase(pinyinArray[0].charAt(0)));
                    }
                } catch (BadHanyuPinyinOutputFormatCombination e) {
                    firstLetters.append(Character.toUpperCase(c));
                }
            } else if (Character.isLetter(c)) {
                firstLetters.append(Character.toUpperCase(c));
            }
        }
        
        return firstLetters.toString();
    }
    
    public Set<String> getAllPinyinCombinations(String chinese) {
        if (chinese == null || chinese.isEmpty()) {
            return Collections.emptySet();
        }
        
        List<List<String>> charPinyins = new ArrayList<>();
        char[] chars = chinese.toCharArray();
        
        for (char c : chars) {
            List<String> variants = new ArrayList<>();
            if (isChineseChar(c)) {
                try {
                    String[] pinyinArray = PinyinHelper.toHanyuPinyinStringArray(c, format);
                    if (pinyinArray != null && pinyinArray.length > 0) {
                        Set<String> uniquePinyins = new LinkedHashSet<>();
                        for (String p : pinyinArray) {
                            uniquePinyins.add(p);
                        }
                        variants.addAll(uniquePinyins);
                    }
                } catch (BadHanyuPinyinOutputFormatCombination e) {
                    variants.add(String.valueOf(c));
                }
            } else {
                variants.add(String.valueOf(c));
            }
            charPinyins.add(variants);
        }
        
        return generateCombinations(charPinyins);
    }
    
    public Set<String> getAllFirstLetterCombinations(String chinese) {
        if (chinese == null || chinese.isEmpty()) {
            return Collections.emptySet();
        }
        
        List<List<Character>> charFirstLetters = new ArrayList<>();
        char[] chars = chinese.toCharArray();
        
        for (char c : chars) {
            List<Character> variants = new ArrayList<>();
            if (isChineseChar(c)) {
                try {
                    String[] pinyinArray = PinyinHelper.toHanyuPinyinStringArray(c, format);
                    if (pinyinArray != null && pinyinArray.length > 0) {
                        Set<Character> uniqueFirstLetters = new LinkedHashSet<>();
                        for (String p : pinyinArray) {
                            uniqueFirstLetters.add(Character.toUpperCase(p.charAt(0)));
                        }
                        variants.addAll(uniqueFirstLetters);
                    }
                } catch (BadHanyuPinyinOutputFormatCombination e) {
                    variants.add(Character.toUpperCase(c));
                }
            } else if (Character.isLetter(c)) {
                variants.add(Character.toUpperCase(c));
            }
            charFirstLetters.add(variants);
        }
        
        return generateFirstLetterCombinations(charFirstLetters);
    }
    
    public Set<String> getAllSearchKeywords(String chinese) {
        Set<String> keywords = new LinkedHashSet<>();
        
        keywords.add(chinese);
        
        String primaryPinyin = getPrimaryPinyin(chinese);
        if (!primaryPinyin.isEmpty()) {
            keywords.add(primaryPinyin);
        }
        
        String primaryFirstLetter = getPrimaryFirstLetter(chinese);
        if (!primaryFirstLetter.isEmpty()) {
            keywords.add(primaryFirstLetter);
        }
        
        Set<String> allPinyins = getAllPinyinCombinations(chinese);
        keywords.addAll(allPinyins);
        
        Set<String> allFirstLetters = getAllFirstLetterCombinations(chinese);
        keywords.addAll(allFirstLetters);
        
        keywords.remove("");
        
        return keywords;
    }
    
    private Set<String> generateCombinations(List<List<String>> charPinyins) {
        if (charPinyins.isEmpty()) {
            return Collections.emptySet();
        }
        
        Set<String> combinations = new LinkedHashSet<>();
        combinations.add("");
        
        for (List<String> charVariants : charPinyins) {
            Set<String> newCombinations = new LinkedHashSet<>();
            for (String existing : combinations) {
                for (String variant : charVariants) {
                    newCombinations.add(existing + variant);
                }
            }
            combinations = newCombinations;
        }
        
        return combinations;
    }
    
    private Set<String> generateFirstLetterCombinations(List<List<Character>> charFirstLetters) {
        if (charFirstLetters.isEmpty()) {
            return Collections.emptySet();
        }
        
        Set<String> combinations = new LinkedHashSet<>();
        combinations.add("");
        
        for (List<Character> charVariants : charFirstLetters) {
            Set<String> newCombinations = new LinkedHashSet<>();
            for (String existing : combinations) {
                for (Character variant : charVariants) {
                    newCombinations.add(existing + variant);
                }
            }
            combinations = newCombinations;
        }
        
        return combinations;
    }
    
    private boolean isChineseChar(char c) {
        return Character.toString(c).matches("[\\u4E00-\\u9FA5]+");
    }
}
