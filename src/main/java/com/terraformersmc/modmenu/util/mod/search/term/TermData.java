package com.terraformersmc.modmenu.util.mod.search.term;

import java.util.regex.Matcher;

public record TermData(String content, String contentWithWhitespace, int start) {

    @Override
    public String toString() {
        return "TermData{'" + this.contentWithWhitespace + "', " + this.start + "}";
    }

    public static TermData of(Matcher matcher, String string, int start) {
        String content = string.substring(start, matcher.start());
        String contentWithWhitespace = string.substring(start, matcher.end());

        return new TermData(content, contentWithWhitespace, start);
    }
}
