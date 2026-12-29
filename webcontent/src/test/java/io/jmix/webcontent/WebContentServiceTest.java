package io.jmix.webcontent;

import io.jmix.core.DataManager;
import io.jmix.webcontent.entity.WebContent;
import io.jmix.webcontent.entity.WebContentType;
import io.jmix.webcontent.service.WebContentService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A slug present in both the requested language and English resolves to the requested one, else to English. */
@SpringBootTest
class WebContentServiceTest {

    @Autowired
    DataManager dataManager;
    @Autowired
    WebContentService webContentService;

    private final List<WebContent> created = new ArrayList<>();

    @AfterEach
    void tearDown() {
        created.forEach(dataManager::remove);
        created.clear();
    }

    @Test
    void prefersTheRequestedLanguageOverEnglish() {
        String slug = "pref-" + UUID.randomUUID();
        save(slug, "en", "<p>English</p>");
        save(slug, "ru", "<p>Русский</p>");

        WebContent ru = webContentService.queryBySlug(slug, true, "ru").maxResults(1).one();
        WebContent en = webContentService.queryBySlug(slug, true, "en").maxResults(1).one();

        assertEquals("ru", ru.getLang());
        assertEquals("en", en.getLang());
    }

    @Test
    void fallsBackToEnglish() {
        String slug = "fallback-" + UUID.randomUUID();
        save(slug, "en", "<p>English</p>");

        assertEquals("en", webContentService.queryBySlug(slug, true, "de").maxResults(1).one().getLang());
    }

    /** Both rows match; findBySlug reads the first, so the order is what makes it pick the right one. */
    @Test
    void ordersTheRequestedLanguageFirst() {
        String slug = "order-" + UUID.randomUUID();
        save(slug, "en", "<p>English</p>");
        save(slug, "ru", "<p>Русский</p>");

        List<WebContent> rows = webContentService.queryBySlug(slug, true, "ru").list();

        assertEquals(2, rows.size());
        assertEquals("ru", rows.get(0).getLang());
        assertTrue(rows.get(0).getContents().contains("Русский"));
    }

    private void save(String slug, String lang, String html) {
        WebContent content = dataManager.create(WebContent.class);
        content.setSlug(slug);
        content.setLang(lang);
        content.setTitle(slug);
        content.setType(WebContentType.HTML);
        content.setContents(html);
        created.add(dataManager.save(content));
    }
}
