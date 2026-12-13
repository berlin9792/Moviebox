    /* JADX WARN: Code duplicated, block: B:50:0x01e8  */
    /* JADX WARN: Code duplicated, block: B:97:0x0472  */
    private final List<StreamOption> parsePlayResponse(String rawJson, ResolverConfig config, ResolverHostConfig host, String referer) throws IOException {
        JSONObject jSONObjectOptJSONObject;
        ArrayList arrayList;
        String str;
        String str2;
        String str3;
        String str4;
        String str5;
        String str6;
        String str7;
        String str8;
        String str9;
        String str10;
        long j;
        String str11;
        String str12;
        String str13;
        String str14;
        String str15;
        int iOptInt;
        long j2;
        String str16;
        long jOptLong;
        String str17;
        String str18;
        String str19;
        String str20;
        String str21;
        String str22;
        String str23;
        String str24;
        String str25;
        String str26;
        String str27;
        int i;
        String str28;
        String str29;
        String str30;
        ArrayList arrayList2;
        String str31;
        int i2;
        String str32;
        String str33;
        long j3;
        long jOptLong2;
        JSONObject jSONObject = new JSONObject(rawJson);
        if (jSONObject.optInt("code", -1) == 0 && (jSONObjectOptJSONObject = jSONObject.optJSONObject("data")) != null) {
            String streamOrigin = host.getStreamOrigin();
            if (StringsKt.isBlank(streamOrigin)) {
                streamOrigin = host.getBase();
            }
            String str34 = streamOrigin;
            ArrayList arrayList3 = new ArrayList();
            JSONArray jSONArrayOptJSONArray = jSONObjectOptJSONObject.optJSONArray("streams");
            String str35 = "height";
            String str36 = "codecName";
            String str37 = "signHeaderKey";
            String str38 = "signCookie";
            String str39 = "resolutions";
            String str40 = "url";
            String str41 = "0";
            String str42 = "size";
            String str43 = "h264";
            ArrayList arrayList4 = arrayList3;
            String str44 = "X-MB-Token";
            String str45 = ")";
            String str46 = "optString(...)";
            String str47 = TtmlNode.ATTR_ID;
            String str48 = "_";
            if (jSONArrayOptJSONArray != null) {
                int length = jSONArrayOptJSONArray.length();
                String str49 = str34;
                int i3 = 0;
                while (i3 < length) {
                    int i4 = length;
                    JSONObject jSONObjectOptJSONObject2 = jSONArrayOptJSONArray.optJSONObject(i3);
                    if (jSONObjectOptJSONObject2 == null) {
                        str28 = str39;
                        str29 = str45;
                        str30 = str48;
                        arrayList2 = arrayList4;
                        str31 = str40;
                        i2 = i3;
                        str32 = str47;
                        str33 = str49;
                    } else {
                        String strOptString = jSONObjectOptJSONObject2.optString(str40, "");
                        Intrinsics.checkNotNull(strOptString);
                        if (StringsKt.isBlank(strOptString)) {
                            str28 = str39;
                            str29 = str45;
                            str30 = str48;
                            arrayList2 = arrayList4;
                            str31 = str40;
                            i2 = i3;
                            str32 = str47;
                            str33 = str49;
                        } else {
                            String str50 = str40;
                            String strOptString2 = jSONObjectOptJSONObject2.optString(str39, str41);
                            Intrinsics.checkNotNullExpressionValue(strOptString2, str46);
                            String str51 = strOptString2;
                            String str52 = str39;
                            StringBuilder sb = new StringBuilder();
                            int i5 = i3;
                            int length2 = str51.length();
                            int i6 = 0;
                            while (i6 < length2) {
                                int i7 = length2;
                                char cCharAt = str51.charAt(i6);
                                if (Character.isDigit(cCharAt)) {
                                    sb.append(cCharAt);
                                }
                                i6++;
                                length2 = i7;
                            }
                            Integer intOrNull = StringsKt.toIntOrNull(sb.toString());
                            int iIntValue = intOrNull != null ? intOrNull.intValue() : jSONObjectOptJSONObject2.optInt(str35, 0);
                            String strOptString3 = jSONObjectOptJSONObject2.optString(str36, jSONObjectOptJSONObject2.optString("codec", str43));
                            if (StringsKt.isBlank(strOptString3)) {
                                strOptString3 = str43;
                            }
                            String str53 = strOptString3;
                            String strOptString4 = jSONObjectOptJSONObject2.optString(str42, str41);
                            Intrinsics.checkNotNullExpressionValue(strOptString4, str46);
                            Long longOrNull = StringsKt.toLongOrNull(strOptString4);
                            if (longOrNull != null) {
                                jOptLong2 = longOrNull.longValue();
                                j3 = 0;
                            } else {
                                j3 = 0;
                                jOptLong2 = jSONObjectOptJSONObject2.optLong(str42, 0L);
                            }
                            String strOptString5 = jSONObjectOptJSONObject2.optString(str38, "");
                            String strOptString6 = jSONObjectOptJSONObject2.optString("signHeaderKey", str44);
                            if (StringsKt.isBlank(strOptString6)) {
                                strOptString6 = str44;
                            }
                            String str54 = strOptString6;
                            long j4 = j3;
                            String userAgent = config.getUserAgent();
                            Intrinsics.checkNotNull(strOptString5);
                            Intrinsics.checkNotNull(str54);
                            str33 = str49;
                            i2 = i5;
                            str28 = str52;
                            str31 = str50;
                            Map<String, String> mapBuildStreamHeaders = buildStreamHeaders(userAgent, referer, str33, strOptString5, str54);
                            str30 = str48;
                            str32 = str47;
                            String strOptString7 = jSONObjectOptJSONObject2.optString(str32, "mp4_" + iIntValue + str30 + i2);
                            String str55 = jOptLong2 > j4 ? " • " + ApiModelsKt.formatBytes(jOptLong2) : "";
                            String str56 = iIntValue > 0 ? iIntValue + TtmlNode.TAG_P : "MP4";
                            Intrinsics.checkNotNull(strOptString7);
                            Intrinsics.checkNotNull(str53);
                            str29 = str45;
                            int i8 = iIntValue;
                            arrayList2 = arrayList4;
                            arrayList2.add(new StreamOption("MP4", strOptString7, i8, str53, jOptLong2, str56 + " MP4 (" + str53 + str29 + str55, strOptString, strOptString, strOptString, strOptString, strOptString, strOptString5, str54, mapBuildStreamHeaders));
                        }
                    }
                    int i9 = i2 + 1;
                    str41 = str41;
                    str42 = str42;
                    str48 = str30;
                    str47 = str32;
                    arrayList4 = arrayList2;
                    str45 = str29;
                    str40 = str31;
                    str36 = str36;
                    str43 = str43;
                    length = i4;
                    jSONArrayOptJSONArray = jSONArrayOptJSONArray;
                    str35 = str35;
                    str39 = str28;
                    str44 = str44;
                    str49 = str33;
                    i3 = i9;
                    str38 = str38;
                    str46 = str46;
                }
                str34 = str49;
                arrayList = arrayList4;
                str2 = str44;
                str3 = str39;
                str5 = str42;
                str6 = str46;
                str7 = str35;
                str8 = str36;
                str9 = str45;
                str10 = str48;
                j = 0;
                str = str43;
                str11 = str38;
                str12 = str40;
                str4 = str41;
            } else {
                arrayList = arrayList4;
                str = "h264";
                str2 = "X-MB-Token";
                str3 = "resolutions";
                str4 = "0";
                str5 = "size";
                str6 = "optString(...)";
                str7 = "height";
                str8 = "codecName";
                str9 = str45;
                str10 = str48;
                j = 0;
                str11 = "signCookie";
                str12 = "url";
            }
            String str57 = str47;
            JSONArray jSONArrayOptJSONArray2 = jSONObjectOptJSONObject.optJSONArray("dash");
            boolean z = true;
            if (jSONArrayOptJSONArray2 != null) {
                int i10 = 0;
                for (int length3 = jSONArrayOptJSONArray2.length(); i10 < length3; length3 = length3) {
                    ArrayList arrayList5 = arrayList;
                    JSONObject jSONObjectOptJSONObject3 = jSONArrayOptJSONArray2.optJSONObject(i10);
                    if (jSONObjectOptJSONObject3 == null) {
                        String str58 = str8;
                        str21 = str57;
                        str22 = str58;
                        arrayList = arrayList5;
                        str23 = str5;
                        str24 = str6;
                        str25 = str;
                        str26 = str3;
                        str27 = str10;
                        i = i10;
                    } else {
                        String strOptString8 = jSONObjectOptJSONObject3.optString(str12, "");
                        Intrinsics.checkNotNull(strOptString8);
                        if (StringsKt.isBlank(strOptString8)) {
                            String str59 = str8;
                            str21 = str57;
                            str22 = str59;
                            arrayList = arrayList5;
                            str23 = str5;
                            str24 = str6;
                            str25 = str;
                            str26 = str3;
                            str27 = str10;
                            i = i10;
                        } else {
                            String strOptString9 = jSONObjectOptJSONObject3.optString(str11, "");
                            String str60 = str2;
                            String strOptString10 = jSONObjectOptJSONObject3.optString(str37, str60);
                            if (StringsKt.isBlank(strOptString10)) {
                                strOptString10 = str60;
                            }
                            String str61 = strOptString10;
                            String str62 = str10;
                            String userAgent2 = config.getUserAgent();
                            Intrinsics.checkNotNull(strOptString9);
                            Intrinsics.checkNotNull(str61);
                            str2 = str60;
                            str27 = str62;
                            String str63 = str57;
                            Map<String, String> mapBuildStreamHeaders2 = buildStreamHeaders(userAgent2, referer, str34, strOptString9, str61);
                            str25 = str;
                            str22 = str8;
                            String strOptString11 = jSONObjectOptJSONObject3.optString(str22, jSONObjectOptJSONObject3.optString("codec", str25));
                            if (StringsKt.isBlank(strOptString11)) {
                                strOptString11 = str25;
                            }
                            String str64 = strOptString11;
                            String strOptString12 = jSONObjectOptJSONObject3.optString(str5, str4);
                            str24 = str6;
                            Intrinsics.checkNotNullExpressionValue(strOptString12, str24);
                            Long longOrNull2 = StringsKt.toLongOrNull(strOptString12);
                            long jLongValue = longOrNull2 != null ? longOrNull2.longValue() : jSONObjectOptJSONObject3.optLong(str5, j);
                            String str65 = str63;
                            String strOptString13 = jSONObjectOptJSONObject3.optString(str65, "dash_" + i10);
                            str26 = str3;
                            String strOptString14 = jSONObjectOptJSONObject3.optString(str26, "");
                            Intrinsics.checkNotNull(strOptString14);
                            List listSplit$default = StringsKt.split$default((CharSequence) strOptString14, new String[]{","}, false, 0, 6, (Object) null);
                            ArrayList arrayList6 = new ArrayList();
                            Iterator it = listSplit$default.iterator();
                            while (it.hasNext()) {
                                Iterator it2 = it;
                                String str66 = (String) it.next();
                                int i11 = i10;
                                StringBuilder sb2 = new StringBuilder();
                                String str67 = str65;
                                int length4 = str66.length();
                                String str68 = str5;
                                int i12 = 0;
                                while (i12 < length4) {
                                    int i13 = length4;
                                    char cCharAt2 = str66.charAt(i12);
                                    if (Character.isDigit(cCharAt2)) {
                                        sb2.append(cCharAt2);
                                    }
                                    i12++;
                                    length4 = i13;
                                }
                                Integer intOrNull2 = StringsKt.toIntOrNull(sb2.toString());
                                if (intOrNull2 != null) {
                                    arrayList6.add(intOrNull2);
                                }
                                str65 = str67;
                                it = it2;
                                i10 = i11;
                                str5 = str68;
                            }
                            str23 = str5;
                            i = i10;
                            str21 = str65;
                            ArrayList arrayList7 = new ArrayList();
                            for (Object obj : arrayList6) {
                                if (((Number) obj).intValue() > 0) {
                                    arrayList7.add(obj);
                                }
                            }
                            Iterator it3 = CollectionsKt.sortedDescending(CollectionsKt.distinct(arrayList7)).iterator();
                            while (it3.hasNext()) {
                                int iIntValue2 = ((Number) it3.next()).intValue();
                                Intrinsics.checkNotNull(str64);
                                String str69 = str64;
                                arrayList5.add(new StreamOption("DASH", strOptString13 + str27 + iIntValue2, iIntValue2, str69, jLongValue, iIntValue2 + "p DASH (" + str64 + str9, strOptString8, strOptString8, strOptString8, strOptString8, strOptString8, strOptString9, str61, mapBuildStreamHeaders2));
                                str64 = str69;
                            }
                            arrayList = arrayList5;
                            String str70 = str64;
                            Intrinsics.checkNotNull(str70);
                            arrayList.add(new StreamOption("DASH", strOptString13 + "_auto", 0, str70, jLongValue, "Auto DASH", strOptString8, strOptString8, strOptString8, strOptString8, strOptString8, strOptString9, str61, mapBuildStreamHeaders2));
                        }
                    }
                    i10 = i + 1;
                    String str71 = str21;
                    str8 = str22;
                    str57 = str71;
                    str = str25;
                    str10 = str27;
                    str3 = str26;
                    str34 = str34;
                    str11 = str11;
                    jSONArrayOptJSONArray2 = jSONArrayOptJSONArray2;
                    str37 = str37;
                    str12 = str12;
                    str5 = str23;
                    z = true;
                    j = 0;
                    str6 = str24;
                }
                String str72 = str8;
                str13 = str57;
                str14 = str72;
            } else {
                String str73 = str8;
                str13 = str57;
                str14 = str73;
            }
            String str74 = str5;
            String str75 = str11;
            String str76 = str12;
            String str77 = str37;
            String str78 = str6;
            String str79 = str;
            String str80 = str3;
            String str81 = str10;
            String str82 = str34;
            JSONArray jSONArrayOptJSONArray3 = jSONObjectOptJSONObject.optJSONArray("hls");
            if (jSONArrayOptJSONArray3 != null) {
                int length5 = jSONArrayOptJSONArray3.length();
                int i14 = 0;
                while (i14 < length5) {
                    JSONObject jSONObjectOptJSONObject4 = jSONArrayOptJSONArray3.optJSONObject(i14);
                    if (jSONObjectOptJSONObject4 != null) {
                        String str83 = str76;
                        String strOptString15 = jSONObjectOptJSONObject4.optString(str83, "");
                        Intrinsics.checkNotNull(strOptString15);
                        if (StringsKt.isBlank(strOptString15)) {
                            str76 = str83;
                        } else {
                            String strOptString16 = jSONObjectOptJSONObject4.optString(str80, str4);
                            Intrinsics.checkNotNullExpressionValue(strOptString16, str78);
                            String str84 = strOptString16;
                            StringBuilder sb3 = new StringBuilder();
                            jSONArrayOptJSONArray3 = jSONArrayOptJSONArray3;
                            int length6 = str84.length();
                            int i15 = 0;
                            while (i15 < length6) {
                                int i16 = length6;
                                char cCharAt3 = str84.charAt(i15);
                                if (Character.isDigit(cCharAt3)) {
                                    sb3.append(cCharAt3);
                                }
                                i15++;
                                length6 = i16;
                            }
                            Integer intOrNull3 = StringsKt.toIntOrNull(sb3.toString());
                            if (intOrNull3 != null) {
                                iOptInt = intOrNull3.intValue();
                                str15 = str7;
                            } else {
                                str15 = str7;
                                iOptInt = jSONObjectOptJSONObject4.optInt(str15, 0);
                            }
                            String strOptString17 = jSONObjectOptJSONObject4.optString(str14, jSONObjectOptJSONObject4.optString("codec", str79));
                            if (StringsKt.isBlank(strOptString17)) {
                                strOptString17 = str79;
                            }
                            String str85 = strOptString17;
                            String str86 = str74;
                            String strOptString18 = jSONObjectOptJSONObject4.optString(str86, str4);
                            Intrinsics.checkNotNullExpressionValue(strOptString18, str78);
                            Long longOrNull3 = StringsKt.toLongOrNull(strOptString18);
                            if (longOrNull3 != null) {
                                str16 = str75;
                                jOptLong = longOrNull3.longValue();
                                j2 = 0;
                            } else {
                                j2 = 0;
                                str16 = str75;
                                jOptLong = jSONObjectOptJSONObject4.optLong(str86, 0L);
                            }
                            String strOptString19 = jSONObjectOptJSONObject4.optString(str16, "");
                            str17 = str16;
                            str7 = str15;
                            String str87 = str77;
                            String str88 = str2;
                            String strOptString20 = jSONObjectOptJSONObject4.optString(str87, str88);
                            if (StringsKt.isBlank(strOptString20)) {
                                strOptString20 = str88;
                            }
                            String str89 = strOptString20;
                            str74 = str86;
                            String userAgent3 = config.getUserAgent();
                            Intrinsics.checkNotNull(strOptString19);
                            Intrinsics.checkNotNull(str89);
                            str77 = str87;
                            str2 = str88;
                            str79 = str79;
                            str18 = str78;
                            str19 = str82;
                            str76 = str83;
                            int i17 = iOptInt;
                            Map<String, String> mapBuildStreamHeaders3 = buildStreamHeaders(userAgent3, referer, str19, strOptString19, str89);
                            String str90 = i17 > 0 ? i17 + "p HLS" : "Auto HLS";
                            str20 = str13;
                            String strOptString21 = jSONObjectOptJSONObject4.optString(str20, "hls_" + i17 + str81 + i14);
                            Intrinsics.checkNotNullExpressionValue(strOptString21, str18);
                            Intrinsics.checkNotNull(str85);
                            arrayList.add(new StreamOption("HLS", strOptString21, i17, str85, jOptLong, str90, strOptString15, strOptString15, strOptString15, strOptString15, strOptString15, strOptString19, str89, mapBuildStreamHeaders3));
                        }
                        i14++;
                        str78 = str18;
                        str13 = str20;
                        str14 = str14;
                        str4 = str4;
                        str75 = str17;
                        str79 = str79;
                        jSONArrayOptJSONArray3 = jSONArrayOptJSONArray3;
                        str82 = str19;
                    }
                    str18 = str78;
                    str19 = str82;
                    str17 = str75;
                    str4 = str4;
                    str20 = str13;
                    i14++;
                    str78 = str18;
                    str13 = str20;
                    str14 = str14;
                    str4 = str4;
                    str75 = str17;
                    str79 = str79;
                    jSONArrayOptJSONArray3 = jSONArrayOptJSONArray3;
                    str82 = str19;
                }
            }
            return CollectionsKt.sortedWith(arrayList, ComparisonsKt.compareBy(new Function1() { // from class: com.example.data.api.DirectStreamResolver$$ExternalSyntheticLambda0
                @Override // kotlin.jvm.functions.Function1
                public final Object invoke(Object obj2) {
                    return DirectStreamResolver.parsePlayResponse$lambda$11((StreamOption) obj2);
                }
            }, new Function1() { // from class: com.example.data.api.DirectStreamResolver$$ExternalSyntheticLambda1
                @Override // kotlin.jvm.functions.Function1
                public final Object invoke(Object obj2) {
                    return DirectStreamResolver.parsePlayResponse$lambda$12((StreamOption) obj2);
                }
            }));
        }
        return CollectionsKt.emptyList();
    }
