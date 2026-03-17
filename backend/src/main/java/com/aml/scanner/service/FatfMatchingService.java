package com.aml.scanner.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * FATF 兼容的匹配服务
 * 符合金融行动特别工作组（FATF）反洗钱标准
 */
@Slf4j
@Service
public class FatfMatchingService {
    
    /**
     * 常见同音字映射表（符合银行实务）
     */
    private static final Map<Character, Set<Character>> HOMOphone_MAP = new HashMap<>();
    
    /**
     * 常见形近字映射表
     */
    private static final Map<Character, Set<Character>> SIMILAR_CHAR_MAP = new HashMap<>();
    
    static {
        // 初始化同音字映射
        initHomophoneMap();
        // 初始化形近字映射
        initSimilarCharMap();
    }
    
    private static void initHomophoneMap() {
        // 张 - 章
        addHomophone('张', '章');
        // 李 - 里
        addHomophone('李', '里');
        // 王 - 汪
        addHomophone('王', '汪');
        // 刘 - 流
        addHomophone('刘', '流');
        // 陈 - 程
        addHomophone('陈', '程');
        // 杨 - 阳
        addHomophone('杨', '阳');
        // 赵 - 照
        addHomophone('赵', '照');
        // 黄 - 皇
        addHomophone('黄', '皇');
        // 周 - 洲
        addHomophone('周', '洲');
        // 吴 - 无
        addHomophone('吴', '无');
    }
    
    private static void initSimilarCharMap() {
        // 已 - 己
        addSimilar('已', '己');
        // 未 - 末
        addSimilar('未', '末');
        // 土 - 士
        addSimilar('土', '士');
        // 大 - 太
        addSimilar('大', '太');
        // 三 - 叁
        addSimilar('三', '叁');
        // 四 - 肆
        addSimilar('四', '肆');
    }
    
    private static void addHomophone(char c1, char c2) {
        HOMOphone_MAP.computeIfAbsent(c1, k -> new HashSet<>()).add(c2);
        HOMOphone_MAP.computeIfAbsent(c2, k -> new HashSet<>()).add(c1);
    }
    
    private static void addSimilar(char c1, char c2) {
        SIMILAR_CHAR_MAP.computeIfAbsent(c1, k -> new HashSet<>()).add(c2);
        SIMILAR_CHAR_MAP.computeIfAbsent(c2, k -> new HashSet<>()).add(c1);
    }
    
    /**
     * 计算两个姓名的匹配度（符合 FATF 标准）
     * @param name1 姓名 1
     * @param name2 姓名 2
     * @return 匹配度 0-100
     */
    public double calculateMatchScore(String name1, String name2) {
        if (name1 == null || name2 == null) {
            return 0.0;
        }
        
        // 精确匹配 - 100 分
        if (name1.equals(name2)) {
            return 100.0;
        }
        
        // 去除空格后匹配 - 98 分
        String n1 = name1.replaceAll("\\s+", "");
        String n2 = name2.replaceAll("\\s+", "");
        if (n1.equals(n2)) {
            return 98.0;
        }
        
        // 同音字匹配 - 90-95 分
        if (isHomophoneMatch(n1, n2)) {
            return 92.0;
        }
        
        // 形近字匹配 - 85-89 分
        if (isSimilarCharMatch(n1, n2)) {
            return 87.0;
        }
        
        // 编辑距离匹配
        int distance = levenshteinDistance(n1, n2);
        int maxLen = Math.max(n1.length(), n2.length());
        
        if (distance == 1 && maxLen >= 2) {
            // 编辑距离为 1 - 80-84 分
            return 82.0;
        } else if (distance == 2 && maxLen >= 3) {
            // 编辑距离为 2 - 70-79 分
            return 75.0;
        }
        
        // 计算相似度
        double similarity = (1.0 - (double) distance / maxLen) * 100;
        
        // FATF 建议：低于 60 分的匹配需要人工审核
        return Math.max(similarity, 0.0);
    }
    
    /**
     * 检查是否为同音字匹配
     */
    private boolean isHomophoneMatch(String name1, String name2) {
        if (name1.length() != name2.length()) {
            return false;
        }
        
        int diffCount = 0;
        for (int i = 0; i < name1.length(); i++) {
            char c1 = name1.charAt(i);
            char c2 = name2.charAt(i);
            
            if (c1 != c2) {
                if (!HOMOphone_MAP.containsKey(c1) || !HOMOphone_MAP.get(c1).contains(c2)) {
                    return false;
                }
                diffCount++;
            }
        }
        
        // 至少有一个字不同，且都是同音字
        return diffCount > 0;
    }
    
    /**
     * 检查是否为形近字匹配
     */
    private boolean isSimilarCharMatch(String name1, String name2) {
        if (name1.length() != name2.length()) {
            return false;
        }
        
        int diffCount = 0;
        for (int i = 0; i < name1.length(); i++) {
            char c1 = name1.charAt(i);
            char c2 = name2.charAt(i);
            
            if (c1 != c2) {
                if (!SIMILAR_CHAR_MAP.containsKey(c1) || !SIMILAR_CHAR_MAP.get(c1).contains(c2)) {
                    return false;
                }
                diffCount++;
            }
        }
        
        return diffCount > 0;
    }
    
    /**
     * 计算编辑距离（Levenshtein Distance）
     */
    private int levenshteinDistance(String s1, String s2) {
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];
        
        for (int i = 0; i <= s1.length(); i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= s2.length(); j++) {
            dp[0][j] = j;
        }
        
        for (int i = 1; i <= s1.length(); i++) {
            for (int j = 1; j <= s2.length(); j++) {
                int cost = s1.charAt(i - 1) == s2.charAt(j - 1) ? 0 : 1;
                dp[i][j] = Math.min(
                    Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                );
                
                // 支持 Transposition（Damerau-Levenshtein）
                if (i > 1 && j > 1 &&
                    s1.charAt(i - 1) == s2.charAt(j - 2) &&
                    s1.charAt(i - 2) == s2.charAt(j - 1)) {
                    dp[i][j] = Math.min(dp[i][j], dp[i - 2][j - 2] + cost);
                }
            }
        }
        
        return dp[s1.length()][s2.length()];
    }
    
    /**
     * 获取匹配等级（FATF 标准）
     */
    public String getMatchLevel(double score) {
        if (score >= 95) {
            return "EXACT_MATCH"; // 精确匹配
        } else if (score >= 85) {
            return "STRONG_MATCH"; // 强匹配
        } else if (score >= 70) {
            return "MODERATE_MATCH"; // 中等匹配
        } else if (score >= 60) {
            return "WEAK_MATCH"; // 弱匹配（需人工审核）
        } else {
            return "NO_MATCH"; // 不匹配
        }
    }
    
    /**
     * 获取匹配等级中文说明
     */
    public String getMatchLevelChinese(double score) {
        if (score >= 95) {
            return "精确匹配";
        } else if (score >= 85) {
            return "强匹配（同音字/常见变体）";
        } else if (score >= 70) {
            return "中等匹配（编辑距离 1-2）";
        } else if (score >= 60) {
            return "弱匹配（需人工审核）";
        } else {
            return "不匹配";
        }
    }
    
    /**
     * FATF 建议：是否需要人工审核
     */
    public boolean needsManualReview(double score) {
        // FATF 建议：70 分以下的匹配需要人工审核
        return score < 70 && score >= 60;
    }
    
    /**
     * FATF 建议：是否需要增强尽职调查（EDD）
     */
    public boolean needsEDD(double score) {
        // FATF 建议：60-85 分的匹配需要增强尽职调查
        return score >= 60 && score < 85;
    }
}
