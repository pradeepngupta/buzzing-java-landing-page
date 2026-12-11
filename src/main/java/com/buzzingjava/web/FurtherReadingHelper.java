package com.buzzingjava.web;

import com.buzzingjava.config.SiteProperties;
import java.util.ArrayList;
import java.util.List;

public class FurtherReadingHelper {
    public List<SiteProperties.FurtherReading> forPage(SiteProperties site, String page) {
        return site.furtherReading().stream()
                .filter(item -> item.pages().contains(page))
                .limit(3)
                .toList();
    }

    public String trackedUrl(String url) {
        return trackedUrl(url, "further-reading");
    }

    public String trackedUrl(String url, String campaign) {
        int fragmentIndex = url.indexOf('#');
        String fragment = fragmentIndex >= 0 ? url.substring(fragmentIndex) : "";
        String base = fragmentIndex >= 0 ? url.substring(0, fragmentIndex) : url;
        int queryIndex = base.indexOf('?');
        String path = queryIndex >= 0 ? base.substring(0, queryIndex) : base;
        String query = queryIndex >= 0 ? base.substring(queryIndex + 1) : "";
        List<String> parameters = new ArrayList<>();
        for (String parameter : query.split("&")) {
            String name = parameter.split("=", 2)[0];
            if (!name.isEmpty() && !List.of("utm_source", "utm_medium", "utm_campaign").contains(name)) {
                parameters.add(parameter);
            }
        }
        parameters.add("utm_source=buzzingjava");
        parameters.add("utm_medium=site");
        parameters.add("utm_campaign=" + campaign);
        return path + "?" + String.join("&", parameters) + fragment;
    }
}
