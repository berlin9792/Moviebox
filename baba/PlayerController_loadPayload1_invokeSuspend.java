.method public final invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;
    .registers 56

    move-object/from16 v0, p0

    invoke-static {}, Lkotlin/coroutines/intrinsics/IntrinsicsKt;->getCOROUTINE_SUSPENDED()Ljava/lang/Object;

    move-result-object v1

    .line 278
    iget v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->label:I

    const-string v3, "en"

    const/4 v4, -0x1

    const/4 v5, 0x0

    const/4 v6, 0x3

    const/4 v7, 0x2

    const/4 v8, 0x1

    if-eqz v2, :cond_3e

    if-eq v2, v8, :cond_38

    if-eq v2, v7, :cond_29

    if-ne v2, v6, :cond_21

    iget-wide v1, v0, Lcom/example/player/PlayerController$loadPayload$1;->J$0:J

    invoke-static/range {p1 .. p1}, Lkotlin/ResultKt;->throwOnFailure(Ljava/lang/Object;)V

    move-wide v13, v1

    move-object/from16 v2, p1

    goto/16 :goto_25c

    :cond_21
    new-instance v0, Ljava/lang/IllegalStateException;

    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw v0

    :cond_29
    iget-wide v1, v0, Lcom/example/player/PlayerController$loadPayload$1;->J$0:J

    iget-object v6, v0, Lcom/example/player/PlayerController$loadPayload$1;->L$0:Ljava/lang/Object;

    check-cast v6, Lcom/example/data/api/StreamOption;

    invoke-static/range {p1 .. p1}, Lkotlin/ResultKt;->throwOnFailure(Ljava/lang/Object;)V

    move-wide v9, v1

    move-object v12, v6

    move-object/from16 v2, p1

    goto/16 :goto_11c

    :cond_38
    invoke-static/range {p1 .. p1}, Lkotlin/ResultKt;->throwOnFailure(Ljava/lang/Object;)V

    move-object/from16 v2, p1

    goto :goto_7a

    :cond_3e
    invoke-static/range {p1 .. p1}, Lkotlin/ResultKt;->throwOnFailure(Ljava/lang/Object;)V

    .line 279
    iget-object v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v2}, Lcom/example/data/api/PlayerLaunchPayload;->getResumePositionMs()J

    move-result-wide v9

    const-wide/16 v11, 0x0

    cmp-long v2, v9, v11

    if-lez v2, :cond_55

    .line 280
    iget-object v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v2}, Lcom/example/data/api/PlayerLaunchPayload;->getResumePositionMs()J

    move-result-wide v9

    :goto_53
    move-wide v15, v9

    goto :goto_81

    .line 282
    :cond_55
    iget-object v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->this$0:Lcom/example/player/PlayerController;

    invoke-static {v2}, Lcom/example/player/PlayerController;->access$getDownloadRepository$p(Lcom/example/player/PlayerController;)Lcom/example/download/DownloadRepository;

    move-result-object v2

    iget-object v9, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v9}, Lcom/example/data/api/PlayerLaunchPayload;->getSubjectId()Ljava/lang/String;

    move-result-object v9

    iget-object v10, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v10}, Lcom/example/data/api/PlayerLaunchPayload;->getSe()I

    move-result v10

    iget-object v11, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v11}, Lcom/example/data/api/PlayerLaunchPayload;->getEp()I

    move-result v11

    move-object v12, v0

    check-cast v12, Lkotlin/coroutines/Continuation;

    iput v8, v0, Lcom/example/player/PlayerController$loadPayload$1;->label:I

    invoke-virtual {v2, v9, v10, v11, v12}, Lcom/example/download/DownloadRepository;->getResumePositionMs(Ljava/lang/String;IILkotlin/coroutines/Continuation;)Ljava/lang/Object;

    move-result-object v2

    if-ne v2, v1, :cond_7a

    goto/16 :goto_25a

    :cond_7a
    :goto_7a
    check-cast v2, Ljava/lang/Number;

    invoke-virtual {v2}, Ljava/lang/Number;->longValue()J

    move-result-wide v9

    goto :goto_53

    .line 285
    :goto_81
    iget-object v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v2}, Lcom/example/data/api/PlayerLaunchPayload;->isOffline()Z

    move-result v2

    if-eqz v2, :cond_af

    .line 286
    iget-object v11, v0, Lcom/example/player/PlayerController$loadPayload$1;->this$0:Lcom/example/player/PlayerController;

    .line 287
    iget-object v1, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v1}, Lcom/example/data/api/PlayerLaunchPayload;->getLocalFilePath()Ljava/lang/String;

    move-result-object v12

    .line 288
    iget-object v1, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v1}, Lcom/example/data/api/PlayerLaunchPayload;->getOfflineStreamType()Ljava/lang/String;

    move-result-object v13

    .line 289
    iget-object v1, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v1}, Lcom/example/data/api/PlayerLaunchPayload;->isPartialFile()Z

    move-result v14

    .line 290
    iget-object v1, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v1}, Lcom/example/data/api/PlayerLaunchPayload;->getSubtitles()Ljava/util/List;

    move-result-object v1

    .line 291
    iget v0, v0, Lcom/example/player/PlayerController$loadPayload$1;->$defaultSubIndex:I

    move-wide/from16 v17, v15

    move/from16 v16, v0

    move-object v15, v1

    .line 286
    invoke-static/range {v11 .. v18}, Lcom/example/player/PlayerController;->access$playOfflineSource(Lcom/example/player/PlayerController;Ljava/lang/String;Ljava/lang/String;ZLjava/util/List;IJ)V

    goto/16 :goto_30b

    .line 294
    :cond_af
    iget-object v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->$streams:Ljava/util/List;

    check-cast v2, Ljava/util/Collection;

    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    move-result v2

    if-nez v2, :cond_1bb

    .line 295
    iget-object v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->$streams:Ljava/util/List;

    iget v6, v0, Lcom/example/player/PlayerController$loadPayload$1;->$idx:I

    invoke-interface {v2, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v2

    move-object v12, v2

    check-cast v12, Lcom/example/data/api/StreamOption;

    .line 296
    iget-object v11, v0, Lcom/example/player/PlayerController$loadPayload$1;->this$0:Lcom/example/player/PlayerController;

    .line 298
    iget-object v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v2}, Lcom/example/data/api/PlayerLaunchPayload;->getSubtitles()Ljava/util/List;

    move-result-object v13

    .line 299
    iget v14, v0, Lcom/example/player/PlayerController$loadPayload$1;->$defaultSubIndex:I

    .line 296
    invoke-static/range {v11 .. v16}, Lcom/example/player/PlayerController;->access$playOnlineStream(Lcom/example/player/PlayerController;Lcom/example/data/api/StreamOption;Ljava/util/List;IJ)V

    move-wide v9, v15

    .line 303
    iget-object v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v2}, Lcom/example/data/api/PlayerLaunchPayload;->getSubtitles()Ljava/util/List;

    move-result-object v2

    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    move-result v2

    if-eqz v2, :cond_30b

    iget-object v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v2}, Lcom/example/data/api/PlayerLaunchPayload;->getSubjectId()Ljava/lang/String;

    move-result-object v2

    check-cast v2, Ljava/lang/CharSequence;

    invoke-static {v2}, Lkotlin/text/StringsKt;->isBlank(Ljava/lang/CharSequence;)Z

    move-result v2

    if-nez v2, :cond_30b

    .line 304
    iget-object v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->this$0:Lcom/example/player/PlayerController;

    invoke-static {v2}, Lcom/example/player/PlayerController;->access$getStreamResolver$p(Lcom/example/player/PlayerController;)Lcom/example/data/api/DirectStreamResolver;

    move-result-object v13

    .line 305
    iget-object v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v2}, Lcom/example/data/api/PlayerLaunchPayload;->getSubjectId()Ljava/lang/String;

    move-result-object v14

    .line 306
    iget-object v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v2}, Lcom/example/data/api/PlayerLaunchPayload;->getDetailPath()Ljava/lang/String;

    move-result-object v15

    .line 307
    iget-object v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v2}, Lcom/example/data/api/PlayerLaunchPayload;->getSe()I

    move-result v16

    .line 308
    iget-object v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v2}, Lcom/example/data/api/PlayerLaunchPayload;->getEp()I

    move-result v17

    move-object/from16 v18, v0

    check-cast v18, Lkotlin/coroutines/Continuation;

    .line 304
    iput-object v12, v0, Lcom/example/player/PlayerController$loadPayload$1;->L$0:Ljava/lang/Object;

    iput-wide v9, v0, Lcom/example/player/PlayerController$loadPayload$1;->J$0:J

    iput v7, v0, Lcom/example/player/PlayerController$loadPayload$1;->label:I

    invoke-virtual/range {v13 .. v18}, Lcom/example/data/api/DirectStreamResolver;->resolveSubtitlesOnly(Ljava/lang/String;Ljava/lang/String;IILkotlin/coroutines/Continuation;)Ljava/lang/Object;

    move-result-object v2

    if-ne v2, v1, :cond_11c

    goto/16 :goto_25a

    .line 278
    :cond_11c
    :goto_11c
    move-object/from16 v26, v2

    check-cast v26, Ljava/util/List;

    .line 310
    move-object/from16 v1, v26

    check-cast v1, Ljava/util/Collection;

    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    move-result v1

    if-nez v1, :cond_30b

    .line 1091
    invoke-interface/range {v26 .. v26}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :goto_12e
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-eqz v2, :cond_149

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    .line 1092
    check-cast v2, Lcom/example/data/api/SubtitleOption;

    .line 311
    invoke-virtual {v2}, Lcom/example/data/api/SubtitleOption;->getLan()Ljava/lang/String;

    move-result-object v2

    invoke-static {v2, v3, v8}, Lkotlin/text/StringsKt;->equals(Ljava/lang/String;Ljava/lang/String;Z)Z

    move-result v2

    if-eqz v2, :cond_146

    move v14, v5

    goto :goto_14a

    :cond_146
    add-int/lit8 v5, v5, 0x1

    goto :goto_12e

    :cond_149
    move v14, v4

    .line 312
    :goto_14a
    iget-object v1, v0, Lcom/example/player/PlayerController$loadPayload$1;->this$0:Lcom/example/player/PlayerController;

    invoke-static {v1}, Lcom/example/player/PlayerController;->access$get_uiState$p(Lcom/example/player/PlayerController;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v1

    .line 1098
    :goto_150
    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v2

    .line 1099
    move-object v13, v2

    check-cast v13, Lcom/example/player/PlayerUiState;

    const/16 v50, -0x3001

    const/16 v51, 0x0

    move/from16 v27, v14

    const/4 v14, 0x0

    const/4 v15, 0x0

    const/16 v16, 0x0

    const/16 v17, 0x0

    const/16 v18, 0x0

    const/16 v19, 0x0

    const/16 v20, 0x0

    const/16 v21, 0x0

    const/16 v22, 0x0

    const/16 v23, 0x0

    const/16 v24, 0x0

    const/16 v25, 0x0

    const/16 v28, 0x0

    const/16 v29, 0x0

    const/16 v30, 0x0

    const/16 v31, 0x0

    const/16 v32, 0x0

    const/16 v33, 0x0

    const/16 v34, 0x0

    const-wide/16 v35, 0x0

    const-wide/16 v37, 0x0

    const-wide/16 v39, 0x0

    const/16 v41, 0x0

    const/16 v42, 0x0

    const/16 v43, 0x0

    const/16 v44, 0x0

    const-wide/16 v45, 0x0

    const/16 v47, 0x0

    const/16 v48, 0x0

    const/16 v49, 0x0

    .line 313
    invoke-static/range {v13 .. v51}, Lcom/example/player/PlayerUiState;->copy$default(Lcom/example/player/PlayerUiState;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IIIILjava/util/List;Ljava/util/List;ILjava/util/List;ILjava/util/List;Ljava/lang/String;ZZZZZJJJFZLcom/example/player/AspectRatioMode;Lcom/example/player/SleepTimerOption;JLjava/lang/Integer;Ljava/lang/String;Ljava/lang/String;ILjava/lang/Object;)Lcom/example/player/PlayerUiState;

    move-result-object v3

    .line 1100
    invoke-interface {v1, v2, v3}, Lkotlinx/coroutines/flow/MutableStateFlow;->compareAndSet(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v2

    if-eqz v2, :cond_1b8

    .line 315
    iget-object v11, v0, Lcom/example/player/PlayerController$loadPayload$1;->this$0:Lcom/example/player/PlayerController;

    .line 319
    invoke-virtual {v11}, Lcom/example/player/PlayerController;->getExoPlayer()Landroidx/media3/exoplayer/ExoPlayer;

    move-result-object v0

    invoke-interface {v0}, Landroidx/media3/exoplayer/ExoPlayer;->getCurrentPosition()J

    move-result-wide v0

    invoke-static {v0, v1, v9, v10}, Lkotlin/ranges/RangesKt;->coerceAtLeast(JJ)J

    move-result-wide v15

    move-object/from16 v13, v26

    move/from16 v14, v27

    .line 315
    invoke-static/range {v11 .. v16}, Lcom/example/player/PlayerController;->access$playOnlineStream(Lcom/example/player/PlayerController;Lcom/example/data/api/StreamOption;Ljava/util/List;IJ)V

    goto/16 :goto_30b

    :cond_1b8
    move/from16 v14, v27

    goto :goto_150

    :cond_1bb
    move-wide v9, v15

    .line 323
    iget-object v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v2}, Lcom/example/data/api/PlayerLaunchPayload;->getSubjectId()Ljava/lang/String;

    move-result-object v2

    check-cast v2, Ljava/lang/CharSequence;

    invoke-static {v2}, Lkotlin/text/StringsKt;->isBlank(Ljava/lang/CharSequence;)Z

    move-result v2

    if-nez v2, :cond_30b

    .line 325
    iget-object v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->this$0:Lcom/example/player/PlayerController;

    invoke-static {v2}, Lcom/example/player/PlayerController;->access$get_uiState$p(Lcom/example/player/PlayerController;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v2

    .line 1103
    :cond_1d0
    invoke-interface {v2}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v7

    .line 1104
    move-object v11, v7

    check-cast v11, Lcom/example/player/PlayerUiState;

    const v48, -0x40100001    # -1.8749999f

    const/16 v49, 0x0

    const/4 v12, 0x0

    const/4 v13, 0x0

    const/4 v14, 0x0

    const/4 v15, 0x0

    const/16 v16, 0x0

    const/16 v17, 0x0

    const/16 v18, 0x0

    const/16 v19, 0x0

    const/16 v20, 0x0

    const/16 v21, 0x0

    const/16 v22, 0x0

    const/16 v23, 0x0

    const/16 v24, 0x0

    const/16 v25, 0x0

    const/16 v26, 0x0

    const/16 v27, 0x0

    const/16 v28, 0x0

    const/16 v29, 0x0

    const/16 v30, 0x0

    const/16 v31, 0x0

    const/16 v32, 0x1

    const-wide/16 v33, 0x0

    const-wide/16 v35, 0x0

    const-wide/16 v37, 0x0

    const/16 v39, 0x0

    const/16 v40, 0x0

    const/16 v41, 0x0

    const/16 v42, 0x0

    const-wide/16 v43, 0x0

    const/16 v45, 0x0

    .line 325
    const-string v46, "Resolving direct stream\u2026"

    const/16 v47, 0x0

    invoke-static/range {v11 .. v49}, Lcom/example/player/PlayerUiState;->copy$default(Lcom/example/player/PlayerUiState;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IIIILjava/util/List;Ljava/util/List;ILjava/util/List;ILjava/util/List;Ljava/lang/String;ZZZZZJJJFZLcom/example/player/AspectRatioMode;Lcom/example/player/SleepTimerOption;JLjava/lang/Integer;Ljava/lang/String;Ljava/lang/String;ILjava/lang/Object;)Lcom/example/player/PlayerUiState;

    move-result-object v11

    .line 1105
    invoke-interface {v2, v7, v11}, Lkotlinx/coroutines/flow/MutableStateFlow;->compareAndSet(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v7

    if-eqz v7, :cond_1d0

    .line 326
    iget-object v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->this$0:Lcom/example/player/PlayerController;

    invoke-static {v2}, Lcom/example/player/PlayerController;->access$getStreamResolver$p(Lcom/example/player/PlayerController;)Lcom/example/data/api/DirectStreamResolver;

    move-result-object v11

    .line 327
    iget-object v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v2}, Lcom/example/data/api/PlayerLaunchPayload;->getSubjectId()Ljava/lang/String;

    move-result-object v12

    .line 328
    iget-object v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v2}, Lcom/example/data/api/PlayerLaunchPayload;->getDetailPath()Ljava/lang/String;

    move-result-object v13

    .line 329
    iget-object v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v2}, Lcom/example/data/api/PlayerLaunchPayload;->getSe()I

    move-result v14

    .line 330
    iget-object v2, v0, Lcom/example/player/PlayerController$loadPayload$1;->$payload:Lcom/example/data/api/PlayerLaunchPayload;

    invoke-virtual {v2}, Lcom/example/data/api/PlayerLaunchPayload;->getEp()I

    move-result v15

    .line 326
    move-object/from16 v20, v0

    check-cast v20, Lkotlin/coroutines/Continuation;

    iput-wide v9, v0, Lcom/example/player/PlayerController$loadPayload$1;->J$0:J

    iput v6, v0, Lcom/example/player/PlayerController$loadPayload$1;->label:I

    const/16 v16, 0x0

    const/16 v17, 0x0

    const/16 v18, 0x0

    const/16 v19, 0x0

    const/16 v21, 0xf0

    const/16 v22, 0x0

    invoke-static/range {v11 .. v22}, Lcom/example/data/api/DirectStreamResolver;->resolve$default(Lcom/example/data/api/DirectStreamResolver;Ljava/lang/String;Ljava/lang/String;IILjava/lang/String;Ljava/lang/String;Ljava/lang/String;ZLkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    if-ne v2, v1, :cond_25b

    :goto_25a
    return-object v1

    :cond_25b
    move-wide v13, v9

    .line 278
    :goto_25c
    move-object v7, v2

    check-cast v7, Lcom/example/data/api/PlayResolutionResult;

    .line 332
    invoke-virtual {v7}, Lcom/example/data/api/PlayResolutionResult;->getSubtitles()Ljava/util/List;

    move-result-object v1

    .line 1108
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :goto_267
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-eqz v2, :cond_282

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    .line 1109
    check-cast v2, Lcom/example/data/api/SubtitleOption;

    .line 332
    invoke-virtual {v2}, Lcom/example/data/api/SubtitleOption;->getLan()Ljava/lang/String;

    move-result-object v2

    invoke-static {v2, v3, v8}, Lkotlin/text/StringsKt;->equals(Ljava/lang/String;Ljava/lang/String;Z)Z

    move-result v2

    if-eqz v2, :cond_27f

    move v12, v5

    goto :goto_283

    :cond_27f
    add-int/lit8 v5, v5, 0x1

    goto :goto_267

    :cond_282
    move v12, v4

    .line 333
    :goto_283
    iget-object v1, v0, Lcom/example/player/PlayerController$loadPayload$1;->this$0:Lcom/example/player/PlayerController;

    invoke-static {v1}, Lcom/example/player/PlayerController;->access$get_uiState$p(Lcom/example/player/PlayerController;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v11

    .line 1115
    :cond_289
    invoke-interface {v11}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v1

    .line 1116
    move-object v15, v1

    check-cast v15, Lcom/example/player/PlayerUiState;

    .line 335
    invoke-virtual {v7}, Lcom/example/data/api/PlayResolutionResult;->getOptions()Ljava/util/List;

    move-result-object v26

    .line 337
    invoke-virtual {v7}, Lcom/example/data/api/PlayResolutionResult;->getSubtitles()Ljava/util/List;

    move-result-object v28

    .line 339
    invoke-virtual {v7}, Lcom/example/data/api/PlayResolutionResult;->getSe()I

    move-result v22

    .line 340
    invoke-virtual {v7}, Lcom/example/data/api/PlayResolutionResult;->getEp()I

    move-result v23

    .line 343
    invoke-virtual {v7}, Lcom/example/data/api/PlayResolutionResult;->getOptions()Ljava/util/List;

    move-result-object v2

    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    move-result v2

    if-eqz v2, :cond_2ad

    const-string v2, "No playable streams found."

    goto :goto_2ae

    :cond_2ad
    const/4 v2, 0x0

    :goto_2ae
    move-object/from16 v51, v2

    const v52, 0x3fefc33f

    const/16 v53, 0x0

    const/16 v16, 0x0

    const/16 v17, 0x0

    const/16 v18, 0x0

    const/16 v19, 0x0

    const/16 v20, 0x0

    const/16 v21, 0x0

    const/16 v24, 0x0

    const/16 v25, 0x0

    const/16 v27, 0x0

    const/16 v30, 0x0

    const/16 v31, 0x0

    const/16 v32, 0x0

    const/16 v33, 0x0

    const/16 v34, 0x0

    const/16 v35, 0x0

    const/16 v36, 0x0

    const-wide/16 v37, 0x0

    const-wide/16 v39, 0x0

    const-wide/16 v41, 0x0

    const/16 v43, 0x0

    const/16 v44, 0x0

    const/16 v45, 0x0

    const/16 v46, 0x0

    const-wide/16 v47, 0x0

    const/16 v49, 0x0

    const/16 v50, 0x0

    move/from16 v29, v12

    .line 334
    invoke-static/range {v15 .. v53}, Lcom/example/player/PlayerUiState;->copy$default(Lcom/example/player/PlayerUiState;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IIIILjava/util/List;Ljava/util/List;ILjava/util/List;ILjava/util/List;Ljava/lang/String;ZZZZZJJJFZLcom/example/player/AspectRatioMode;Lcom/example/player/SleepTimerOption;JLjava/lang/Integer;Ljava/lang/String;Ljava/lang/String;ILjava/lang/Object;)Lcom/example/player/PlayerUiState;

    move-result-object v2

    .line 1117
    invoke-interface {v11, v1, v2}, Lkotlinx/coroutines/flow/MutableStateFlow;->compareAndSet(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_289

    .line 346
    invoke-virtual {v7}, Lcom/example/data/api/PlayResolutionResult;->getOptions()Ljava/util/List;

    move-result-object v1

    invoke-static {v1}, Lkotlin/collections/CollectionsKt;->firstOrNull(Ljava/util/List;)Ljava/lang/Object;

    move-result-object v1

    move-object v10, v1

    check-cast v10, Lcom/example/data/api/StreamOption;

    if-eqz v10, :cond_30b

    iget-object v9, v0, Lcom/example/player/PlayerController$loadPayload$1;->this$0:Lcom/example/player/PlayerController;

    .line 347
    invoke-virtual {v7}, Lcom/example/data/api/PlayResolutionResult;->getSubtitles()Ljava/util/List;

    move-result-object v11

    invoke-static/range {v9 .. v14}, Lcom/example/player/PlayerController;->access$playOnlineStream(Lcom/example/player/PlayerController;Lcom/example/data/api/StreamOption;Ljava/util/List;IJ)V

    .line 350
    :cond_30b
    :goto_30b
    sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object v0
.end method
