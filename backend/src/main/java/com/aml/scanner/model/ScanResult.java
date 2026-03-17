package com.aml.scanner.model;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ScanResult {
    
    private Boolean hit;
    
    private Integer matchCount;
    
    private List<MatchDetail> matches;
    
    private Long scanTimeMs;
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MatchDetail {
        private Long blacklistId;
        private String blacklistName;
        private Double score;
        private String matchType;
        private String matchedField;
        private String highlight;
        private Integer riskLevel;
        private String remark;
    }
    
    public static ScanResult noHit(Long scanTimeMs) {
        return new ScanResult(false, 0, null, scanTimeMs);
    }
}
