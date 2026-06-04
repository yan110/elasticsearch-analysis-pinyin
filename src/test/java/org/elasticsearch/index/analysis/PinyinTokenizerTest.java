package org.elasticsearch.index.analysis;

import org.apache.lucene.analysis.tokenattributes.CharTermAttribute;
import org.elasticsearch.analysis.PinyinConfig;
import org.junit.Test;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class PinyinTokenizerTest {

    private List<String> tokenize(String input, PinyinConfig config) throws IOException {
        PinyinTokenizer tokenizer = new PinyinTokenizer(config);
        tokenizer.setReader(new StringReader(input));
        tokenizer.reset();
        List<String> tokens = new ArrayList<>();
        while (tokenizer.incrementToken()) {
            CharTermAttribute attr = tokenizer.getAttribute(CharTermAttribute.class);
            tokens.add(attr.toString());
        }
        tokenizer.close();
        return tokens;
    }

    @Test(expected = ConfigErrorException.class)
    public void testInvalidConfigThrowsException() {
        PinyinConfig config = new PinyinConfig();
        config.keepFirstLetter = false;
        config.keepSeparateFirstLetter = false;
        config.keepFullPinyin = false;
        config.keepJoinedFullPinyin = false;
        new PinyinTokenizer(config);
    }

    @Test
    public void testBasicChinesePinyin() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = true;
        config.keepFirstLetter = true;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = tokenize("刘德华", config);
        assertTrue(tokens.contains("liu"));
        assertTrue(tokens.contains("de"));
        assertTrue(tokens.contains("hua"));
        assertTrue(tokens.contains("ldh"));
    }

    @Test
    public void testKeepOriginal() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = true;
        config.keepFirstLetter = true;
        config.keepOriginal = true;
        config.ignorePinyinOffset = true;
        List<String> tokens = tokenize("北京", config);
        assertTrue(tokens.contains("北京"));
        assertTrue(tokens.contains("bei"));
        assertTrue(tokens.contains("jing"));
    }

    @Test
    public void testKeepJoinedFullPinyin() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = false;
        config.keepFirstLetter = false;
        config.keepJoinedFullPinyin = true;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = tokenize("刘德华", config);
        assertTrue(tokens.contains("liudehua"));
    }

    @Test
    public void testKeepSeparateFirstLetter() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = true;
        config.keepFirstLetter = true;
        config.keepSeparateFirstLetter = true;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = tokenize("中国", config);
        assertTrue(tokens.contains("z"));
        assertTrue(tokens.contains("g"));
        assertTrue(tokens.contains("zhong"));
        assertTrue(tokens.contains("guo"));
    }

    @Test
    public void testKeepNoneChineseFalse() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = true;
        config.keepFirstLetter = true;
        config.keepNoneChinese = false;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = tokenize("hello世界", config);
        assertTrue(tokens.contains("shi"));
        assertTrue(tokens.contains("jie"));
        // "hello" should not appear as a token since keepNoneChinese is false
        assertFalse(tokens.contains("hello"));
    }

    @Test
    public void testKeepNoneChineseTrue() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = true;
        config.keepFirstLetter = true;
        config.keepNoneChinese = true;
        config.keepNoneChineseTogether = true;
        config.noneChinesePinyinTokenize = false;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = tokenize("test世界", config);
        assertTrue(tokens.contains("test"));
    }

    @Test
    public void testRemoveDuplicateTerm() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = true;
        config.keepFirstLetter = true;
        config.keepOriginal = false;
        config.removeDuplicateTerm = true;
        config.ignorePinyinOffset = true;
        List<String> tokens = tokenize("的的", config);
        // with removeDuplicateTerm, "de" should appear only once
        int count = 0;
        for (String t : tokens) {
            if (t.equals("de")) count++;
        }
        assertEquals(1, count);
    }

    @Test
    public void testLimitFirstLetterLength() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = false;
        config.keepFirstLetter = true;
        config.keepOriginal = false;
        config.LimitFirstLetterLength = 2;
        config.ignorePinyinOffset = true;
        List<String> tokens = tokenize("中华人民共和国", config);
        // first letter string should be truncated to 2 chars
        boolean foundTruncated = false;
        for (String t : tokens) {
            if (t.length() == 2 && !t.contains("中")) {
                foundTruncated = true;
                break;
            }
        }
        assertTrue("Should have a 2-char first letter token", foundTruncated);
    }

    @Test
    public void testLowercaseOption() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = true;
        config.keepFirstLetter = true;
        config.keepNoneChinese = true;
        config.keepNoneChineseTogether = true;
        config.noneChinesePinyinTokenize = false;
        config.lowercase = true;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = tokenize("ABC世界", config);
        assertTrue(tokens.contains("abc"));
        assertFalse(tokens.contains("ABC"));
    }

    @Test
    public void testKeepNoneChineseTogetherFalse() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = true;
        config.keepFirstLetter = true;
        config.keepNoneChinese = true;
        config.keepNoneChineseTogether = false;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = tokenize("AB中国", config);
        assertTrue(tokens.contains("a"));
        assertTrue(tokens.contains("b"));
    }

    @Test
    public void testEmptyInput() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = true;
        config.keepFirstLetter = true;
        config.ignorePinyinOffset = true;
        List<String> tokens = tokenize("", config);
        assertTrue(tokens.isEmpty());
    }

    @Test
    public void testPureAsciiInput() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = true;
        config.keepFirstLetter = true;
        config.keepNoneChinese = true;
        config.keepNoneChineseTogether = true;
        config.noneChinesePinyinTokenize = true;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = tokenize("hello", config);
        assertFalse(tokens.isEmpty());
    }

    @Test
    public void testResetAndReuse() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = true;
        config.keepFirstLetter = true;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;

        PinyinTokenizer tokenizer = new PinyinTokenizer(config);

        // First use
        tokenizer.setReader(new StringReader("中国"));
        tokenizer.reset();
        List<String> tokens1 = new ArrayList<>();
        while (tokenizer.incrementToken()) {
            tokens1.add(tokenizer.getAttribute(CharTermAttribute.class).toString());
        }
        tokenizer.end();
        tokenizer.close();

        // Second use after reset
        tokenizer.setReader(new StringReader("北京"));
        tokenizer.reset();
        List<String> tokens2 = new ArrayList<>();
        while (tokenizer.incrementToken()) {
            tokens2.add(tokenizer.getAttribute(CharTermAttribute.class).toString());
        }
        tokenizer.end();
        tokenizer.close();

        assertTrue(tokens1.contains("zhong"));
        assertTrue(tokens2.contains("bei"));
    }

    @Test
    public void testNoneChinesePinyinTokenize() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = true;
        config.keepFirstLetter = false;
        config.keepNoneChinese = true;
        config.keepNoneChineseTogether = true;
        config.noneChinesePinyinTokenize = true;
        config.keepOriginal = false;
        config.keepJoinedFullPinyin = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = tokenize("liudehua", config);
        assertTrue(tokens.contains("liu"));
        assertTrue(tokens.contains("de"));
        assertTrue(tokens.contains("hua"));
    }

    @Test
    public void testKeepNoneChineseInJoinedFullPinyin() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = false;
        config.keepFirstLetter = false;
        config.keepJoinedFullPinyin = true;
        config.keepNoneChinese = true;
        config.keepNoneChineseInJoinedFullPinyin = true;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = tokenize("test中国", config);
        boolean foundJoined = false;
        for (String t : tokens) {
            if (t.contains("zhong") && t.contains("guo") && t.contains("test")) {
                foundJoined = true;
                break;
            }
        }
        assertTrue("Should contain joined full pinyin with non-Chinese", foundJoined);
    }

    @Test
    public void testFixedPinyinOffset() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = true;
        config.keepFirstLetter = true;
        config.keepOriginal = false;
        config.fixedPinyinOffset = true;
        config.noneChinesePinyinTokenize = true;
        config.keepNoneChinese = true;
        config.ignorePinyinOffset = true;
        List<String> tokens = tokenize("liudehua中国", config);
        assertFalse(tokens.isEmpty());
    }

    @Test
    public void testNumbersInInput() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = true;
        config.keepFirstLetter = true;
        config.keepNoneChinese = true;
        config.keepNoneChineseTogether = true;
        config.noneChinesePinyinTokenize = false;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = tokenize("123中国", config);
        assertTrue(tokens.contains("123"));
    }
}
