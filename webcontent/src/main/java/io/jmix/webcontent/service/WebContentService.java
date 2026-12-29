package io.jmix.webcontent.service;

import io.jmix.core.DataManager;
import io.jmix.core.FluentLoader;
import io.jmix.core.UnconstrainedDataManager;
import io.jmix.core.security.CurrentAuthentication;
import io.jmix.webcontent.entity.WebContent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service("wc_WebContentService")
public class WebContentService {

    @Autowired
    private DataManager dataManager;

    @Autowired
    private CurrentAuthentication currentAuthentication;

    /**
     * The item with this slug in the current user's language, falling back to English. Both rows may match, so
     * the requested language is ordered first: read one result with {@code maxResults(1)} (or take the first of
     * the list) to get the preferred one.
     */
    public FluentLoader.ByQuery<WebContent> queryBySlug(String slug) {
        return queryBySlug(slug, false);
    }

    /** As {@link #queryBySlug(String)}; {@code isUnconstrainted} skips row-level security, e.g. for anonymous pages. */
    public FluentLoader.ByQuery<WebContent> queryBySlug(String slug, boolean isUnconstrainted) {
        return queryBySlug(slug, isUnconstrainted, currentAuthentication.getLocale().getLanguage());
    }

    /**
     * As {@link #queryBySlug(String, boolean)} for an explicit language — for a caller that knows the display
     * language better than the authentication does (an anonymous visitor whose browser locale is applied later,
     * for instance).
     */
    public FluentLoader.ByQuery<WebContent> queryBySlug(String slug, boolean isUnconstrainted, String lang) {
        UnconstrainedDataManager dm = isUnconstrainted ? dataManager.unconstrained() : dataManager;
        return dm.load(WebContent.class)
                .query("select wc from WebContent wc " +
                        "where wc.slug = :slug and (wc.lang = :lang or wc.lang = :lang_default) " +
                        "order by case when wc.lang = :lang then 0 else 1 end")
                .parameter("slug", slug)
                .parameter("lang", lang)
                .parameter("lang_default", Locale.ENGLISH.getLanguage());
    }

    /** The item with this slug in the current user's language, else in English; fails if there is neither. */
    public WebContent findBySlug(String slug) {
        return queryBySlug(slug).maxResults(1).one();
    }
}
