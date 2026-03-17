package com.aml.scanner.controller;

import com.aml.scanner.model.BlacklistEntry;
import com.aml.scanner.model.ScanRequest;
import com.aml.scanner.model.ScanResult;
import com.aml.scanner.repository.BlacklistRepository;
import com.aml.scanner.lucene.LuceneService;
import com.aml.scanner.util.PinyinUtil;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/blacklist")
@CrossOrigin(origins = "*")
public class BlacklistController {
    
    private final BlacklistRepository repository;
    private final LuceneService luceneService;
    
    public BlacklistController(BlacklistRepository repository, LuceneService luceneService) {
        this.repository = repository;
        this.luceneService = luceneService;
    }
    
    /**
     * 获取所有黑名单条目（包括禁用的）
     */
    @GetMapping
    public ResponseEntity<List<BlacklistEntry>> getAll() {
        List<BlacklistEntry> entries = repository.findAllByOrderByCreatedAtDesc();
        return ResponseEntity.ok(entries);
    }
    
    /**
     * 根据 ID 获取黑名单条目
     */
    @GetMapping("/{id}")
    public ResponseEntity<BlacklistEntry> getById(@PathVariable Long id) {
        return repository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * 添加黑名单条目
     */
    @PostMapping
    public ResponseEntity<BlacklistEntry> add(@Valid @RequestBody BlacklistEntry entry) {
        try {
            // 自动生成拼音
            if (entry.getName() != null) {
                entry.setNamePinyin(PinyinUtil.toPinyin(entry.getName()));
            }
            
            BlacklistEntry saved = repository.save(entry);
            
            try {
                luceneService.addDocument(saved);
            } catch (Exception e) {
                log.error("Failed to add Lucene document", e);
            }
            
            log.info("Added blacklist entry: {} (id={})", saved.getName(), saved.getId());
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            log.error("Failed to save entry", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 更新黑名单条目
     */
    @PutMapping("/{id}")
    public ResponseEntity<BlacklistEntry> update(
            @PathVariable Long id,
            @Valid @RequestBody BlacklistEntry entry) {
        try {
            return repository.findById(id)
                .map(existing -> {
                    existing.setName(entry.getName());
                    existing.setNameEn(entry.getNameEn());
                    existing.setIdType(entry.getIdType());
                    existing.setIdNumber(entry.getIdNumber());
                    existing.setCountry(entry.getCountry());
                    existing.setRemark(entry.getRemark());
                    existing.setRiskLevel(entry.getRiskLevel());
                    existing.setActive(entry.getActive());
                    
                    if (entry.getName() != null) {
                        existing.setNamePinyin(PinyinUtil.toPinyin(entry.getName()));
                    }
                    
                    BlacklistEntry saved = repository.save(existing);
                    
                    try {
                        luceneService.updateDocument(saved);
                    } catch (Exception e) {
                        log.error("Failed to update Lucene document", e);
                    }
                    
                    log.info("Updated blacklist entry: {} (id={})", saved.getName(), saved.getId());
                    return ResponseEntity.ok(saved);
                })
                .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            log.error("Failed to update entry", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 删除黑名单条目
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        try {
            repository.findById(id).ifPresent(entry -> {
                entry.setActive(false);
                repository.save(entry);
                
                try {
                    luceneService.deleteDocument(id);
                } catch (Exception e) {
                    log.error("Failed to delete Lucene document", e);
                }
                
                log.info("Deleted blacklist entry: {} (id={})", entry.getName(), id);
            });
            
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Failed to delete entry", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 扫描匹配
     */
    @PostMapping("/scan")
    public ResponseEntity<ScanResult> scan(@RequestBody ScanRequest request) {
        try {
            log.info("Scan request: name={}, idNumber={}", request.getName(), request.getIdNumber());
            
            // 构建查询对象
            BlacklistEntry query = new BlacklistEntry();
            query.setName(request.getName());
            query.setNameEn(request.getNameEn());
            query.setIdType(request.getIdType());
            query.setIdNumber(request.getIdNumber());
            query.setCountry(request.getCountry());
            
            double threshold = request.getThreshold() != null ? request.getThreshold() : 0.6;
            
            // 使用 Lucene 进行扫描
            ScanResult result = luceneService.scan(query, threshold);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Scan failed", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 批量扫描
     */
    @PostMapping("/scan/batch")
    public ResponseEntity<Map<String, Object>> scanBatch(@RequestBody List<ScanRequest> requests) {
        try {
            long startTime = System.currentTimeMillis();
            Map<String, Object> response = new HashMap<>();
            List<ScanResult> results = new java.util.ArrayList<>();
            long totalHits = 0;
            
            for (ScanRequest request : requests) {
                BlacklistEntry query = new BlacklistEntry();
                query.setName(request.getName());
                query.setNameEn(request.getNameEn());
                query.setIdNumber(request.getIdNumber());
                
                double threshold = request.getThreshold() != null ? request.getThreshold() : 0.6;
                ScanResult result = luceneService.scan(query, threshold);
                results.add(result);
                
                if (result.getHit()) {
                    totalHits += result.getMatchCount();
                }
            }
            
            response.put("total", requests.size());
            response.put("hits", totalHits);
            response.put("results", results);
            response.put("scanTimeMs", System.currentTimeMillis() - startTime);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Batch scan failed", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 重建索引
     */
    @PostMapping("/rebuild-index")
    public ResponseEntity<Map<String, String>> rebuildIndex() {
        try {
            luceneService.rebuildIndex();
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Index rebuilt successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Rebuild index failed", e);
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 统计信息
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalEntries", repository.countByActiveTrue());
        stats.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(stats);
    }
}
