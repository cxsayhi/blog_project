package org.example.DTO;

import java.time.LocalDateTime;

public record BlogDoc(Long id,
                      Long userId,
                      String title,
                      String content,   // Markdown 原文
                      LocalDateTime createdAt) {

    /** 合并标题+正文（去除 Markdown）做关键词抽取 */
    public String mergedPlainText() {
        var html     = com.vladsch.flexmark.html2md.converter.FlexmarkHtmlConverter.builder().build().convert(content);
        var stripped = html.replaceAll("[\\p{Punct}]", " "); // 简易去符号
        return title + " " + stripped;
    }
}