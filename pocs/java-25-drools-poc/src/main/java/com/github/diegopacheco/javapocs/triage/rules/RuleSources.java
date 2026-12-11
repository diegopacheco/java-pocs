package com.github.diegopacheco.javapocs.triage.rules;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class RuleSources {
    private static final String RULE = "rule \"";
    private static final String END = "end";

    private RuleSources() {
    }

    static Map<String, RuleSource> load(List<String> paths) {
        Map<String, RuleSource> all = new HashMap<>();
        paths.forEach(path -> all.putAll(parse(path, read(path))));
        return Map.copyOf(all);
    }

    static Map<String, RuleSource> parse(String file, String drl) {
        String[] lines = drl.split("\n", -1);
        Map<String, RuleSource> rules = new HashMap<>();
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].strip();
            if (!line.startsWith(RULE)) {
                continue;
            }
            String name = line.substring(RULE.length(), line.indexOf('"', RULE.length()));
            int end = i;
            while (end < lines.length && !lines[end].strip().equals(END)) {
                end++;
            }
            if (end == lines.length) {
                throw new RulesCompilationException("rule \"" + name + "\" in " + file + " has no end");
            }
            rules.put(name, new RuleSource(file, i + 1, String.join("\n", List.of(lines).subList(i, end + 1))));
            i = end;
        }
        return Map.copyOf(rules);
    }

    private static String read(String path) {
        try (InputStream in = RuleSources.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new RulesCompilationException("rule file not found: " + path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
