METHOD=com.example.player.PlayerController.playOnlineStream
    /* JADX INFO: Access modifiers changed from: private */
    public final void playOnlineStream(StreamOption stream, List<SubtitleOption> subtitles, int selectedSubIdx, long startPosMs) {
        ProgressiveMediaSource progressiveMediaSource;
        MediaSource mediaSourceCreateMediaSource;
        PlayerUiState value;
        PlayerUiState value2;
        String strResolvedUrl = stream.resolvedUrl();
        if (StringsKt.isBlank(strResolvedUrl)) {
            MutableStateFlow<PlayerUiState> mutableStateFlow = this._uiState;
            do {
                value2 = mutableStateFlow.getValue();
            } while (!mutableStateFlow.compareAndSet(value2, PlayerUiState.copy$default(value2, null, null, null, null, null, 0, 0, 0, 0, null, null, 0, null, 0, null, null, false, false, false, false, false, 0L, 0L, 0L, 0.0f, false, null, null, 0L, null, null, "Empty stream URL", 2146959359, null)));
            return;
        }
        this.currentStreamHeaders = stream.getHeaders();
        this.lastKnownPositionMs = RangesKt.coerceAtLeast(startPosMs, 0L);
        OkHttpDataSource.Factory factory = new OkHttpDataSource.Factory(DekhoApiClient.INSTANCE.createCdnOkHttpClient(new Function0() { // from class: com.example.player.PlayerController$$ExternalSyntheticLambda0
            @Override // kotlin.jvm.functions.Function0
            public final Object invoke() {
                return this.f$0.currentStreamHeaders;
            }
        }));
        if (!this.currentStreamHeaders.isEmpty()) {
            factory.setDefaultRequestProperties(this.currentStreamHeaders);
        }
        List<MediaItem.SubtitleConfiguration> listBuildSubtitleConfigurations = buildSubtitleConfigurations(subtitles, selectedSubIdx);
        String strNormalizedType = stream.normalizedType();
        MediaItem.Builder subtitleConfigurations = new MediaItem.Builder().setUri(Uri.parse(strResolvedUrl)).setSubtitleConfigurations(listBuildSubtitleConfigurations);
        Intrinsics.checkNotNullExpressionValue(subtitleConfigurations, "setSubtitleConfigurations(...)");
        if (Intrinsics.areEqual(strNormalizedType, "DASH")) {
            subtitleConfigurations.setMimeType(MimeTypes.APPLICATION_MPD);
        } else if (Intrinsics.areEqual(strNormalizedType, "HLS")) {
            subtitleConfigurations.setMimeType(MimeTypes.APPLICATION_M3U8);
        }
        MediaItem mediaItemBuild = subtitleConfigurations.build();
        Intrinsics.checkNotNullExpressionValue(mediaItemBuild, "build(...)");
        TrackSelectionParameters.Builder builderBuildUpon = this.exoPlayer.getTrackSelectionParameters().buildUpon();
        Intrinsics.checkNotNullExpressionValue(builderBuildUpon, "buildUpon(...)");
        if (Intrinsics.areEqual(strNormalizedType, "DASH") && stream.getHeight() > 0) {
            builderBuildUpon.setMaxVideoSize(Integer.MAX_VALUE, stream.getHeight()).setMinVideoSize(0, RangesKt.coerceAtLeast(stream.getHeight() - 60, 0));
        } else {
            builderBuildUpon.clearVideoSizeConstraints();
        }
        applySubtitleTrackSelection(builderBuildUpon, subtitles, selectedSubIdx);
        this.exoPlayer.setTrackSelectionParameters(builderBuildUpon.build());
        if (Intrinsics.areEqual(strNormalizedType, "DASH")) {
            DashMediaSource dashMediaSourceCreateMediaSource = new DashMediaSource.Factory(factory).createMediaSource(mediaItemBuild);
            Intrinsics.checkNotNullExpressionValue(dashMediaSourceCreateMediaSource, "createMediaSource(...)");
            progressiveMediaSource = dashMediaSourceCreateMediaSource;
        } else if (Intrinsics.areEqual(strNormalizedType, "HLS")) {
            HlsMediaSource hlsMediaSourceCreateMediaSource = new HlsMediaSource.Factory(factory).createMediaSource(mediaItemBuild);
            Intrinsics.checkNotNullExpressionValue(hlsMediaSourceCreateMediaSource, "createMediaSource(...)");
            progressiveMediaSource = hlsMediaSourceCreateMediaSource;
        } else {
            ProgressiveMediaSource progressiveMediaSourceCreateMediaSource = new ProgressiveMediaSource.Factory(factory).createMediaSource(mediaItemBuild);
            Intrinsics.checkNotNullExpressionValue(progressiveMediaSourceCreateMediaSource, "createMediaSource(...)");
            progressiveMediaSource = progressiveMediaSourceCreateMediaSource;
        }
        if (!listBuildSubtitleConfigurations.isEmpty()) {
            mediaSourceCreateMediaSource = new DefaultMediaSourceFactory(factory).createMediaSource(mediaItemBuild);
        } else {
            mediaSourceCreateMediaSource = progressiveMediaSource;
        }
        Intrinsics.checkNotNull(mediaSourceCreateMediaSource);
        MutableStateFlow<PlayerUiState> mutableStateFlow2 = this._uiState;
        do {
            value = mutableStateFlow2.getValue();
        } while (!mutableStateFlow2.compareAndSet(value, PlayerUiState.copy$default(value, null, null, null, null, null, 0, 0, 0, 0, null, null, 0, null, 0, null, null, false, false, false, true, false, 0L, 0L, 0L, 0.0f, false, null, null, 0L, null, null, null, 2146959359, null)));
        this.exoPlayer.setMediaSource(mediaSourceCreateMediaSource, RangesKt.coerceAtLeast(startPosMs, 0L));
        this.exoPlayer.prepare();
        this.exoPlayer.setPlayWhenReady(true);
    }
