    /* JADX INFO: Access modifiers changed from: private */
    public final boolean refreshGuestTokenDynamic(ResolverConfig config, String lang, String aid) {
        Object objM6885constructorimpl;
        TokenRefreshConfig tokenRefresh = config.getTokenRefresh();
        if (tokenRefresh == null) {
            return false;
        }
        for (String str : tokenRefresh.getPaths()) {
            if (!StringsKt.startsWith$default(str, "/", false, 2, (Object) null)) {
                str = "/" + str;
            }
            String str2 = tokenRefresh.getBaseUrl() + str;
            String referer = tokenRefresh.getReferer();
            String origin = tokenRefresh.getOrigin();
            if (StringsKt.isBlank(origin)) {
                origin = null;
            }
            Request requestBuildDynamicRequest = buildDynamicRequest(str2, config, referer, origin, lang, aid, "", false);
            try {
                Result.Companion companion = Result.INSTANCE;
                DirectStreamResolver directStreamResolver = this;
                Response responseExecute = this.resolverClient.newCall(requestBuildDynamicRequest).execute();
                try {
                    boolean zCaptureUpdatedToken = captureUpdatedToken(responseExecute);
                    CloseableKt.closeFinally(responseExecute, null);
                    objM6885constructorimpl = Result.m6885constructorimpl(Boolean.valueOf(zCaptureUpdatedToken));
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
            if (Result.m6891isFailureimpl(objM6885constructorimpl)) {
                objM6885constructorimpl = false;
            }
            if (((Boolean) objM6885constructorimpl).booleanValue()) {
                return true;
            }
        }
        return false;
    }
