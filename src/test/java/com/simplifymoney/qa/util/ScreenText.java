package com.simplifymoney.qa.util;

import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Pulls every visible string (text and content-desc) out of one page-source snapshot.
 * One getPageSource() call is much faster than findElements + getText on each node,
 * and it works for native, React Native and Flutter screens alike.
 */
public final class ScreenText {
    private ScreenText() {}

    public static List<String> fromPageSource(String xml) {
        List<String> out = new ArrayList<>();
        try {
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            NodeList nodes = f.newDocumentBuilder()
                    .parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)))
                    .getElementsByTagName("*");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element e = (Element) nodes.item(i);
                add(out, e.getAttribute("text"));
                add(out, e.getAttribute("content-desc"));
            }
        } catch (Exception e) {
            throw new IllegalStateException("Could not parse page source", e);
        }
        return out;
    }

    private static void add(List<String> out, String s) {
        if (s != null && !s.isBlank()) out.add(s.trim());
    }

    /** Strings present now that were not present in the baseline (multiset difference, order kept). */
    public static List<String> newSince(List<String> baseline, List<String> now) {
        List<String> remaining = new ArrayList<>(baseline);
        List<String> fresh = new ArrayList<>();
        for (String s : now) {
            if (!remaining.remove(s)) fresh.add(s);
        }
        return fresh;
    }
}
