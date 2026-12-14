METHOD=com.example.data.api.StreamOption.normalizedType
    public final String normalizedType() {
        String string = StringsKt.trim((CharSequence) this.type).toString();
        Locale US = Locale.US;
        Intrinsics.checkNotNullExpressionValue(US, "US");
        String upperCase = string.toUpperCase(US);
        Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
        int iHashCode = upperCase.hashCode();
        if (iHashCode == 71631 ? upperCase.equals("HLS") : !(iHashCode == 76529 ? !upperCase.equals("MP4") : !(iHashCode == 2090898 && upperCase.equals("DASH")))) {
            return upperCase;
        }
        String strResolvedUrl = resolvedUrl();
        Locale US2 = Locale.US;
        Intrinsics.checkNotNullExpressionValue(US2, "US");
        String lowerCase = strResolvedUrl.toLowerCase(US2);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        String str = lowerCase;
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) ".mpd", false, 2, (Object) null)) {
            return "DASH";
        }
        return StringsKt.contains$default((CharSequence) str, (CharSequence) ".m3u8", false, 2, (Object) null) ? "HLS" : "MP4";
    }
