package com.daqem.jobsplus.integration.arc;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Editors resolve ArcDefinition and ArcField keys on the client, so every Jobs+ key needs an English entry. */
class ArcTranslationTest {
    private static final List<String> DEFINITIONS = List.of(
            "action.on_job_exp", "action.on_job_level_up",
            "condition.has_job", "condition.job_level", "condition.job_experience_percentage",
            "condition.powerup_not_active", "condition.has_powerup_activated",
            "reward.job_exp", "reward.job_coin", "reward.job_exp_multiplier");
    private static final List<String> FIELDS = List.of("job", "job_level", "powerup", "coins", "percentage");

    @Test
    void definitionAndFieldKeysAreTranslated() throws Exception {
        var stream = getClass().getResourceAsStream("/assets/jobsplus/lang/en_us.json");
        assertNotNull(stream);
        Set<String> lang = new HashSet<>();
        try (stream) {
            var matcher = Pattern.compile("^\\s*\"([^\"]+)\"\\s*:", Pattern.MULTILINE)
                    .matcher(new String(stream.readAllBytes(), StandardCharsets.UTF_8));
            while (matcher.find()) lang.add(matcher.group(1));
        }
        for (String definition : DEFINITIONS) {
            String kind = definition.substring(0, definition.indexOf('.'));
            String path = definition.substring(kind.length() + 1);
            assertTrue(lang.contains("jobsplus." + definition), definition);
            assertTrue(lang.contains("jobsplus." + kind + ".description." + path), definition + " description");
            assertTrue(lang.contains("arc." + definition), definition + " runtime name");
        }
        for (String field : FIELDS) {
            assertTrue(lang.contains("jobsplus.arc.field." + field), field);
            assertTrue(lang.contains("jobsplus.arc.field." + field + ".description"), field + " description");
        }
        assertTrue(lang.contains("jobsplus.arc.source_job"));
    }
}
