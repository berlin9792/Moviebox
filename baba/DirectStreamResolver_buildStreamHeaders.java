    private final Map<String, String> buildStreamHeaders(String userAgent, String referer, String streamOrigin, String signCookie, String signHeaderKey) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        if (!StringsKt.isBlank(userAgent)) {
            linkedHashMap.put(HttpHeaders.USER_AGENT, userAgent);
        }
        if (!StringsKt.isBlank(referer)) {
            linkedHashMap.put(HttpHeaders.REFERER, referer);
        }
        if (!StringsKt.isBlank(streamOrigin)) {
            linkedHashMap.put(HttpHeaders.ORIGIN, streamOrigin);
        }
        LinkedHashMap linkedHashMap2 = linkedHashMap;
        linkedHashMap2.put(HttpHeaders.ACCEPT, "*/*");
        linkedHashMap2.put(HttpHeaders.ACCEPT_LANGUAGE, "en-US,en;q=0.9");
        if (!StringsKt.isBlank(signCookie)) {
            String str = signHeaderKey;
            if (StringsKt.isBlank(str)) {
                str = "X-MB-Token";
            }
            linkedHashMap2.put(str, signCookie);
            linkedHashMap2.put(HttpHeaders.COOKIE, signCookie);
        }
        return linkedHashMap2;
    }
