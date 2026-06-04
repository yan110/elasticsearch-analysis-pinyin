package org.elasticsearch.analysis;

import org.elasticsearch.common.settings.Settings;
import org.junit.Test;

import static org.junit.Assert.*;

public class PinyinConfigTest {

    @Test
    public void testDefaultConstructorValues() {
        PinyinConfig config = new PinyinConfig();
        assertTrue(config.lowercase);
        assertTrue(config.trimWhitespace);
        assertTrue(config.keepNoneChinese);
        assertTrue(config.keepNoneChineseInFirstLetter);
        assertFalse(config.keepNoneChineseInJoinedFullPinyin);
        assertFalse(config.keepOriginal);
        assertTrue(config.keepFirstLetter);
        assertFalse(config.keepSeparateFirstLetter);
        assertTrue(config.keepNoneChineseTogether);
        assertTrue(config.noneChinesePinyinTokenize);
        assertEquals(16, config.LimitFirstLetterLength);
        assertTrue(config.keepFullPinyin);
        assertFalse(config.keepJoinedFullPinyin);
        assertFalse(config.removeDuplicateTerm);
        assertFalse(config.fixedPinyinOffset);
        assertTrue(config.ignorePinyinOffset);
    }

    @Test
    public void testSettingsConstructorDefaults() {
        Settings settings = Settings.EMPTY;
        PinyinConfig config = new PinyinConfig(settings);
        assertTrue(config.keepFirstLetter);
        assertFalse(config.keepSeparateFirstLetter);
        assertTrue(config.keepFullPinyin);
        assertFalse(config.keepJoinedFullPinyin);
        assertTrue(config.keepNoneChinese);
        assertTrue(config.keepNoneChineseTogether);
        assertTrue(config.noneChinesePinyinTokenize);
        assertFalse(config.keepOriginal);
        assertEquals(16, config.LimitFirstLetterLength);
        assertTrue(config.lowercase);
        assertTrue(config.trimWhitespace);
        assertTrue(config.keepNoneChineseInFirstLetter);
        assertFalse(config.keepNoneChineseInJoinedFullPinyin);
        assertFalse(config.removeDuplicateTerm);
        assertFalse(config.fixedPinyinOffset);
        assertTrue(config.ignorePinyinOffset);
    }

    @Test
    public void testSettingsConstructorCustomValues() {
        Settings settings = Settings.builder()
                .put("keep_first_letter", false)
                .put("keep_separate_first_letter", true)
                .put("keep_full_pinyin", false)
                .put("keep_joined_full_pinyin", true)
                .put("keep_none_chinese", false)
                .put("keep_none_chinese_together", false)
                .put("none_chinese_pinyin_tokenize", false)
                .put("keep_original", true)
                .put("limit_first_letter_length", 32)
                .put("lowercase", false)
                .put("trim_whitespace", false)
                .put("keep_none_chinese_in_first_letter", false)
                .put("keep_none_chinese_in_joined_full_pinyin", true)
                .put("remove_duplicated_term", true)
                .put("fixed_pinyin_offset", true)
                .put("ignore_pinyin_offset", false)
                .build();
        PinyinConfig config = new PinyinConfig(settings);
        assertFalse(config.keepFirstLetter);
        assertTrue(config.keepSeparateFirstLetter);
        assertFalse(config.keepFullPinyin);
        assertTrue(config.keepJoinedFullPinyin);
        assertFalse(config.keepNoneChinese);
        assertFalse(config.keepNoneChineseTogether);
        assertFalse(config.noneChinesePinyinTokenize);
        assertTrue(config.keepOriginal);
        assertEquals(32, config.LimitFirstLetterLength);
        assertFalse(config.lowercase);
        assertFalse(config.trimWhitespace);
        assertFalse(config.keepNoneChineseInFirstLetter);
        assertTrue(config.keepNoneChineseInJoinedFullPinyin);
        assertTrue(config.removeDuplicateTerm);
        assertTrue(config.fixedPinyinOffset);
        assertFalse(config.ignorePinyinOffset);
    }

    @Test
    public void testSettingsConstructorPartialOverride() {
        Settings settings = Settings.builder()
                .put("keep_first_letter", false)
                .put("keep_full_pinyin", false)
                .put("keep_joined_full_pinyin", true)
                .build();
        PinyinConfig config = new PinyinConfig(settings);
        assertFalse(config.keepFirstLetter);
        assertFalse(config.keepFullPinyin);
        assertTrue(config.keepJoinedFullPinyin);
        // other values remain at defaults
        assertFalse(config.keepSeparateFirstLetter);
        assertTrue(config.keepNoneChinese);
        assertTrue(config.lowercase);
        assertEquals(16, config.LimitFirstLetterLength);
    }
}
