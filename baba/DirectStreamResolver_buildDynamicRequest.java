    private final Request buildDynamicRequest(String url, ResolverConfig config, String referer, String origin, String lang, String aid, String token, boolean includeAuth) {
        Request.Builder builder = new Request.Builder().url(url).get();
        for (Map.Entry<String, String> entry : config.getCommonHeaders().entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (!StringsKt.isBlank(key) && !StringsKt.equals(key, HttpHeaders.CONTENT_TYPE, true)) {
                builder.header(key, value);
            }
        }
        if (!StringsKt.isBlank(config.getUserAgent())) {
            builder.header(HttpHeaders.USER_AGENT, config.getUserAgent());
        }
        if (!StringsKt.isBlank(referer)) {
            builder.header(HttpHeaders.REFERER, referer);
        }
        String str = origin;
        if (str != null && !StringsKt.isBlank(str)) {
            builder.header(HttpHeaders.ORIGIN, origin);
        }
        builder.header("x-request-lang", lang);
        builder.header("x-u-aid", aid);
        if (includeAuth) {
            if (!StringsKt.isBlank(token)) {
                builder.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
            }
            if (!StringsKt.isBlank(config.getCookieTemplate())) {
                builder.header(HttpHeaders.COOKIE, StringsKt.replace$default(StringsKt.replace$default(config.getCookieTemplate(), "{token}", token, false, 4, (Object) null), "{lang}", lang, false, 4, (Object) null));
            }
        }
        return builder.build();
    }
