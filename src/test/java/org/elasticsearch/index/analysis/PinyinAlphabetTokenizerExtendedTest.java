package org.elasticsearch.index.analysis;

import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class PinyinAlphabetTokenizerExtendedTest {

    @Test
    public void testSinglePinyin() {
        Assert.assertEquals(Arrays.asList("wo"), PinyinAlphabetTokenizer.walk("wo"));
    }

    @Test
    public void testMultiplePinyin() {
        Assert.assertEquals(
                Arrays.asList("ni", "hao"),
                PinyinAlphabetTokenizer.walk("nihao"));
    }

    @Test
    public void testUpperCaseInput() {
        // walk lowercases the input
        Assert.assertEquals(
                Arrays.asList("bei", "jing"),
                PinyinAlphabetTokenizer.walk("BeiJing"));
    }

    @Test
    public void testMixedNumbersAndPinyin() {
        List<String> result = PinyinAlphabetTokenizer.walk("123abc");
        Assert.assertEquals(Arrays.asList("123", "a", "b", "c"), result);
    }

    @Test
    public void testPureNumbers() {
        Assert.assertEquals(Arrays.asList("456"), PinyinAlphabetTokenizer.walk("456"));
    }

    @Test
    public void testSingleCharacter() {
        Assert.assertEquals(Arrays.asList("a"), PinyinAlphabetTokenizer.walk("a"));
    }

    @Test
    public void testLongCompoundPinyin() {
        List<String> result = PinyinAlphabetTokenizer.walk("zhongguoren");
        Assert.assertEquals(Arrays.asList("zhong", "guo", "ren"), result);
    }

    @Test
    public void testPinyinWithNumbersInBetween() {
        List<String> result = PinyinAlphabetTokenizer.walk("ni3hao");
        // numbers split the pinyin
        Assert.assertTrue(result.contains("ni"));
        Assert.assertTrue(result.contains("3"));
        Assert.assertTrue(result.contains("hao"));
    }

    @Test
    public void testEmptyString() {
        List<String> result = PinyinAlphabetTokenizer.walk("");
        Assert.assertTrue(result.isEmpty());
    }

    @Test
    public void testAllTones() {
        // zhuang is a valid pinyin
        List<String> result = PinyinAlphabetTokenizer.walk("zhuang");
        Assert.assertEquals(Arrays.asList("zhuang"), result);
    }

    @Test
    public void testNonPinyinLetters() {
        // "xyz" are not valid pinyins, should pass through
        List<String> result = PinyinAlphabetTokenizer.walk("xyz");
        Assert.assertFalse(result.isEmpty());
    }

    @Test
    public void testTrailingNumbers() {
        List<String> result = PinyinAlphabetTokenizer.walk("liu99");
        Assert.assertEquals(Arrays.asList("liu", "99"), result);
    }

    @Test
    public void testLeadingNumbers() {
        List<String> result = PinyinAlphabetTokenizer.walk("99liu");
        Assert.assertEquals(Arrays.asList("99", "liu"), result);
    }

    @Test
    public void testPinyinAlphabetDictSingleton() {
        PinyinAlphabetDict dict1 = PinyinAlphabetDict.getInstance();
        PinyinAlphabetDict dict2 = PinyinAlphabetDict.getInstance();
        Assert.assertSame(dict1, dict2);
    }

    @Test
    public void testPinyinAlphabetDictMatchValid() {
        Assert.assertTrue(PinyinAlphabetDict.getInstance().match("zhong"));
        Assert.assertTrue(PinyinAlphabetDict.getInstance().match("liu"));
        Assert.assertTrue(PinyinAlphabetDict.getInstance().match("wo"));
    }

    @Test
    public void testPinyinAlphabetDictMatchInvalid() {
        Assert.assertFalse(PinyinAlphabetDict.getInstance().match("xyz"));
        Assert.assertFalse(PinyinAlphabetDict.getInstance().match(""));
        Assert.assertFalse(PinyinAlphabetDict.getInstance().match("zzz"));
    }
}
