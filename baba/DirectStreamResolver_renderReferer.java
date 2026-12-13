    private final String renderReferer(ResolverHostConfig host, String subjectId, String detailPath, String lang) {
        return StringsKt.isBlank(host.getRefererTemplate()) ? "" : StringsKt.replace$default(StringsKt.replace$default(StringsKt.replace$default(StringsKt.replace$default(host.getRefererTemplate(), "{base}", host.getBase(), false, 4, (Object) null), "{detailPath}", StringsKt.trimStart(detailPath, '/'), false, 4, (Object) null), "{subjectId}", encode(subjectId), false, 4, (Object) null), "{lang}", encode(lang), false, 4, (Object) null);
    }
