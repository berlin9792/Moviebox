    /* JADX INFO: Access modifiers changed from: private */
    public final List<StreamOption> trySingleHostForStreams(ResolverConfig config, ResolverHostConfig host, String subjectId, String detailPath, int se, int ep, String lang, String aid) {
        Object objM6885constructorimpl;
        List<StreamOption> listEmptyList;
        String strResolveActiveToken = resolveActiveToken(config);
        HttpUrl httpUrl = HttpUrl.INSTANCE.parse(host.getBase() + config.getPlayPath());
        if (httpUrl == null) {
            return CollectionsKt.emptyList();
        }
        HttpUrl.Builder builderAddQueryParameter = httpUrl.newBuilder().addQueryParameter("subjectId", subjectId).addQueryParameter("se", String.valueOf(se)).addQueryParameter("ep", String.valueOf(ep)).addQueryParameter("detailPath", detailPath);
        for (Map.Entry<String, String> entry : config.getPlayQueryStatic().entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (!StringsKt.isBlank(key)) {
                builderAddQueryParameter.addQueryParameter(key, value);
            }
        }
        String strRenderReferer = renderReferer(host, subjectId, detailPath, lang);
        Request requestBuildDynamicRequest = buildDynamicRequest(builderAddQueryParameter.build().getUrl(), config, strRenderReferer, host.getSendOriginHeader() ? host.getBase() : null, lang, aid, strResolveActiveToken, true);
        try {
            Result.Companion companion = Result.INSTANCE;
            DirectStreamResolver directStreamResolver = this;
            Response responseExecute = this.resolverClient.newCall(requestBuildDynamicRequest).execute();
            try {
                Response response = responseExecute;
                captureUpdatedToken(response);
                if (response.isSuccessful()) {
                    ResponseBody responseBodyBody = response.body();
                    String strString = responseBodyBody != null ? responseBodyBody.string() : null;
                    if (strString == null) {
                        strString = "";
                    }
                    listEmptyList = StringsKt.isBlank(strString) ? CollectionsKt.emptyList() : parsePlayResponse(strString, config, host, strRenderReferer);
                } else {
                    listEmptyList = CollectionsKt.emptyList();
                }
                CloseableKt.closeFinally(responseExecute, null);
                objM6885constructorimpl = Result.m6885constructorimpl(listEmptyList);
            } catch (Throwable th) {
                try {
                    throw th;
                } catch (Throwable th2) {
                    CloseableKt.closeFinally(responseExecute, th);
                    throw th2;
                }
            }
        } catch (Throwable th3) {
            Result.Companion companion2 = Result.INSTANCE;
            objM6885constructorimpl = Result.m6885constructorimpl(ResultKt.createFailure(th3));
        }
        List listEmptyList2 = CollectionsKt.emptyList();
        if (Result.m6891isFailureimpl(objM6885constructorimpl)) {
            objM6885constructorimpl = listEmptyList2;
        }
        return (List) objM6885constructorimpl;
    }
