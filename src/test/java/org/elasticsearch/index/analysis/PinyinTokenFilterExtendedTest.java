package org.elasticsearch.index.analysis;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.core.KeywordAnalyzer;
import org.apache.lucene.analysis.core.WhitespaceAnalyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.analysis.tokenattributes.CharTermAttribute;
import org.elasticsearch.analysis.PinyinConfig;
import org.junit.Test;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class PinyinTokenFilterExtendedTest {

    private List<String> filterTokens(String input, PinyinConfig config, Analyzer analyzer) throws IOException {
        StringReader sr = new StringReader(input);
        PinyinTokenFilter filter = new PinyinTokenFilter(analyzer.tokenStream("f", sr), config);
        filter.reset();
        List<String> tokens = new ArrayList<>();
        while (filter.incrementToken()) {
            CharTermAttribute attr = filter.getAttribute(CharTermAttribute.class);
            tokens.add(attr.toString());
        }
        filter.close();
        return tokens;
    }

    @Test(expected = ConfigErrorException.class)
    public void testInvalidConfigThrowsException() {
        PinyinConfig config = new PinyinConfig();
        config.keepFirstLetter = false;
        config.keepSeparateFirstLetter = false;
        config.keepFullPinyin = false;
        config.keepJoinedFullPinyin = false;
        new PinyinTokenFilter(new StandardAnalyzer().tokenStream("f", new StringReader("test")), config);
    }

    @Test
    public void testKeepJoinedFullPinyin() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFirstLetter = false;
        config.keepFullPinyin = false;
        config.keepJoinedFullPinyin = true;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = filterTokens("刘德华", config, new KeywordAnalyzer());
        assertTrue(tokens.contains("liudehua"));
    }

    @Test
    public void testRemoveDuplicateTerm() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFirstLetter = true;
        config.keepFullPinyin = true;
        config.keepOriginal = false;
        config.removeDuplicateTerm = true;
        config.ignorePinyinOffset = true;
        // Use KeywordAnalyzer so the whole input is one token processed at once
        List<String> tokens = filterTokens("的的", config, new KeywordAnalyzer());
        int count = 0;
        for (String t : tokens) {
            if (t.equals("de")) count++;
        }
        assertEquals(1, count);
    }

    @Test
    public void testKeepOriginal() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFirstLetter = true;
        config.keepFullPinyin = true;
        config.keepOriginal = true;
        config.ignorePinyinOffset = true;
        List<String> tokens = filterTokens("北京", config, new KeywordAnalyzer());
        assertTrue(tokens.contains("北京"));
        assertTrue(tokens.contains("bei"));
        assertTrue(tokens.contains("jing"));
    }

    @Test
    public void testKeepSeparateFirstLetter() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFirstLetter = true;
        config.keepSeparateFirstLetter = true;
        config.keepFullPinyin = true;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = filterTokens("中国", config, new KeywordAnalyzer());
        assertTrue(tokens.contains("z"));
        assertTrue(tokens.contains("g"));
        assertTrue(tokens.contains("zhong"));
        assertTrue(tokens.contains("guo"));
    }

    @Test
    public void testLimitFirstLetterLength() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFirstLetter = true;
        config.keepFullPinyin = false;
        config.keepOriginal = false;
        config.LimitFirstLetterLength = 3;
        config.ignorePinyinOffset = true;
        // 7 characters -> first letters "zhrmghg" truncated to 3
        List<String> tokens = filterTokens("中华人民共和国", config, new KeywordAnalyzer());
        boolean foundTruncated = false;
        for (String t : tokens) {
            if (t.length() == 3 && t.matches("[a-z]+")) {
                foundTruncated = true;
                break;
            }
        }
        assertTrue("Should contain a 3-char first-letter token", foundTruncated);
    }

    @Test
    public void testMixedChineseAndEnglish() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFirstLetter = true;
        config.keepFullPinyin = true;
        config.keepNoneChinese = true;
        config.keepNoneChineseTogether = true;
        config.noneChinesePinyinTokenize = false;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = filterTokens("hello世界", config, new KeywordAnalyzer());
        assertTrue(tokens.contains("shi"));
        assertTrue(tokens.contains("jie"));
    }

    @Test
    public void testWhitespaceAnalyzerMultipleWords() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFirstLetter = true;
        config.keepFullPinyin = true;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = filterTokens("北京 上海", config, new WhitespaceAnalyzer());
        assertTrue(tokens.contains("bei"));
        assertTrue(tokens.contains("jing"));
        assertTrue(tokens.contains("shang"));
        assertTrue(tokens.contains("hai"));
    }

    @Test
    public void testLowercaseEnabled() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFirstLetter = true;
        config.keepFullPinyin = true;
        config.keepNoneChinese = true;
        config.keepNoneChineseTogether = true;
        config.noneChinesePinyinTokenize = false;
        config.lowercase = true;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = filterTokens("ABC中国", config, new KeywordAnalyzer());
        assertTrue(tokens.contains("abc"));
    }

    @Test
    public void testTrimWhitespace() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFirstLetter = true;
        config.keepFullPinyin = true;
        config.keepOriginal = false;
        config.trimWhitespace = true;
        config.ignorePinyinOffset = true;
        List<String> tokens = filterTokens(" 中国 ", config, new KeywordAnalyzer());
        assertTrue(tokens.contains("zhong"));
        assertTrue(tokens.contains("guo"));
    }

    @Test
    public void testKeepNoneChineseInFirstLetter() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFirstLetter = true;
        config.keepFullPinyin = false;
        config.keepNoneChinese = true;
        config.keepNoneChineseInFirstLetter = true;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = filterTokens("A中国", config, new KeywordAnalyzer());
        // first letters should include 'a' from non-chinese
        boolean foundWithA = false;
        for (String t : tokens) {
            if (t.startsWith("a") && t.contains("z") && t.contains("g")) {
                foundWithA = true;
                break;
            }
        }
        assertTrue("First letter token should include non-Chinese chars", foundWithA);
    }

    @Test
    public void testKeepNoneChineseInJoinedFullPinyin() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFirstLetter = false;
        config.keepFullPinyin = false;
        config.keepJoinedFullPinyin = true;
        config.keepNoneChinese = true;
        config.keepNoneChineseInJoinedFullPinyin = true;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = filterTokens("X中国", config, new KeywordAnalyzer());
        boolean foundJoined = false;
        for (String t : tokens) {
            if (t.contains("x") && t.contains("zhong") && t.contains("guo")) {
                foundJoined = true;
                break;
            }
        }
        assertTrue("Joined full pinyin should include non-Chinese chars", foundJoined);
    }

    @Test
    public void testNoneChinesePinyinTokenize() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFirstLetter = false;
        config.keepFullPinyin = true;
        config.keepNoneChinese = true;
        config.keepNoneChineseTogether = true;
        config.noneChinesePinyinTokenize = true;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = filterTokens("liudehua", config, new KeywordAnalyzer());
        assertTrue(tokens.contains("liu"));
        assertTrue(tokens.contains("de"));
        assertTrue(tokens.contains("hua"));
    }

    @Test
    public void testKeepNoneChineseTogetherFalse() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFirstLetter = true;
        config.keepFullPinyin = true;
        config.keepNoneChinese = true;
        config.keepNoneChineseTogether = false;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = filterTokens("AB中国", config, new KeywordAnalyzer());
        assertTrue(tokens.contains("a"));
        assertTrue(tokens.contains("b"));
    }

    @Test
    public void testNumbersAsInput() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFirstLetter = true;
        config.keepFullPinyin = true;
        config.keepNoneChinese = true;
        config.keepNoneChineseTogether = true;
        config.noneChinesePinyinTokenize = false;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = filterTokens("123中国", config, new KeywordAnalyzer());
        assertTrue(tokens.contains("123"));
    }
}
