package org.example.recommend;

import com.huaban.analysis.jieba.JiebaSegmenter;
import org.example.DTO.BlogDoc;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
public class KeywordRecommendationGenerator {

    // 建议做成单例（static final）以减少反复创建开销
    private static final JiebaSegmenter SEGMENTER = new JiebaSegmenter();

    /** 可根据业务扩充或改为读取外部文件 */
    private static final Set<String> STOP_WORDS = Set.of(
            "的", "了", "和", "是", "在", "我", "有", "也", "就", "不",
            "the", "is", "一个"
    );

    /** 允许的“合法词”正则：至少 2 个汉字/字母/数字，排除纯符号 */
    private static final Pattern VALID_WORD =
            Pattern.compile("(?i)^[\\p{IsHan}\\p{L}\\p{N}]{2,}$");
    // (?i)               → 不区分大小写
    // \\p{IsHan}         → 任意汉字
    // \\p{L} / \\p{N}    → 任意字母 / 数字
    // {2,}               → 长度 ≥ 2

    /**
     * @param docs 最近浏览的文章（已含 Markdown → 纯文本转换）
     * @param topK 返回前 K 个关键词
     * @return List<String> 关键词
     */
    public List<String> generate(List<BlogDoc> docs, int topK) {
        if (docs == null || docs.isEmpty()) {
            return List.of();
        }

        Map<String, Double> tf = new HashMap<>();
        Map<String, Integer> df = new HashMap<>();
        int N = docs.size();

        // 计算 TF & DF
        docs.forEach(d -> {
            List<String> terms = SEGMENTER.sentenceProcess(d.mergedPlainText());
            Set<String> seenInDoc = new HashSet<>();
            for (String term : terms) {
                if (shouldFilter(term)) continue;          // 去掉无效词

                tf.merge(term, 1D, Double::sum);           // 词频
                if (seenInDoc.add(term)) {                 // 文档频
                    df.merge(term, 1, Integer::sum);
                }
            }
        });

        // TF‑IDF 计算 + Top‑K
        //TF-IDF(term) = TF(term) × log(N / (1 + DF(term)))
        return tf.entrySet().stream()
                .map(e -> Map.entry(
                        e.getKey(),
                        e.getValue() * Math.log((double) N / (1 + df.getOrDefault(e.getKey(), 1)))
                ))
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(topK)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /** 过滤规则：空白 / 停用词 / 不符合 VALID_WORD */
    private boolean shouldFilter(String term) {
        return term == null
                || term.isBlank()
                || STOP_WORDS.contains(term)
                || !VALID_WORD.matcher(term).matches();
    }
}