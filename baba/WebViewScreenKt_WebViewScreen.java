    /* JADX WARN: Code duplicated, block: B:102:0x02de  */
    /* JADX WARN: Code duplicated, block: B:108:0x02eb  */
    /* JADX WARN: Code duplicated, block: B:111:0x02f2  */
    /* JADX WARN: Code duplicated, block: B:112:0x02f4  */
    /* JADX WARN: Code duplicated, block: B:115:0x0301  */
    /* JADX WARN: Code duplicated, block: B:119:0x031e  */
    /* JADX WARN: Code duplicated, block: B:122:0x0363  */
    /* JADX WARN: Code duplicated, block: B:135:0x03f6  */
    /* JADX WARN: Code duplicated, block: B:138:0x040d  */
    /* JADX WARN: Code duplicated, block: B:140:0x042d  */
    /* JADX WARN: Code duplicated, block: B:142:0x0435  */
    /* JADX WARN: Code duplicated, block: B:144:0x045b  */
    /* JADX WARN: Code duplicated, block: B:147:0x047c  */
    /* JADX WARN: Code duplicated, block: B:151:0x0486  */
    /* JADX WARN: Code duplicated, block: B:153:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:54:0x00b0 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:55:0x00b2  */
    /* JADX WARN: Code duplicated, block: B:58:0x00bd  */
    /* JADX WARN: Code duplicated, block: B:61:0x00f1  */
    /* JADX WARN: Code duplicated, block: B:64:0x0113  */
    /* JADX WARN: Code duplicated, block: B:67:0x0137  */
    /* JADX WARN: Code duplicated, block: B:70:0x0160  */
    /* JADX WARN: Code duplicated, block: B:73:0x0181  */
    /* JADX WARN: Code duplicated, block: B:76:0x01b2  */
    /* JADX WARN: Code duplicated, block: B:82:0x01c0  */
    /* JADX WARN: Code duplicated, block: B:85:0x01c7  */
    /* JADX WARN: Code duplicated, block: B:87:0x01cf  */
    /* JADX WARN: Code duplicated, block: B:90:0x0264  */
    /* JADX WARN: Code duplicated, block: B:93:0x0270  */
    /* JADX WARN: Code duplicated, block: B:94:0x0274  */
    /* JADX WARN: Code duplicated, block: B:97:0x0299  */
    /* JADX WARN: Code duplicated, block: B:99:0x02a7  */
    public static final void WebViewScreen(final DekhoHatkeBridge bridge, final UserIdentityStore identityStore, final Function1<? super WebView, Unit> onWebViewReady, final Function0<Unit> onOpenDownloads, Modifier modifier, Composer composer, final int i, final int i2) {
        int i3;
        Modifier modifier2;
        int i4;
        final Context context;
        Object objRememberedValue;
        final MutableIntState mutableIntState;
        Object objRememberedValue2;
        final MutableState mutableState;
        Object objRememberedValue3;
        final MutableState mutableState2;
        Object objRememberedValue4;
        final MutableState mutableState3;
        Object objRememberedValue5;
        final String str;
        boolean z;
        Object objRememberedValue6;
        final Map map;
        int currentCompositeKeyHash;
        Function0<ComposeUiNode> constructor;
        Composer composerM3313constructorimpl;
        Function2<ComposeUiNode, Integer, Unit> setCompositeKeyHash;
        boolean z2;
        boolean z3;
        boolean zChangedInstance;
        Object objRememberedValue7;
        float f;
        Object obj;
        int i5;
        int i6;
        MutableState mutableState4;
        final MutableIntState mutableIntState2;
        MutableState mutableState5;
        Composer composer2;
        boolean zChangedInstance2;
        Object objRememberedValue8;
        ScopeUpdateScope scopeUpdateScopeEndRestartGroup;
        Intrinsics.checkNotNullParameter(bridge, "bridge");
        Intrinsics.checkNotNullParameter(identityStore, "identityStore");
        Intrinsics.checkNotNullParameter(onWebViewReady, "onWebViewReady");
        Intrinsics.checkNotNullParameter(onOpenDownloads, "onOpenDownloads");
        Composer composerStartRestartGroup = composer.startRestartGroup(258564839);
        ComposerKt.sourceInformation(composerStartRestartGroup, "C(WebViewScreen)P(!2,4,3)75@3117L7,76@3149L33,77@3204L33,78@3264L57,79@3349L43,81@3413L88,85@3525L229,96@3858L11,93@3760L4814:WebViewScreen.kt#eff1lc");
        if ((i & 6) == 0) {
            i3 = ((i & 8) == 0 ? composerStartRestartGroup.changed(bridge) : composerStartRestartGroup.changedInstance(bridge) ? 4 : 2) | i;
        } else {
            i3 = i;
        }
        if ((i & 48) == 0) {
            i3 |= (i & 64) == 0 ? composerStartRestartGroup.changed(identityStore) : composerStartRestartGroup.changedInstance(identityStore) ? 32 : 16;
        }
        if ((i & RendererCapabilities.DECODER_SUPPORT_MASK) == 0) {
            i3 |= composerStartRestartGroup.changedInstance(onWebViewReady) ? 256 : 128;
        }
        if ((i & 3072) == 0) {
            i3 |= composerStartRestartGroup.changedInstance(onOpenDownloads) ? 2048 : 1024;
        }
        int i7 = i2 & 16;
        if (i7 == 0) {
            if ((i & 24576) == 0) {
                modifier2 = modifier;
                i3 |= composerStartRestartGroup.changed(modifier2) ? 16384 : 8192;
            }
            i4 = i3;
            if ((i4 & 9363) != 9362 && composerStartRestartGroup.getSkipping()) {
                composerStartRestartGroup.skipToGroupEnd();
                composer2 = composerStartRestartGroup;
            } else {
                if (i7 != 0) {
                    modifier2 = Modifier.INSTANCE;
                }
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(258564839, i4, -1, "com.example.ui.webview.WebViewScreen (WebViewScreen.kt:74)");
                }
                ProvidableCompositionLocal<Context> localContext = AndroidCompositionLocals_androidKt.getLocalContext();
                ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, 2023513938, "CC:CompositionLocal.kt#9igjgp");
                Object objConsume = composerStartRestartGroup.consume(localContext);
                ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
                context = (Context) objConsume;
                ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -627284536, "CC(remember):WebViewScreen.kt#9igjgp");
                objRememberedValue = composerStartRestartGroup.rememberedValue();
                if (objRememberedValue == Composer.INSTANCE.getEmpty()) {
                    objRememberedValue = SnapshotIntStateKt.mutableIntStateOf(0);
                    composerStartRestartGroup.updateRememberedValue(objRememberedValue);
                }
                mutableIntState = (MutableIntState) objRememberedValue;
                ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
                ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -627282776, "CC(remember):WebViewScreen.kt#9igjgp");
                objRememberedValue2 = composerStartRestartGroup.rememberedValue();
                if (objRememberedValue2 == Composer.INSTANCE.getEmpty()) {
                    objRememberedValue2 = SnapshotStateKt__SnapshotStateKt.mutableStateOf$default(true, null, 2, null);
                    composerStartRestartGroup.updateRememberedValue(objRememberedValue2);
                }
                mutableState = (MutableState) objRememberedValue2;
                ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
                ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -627280832, "CC(remember):WebViewScreen.kt#9igjgp");
                objRememberedValue3 = composerStartRestartGroup.rememberedValue();
                if (objRememberedValue3 == Composer.INSTANCE.getEmpty()) {
                    objRememberedValue3 = SnapshotStateKt__SnapshotStateKt.mutableStateOf$default(Boolean.valueOf(!isNetworkAvailable(context)), null, 2, null);
                    composerStartRestartGroup.updateRememberedValue(objRememberedValue3);
                }
                mutableState2 = (MutableState) objRememberedValue3;
                ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
                ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -627278126, "CC(remember):WebViewScreen.kt#9igjgp");
                objRememberedValue4 = composerStartRestartGroup.rememberedValue();
                if (objRememberedValue4 == Composer.INSTANCE.getEmpty()) {
                    objRememberedValue4 = SnapshotStateKt__SnapshotStateKt.mutableStateOf$default(null, null, 2, null);
                    composerStartRestartGroup.updateRememberedValue(objRememberedValue4);
                }
                mutableState3 = (MutableState) objRememberedValue4;
                ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
                ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -627276033, "CC(remember):WebViewScreen.kt#9igjgp");
                objRememberedValue5 = composerStartRestartGroup.rememberedValue();
                if (objRememberedValue5 == Composer.INSTANCE.getEmpty()) {
                    objRememberedValue5 = StringsKt.trimEnd(BuildConfig.BASE_URL, '/') + "/?app=android&nativeNav=1";
                    composerStartRestartGroup.updateRememberedValue(objRememberedValue5);
                }
                str = (String) objRememberedValue5;
                ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
                ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -627272308, "CC(remember):WebViewScreen.kt#9igjgp");
                if ((i4 & 112) != 32 || ((i4 & 64) != 0 && composerStartRestartGroup.changed(identityStore))) {
                    z = true;
                } else {
                    z = false;
                }
                objRememberedValue6 = composerStartRestartGroup.rememberedValue();
                if (!z || objRememberedValue6 == Composer.INSTANCE.getEmpty()) {
                    objRememberedValue6 = MapsKt.mapOf(TuplesKt.to("X-User-Lang", identityStore.getUserLang()), TuplesKt.to("X-User-Aid", identityStore.getUserAid()), TuplesKt.to("X-User-Token", identityStore.getUserToken()));
                    composerStartRestartGroup.updateRememberedValue(objRememberedValue6);
                }
                map = (Map) objRememberedValue6;
                ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
                Modifier modifierStatusBarsPadding = WindowInsetsPadding_androidKt.statusBarsPadding(BackgroundKt.m225backgroundbw27NRU$default(SizeKt.fillMaxSize$default(modifier2, 0.0f, 1, null), MaterialTheme.INSTANCE.getColorScheme(composerStartRestartGroup, 6).getBackground(), null, 2, null));
                ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, 733328855, "CC(Box)P(2,1,3)72@3384L130:Box.kt#2w3rfo");
                MeasurePolicy measurePolicyMaybeCachedBoxMeasurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.INSTANCE.getTopStart(), false);
                ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -1323940314, "CC(Layout)P(!1,2)78@3182L23,81@3333L411:Layout.kt#80mrfh");
                currentCompositeKeyHash = ComposablesKt.getCurrentCompositeKeyHash(composerStartRestartGroup, 0);
                CompositionLocalMap currentCompositionLocalMap = composerStartRestartGroup.getCurrentCompositionLocalMap();
                Modifier modifierMaterializeModifier = ComposedModifierKt.materializeModifier(composerStartRestartGroup, modifierStatusBarsPadding);
                constructor = ComposeUiNode.INSTANCE.getConstructor();
                ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -692256719, "CC(ReusableComposeNode)P(1,2)376@14062L9:Composables.kt#9igjgp");
                if (!(composerStartRestartGroup.getApplier() instanceof Applier)) {
                    ComposablesKt.invalidApplier();
                }
                composerStartRestartGroup.startReusableNode();
                if (composerStartRestartGroup.getInserting()) {
                    composerStartRestartGroup.createNode(constructor);
                } else {
                    composerStartRestartGroup.useNode();
                }
                composerM3313constructorimpl = Updater.m3313constructorimpl(composerStartRestartGroup);
                Updater.m3320setimpl(composerM3313constructorimpl, measurePolicyMaybeCachedBoxMeasurePolicy, ComposeUiNode.INSTANCE.getSetMeasurePolicy());
                Updater.m3320setimpl(composerM3313constructorimpl, currentCompositionLocalMap, ComposeUiNode.INSTANCE.getSetResolvedCompositionLocals());
                setCompositeKeyHash = ComposeUiNode.INSTANCE.getSetCompositeKeyHash();
                if (!composerM3313constructorimpl.getInserting() || !Intrinsics.areEqual(composerM3313constructorimpl.rememberedValue(), Integer.valueOf(currentCompositeKeyHash))) {
                    composerM3313constructorimpl.updateRememberedValue(Integer.valueOf(currentCompositeKeyHash));
                    composerM3313constructorimpl.apply(Integer.valueOf(currentCompositeKeyHash), setCompositeKeyHash);
                }
                Updater.m3320setimpl(composerM3313constructorimpl, modifierMaterializeModifier, ComposeUiNode.INSTANCE.getSetModifier());
                ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -2146769399, "C73@3429L9:Box.kt#2w3rfo");
                BoxScopeInstance boxScopeInstance = BoxScopeInstance.INSTANCE;
                ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, 1718178148, "C101@4073L3332,100@4038L3483:WebViewScreen.kt#eff1lc");
                ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, 1717993009, "CC(remember):WebViewScreen.kt#9igjgp");
                if ((i4 & 14) != 4 || ((i4 & 8) != 0 && composerStartRestartGroup.changedInstance(bridge))) {
                    z2 = true;
                } else {
                    z2 = false;
                }
                if ((i4 & 896) == 256) {
                    z3 = true;
                } else {
                    z3 = false;
                }
                zChangedInstance = z2 | z3 | composerStartRestartGroup.changedInstance(map);
                objRememberedValue7 = composerStartRestartGroup.rememberedValue();
                if (!zChangedInstance || objRememberedValue7 == Composer.INSTANCE.getEmpty()) {
                    f = 0.0f;
                    obj = null;
                    i5 = 1;
                    i6 = 0;
                    Function1 function1 = new Function1() { // from class: com.example.ui.webview.WebViewScreenKt$$ExternalSyntheticLambda0
                        @Override // kotlin.jvm.functions.Function1
                        public final Object invoke(Object obj2) {
                            return WebViewScreenKt.WebViewScreen$lambda$14$0$0(bridge, onWebViewReady, str, map, mutableIntState, mutableState, mutableState2, mutableState3, (Context) obj2);
                        }
                    };
                    mutableState4 = mutableState2;
                    mutableIntState2 = mutableIntState;
                    mutableState5 = mutableState;
                    composerStartRestartGroup.updateRememberedValue(function1);
                    objRememberedValue7 = function1;
                } else {
                    mutableState4 = mutableState2;
                    mutableState5 = mutableState;
                    mutableIntState2 = mutableIntState;
                    f = 0.0f;
                    obj = null;
                    i5 = 1;
                    i6 = 0;
                }
                ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
                AndroidView_androidKt.AndroidView((Function1) objRememberedValue7, TestTagKt.testTag(SizeKt.fillMaxSize$default(Modifier.INSTANCE, f, i5, obj), "dekho_webview"), null, composerStartRestartGroup, 48, 4);
                if (WebViewScreen$lambda$4(mutableState5) || WebViewScreen$lambda$7(mutableState4)) {
                    composer2 = composerStartRestartGroup;
                    composer2.startReplaceGroup(1722008693);
                    composer2.endReplaceGroup();
                } else {
                    int iWebViewScreen$lambda$1 = WebViewScreen$lambda$1(mutableIntState2);
                    if (((i5 > iWebViewScreen$lambda$1 || iWebViewScreen$lambda$1 >= 95) ? i6 : i5) != 0) {
                        composerStartRestartGroup.startReplaceGroup(1721644164);
                        ComposerKt.sourceInformation(composerStartRestartGroup, "184@7777L11,185@7841L11,183@7714L23,182@7662L369");
                        long primary = MaterialTheme.INSTANCE.getColorScheme(composerStartRestartGroup, 6).getPrimary();
                        long surface = MaterialTheme.INSTANCE.getColorScheme(composerStartRestartGroup, 6).getSurface();
                        Modifier modifierAlign = boxScopeInstance.align(SizeKt.m701height3ABfNKs(SizeKt.fillMaxWidth$default(Modifier.INSTANCE, f, i5, obj), Dp.m6261constructorimpl(2.5f)), Alignment.INSTANCE.getTopCenter());
                        ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, 1718106212, "CC(remember):WebViewScreen.kt#9igjgp");
                        Object objRememberedValue9 = composerStartRestartGroup.rememberedValue();
                        if (objRememberedValue9 == Composer.INSTANCE.getEmpty()) {
                            objRememberedValue9 = new Function0() { // from class: com.example.ui.webview.WebViewScreenKt$$ExternalSyntheticLambda1
                                @Override // kotlin.jvm.functions.Function0
                                public final Object invoke() {
                                    return Float.valueOf(WebViewScreenKt.WebViewScreen$lambda$14$1$0(mutableIntState2));
                                }
                            };
                            composerStartRestartGroup.updateRememberedValue(objRememberedValue9);
                        }
                        ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
                        ProgressIndicatorKt.m2032LinearProgressIndicatorGJbTh5U((Function0) objRememberedValue9, modifierAlign, primary, surface, 0, 0.0f, null, composerStartRestartGroup, 6, 112);
                        composer2 = composerStartRestartGroup;
                        composer2.endReplaceGroup();
                    } else {
                        composer2 = composerStartRestartGroup;
                        composer2.startReplaceGroup(1722008693);
                        composer2.endReplaceGroup();
                    }
                }
                if (WebViewScreen$lambda$7(mutableState4)) {
                    composer2.startReplaceGroup(1722151882);
                    ComposerKt.sourceInformation(composer2, "196@8237L256,195@8187L371");
                    ComposerKt.sourceInformationMarkerStart(composer2, 1718123181, "CC(remember):WebViewScreen.kt#9igjgp");
                    zChangedInstance2 = composer2.changedInstance(context) | composer2.changedInstance(map);
                    objRememberedValue8 = composer2.rememberedValue();
                    if (!zChangedInstance2 || objRememberedValue8 == Composer.INSTANCE.getEmpty()) {
                        final MutableState mutableState6 = mutableState5;
                        final MutableState mutableState7 = mutableState4;
                        Function0 function0 = new Function0() { // from class: com.example.ui.webview.WebViewScreenKt$$ExternalSyntheticLambda2
                            @Override // kotlin.jvm.functions.Function0
                            public final Object invoke() {
                                return WebViewScreenKt.WebViewScreen$lambda$14$2$0(context, str, map, mutableState7, mutableState6, mutableState3);
                            }
                        };
                        composer2.updateRememberedValue(function0);
                        objRememberedValue8 = function0;
                    }
                    ComposerKt.sourceInformationMarkerEnd(composer2);
                    OfflineFallbackOverlay((Function0) objRememberedValue8, onOpenDownloads, composer2, (i4 >> 6) & 112);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(1722531477);
                    composer2.endReplaceGroup();
                }
                ComposerKt.sourceInformationMarkerEnd(composer2);
                ComposerKt.sourceInformationMarkerEnd(composer2);
                composer2.endNode();
                ComposerKt.sourceInformationMarkerEnd(composer2);
                ComposerKt.sourceInformationMarkerEnd(composer2);
                ComposerKt.sourceInformationMarkerEnd(composer2);
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventEnd();
                }
                modifier2 = modifier2;
            }
            scopeUpdateScopeEndRestartGroup = composer2.endRestartGroup();
            if (scopeUpdateScopeEndRestartGroup != null) {
                final Modifier modifier3 = modifier2;
                scopeUpdateScopeEndRestartGroup.updateScope(new Function2() { // from class: com.example.ui.webview.WebViewScreenKt$$ExternalSyntheticLambda3
                    @Override // kotlin.jvm.functions.Function2
                    public final Object invoke(Object obj2, Object obj3) {
                        return WebViewScreenKt.WebViewScreen$lambda$15(bridge, identityStore, onWebViewReady, onOpenDownloads, modifier3, i, i2, (Composer) obj2, ((Integer) obj3).intValue());
                    }
                });
            }
        }
        i3 |= 24576;
        modifier2 = modifier;
        i4 = i3;
        if ((i4 & 9363) != 9362) {
            if (i7 != 0) {
                modifier2 = Modifier.INSTANCE;
            }
            if (ComposerKt.isTraceInProgress()) {
                ComposerKt.traceEventStart(258564839, i4, -1, "com.example.ui.webview.WebViewScreen (WebViewScreen.kt:74)");
            }
            ProvidableCompositionLocal<Context> localContext2 = AndroidCompositionLocals_androidKt.getLocalContext();
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, 2023513938, "CC:CompositionLocal.kt#9igjgp");
            Object objConsume2 = composerStartRestartGroup.consume(localContext2);
            ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
            context = (Context) objConsume2;
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -627284536, "CC(remember):WebViewScreen.kt#9igjgp");
            objRememberedValue = composerStartRestartGroup.rememberedValue();
            if (objRememberedValue == Composer.INSTANCE.getEmpty()) {
                objRememberedValue = SnapshotIntStateKt.mutableIntStateOf(0);
                composerStartRestartGroup.updateRememberedValue(objRememberedValue);
            }
            mutableIntState = (MutableIntState) objRememberedValue;
            ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -627282776, "CC(remember):WebViewScreen.kt#9igjgp");
            objRememberedValue2 = composerStartRestartGroup.rememberedValue();
            if (objRememberedValue2 == Composer.INSTANCE.getEmpty()) {
                objRememberedValue2 = SnapshotStateKt__SnapshotStateKt.mutableStateOf$default(true, null, 2, null);
                composerStartRestartGroup.updateRememberedValue(objRememberedValue2);
            }
            mutableState = (MutableState) objRememberedValue2;
            ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -627280832, "CC(remember):WebViewScreen.kt#9igjgp");
            objRememberedValue3 = composerStartRestartGroup.rememberedValue();
            if (objRememberedValue3 == Composer.INSTANCE.getEmpty()) {
                objRememberedValue3 = SnapshotStateKt__SnapshotStateKt.mutableStateOf$default(Boolean.valueOf(!isNetworkAvailable(context)), null, 2, null);
                composerStartRestartGroup.updateRememberedValue(objRememberedValue3);
            }
            mutableState2 = (MutableState) objRememberedValue3;
            ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -627278126, "CC(remember):WebViewScreen.kt#9igjgp");
            objRememberedValue4 = composerStartRestartGroup.rememberedValue();
            if (objRememberedValue4 == Composer.INSTANCE.getEmpty()) {
                objRememberedValue4 = SnapshotStateKt__SnapshotStateKt.mutableStateOf$default(null, null, 2, null);
                composerStartRestartGroup.updateRememberedValue(objRememberedValue4);
            }
            mutableState3 = (MutableState) objRememberedValue4;
            ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -627276033, "CC(remember):WebViewScreen.kt#9igjgp");
            objRememberedValue5 = composerStartRestartGroup.rememberedValue();
            if (objRememberedValue5 == Composer.INSTANCE.getEmpty()) {
                objRememberedValue5 = StringsKt.trimEnd(BuildConfig.BASE_URL, '/') + "/?app=android&nativeNav=1";
                composerStartRestartGroup.updateRememberedValue(objRememberedValue5);
            }
            str = (String) objRememberedValue5;
            ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -627272308, "CC(remember):WebViewScreen.kt#9igjgp");
            if ((i4 & 112) != 32) {
                z = true;
            } else {
                z = true;
            }
            objRememberedValue6 = composerStartRestartGroup.rememberedValue();
            if (!z) {
                objRememberedValue6 = MapsKt.mapOf(TuplesKt.to("X-User-Lang", identityStore.getUserLang()), TuplesKt.to("X-User-Aid", identityStore.getUserAid()), TuplesKt.to("X-User-Token", identityStore.getUserToken()));
                composerStartRestartGroup.updateRememberedValue(objRememberedValue6);
            } else {
                objRememberedValue6 = MapsKt.mapOf(TuplesKt.to("X-User-Lang", identityStore.getUserLang()), TuplesKt.to("X-User-Aid", identityStore.getUserAid()), TuplesKt.to("X-User-Token", identityStore.getUserToken()));
                composerStartRestartGroup.updateRememberedValue(objRememberedValue6);
            }
            map = (Map) objRememberedValue6;
            ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
            Modifier modifierStatusBarsPadding2 = WindowInsetsPadding_androidKt.statusBarsPadding(BackgroundKt.m225backgroundbw27NRU$default(SizeKt.fillMaxSize$default(modifier2, 0.0f, 1, null), MaterialTheme.INSTANCE.getColorScheme(composerStartRestartGroup, 6).getBackground(), null, 2, null));
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, 733328855, "CC(Box)P(2,1,3)72@3384L130:Box.kt#2w3rfo");
            MeasurePolicy measurePolicyMaybeCachedBoxMeasurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.INSTANCE.getTopStart(), false);
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -1323940314, "CC(Layout)P(!1,2)78@3182L23,81@3333L411:Layout.kt#80mrfh");
            currentCompositeKeyHash = ComposablesKt.getCurrentCompositeKeyHash(composerStartRestartGroup, 0);
            CompositionLocalMap currentCompositionLocalMap2 = composerStartRestartGroup.getCurrentCompositionLocalMap();
            Modifier modifierMaterializeModifier2 = ComposedModifierKt.materializeModifier(composerStartRestartGroup, modifierStatusBarsPadding2);
            constructor = ComposeUiNode.INSTANCE.getConstructor();
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -692256719, "CC(ReusableComposeNode)P(1,2)376@14062L9:Composables.kt#9igjgp");
            if (!(composerStartRestartGroup.getApplier() instanceof Applier)) {
                ComposablesKt.invalidApplier();
            }
            composerStartRestartGroup.startReusableNode();
            if (composerStartRestartGroup.getInserting()) {
                composerStartRestartGroup.createNode(constructor);
            } else {
                composerStartRestartGroup.useNode();
            }
            composerM3313constructorimpl = Updater.m3313constructorimpl(composerStartRestartGroup);
            Updater.m3320setimpl(composerM3313constructorimpl, measurePolicyMaybeCachedBoxMeasurePolicy2, ComposeUiNode.INSTANCE.getSetMeasurePolicy());
            Updater.m3320setimpl(composerM3313constructorimpl, currentCompositionLocalMap2, ComposeUiNode.INSTANCE.getSetResolvedCompositionLocals());
            setCompositeKeyHash = ComposeUiNode.INSTANCE.getSetCompositeKeyHash();
            if (!composerM3313constructorimpl.getInserting()) {
                composerM3313constructorimpl.updateRememberedValue(Integer.valueOf(currentCompositeKeyHash));
                composerM3313constructorimpl.apply(Integer.valueOf(currentCompositeKeyHash), setCompositeKeyHash);
            } else {
                composerM3313constructorimpl.updateRememberedValue(Integer.valueOf(currentCompositeKeyHash));
                composerM3313constructorimpl.apply(Integer.valueOf(currentCompositeKeyHash), setCompositeKeyHash);
            }
            Updater.m3320setimpl(composerM3313constructorimpl, modifierMaterializeModifier2, ComposeUiNode.INSTANCE.getSetModifier());
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -2146769399, "C73@3429L9:Box.kt#2w3rfo");
            BoxScopeInstance boxScopeInstance2 = BoxScopeInstance.INSTANCE;
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, 1718178148, "C101@4073L3332,100@4038L3483:WebViewScreen.kt#eff1lc");
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, 1717993009, "CC(remember):WebViewScreen.kt#9igjgp");
            if ((i4 & 14) != 4) {
                z2 = true;
            } else {
                z2 = true;
            }
            if ((i4 & 896) == 256) {
                z3 = true;
            } else {
                z3 = false;
            }
            zChangedInstance = z2 | z3 | composerStartRestartGroup.changedInstance(map);
            objRememberedValue7 = composerStartRestartGroup.rememberedValue();
            if (zChangedInstance) {
                f = 0.0f;
                obj = null;
                i5 = 1;
                i6 = 0;
                Function1 function2 = new Function1() { // from class: com.example.ui.webview.WebViewScreenKt$$ExternalSyntheticLambda0
                    @Override // kotlin.jvm.functions.Function1
                    public final Object invoke(Object obj2) {
                        return WebViewScreenKt.WebViewScreen$lambda$14$0$0(bridge, onWebViewReady, str, map, mutableIntState, mutableState, mutableState2, mutableState3, (Context) obj2);
                    }
                };
                mutableState4 = mutableState2;
                mutableIntState2 = mutableIntState;
                mutableState5 = mutableState;
                composerStartRestartGroup.updateRememberedValue(function2);
                objRememberedValue7 = function2;
            } else {
                f = 0.0f;
                obj = null;
                i5 = 1;
                i6 = 0;
                Function1 function3 = new Function1() { // from class: com.example.ui.webview.WebViewScreenKt$$ExternalSyntheticLambda0
                    @Override // kotlin.jvm.functions.Function1
                    public final Object invoke(Object obj2) {
                        return WebViewScreenKt.WebViewScreen$lambda$14$0$0(bridge, onWebViewReady, str, map, mutableIntState, mutableState, mutableState2, mutableState3, (Context) obj2);
                    }
                };
                mutableState4 = mutableState2;
                mutableIntState2 = mutableIntState;
                mutableState5 = mutableState;
                composerStartRestartGroup.updateRememberedValue(function3);
                objRememberedValue7 = function3;
            }
            ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
            AndroidView_androidKt.AndroidView((Function1) objRememberedValue7, TestTagKt.testTag(SizeKt.fillMaxSize$default(Modifier.INSTANCE, f, i5, obj), "dekho_webview"), null, composerStartRestartGroup, 48, 4);
            if (WebViewScreen$lambda$4(mutableState5)) {
                composer2 = composerStartRestartGroup;
                composer2.startReplaceGroup(1722008693);
                composer2.endReplaceGroup();
            } else {
                composer2 = composerStartRestartGroup;
                composer2.startReplaceGroup(1722008693);
                composer2.endReplaceGroup();
            }
            if (WebViewScreen$lambda$7(mutableState4)) {
                composer2.startReplaceGroup(1722151882);
                ComposerKt.sourceInformation(composer2, "196@8237L256,195@8187L371");
                ComposerKt.sourceInformationMarkerStart(composer2, 1718123181, "CC(remember):WebViewScreen.kt#9igjgp");
                zChangedInstance2 = composer2.changedInstance(context) | composer2.changedInstance(map);
                objRememberedValue8 = composer2.rememberedValue();
                if (!zChangedInstance2) {
                    final MutableState mutableState8 = mutableState5;
                    final MutableState mutableState9 = mutableState4;
                    Function0 function4 = new Function0() { // from class: com.example.ui.webview.WebViewScreenKt$$ExternalSyntheticLambda2
                        @Override // kotlin.jvm.functions.Function0
                        public final Object invoke() {
                            return WebViewScreenKt.WebViewScreen$lambda$14$2$0(context, str, map, mutableState9, mutableState8, mutableState3);
                        }
                    };
                    composer2.updateRememberedValue(function4);
                    objRememberedValue8 = function4;
                } else {
                    final MutableState mutableState10 = mutableState5;
                    final MutableState mutableState11 = mutableState4;
                    Function0 function5 = new Function0() { // from class: com.example.ui.webview.WebViewScreenKt$$ExternalSyntheticLambda2
                        @Override // kotlin.jvm.functions.Function0
                        public final Object invoke() {
                            return WebViewScreenKt.WebViewScreen$lambda$14$2$0(context, str, map, mutableState11, mutableState10, mutableState3);
                        }
                    };
                    composer2.updateRememberedValue(function5);
                    objRememberedValue8 = function5;
                }
                ComposerKt.sourceInformationMarkerEnd(composer2);
                OfflineFallbackOverlay((Function0) objRememberedValue8, onOpenDownloads, composer2, (i4 >> 6) & 112);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1722531477);
                composer2.endReplaceGroup();
            }
            ComposerKt.sourceInformationMarkerEnd(composer2);
            ComposerKt.sourceInformationMarkerEnd(composer2);
            composer2.endNode();
            ComposerKt.sourceInformationMarkerEnd(composer2);
            ComposerKt.sourceInformationMarkerEnd(composer2);
            ComposerKt.sourceInformationMarkerEnd(composer2);
            if (ComposerKt.isTraceInProgress()) {
                ComposerKt.traceEventEnd();
            }
            modifier2 = modifier2;
        } else {
            if (i7 != 0) {
                modifier2 = Modifier.INSTANCE;
            }
            if (ComposerKt.isTraceInProgress()) {
                ComposerKt.traceEventStart(258564839, i4, -1, "com.example.ui.webview.WebViewScreen (WebViewScreen.kt:74)");
            }
            ProvidableCompositionLocal<Context> localContext3 = AndroidCompositionLocals_androidKt.getLocalContext();
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, 2023513938, "CC:CompositionLocal.kt#9igjgp");
            Object objConsume3 = composerStartRestartGroup.consume(localContext3);
            ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
            context = (Context) objConsume3;
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -627284536, "CC(remember):WebViewScreen.kt#9igjgp");
            objRememberedValue = composerStartRestartGroup.rememberedValue();
            if (objRememberedValue == Composer.INSTANCE.getEmpty()) {
                objRememberedValue = SnapshotIntStateKt.mutableIntStateOf(0);
                composerStartRestartGroup.updateRememberedValue(objRememberedValue);
            }
            mutableIntState = (MutableIntState) objRememberedValue;
            ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -627282776, "CC(remember):WebViewScreen.kt#9igjgp");
            objRememberedValue2 = composerStartRestartGroup.rememberedValue();
            if (objRememberedValue2 == Composer.INSTANCE.getEmpty()) {
                objRememberedValue2 = SnapshotStateKt__SnapshotStateKt.mutableStateOf$default(true, null, 2, null);
                composerStartRestartGroup.updateRememberedValue(objRememberedValue2);
            }
            mutableState = (MutableState) objRememberedValue2;
            ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -627280832, "CC(remember):WebViewScreen.kt#9igjgp");
            objRememberedValue3 = composerStartRestartGroup.rememberedValue();
            if (objRememberedValue3 == Composer.INSTANCE.getEmpty()) {
                objRememberedValue3 = SnapshotStateKt__SnapshotStateKt.mutableStateOf$default(Boolean.valueOf(!isNetworkAvailable(context)), null, 2, null);
                composerStartRestartGroup.updateRememberedValue(objRememberedValue3);
            }
            mutableState2 = (MutableState) objRememberedValue3;
            ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -627278126, "CC(remember):WebViewScreen.kt#9igjgp");
            objRememberedValue4 = composerStartRestartGroup.rememberedValue();
            if (objRememberedValue4 == Composer.INSTANCE.getEmpty()) {
                objRememberedValue4 = SnapshotStateKt__SnapshotStateKt.mutableStateOf$default(null, null, 2, null);
                composerStartRestartGroup.updateRememberedValue(objRememberedValue4);
            }
            mutableState3 = (MutableState) objRememberedValue4;
            ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -627276033, "CC(remember):WebViewScreen.kt#9igjgp");
            objRememberedValue5 = composerStartRestartGroup.rememberedValue();
            if (objRememberedValue5 == Composer.INSTANCE.getEmpty()) {
                objRememberedValue5 = StringsKt.trimEnd(BuildConfig.BASE_URL, '/') + "/?app=android&nativeNav=1";
                composerStartRestartGroup.updateRememberedValue(objRememberedValue5);
            }
            str = (String) objRememberedValue5;
            ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -627272308, "CC(remember):WebViewScreen.kt#9igjgp");
            if ((i4 & 112) != 32) {
                z = true;
            } else {
                z = true;
            }
            objRememberedValue6 = composerStartRestartGroup.rememberedValue();
            if (!z) {
                objRememberedValue6 = MapsKt.mapOf(TuplesKt.to("X-User-Lang", identityStore.getUserLang()), TuplesKt.to("X-User-Aid", identityStore.getUserAid()), TuplesKt.to("X-User-Token", identityStore.getUserToken()));
                composerStartRestartGroup.updateRememberedValue(objRememberedValue6);
            } else {
                objRememberedValue6 = MapsKt.mapOf(TuplesKt.to("X-User-Lang", identityStore.getUserLang()), TuplesKt.to("X-User-Aid", identityStore.getUserAid()), TuplesKt.to("X-User-Token", identityStore.getUserToken()));
                composerStartRestartGroup.updateRememberedValue(objRememberedValue6);
            }
            map = (Map) objRememberedValue6;
            ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
            Modifier modifierStatusBarsPadding3 = WindowInsetsPadding_androidKt.statusBarsPadding(BackgroundKt.m225backgroundbw27NRU$default(SizeKt.fillMaxSize$default(modifier2, 0.0f, 1, null), MaterialTheme.INSTANCE.getColorScheme(composerStartRestartGroup, 6).getBackground(), null, 2, null));
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, 733328855, "CC(Box)P(2,1,3)72@3384L130:Box.kt#2w3rfo");
            MeasurePolicy measurePolicyMaybeCachedBoxMeasurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.INSTANCE.getTopStart(), false);
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -1323940314, "CC(Layout)P(!1,2)78@3182L23,81@3333L411:Layout.kt#80mrfh");
            currentCompositeKeyHash = ComposablesKt.getCurrentCompositeKeyHash(composerStartRestartGroup, 0);
            CompositionLocalMap currentCompositionLocalMap3 = composerStartRestartGroup.getCurrentCompositionLocalMap();
            Modifier modifierMaterializeModifier3 = ComposedModifierKt.materializeModifier(composerStartRestartGroup, modifierStatusBarsPadding3);
            constructor = ComposeUiNode.INSTANCE.getConstructor();
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -692256719, "CC(ReusableComposeNode)P(1,2)376@14062L9:Composables.kt#9igjgp");
            if (!(composerStartRestartGroup.getApplier() instanceof Applier)) {
                ComposablesKt.invalidApplier();
            }
            composerStartRestartGroup.startReusableNode();
            if (composerStartRestartGroup.getInserting()) {
                composerStartRestartGroup.createNode(constructor);
            } else {
                composerStartRestartGroup.useNode();
            }
            composerM3313constructorimpl = Updater.m3313constructorimpl(composerStartRestartGroup);
            Updater.m3320setimpl(composerM3313constructorimpl, measurePolicyMaybeCachedBoxMeasurePolicy3, ComposeUiNode.INSTANCE.getSetMeasurePolicy());
            Updater.m3320setimpl(composerM3313constructorimpl, currentCompositionLocalMap3, ComposeUiNode.INSTANCE.getSetResolvedCompositionLocals());
            setCompositeKeyHash = ComposeUiNode.INSTANCE.getSetCompositeKeyHash();
            if (!composerM3313constructorimpl.getInserting()) {
                composerM3313constructorimpl.updateRememberedValue(Integer.valueOf(currentCompositeKeyHash));
                composerM3313constructorimpl.apply(Integer.valueOf(currentCompositeKeyHash), setCompositeKeyHash);
            } else {
                composerM3313constructorimpl.updateRememberedValue(Integer.valueOf(currentCompositeKeyHash));
                composerM3313constructorimpl.apply(Integer.valueOf(currentCompositeKeyHash), setCompositeKeyHash);
            }
            Updater.m3320setimpl(composerM3313constructorimpl, modifierMaterializeModifier3, ComposeUiNode.INSTANCE.getSetModifier());
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, -2146769399, "C73@3429L9:Box.kt#2w3rfo");
            BoxScopeInstance boxScopeInstance3 = BoxScopeInstance.INSTANCE;
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, 1718178148, "C101@4073L3332,100@4038L3483:WebViewScreen.kt#eff1lc");
            ComposerKt.sourceInformationMarkerStart(composerStartRestartGroup, 1717993009, "CC(remember):WebViewScreen.kt#9igjgp");
            if ((i4 & 14) != 4) {
                z2 = true;
            } else {
                z2 = true;
            }
            if ((i4 & 896) == 256) {
                z3 = true;
            } else {
                z3 = false;
            }
            zChangedInstance = z2 | z3 | composerStartRestartGroup.changedInstance(map);
            objRememberedValue7 = composerStartRestartGroup.rememberedValue();
            if (zChangedInstance) {
                f = 0.0f;
                obj = null;
                i5 = 1;
                i6 = 0;
                Function1 function6 = new Function1() { // from class: com.example.ui.webview.WebViewScreenKt$$ExternalSyntheticLambda0
                    @Override // kotlin.jvm.functions.Function1
                    public final Object invoke(Object obj2) {
                        return WebViewScreenKt.WebViewScreen$lambda$14$0$0(bridge, onWebViewReady, str, map, mutableIntState, mutableState, mutableState2, mutableState3, (Context) obj2);
                    }
                };
                mutableState4 = mutableState2;
                mutableIntState2 = mutableIntState;
                mutableState5 = mutableState;
                composerStartRestartGroup.updateRememberedValue(function6);
                objRememberedValue7 = function6;
            } else {
                f = 0.0f;
                obj = null;
                i5 = 1;
                i6 = 0;
                Function1 function7 = new Function1() { // from class: com.example.ui.webview.WebViewScreenKt$$ExternalSyntheticLambda0
                    @Override // kotlin.jvm.functions.Function1
                    public final Object invoke(Object obj2) {
                        return WebViewScreenKt.WebViewScreen$lambda$14$0$0(bridge, onWebViewReady, str, map, mutableIntState, mutableState, mutableState2, mutableState3, (Context) obj2);
                    }
                };
                mutableState4 = mutableState2;
                mutableIntState2 = mutableIntState;
                mutableState5 = mutableState;
                composerStartRestartGroup.updateRememberedValue(function7);
                objRememberedValue7 = function7;
            }
            ComposerKt.sourceInformationMarkerEnd(composerStartRestartGroup);
            AndroidView_androidKt.AndroidView((Function1) objRememberedValue7, TestTagKt.testTag(SizeKt.fillMaxSize$default(Modifier.INSTANCE, f, i5, obj), "dekho_webview"), null, composerStartRestartGroup, 48, 4);
            if (WebViewScreen$lambda$4(mutableState5)) {
                composer2 = composerStartRestartGroup;
                composer2.startReplaceGroup(1722008693);
                composer2.endReplaceGroup();
            } else {
                composer2 = composerStartRestartGroup;
                composer2.startReplaceGroup(1722008693);
                composer2.endReplaceGroup();
            }
            if (WebViewScreen$lambda$7(mutableState4)) {
                composer2.startReplaceGroup(1722151882);
                ComposerKt.sourceInformation(composer2, "196@8237L256,195@8187L371");
                ComposerKt.sourceInformationMarkerStart(composer2, 1718123181, "CC(remember):WebViewScreen.kt#9igjgp");
                zChangedInstance2 = composer2.changedInstance(context) | composer2.changedInstance(map);
                objRememberedValue8 = composer2.rememberedValue();
                if (!zChangedInstance2) {
                    final MutableState mutableState12 = mutableState5;
                    final MutableState mutableState13 = mutableState4;
                    Function0 function8 = new Function0() { // from class: com.example.ui.webview.WebViewScreenKt$$ExternalSyntheticLambda2
                        @Override // kotlin.jvm.functions.Function0
                        public final Object invoke() {
                            return WebViewScreenKt.WebViewScreen$lambda$14$2$0(context, str, map, mutableState13, mutableState12, mutableState3);
                        }
                    };
                    composer2.updateRememberedValue(function8);
                    objRememberedValue8 = function8;
                } else {
                    final MutableState mutableState14 = mutableState5;
                    final MutableState mutableState15 = mutableState4;
                    Function0 function9 = new Function0() { // from class: com.example.ui.webview.WebViewScreenKt$$ExternalSyntheticLambda2
                        @Override // kotlin.jvm.functions.Function0
                        public final Object invoke() {
                            return WebViewScreenKt.WebViewScreen$lambda$14$2$0(context, str, map, mutableState15, mutableState14, mutableState3);
                        }
                    };
                    composer2.updateRememberedValue(function9);
                    objRememberedValue8 = function9;
                }
                ComposerKt.sourceInformationMarkerEnd(composer2);
                OfflineFallbackOverlay((Function0) objRememberedValue8, onOpenDownloads, composer2, (i4 >> 6) & 112);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1722531477);
                composer2.endReplaceGroup();
            }
            ComposerKt.sourceInformationMarkerEnd(composer2);
            ComposerKt.sourceInformationMarkerEnd(composer2);
            composer2.endNode();
            ComposerKt.sourceInformationMarkerEnd(composer2);
            ComposerKt.sourceInformationMarkerEnd(composer2);
            ComposerKt.sourceInformationMarkerEnd(composer2);
            if (ComposerKt.isTraceInProgress()) {
                ComposerKt.traceEventEnd();
            }
            modifier2 = modifier2;
        }
        scopeUpdateScopeEndRestartGroup = composer2.endRestartGroup();
        if (scopeUpdateScopeEndRestartGroup != null) {
            final Modifier modifier4 = modifier2;
            scopeUpdateScopeEndRestartGroup.updateScope(new Function2() { // from class: com.example.ui.webview.WebViewScreenKt$$ExternalSyntheticLambda3
                @Override // kotlin.jvm.functions.Function2
                public final Object invoke(Object obj2, Object obj3) {
                    return WebViewScreenKt.WebViewScreen$lambda$15(bridge, identityStore, onWebViewReady, onOpenDownloads, modifier4, i, i2, (Composer) obj2, ((Integer) obj3).intValue());
                }
            });
        }
    }
