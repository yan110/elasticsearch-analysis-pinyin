package org.elasticsearch.index.analysis;

import org.apache.lucene.analysis.TokenStream;
import org.apache.lucene.analysis.tokenattributes.CharTermAttribute;
import org.elasticsearch.analysis.PinyinConfig;
import org.junit.Test;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class PinyinAnalyzerTest {

    private List<String> analyze(String input, PinyinConfig config) throws IOException {
        PinyinAnalyzer analyzer = new PinyinAnalyzer(config);
        TokenStream stream = analyzer.tokenStream("test", new StringReader(input));
        stream.reset();
        List<String> tokens = new ArrayList<>();
        while (stream.incrementToken()) {
            CharTermAttribute attr = stream.getAttribute(CharTermAttribute.class);
            tokens.add(attr.toString());
        }
        stream.end();
        stream.close();
        analyzer.close();
        return tokens;
    }

    @Test
    public void testBasicAnalysis() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = true;
        config.keepFirstLetter = true;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = analyze("中国", config);
        assertTrue(tokens.contains("zhong"));
        assertTrue(tokens.contains("guo"));
        assertTrue(tokens.contains("zg"));
    }

    @Test
    public void testAnalyzerWithKeepOriginal() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = true;
        config.keepFirstLetter = true;
        config.keepOriginal = true;
        config.ignorePinyinOffset = true;
        List<String> tokens = analyze("北京", config);
        assertTrue(tokens.contains("北京"));
        assertTrue(tokens.contains("bei"));
        assertTrue(tokens.contains("jing"));
    }

    @Test
    public void testAnalyzerJoinedFullPinyin() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = false;
        config.keepFirstLetter = false;
        config.keepJoinedFullPinyin = true;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = analyze("中国", config);
        assertTrue(tokens.contains("zhongguo"));
    }

    @Test
    public void testAnalyzerReuse() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = true;
        config.keepFirstLetter = true;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;

        PinyinAnalyzer analyzer = new PinyinAnalyzer(config);

        // First analysis
        TokenStream stream1 = analyzer.tokenStream("test", new StringReader("中国"));
        stream1.reset();
        List<String> tokens1 = new ArrayList<>();
        while (stream1.incrementToken()) {
            tokens1.add(stream1.getAttribute(CharTermAttribute.class).toString());
        }
        stream1.end();
        stream1.close();

        // Second analysis - reuse
        TokenStream stream2 = analyzer.tokenStream("test", new StringReader("北京"));
        stream2.reset();
        List<String> tokens2 = new ArrayList<>();
        while (stream2.incrementToken()) {
            tokens2.add(stream2.getAttribute(CharTermAttribute.class).toString());
        }
        stream2.end();
        stream2.close();
        analyzer.close();

        assertTrue(tokens1.contains("zhong"));
        assertTrue(tokens2.contains("bei"));
    }

    @Test
    public void testAnalyzerWithMixedInput() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = true;
        config.keepFirstLetter = true;
        config.keepNoneChinese = true;
        config.keepNoneChineseTogether = true;
        config.noneChinesePinyinTokenize = false;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = analyze("hello世界", config);
        assertTrue(tokens.contains("shi"));
        assertTrue(tokens.contains("jie"));
    }

    @Test
    public void testAnalyzerEmptyInput() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = true;
        config.keepFirstLetter = true;
        config.ignorePinyinOffset = true;
        List<String> tokens = analyze("", config);
        assertTrue(tokens.isEmpty());
    }

    @Test
    public void testAnalyzerSingleCharacter() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = true;
        config.keepFirstLetter = true;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = analyze("人", config);
        assertTrue(tokens.contains("ren"));
    }

    @Test
    public void testAnalyzerLowercaseDisabled() throws IOException {
        PinyinConfig config = new PinyinConfig();
        config.keepFullPinyin = true;
        config.keepFirstLetter = true;
        config.keepNoneChinese = true;
        config.keepNoneChineseTogether = true;
        config.noneChinesePinyinTokenize = false;
        config.lowercase = false;
        config.keepOriginal = false;
        config.ignorePinyinOffset = true;
        List<String> tokens = analyze("ABC中国", config);
        assertTrue(tokens.contains("ABC"));
    }
}
