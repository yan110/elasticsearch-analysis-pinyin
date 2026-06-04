package org.elasticsearch.index.analysis;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class TermItemTest {

    @Test
    public void testConstructorAndFields() {
        TermItem item = new TermItem("liu", 0, 3, 1);
        assertEquals("liu", item.term);
        assertEquals(0, item.startOffset);
        assertEquals(3, item.endOffset);
        assertEquals(1, item.position);
    }

    @Test
    public void testToString() {
        TermItem item = new TermItem("de", 1, 2, 2);
        assertEquals("de", item.toString());
    }

    @Test
    public void testCompareToLessThan() {
        TermItem a = new TermItem("a", 0, 1, 1);
        TermItem b = new TermItem("b", 1, 2, 3);
        assertTrue(a.compareTo(b) < 0);
    }

    @Test
    public void testCompareToGreaterThan() {
        TermItem a = new TermItem("a", 0, 1, 5);
        TermItem b = new TermItem("b", 1, 2, 2);
        assertTrue(a.compareTo(b) > 0);
    }

    @Test
    public void testCompareToEqual() {
        TermItem a = new TermItem("a", 0, 1, 3);
        TermItem b = new TermItem("b", 1, 2, 3);
        assertEquals(0, a.compareTo(b));
    }

    @Test
    public void testSortingByPosition() {
        TermItem c = new TermItem("c", 2, 3, 3);
        TermItem a = new TermItem("a", 0, 1, 1);
        TermItem b = new TermItem("b", 1, 2, 2);

        List<TermItem> items = new ArrayList<>();
        items.add(c);
        items.add(a);
        items.add(b);
        Collections.sort(items);

        assertEquals("a", items.get(0).term);
        assertEquals("b", items.get(1).term);
        assertEquals("c", items.get(2).term);
    }

    @Test
    public void testNegativePosition() {
        TermItem a = new TermItem("a", 0, 1, -1);
        TermItem b = new TermItem("b", 0, 1, 1);
        assertTrue(a.compareTo(b) < 0);
    }
}
