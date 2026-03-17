package com.aml.scanner.lucene;

import com.aml.scanner.model.BlacklistEntry;
import com.aml.scanner.model.ScanResult;
import com.aml.scanner.model.ScanResult.MatchDetail;
import com.aml.scanner.repository.BlacklistRepository;
import com.aml.scanner.util.PinyinUtil;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.*;
import org.apache.lucene.index.*;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.*;
import org.apache.lucene.search.highlight.*;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@Slf4j
@Service
public class LuceneService {
    
    @Value("${aml.scanner.index-path:./data/lucene_index}")
    private String indexPath;
    
    @Value("${aml.scanner.match-threshold:0.6}")
    private double defaultThreshold;
    
    private final BlacklistRepository blacklistRepository;
    
    private Directory directory;
    private IndexWriter indexWriter;
    private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();
    
    private static final String FIELD_ID = "id";
    private static final String FIELD_NAME = "name";
    private static final String FIELD_NAME_EN = "nameEn";
    private static final String FIELD_NAME_PINYIN = "namePinyin";
    private static final String FIELD_NAME_INITIALS = "nameInitials";
    private static final String FIELD_ID_TYPE = "idType";
    private static final String FIELD_ID_NUMBER = "idNumber";
    private static final String FIELD_COUNTRY = "country";
    private static final String FIELD_RISK_LEVEL = "riskLevel";
    private static final String FIELD_REMARK = "remark";
    
    public LuceneService(BlacklistRepository blacklistRepository) {
        this.blacklistRepository = blacklistRepository;
    }
    
    @PostConstruct
    public void init() throws IOException {
        log.info("Initializing Lucene index at: {}", indexPath);
        Files.createDirectories(Paths.get(indexPath));
        directory = FSDirectory.open(Paths.get(indexPath));
        
        Analyzer analyzer = new StandardAnalyzer();
        IndexWriterConfig config = new IndexWriterConfig(analyzer);
        config.setOpenMode(IndexWriterConfig.OpenMode.CREATE_OR_APPEND);
        
        indexWriter = new IndexWriter(directory, config);
        
        // 初始化索引（如果为空）
        try {
            IndexReader reader = DirectoryReader.open(directory);
            if (reader == null || reader.numDocs() == 0) {
                if (reader != null) reader.close();
                rebuildIndex();
            } else {
                reader.close();
            }
        } catch (IOException e) {
            log.error("Failed to check index docs count", e);
            try {
                rebuildIndex();
            } catch (IOException ex) {
                log.error("Failed to rebuild index", ex);
            }
        }
        
        log.info("Lucene index initialized successfully");
    }
    
    @PreDestroy
    public void destroy() throws IOException {
        if (indexWriter != null) {
            indexWriter.close();
        }
        if (directory != null) {
            directory.close();
        }
        log.info("Lucene resources closed");
    }
    
    /**
     * 重建整个索引
     */
    public void rebuildIndex() throws IOException {
        rwLock.writeLock().lock();
        try {
            log.info("Rebuilding index from database...");
            indexWriter.deleteAll();
            
            List<BlacklistEntry> entries = blacklistRepository.findByActiveTrue();
            for (BlacklistEntry entry : entries) {
                addDocument(entry);
            }
            
            indexWriter.commit();
            log.info("Index rebuilt with {} documents", entries.size());
        } finally {
            rwLock.writeLock().unlock();
        }
    }
    
    /**
     * 添加单个文档到索引
     */
    public void addDocument(BlacklistEntry entry) throws IOException {
        Document doc = new Document();
        
        doc.add(new StringField(FIELD_ID, entry.getId().toString(), Field.Store.YES));
        
        // 只索引非空字段
        if (StringUtils.isNotBlank(entry.getName())) {
            // 中文姓名使用 StringField 不分词，精确匹配
            doc.add(new StringField(FIELD_NAME, entry.getName(), Field.Store.YES));
            
            String pinyin = PinyinUtil.toPinyin(entry.getName());
            doc.add(new TextField(FIELD_NAME_PINYIN, pinyin, Field.Store.YES));
            
            String initials = PinyinUtil.toPinyinInitials(entry.getName());
            doc.add(new StringField(FIELD_NAME_INITIALS, initials, Field.Store.YES));
        }
        
        if (StringUtils.isNotBlank(entry.getNameEn())) {
            doc.add(new TextField(FIELD_NAME_EN, entry.getNameEn().toLowerCase(), Field.Store.YES));
        }
        
        if (StringUtils.isNotBlank(entry.getIdType())) {
            doc.add(new TextField(FIELD_ID_TYPE, entry.getIdType(), Field.Store.YES));
        }
        if (StringUtils.isNotBlank(entry.getIdNumber())) {
            doc.add(new StringField(FIELD_ID_NUMBER, entry.getIdNumber().toLowerCase(), Field.Store.YES));
        }
        doc.add(new TextField(FIELD_COUNTRY, StringUtils.defaultString(entry.getCountry()), Field.Store.YES));
        doc.add(new StringField(FIELD_RISK_LEVEL, String.valueOf(entry.getRiskLevel()), Field.Store.YES));
        doc.add(new TextField(FIELD_REMARK, StringUtils.defaultString(entry.getRemark()), Field.Store.YES));
        
        indexWriter.addDocument(doc);
        indexWriter.commit();
    }
    
    /**
     * 从索引删除文档
     */
    public void deleteDocument(Long id) throws IOException {
        rwLock.writeLock().lock();
        try {
            Term term = new Term(FIELD_ID, id.toString());
            indexWriter.deleteDocuments(term);
            indexWriter.commit();
            log.info("Deleted document with id: {}", id);
        } finally {
            rwLock.writeLock().unlock();
        }
    }
    
    /**
     * 更新索引中的文档
     */
    public void updateDocument(BlacklistEntry entry) throws IOException {
        rwLock.writeLock().lock();
        try {
            deleteDocument(entry.getId());
            addDocument(entry);
            log.info("Updated document with id: {}", entry.getId());
        } finally {
            rwLock.writeLock().unlock();
        }
    }
    
    /**
     * 执行扫描匹配（增强版：支持同音字、形近字匹配）
     */
    public ScanResult scan(BlacklistEntry query, double threshold) throws IOException {
        long startTime = System.currentTimeMillis();
        
        rwLock.readLock().lock();
        try {
            IndexReader reader = DirectoryReader.open(directory);
            IndexSearcher searcher = new IndexSearcher(reader);
            
            List<MatchDetail> matches = new ArrayList<>();
            
            // 构建查询
            List<BooleanClause> clauses = new ArrayList<>();
            
            if (StringUtils.isNotBlank(query.getName())) {
                String name = query.getName();
                
                // 中文姓名精确匹配（StringField 不分词）
                Query nameQuery = new TermQuery(new Term(FIELD_NAME, name));
                clauses.add(new BooleanClause(nameQuery, BooleanClause.Occur.SHOULD));
                
                // 同音字匹配
                Set<String> homophoneVariants = PinyinUtil.getHomophoneVariants(name);
                for (String variant : homophoneVariants) {
                    if (!variant.equals(name)) {
                        Query homoQuery = new TermQuery(new Term(FIELD_NAME, variant));
                        clauses.add(new BooleanClause(homoQuery, BooleanClause.Occur.SHOULD));
                    }
                }
                
                // 形近字匹配
                Set<String> similarVariants = PinyinUtil.getSimilarCharVariants(name);
                for (String variant : similarVariants) {
                    if (!variant.equals(name)) {
                        Query similarQuery = new TermQuery(new Term(FIELD_NAME, variant));
                        clauses.add(new BooleanClause(similarQuery, BooleanClause.Occur.SHOULD));
                    }
                }
                
                // 判断输入是否为拼音，如果是则直接匹配拼音字段
                if (name.matches("[a-zA-Z\\s]+")) {
                    // 拼音匹配
                    Query pinyinQuery = new PrefixQuery(new Term(FIELD_NAME_PINYIN, name.toLowerCase()));
                    clauses.add(new BooleanClause(pinyinQuery, BooleanClause.Occur.SHOULD));
                    
                    // 首字母匹配
                    String initials = PinyinUtil.toPinyinInitialsFromPinyin(name);
                    if (initials != null && !initials.isEmpty()) {
                        Query initialsQuery = new PrefixQuery(new Term(FIELD_NAME_INITIALS, initials.toLowerCase()));
                        clauses.add(new BooleanClause(initialsQuery, BooleanClause.Occur.SHOULD));
                    }
                } else {
                    // 中文转拼音匹配
                    String pinyin = PinyinUtil.toPinyin(name);
                    String initials = PinyinUtil.toPinyinInitials(name);
                    
                    // 拼音匹配
                    Query pinyinQuery = new PrefixQuery(new Term(FIELD_NAME_PINYIN, pinyin));
                    clauses.add(new BooleanClause(pinyinQuery, BooleanClause.Occur.SHOULD));
                    
                    // 首字母匹配
                    Query initialsQuery = new PrefixQuery(new Term(FIELD_NAME_INITIALS, initials));
                    clauses.add(new BooleanClause(initialsQuery, BooleanClause.Occur.SHOULD));
                }
            }
            
            if (StringUtils.isNotBlank(query.getNameEn())) {
                Query nameEnQuery = new TermQuery(new Term(FIELD_NAME_EN, query.getNameEn().toLowerCase()));
                clauses.add(new BooleanClause(nameEnQuery, BooleanClause.Occur.SHOULD));
            }
            
            if (StringUtils.isNotBlank(query.getIdNumber())) {
                Query idQuery = new TermQuery(new Term(FIELD_ID_NUMBER, query.getIdNumber().toLowerCase()));
                clauses.add(new BooleanClause(idQuery, BooleanClause.Occur.SHOULD));
            }
            
            if (clauses.isEmpty()) {
                return ScanResult.noHit(System.currentTimeMillis() - startTime);
            }
            
            BooleanQuery.Builder booleanQueryBuilder = new BooleanQuery.Builder();
            for (BooleanClause clause : clauses) {
                booleanQueryBuilder.add(clause);
            }
            booleanQueryBuilder.setMinimumNumberShouldMatch(1);
            BooleanQuery booleanQuery = booleanQueryBuilder.build();
            
            TopDocs topDocs = searcher.search(booleanQuery, 100);
            
            // 创建高亮器
            Analyzer analyzer = new StandardAnalyzer();
            Query highlightQuery;
            try {
                QueryParser parser = new QueryParser(FIELD_NAME, analyzer);
                highlightQuery = parser.parse(query.getName() != null ? query.getName() : "*");
            } catch (Exception e) {
                log.warn("Failed to parse query for highlighter", e);
                highlightQuery = booleanQuery;
            }
            
            Highlighter highlighter = new Highlighter(
                new SimpleHTMLFormatter("<mark>", "</mark>"),
                new QueryScorer(highlightQuery)
            );
            
            for (ScoreDoc scoreDoc : topDocs.scoreDocs) {
                float score = scoreDoc.score;
                
                // 归一化分数到 0-1 范围
                double normalizedScore = normalizeScore(score, topDocs);
                
                if (normalizedScore >= threshold) {
                    Document doc = searcher.doc(scoreDoc.doc);
                    
                    String matchedField = determineMatchedField(searcher, scoreDoc.doc, booleanQuery);
                    String highlight = null;
                    try {
                        highlight = highlighter.getBestFragment(analyzer, FIELD_NAME, doc.get(FIELD_NAME));
                    } catch (Exception e) {
                        log.warn("Failed to get highlight fragment", e);
                        highlight = doc.get(FIELD_NAME);
                    }
                    
                    // 获取名称，优先使用高亮名称，然后是中文名，最后是英文名
                    String name = doc.get(FIELD_NAME);
                    String nameEn = doc.get(FIELD_NAME_EN);
                    String displayName = StringUtils.defaultString(highlight, 
                        StringUtils.defaultString(name, nameEn));
                    String blacklistName = StringUtils.defaultString(name, nameEn);
                    
                    // 根据匹配类型调整分数
                    double adjustedScore = normalizedScore;
                    String matchType = getMatchType(normalizedScore);
                    
                    // 检查是否为同音字匹配
                    if (query.getName() != null && name != null && 
                        !query.getName().equals(name) && 
                        PinyinUtil.areHomophones(query.getName().charAt(0), name.charAt(0))) {
                        adjustedScore = Math.min(normalizedScore, 0.85);
                        matchType = "同音字匹配";
                    }
                    
                    // 检查是否为形近字匹配
                    if (query.getName() != null && name != null && 
                        !query.getName().equals(name) && 
                        PinyinUtil.areSimilarChars(query.getName().charAt(0), name.charAt(0))) {
                        adjustedScore = Math.min(normalizedScore, 0.80);
                        matchType = "形近字匹配";
                    }
                    
                    // 如果是前缀匹配（输入"张"匹配"张三"），降低分数
                    if (query.getName() != null && name != null && 
                        name.startsWith(query.getName()) && !name.equals(query.getName())) {
                        // 前缀匹配最高 80 分
                        adjustedScore = Math.min(normalizedScore, 0.8);
                        matchType = "前缀匹配";
                    }
                    
                    MatchDetail detail = new MatchDetail(
                        Long.parseLong(doc.get(FIELD_ID)),
                        blacklistName,
                        Math.min(adjustedScore * 100, 100.0),
                        matchType,
                        matchedField,
                        displayName,
                        Integer.parseInt(doc.get(FIELD_RISK_LEVEL)),
                        doc.get(FIELD_REMARK)
                    );
                    
                    matches.add(detail);
                }
            }
            
            reader.close();
            
            // 按分数排序
            matches.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));
            
            boolean hit = !matches.isEmpty();
            log.info("Scan completed: hit={}, matches={}, time={}ms", hit, matches.size(), 
                     System.currentTimeMillis() - startTime);
            
            return new ScanResult(hit, matches.size(), matches, System.currentTimeMillis() - startTime);
            
        } finally {
            rwLock.readLock().unlock();
        }
    }
    
    /**
     * 归一化分数到 0-1 范围
     */
    private double normalizeScore(float score, TopDocs topDocs) {
        if (topDocs.totalHits.value == 0) return 0;
        
        float maxScore = topDocs.scoreDocs.length > 0 ? topDocs.scoreDocs[0].score : 1.0f;
        return maxScore > 0 ? score / maxScore : 0;
    }
    
    /**
     * 确定匹配的字段
     */
    private String determineMatchedField(IndexSearcher searcher, int docId, Query query) throws IOException {
        // 简化实现，实际可以分析 Query 来确定具体匹配字段
        return "name";
    }
    
    /**
     * 根据分数确定匹配类型
     */
    private String getMatchType(double score) {
        if (score >= 0.95) return "精确匹配";
        if (score >= 0.85) return "高度相似";
        if (score >= 0.75) return "中度相似";
        if (score >= 0.6) return "低度相似";
        return "拼音/首字母匹配";
    }
    
    /**
     * 计算编辑距离（Levenshtein Distance）
     * 用于相近字匹配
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
                
                // 如果允许替换操作，增加 Transposition 支持
                if (i > 1 && j > 1 && 
                    s1.charAt(i - 1) == s2.charAt(j - 2) && 
                    s1.charAt(i - 2) == s2.charAt(j - 1)) {
                    dp[i][j] = Math.min(dp[i][j], dp[i - 2][j - 2] + cost);
                }
            }
        }
        
        return dp[s1.length()][s2.length()];
    }
}
