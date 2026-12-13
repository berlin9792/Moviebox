        /* JADX WARN: Code duplicated, block: B:103:0x036d  */
        /* JADX WARN: Code duplicated, block: B:106:0x038f A[ADDED_TO_REGION] */
        /* JADX WARN: Code duplicated, block: B:114:0x03d1  */
        /* JADX WARN: Code duplicated, block: B:115:0x03d9  */
        /* JADX WARN: Code duplicated, block: B:118:0x0428  */
        /* JADX WARN: Code duplicated, block: B:122:0x0445  */
        /* JADX WARN: Code duplicated, block: B:125:0x0493  */
        /* JADX WARN: Code duplicated, block: B:129:0x04a8  */
        /* JADX WARN: Code duplicated, block: B:130:0x04ab  */
        /* JADX WARN: Code duplicated, block: B:43:0x014c  */
        /* JADX WARN: Code duplicated, block: B:51:0x0168  */
        /* JADX WARN: Code duplicated, block: B:73:0x026f  */
        /* JADX WARN: Code duplicated, block: B:76:0x0296  */
        /* JADX WARN: Code duplicated, block: B:79:0x029e  */
        /* JADX WARN: Code duplicated, block: B:86:0x02e4  */
        /* JADX WARN: Code duplicated, block: B:89:0x02f6  */
        /* JADX WARN: Code duplicated, block: B:98:0x0339  */
        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Type inference failed for: r13v4, types: [T, java.util.List] */
        /* JADX WARN: Type inference failed for: r14v2, types: [T, java.util.List] */
        /* JADX WARN: Type inference failed for: r3v28, types: [T, java.util.List] */
        /* JADX WARN: Type inference failed for: r3v37, types: [T, java.util.List] */
        /* JADX WARN: Type inference failed for: r3v45, types: [T, java.util.List] */
        /* JADX WARN: Type inference failed for: r3v51, types: [T, java.util.List] */
        /* JADX WARN: Type inference failed for: r3v59, types: [T, java.util.List] */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) {
            String str;
            String str2;
            Ref.IntRef intRef;
            Ref.IntRef intRef2;
            Object resolverConfig;
            Ref.ObjectRef objectRef;
            Ref.ObjectRef objectRef2;
            Ref.IntRef intRef3;
            Ref.IntRef intRef4;
            String str3;
            ResolverConfig resolverConfig2;
            Ref.BooleanRef booleanRef;
            String str4;
            Ref.IntRef intRef5;
            Ref.IntRef intRef6;
            String str5;
            Ref.ObjectRef objectRef3;
            ResolverConfig resolverConfig3;
            Ref.BooleanRef booleanRef2;
            String str6;
            Ref.ObjectRef objectRef4;
            Ref.ObjectRef objectRef5;
            Ref.IntRef intRef7;
            String str7;
            String str8;
            Object resolverConfig4;
            ResolverConfig resolverConfig5;
            Ref.IntRef intRef8;
            boolean zIsEmpty;
            int i;
            Object objPostPlay;
            Ref.IntRef intRef9;
            int i2;
            ResolverConfig resolverConfig6;
            String str9;
            String str10;
            List list;
            Ref.BooleanRef booleanRef3;
            Ref.IntRef intRef10;
            String str11;
            String str12;
            ResolverConfig resolverConfig7;
            List list2;
            Ref.ObjectRef objectRef6;
            Ref.IntRef intRef11;
            Object subtitles;
            int i3;
            Ref.ObjectRef objectRef7;
            boolean z;
            T t;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i4 = this.label;
            if (i4 == 0) {
                ResultKt.throwOnFailure(obj);
                String str13 = this.$langOverride;
                if (str13 != null && !StringsKt.isBlank(str13)) {
                    this.this$0.identityStore.setUserLang(this.$langOverride);
                }
                String str14 = this.$userAidOverride;
                if (str14 != null && !StringsKt.isBlank(str14)) {
                    this.this$0.identityStore.updateUserAidIfBlank(this.$userAidOverride);
                }
                String str15 = this.$userTokenOverride;
                if (str15 != null && !StringsKt.isBlank(str15)) {
                    this.this$0.identityStore.setUserToken(this.$userTokenOverride);
                }
                String userLang = this.$langOverride;
                if (userLang == null) {
                    userLang = this.this$0.identityStore.getUserLang();
                } else {
                    if (StringsKt.isBlank(userLang)) {
                        userLang = null;
                    }
                    if (userLang == null) {
                        userLang = this.this$0.identityStore.getUserLang();
                    }
                }
                str = userLang;
                String userAid = this.$userAidOverride;
                if (userAid == null) {
                    userAid = this.this$0.identityStore.getUserAid();
                } else {
                    if (StringsKt.isBlank(userAid)) {
                        userAid = null;
                    }
                    if (userAid == null) {
                        userAid = this.this$0.identityStore.getUserAid();
                    }
                }
                str2 = userAid;
                intRef = new Ref.IntRef();
                intRef.element = this.$se;
                intRef2 = new Ref.IntRef();
                intRef2.element = this.$ep;
                this.L$0 = str;
                this.L$1 = str2;
                this.L$2 = intRef;
                this.L$3 = intRef2;
                this.label = 1;
                resolverConfig = this.this$0.getResolverConfig(false, this);
                if (resolverConfig != coroutine_suspended) {
                }
                return coroutine_suspended;
            }
            if (i4 == 1) {
                intRef2 = (Ref.IntRef) this.L$3;
                intRef = (Ref.IntRef) this.L$2;
                str2 = (String) this.L$1;
                str = (String) this.L$0;
                ResultKt.throwOnFailure(obj);
                resolverConfig = obj;
            } else {
                if (i4 == 2) {
                    objectRef2 = (Ref.ObjectRef) this.L$7;
                    objectRef3 = (Ref.ObjectRef) this.L$6;
                    booleanRef2 = (Ref.BooleanRef) this.L$5;
                    resolverConfig3 = (ResolverConfig) this.L$4;
                    intRef6 = (Ref.IntRef) this.L$3;
                    intRef5 = (Ref.IntRef) this.L$2;
                    str5 = (String) this.L$1;
                    str6 = (String) this.L$0;
                    ResultKt.throwOnFailure(obj);
                    objectRef = objectRef3;
                    booleanRef = booleanRef2;
                    resolverConfig2 = resolverConfig3;
                    intRef3 = intRef6;
                    intRef4 = intRef5;
                    str3 = str5;
                    str4 = str6;
                    if (((List) objectRef.element).isEmpty()) {
                        this.L$0 = str4;
                        this.L$1 = str3;
                        this.L$2 = intRef4;
                        this.L$3 = intRef3;
                        this.L$4 = resolverConfig2;
                        this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef);
                        this.L$6 = objectRef;
                        this.L$7 = objectRef2;
                        this.L$8 = null;
                        this.L$9 = null;
                        this.label = 3;
                        resolverConfig4 = this.this$0.getResolverConfig(true, this);
                        if (resolverConfig4 != coroutine_suspended) {
                            objectRef5 = objectRef;
                            str11 = str3;
                            str12 = str4;
                            resolverConfig7 = (ResolverConfig) resolverConfig4;
                            if (resolverConfig7 != null) {
                            }
                            objectRef4 = objectRef2;
                            intRef7 = intRef4;
                            str8 = str12;
                            str7 = str11;
                            resolverConfig5 = resolverConfig2;
                            intRef8 = intRef3;
                            if (((List) objectRef5.element).isEmpty()) {
                                intRef7.element = 1;
                                intRef8.element = 1;
                                objectRef5.element = this.this$0.trySingleHostForStreams(resolverConfig5, (ResolverHostConfig) CollectionsKt.first((List) resolverConfig5.getHosts()), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                                if (((List) objectRef5.element).isEmpty()) {
                                    objectRef5.element = this.this$0.tryHostsListForStreams(resolverConfig5, CollectionsKt.drop(resolverConfig5.getHosts(), 1), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                                }
                                if (!resolverConfig5.getSubtitlePaths().isEmpty()) {
                                    objectRef4.element = this.this$0.resolveSubtitlesForHosts(resolverConfig5, resolverConfig5.getHosts(), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                                }
                            }
                            if (((List) objectRef4.element).isEmpty()) {
                                objectRef4.element = this.this$0.resolveSubtitlesForHosts(resolverConfig5, CollectionsKt.drop(resolverConfig5.getHosts(), 1), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                            }
                            zIsEmpty = ((Collection) objectRef5.element).isEmpty();
                            i = !zIsEmpty ? 1 : 0;
                            if (!zIsEmpty) {
                                list = (List) objectRef5.element;
                                booleanRef3 = booleanRef;
                                intRef10 = intRef7;
                                i2 = i;
                                list2 = list;
                                objectRef6 = objectRef5;
                                intRef11 = intRef8;
                                if (((List) objectRef4.element).isEmpty()) {
                                    this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                                    this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                                    this.L$2 = intRef10;
                                    this.L$3 = intRef11;
                                    this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                                    this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef3);
                                    this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef6);
                                    this.L$7 = objectRef4;
                                    this.L$8 = list2;
                                    this.L$9 = objectRef4;
                                    this.I$0 = i2;
                                    this.label = 5;
                                    subtitles = this.this$0.apiClient.getSubtitles(this.$subjectId, this.$detailPath, intRef10.element, intRef11.element, this);
                                    if (subtitles != coroutine_suspended) {
                                        i3 = i2;
                                        objectRef7 = objectRef4;
                                        t = subtitles;
                                    }
                                }
                                List list3 = list2;
                                String str16 = this.$subjectId;
                                int i5 = intRef10.element;
                                int i6 = intRef11.element;
                                List list4 = (List) objectRef4.element;
                                if (i2 != 0) {
                                    z = true;
                                } else {
                                    z = false;
                                }
                                return new PlayResolutionResult(str16, i5, i6, list3, list4, z);
                            }
                            this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                            this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                            this.L$2 = intRef7;
                            this.L$3 = intRef8;
                            this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                            this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef);
                            this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef5);
                            this.L$7 = objectRef4;
                            this.L$8 = null;
                            this.L$9 = null;
                            this.I$0 = i;
                            this.label = 4;
                            objPostPlay = this.this$0.apiClient.postPlay(this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, this);
                            if (objPostPlay != coroutine_suspended) {
                                intRef9 = intRef7;
                                i2 = i;
                                resolverConfig6 = resolverConfig5;
                                str9 = str8;
                                str10 = str7;
                                list = (List) objPostPlay;
                                str7 = str10;
                                str8 = str9;
                                resolverConfig5 = resolverConfig6;
                                booleanRef3 = booleanRef;
                                intRef10 = intRef9;
                                list2 = list;
                                objectRef6 = objectRef5;
                                intRef11 = intRef8;
                                if (((List) objectRef4.element).isEmpty()) {
                                    this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                                    this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                                    this.L$2 = intRef10;
                                    this.L$3 = intRef11;
                                    this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                                    this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef3);
                                    this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef6);
                                    this.L$7 = objectRef4;
                                    this.L$8 = list2;
                                    this.L$9 = objectRef4;
                                    this.I$0 = i2;
                                    this.label = 5;
                                    subtitles = this.this$0.apiClient.getSubtitles(this.$subjectId, this.$detailPath, intRef10.element, intRef11.element, this);
                                    if (subtitles != coroutine_suspended) {
                                        i3 = i2;
                                        objectRef7 = objectRef4;
                                        t = subtitles;
                                    }
                                }
                                List list5 = list2;
                                String str17 = this.$subjectId;
                                int i7 = intRef10.element;
                                int i8 = intRef11.element;
                                List list6 = (List) objectRef4.element;
                                if (i2 != 0) {
                                    z = true;
                                } else {
                                    z = false;
                                }
                                return new PlayResolutionResult(str17, i7, i8, list5, list6, z);
                            }
                        }
                    } else {
                        objectRef4 = objectRef2;
                        objectRef5 = objectRef;
                        intRef7 = intRef4;
                        str7 = str3;
                        str8 = str4;
                        resolverConfig5 = resolverConfig2;
                        intRef8 = intRef3;
                        if (((List) objectRef5.element).isEmpty()) {
                            intRef7.element = 1;
                            intRef8.element = 1;
                            objectRef5.element = this.this$0.trySingleHostForStreams(resolverConfig5, (ResolverHostConfig) CollectionsKt.first((List) resolverConfig5.getHosts()), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                            if (((List) objectRef5.element).isEmpty()) {
                                objectRef5.element = this.this$0.tryHostsListForStreams(resolverConfig5, CollectionsKt.drop(resolverConfig5.getHosts(), 1), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                            }
                            if (!resolverConfig5.getSubtitlePaths().isEmpty()) {
                                objectRef4.element = this.this$0.resolveSubtitlesForHosts(resolverConfig5, resolverConfig5.getHosts(), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                            }
                        }
                        if (((List) objectRef4.element).isEmpty()) {
                            objectRef4.element = this.this$0.resolveSubtitlesForHosts(resolverConfig5, CollectionsKt.drop(resolverConfig5.getHosts(), 1), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                        }
                        zIsEmpty = ((Collection) objectRef5.element).isEmpty();
                        i = !zIsEmpty ? 1 : 0;
                        if (!zIsEmpty) {
                            list = (List) objectRef5.element;
                            booleanRef3 = booleanRef;
                            intRef10 = intRef7;
                            i2 = i;
                            list2 = list;
                            objectRef6 = objectRef5;
                            intRef11 = intRef8;
                            if (((List) objectRef4.element).isEmpty()) {
                                this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                                this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                                this.L$2 = intRef10;
                                this.L$3 = intRef11;
                                this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                                this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef3);
                                this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef6);
                                this.L$7 = objectRef4;
                                this.L$8 = list2;
                                this.L$9 = objectRef4;
                                this.I$0 = i2;
                                this.label = 5;
                                subtitles = this.this$0.apiClient.getSubtitles(this.$subjectId, this.$detailPath, intRef10.element, intRef11.element, this);
                                if (subtitles != coroutine_suspended) {
                                    i3 = i2;
                                    objectRef7 = objectRef4;
                                    t = subtitles;
                                }
                            }
                            List list7 = list2;
                            String str18 = this.$subjectId;
                            int i9 = intRef10.element;
                            int i10 = intRef11.element;
                            List list8 = (List) objectRef4.element;
                            if (i2 != 0) {
                                z = true;
                            } else {
                                z = false;
                            }
                            return new PlayResolutionResult(str18, i9, i10, list7, list8, z);
                        }
                        this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                        this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                        this.L$2 = intRef7;
                        this.L$3 = intRef8;
                        this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                        this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef);
                        this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef5);
                        this.L$7 = objectRef4;
                        this.L$8 = null;
                        this.L$9 = null;
                        this.I$0 = i;
                        this.label = 4;
                        objPostPlay = this.this$0.apiClient.postPlay(this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, this);
                        if (objPostPlay != coroutine_suspended) {
                            intRef9 = intRef7;
                            i2 = i;
                            resolverConfig6 = resolverConfig5;
                            str9 = str8;
                            str10 = str7;
                            list = (List) objPostPlay;
                            str7 = str10;
                            str8 = str9;
                            resolverConfig5 = resolverConfig6;
                            booleanRef3 = booleanRef;
                            intRef10 = intRef9;
                            list2 = list;
                            objectRef6 = objectRef5;
                            intRef11 = intRef8;
                            if (((List) objectRef4.element).isEmpty()) {
                                this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                                this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                                this.L$2 = intRef10;
                                this.L$3 = intRef11;
                                this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                                this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef3);
                                this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef6);
                                this.L$7 = objectRef4;
                                this.L$8 = list2;
                                this.L$9 = objectRef4;
                                this.I$0 = i2;
                                this.label = 5;
                                subtitles = this.this$0.apiClient.getSubtitles(this.$subjectId, this.$detailPath, intRef10.element, intRef11.element, this);
                                if (subtitles != coroutine_suspended) {
                                    i3 = i2;
                                    objectRef7 = objectRef4;
                                    t = subtitles;
                                }
                            }
                            List list9 = list2;
                            String str19 = this.$subjectId;
                            int i11 = intRef10.element;
                            int i12 = intRef11.element;
                            List list10 = (List) objectRef4.element;
                            if (i2 != 0) {
                                z = true;
                            } else {
                                z = false;
                            }
                            return new PlayResolutionResult(str19, i11, i12, list9, list10, z);
                        }
                    }
                    return coroutine_suspended;
                }
                if (i4 == 3) {
                    objectRef2 = (Ref.ObjectRef) this.L$7;
                    objectRef5 = (Ref.ObjectRef) this.L$6;
                    booleanRef = (Ref.BooleanRef) this.L$5;
                    resolverConfig2 = (ResolverConfig) this.L$4;
                    intRef3 = (Ref.IntRef) this.L$3;
                    intRef4 = (Ref.IntRef) this.L$2;
                    str3 = (String) this.L$1;
                    str4 = (String) this.L$0;
                    ResultKt.throwOnFailure(obj);
                    resolverConfig4 = obj;
                    str11 = str3;
                    str12 = str4;
                    resolverConfig7 = (ResolverConfig) resolverConfig4;
                    if (resolverConfig7 != null || resolverConfig7.getHosts().isEmpty() || StringsKt.isBlank(resolverConfig7.getPlayPath())) {
                        objectRef4 = objectRef2;
                        intRef7 = intRef4;
                        str8 = str12;
                        str7 = str11;
                        resolverConfig5 = resolverConfig2;
                        intRef8 = intRef3;
                    } else {
                        objectRef5.element = this.this$0.tryHostsListForStreams(resolverConfig7, resolverConfig7.getHosts(), this.$subjectId, this.$detailPath, intRef4.element, intRef3.element, str12, str11);
                        objectRef4 = objectRef2;
                        intRef8 = intRef3;
                        intRef7 = intRef4;
                        resolverConfig5 = resolverConfig7;
                        str8 = str12;
                        str7 = str11;
                    }
                    if (((List) objectRef5.element).isEmpty() && intRef7.element == 0 && intRef8.element == 0 && resolverConfig5 != null && !resolverConfig5.getHosts().isEmpty()) {
                        intRef7.element = 1;
                        intRef8.element = 1;
                        objectRef5.element = this.this$0.trySingleHostForStreams(resolverConfig5, (ResolverHostConfig) CollectionsKt.first((List) resolverConfig5.getHosts()), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                        if (((List) objectRef5.element).isEmpty() && resolverConfig5.getHosts().size() > 1) {
                            objectRef5.element = this.this$0.tryHostsListForStreams(resolverConfig5, CollectionsKt.drop(resolverConfig5.getHosts(), 1), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                        }
                        if (!resolverConfig5.getSubtitlePaths().isEmpty()) {
                            objectRef4.element = this.this$0.resolveSubtitlesForHosts(resolverConfig5, resolverConfig5.getHosts(), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                        }
                    }
                    if (((List) objectRef4.element).isEmpty() && resolverConfig5 != null && resolverConfig5.getHosts().size() > 1 && !resolverConfig5.getSubtitlePaths().isEmpty()) {
                        objectRef4.element = this.this$0.resolveSubtitlesForHosts(resolverConfig5, CollectionsKt.drop(resolverConfig5.getHosts(), 1), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                    }
                    zIsEmpty = ((Collection) objectRef5.element).isEmpty();
                    i = !zIsEmpty ? 1 : 0;
                    if (!zIsEmpty) {
                        list = (List) objectRef5.element;
                        booleanRef3 = booleanRef;
                        intRef10 = intRef7;
                        i2 = i;
                        list2 = list;
                        objectRef6 = objectRef5;
                        intRef11 = intRef8;
                        if (((List) objectRef4.element).isEmpty()) {
                            this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                            this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                            this.L$2 = intRef10;
                            this.L$3 = intRef11;
                            this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                            this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef3);
                            this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef6);
                            this.L$7 = objectRef4;
                            this.L$8 = list2;
                            this.L$9 = objectRef4;
                            this.I$0 = i2;
                            this.label = 5;
                            subtitles = this.this$0.apiClient.getSubtitles(this.$subjectId, this.$detailPath, intRef10.element, intRef11.element, this);
                            if (subtitles != coroutine_suspended) {
                                i3 = i2;
                                objectRef7 = objectRef4;
                                t = subtitles;
                            }
                        }
                        List list11 = list2;
                        String str110 = this.$subjectId;
                        int i13 = intRef10.element;
                        int i14 = intRef11.element;
                        List list12 = (List) objectRef4.element;
                        if (i2 != 0) {
                            z = true;
                        } else {
                            z = false;
                        }
                        return new PlayResolutionResult(str110, i13, i14, list11, list12, z);
                    }
                    this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                    this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                    this.L$2 = intRef7;
                    this.L$3 = intRef8;
                    this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                    this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef);
                    this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef5);
                    this.L$7 = objectRef4;
                    this.L$8 = null;
                    this.L$9 = null;
                    this.I$0 = i;
                    this.label = 4;
                    objPostPlay = this.this$0.apiClient.postPlay(this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, this);
                    if (objPostPlay != coroutine_suspended) {
                        intRef9 = intRef7;
                        i2 = i;
                        resolverConfig6 = resolverConfig5;
                        str9 = str8;
                        str10 = str7;
                        list = (List) objPostPlay;
                        str7 = str10;
                        str8 = str9;
                        resolverConfig5 = resolverConfig6;
                        booleanRef3 = booleanRef;
                        intRef10 = intRef9;
                        list2 = list;
                        objectRef6 = objectRef5;
                        intRef11 = intRef8;
                        if (((List) objectRef4.element).isEmpty()) {
                            this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                            this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                            this.L$2 = intRef10;
                            this.L$3 = intRef11;
                            this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                            this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef3);
                            this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef6);
                            this.L$7 = objectRef4;
                            this.L$8 = list2;
                            this.L$9 = objectRef4;
                            this.I$0 = i2;
                            this.label = 5;
                            subtitles = this.this$0.apiClient.getSubtitles(this.$subjectId, this.$detailPath, intRef10.element, intRef11.element, this);
                            if (subtitles != coroutine_suspended) {
                                i3 = i2;
                                objectRef7 = objectRef4;
                                t = subtitles;
                            }
                        }
                        List list13 = list2;
                        String str111 = this.$subjectId;
                        int i15 = intRef10.element;
                        int i16 = intRef11.element;
                        List list14 = (List) objectRef4.element;
                        if (i2 != 0) {
                            z = true;
                        } else {
                            z = false;
                        }
                        return new PlayResolutionResult(str111, i15, i16, list13, list14, z);
                    }
                    return coroutine_suspended;
                }
                if (i4 == 4) {
                    i2 = this.I$0;
                    objectRef4 = (Ref.ObjectRef) this.L$7;
                    objectRef5 = (Ref.ObjectRef) this.L$6;
                    booleanRef = (Ref.BooleanRef) this.L$5;
                    resolverConfig6 = (ResolverConfig) this.L$4;
                    intRef8 = (Ref.IntRef) this.L$3;
                    intRef9 = (Ref.IntRef) this.L$2;
                    str10 = (String) this.L$1;
                    str9 = (String) this.L$0;
                    ResultKt.throwOnFailure(obj);
                    objPostPlay = obj;
                    list = (List) objPostPlay;
                    str7 = str10;
                    str8 = str9;
                    resolverConfig5 = resolverConfig6;
                    booleanRef3 = booleanRef;
                    intRef10 = intRef9;
                    list2 = list;
                    objectRef6 = objectRef5;
                    intRef11 = intRef8;
                    if (((List) objectRef4.element).isEmpty()) {
                        this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                        this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                        this.L$2 = intRef10;
                        this.L$3 = intRef11;
                        this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                        this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef3);
                        this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef6);
                        this.L$7 = objectRef4;
                        this.L$8 = list2;
                        this.L$9 = objectRef4;
                        this.I$0 = i2;
                        this.label = 5;
                        subtitles = this.this$0.apiClient.getSubtitles(this.$subjectId, this.$detailPath, intRef10.element, intRef11.element, this);
                        if (subtitles != coroutine_suspended) {
                            i3 = i2;
                            objectRef7 = objectRef4;
                            t = subtitles;
                        }
                        return coroutine_suspended;
                    }
                    List list15 = list2;
                    String str112 = this.$subjectId;
                    int i17 = intRef10.element;
                    int i18 = intRef11.element;
                    List list16 = (List) objectRef4.element;
                    if (i2 != 0) {
                        z = true;
                    } else {
                        z = false;
                    }
                    return new PlayResolutionResult(str112, i17, i18, list15, list16, z);
                }
                if (i4 != 5) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                i3 = this.I$0;
                objectRef7 = (Ref.ObjectRef) this.L$9;
                list2 = (List) this.L$8;
                objectRef4 = (Ref.ObjectRef) this.L$7;
                intRef11 = (Ref.IntRef) this.L$3;
                intRef10 = (Ref.IntRef) this.L$2;
                ResultKt.throwOnFailure(obj);
                t = obj;
            }
            objectRef7.element = t;
            i2 = i3;
            List list17 = list2;
            String str113 = this.$subjectId;
            int i19 = intRef10.element;
            int i110 = intRef11.element;
            List list18 = (List) objectRef4.element;
            if (i2 != 0) {
                z = true;
            } else {
                z = false;
            }
            return new PlayResolutionResult(str113, i19, i110, list17, list18, z);
            Ref.IntRef intRef12 = intRef2;
            Ref.IntRef intRef13 = intRef;
            ResolverConfig resolverConfig8 = (ResolverConfig) resolverConfig;
            Ref.BooleanRef booleanRef4 = new Ref.BooleanRef();
            if (this.$forceTokenRefresh && resolverConfig8 != null) {
                booleanRef4.element = this.this$0.refreshGuestTokenDynamic(resolverConfig8, str, str2);
            }
            Ref.ObjectRef objectRef8 = new Ref.ObjectRef();
            objectRef8.element = CollectionsKt.emptyList();
            Ref.ObjectRef objectRef9 = new Ref.ObjectRef();
            objectRef9.element = CollectionsKt.emptyList();
            if (resolverConfig8 == null || resolverConfig8.getHosts().isEmpty() || StringsKt.isBlank(resolverConfig8.getPlayPath())) {
                objectRef = objectRef8;
                String str20 = str2;
                String str21 = str;
                objectRef2 = objectRef9;
                intRef3 = intRef12;
                intRef4 = intRef13;
                str3 = str20;
                resolverConfig2 = resolverConfig8;
                booleanRef = booleanRef4;
                str4 = str21;
                if (((List) objectRef.element).isEmpty()) {
                    this.L$0 = str4;
                    this.L$1 = str3;
                    this.L$2 = intRef4;
                    this.L$3 = intRef3;
                    this.L$4 = resolverConfig2;
                    this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef);
                    this.L$6 = objectRef;
                    this.L$7 = objectRef2;
                    this.L$8 = null;
                    this.L$9 = null;
                    this.label = 3;
                    resolverConfig4 = this.this$0.getResolverConfig(true, this);
                    if (resolverConfig4 != coroutine_suspended) {
                        objectRef5 = objectRef;
                        str11 = str3;
                        str12 = str4;
                        resolverConfig7 = (ResolverConfig) resolverConfig4;
                        if (resolverConfig7 != null) {
                        }
                        objectRef4 = objectRef2;
                        intRef7 = intRef4;
                        str8 = str12;
                        str7 = str11;
                        resolverConfig5 = resolverConfig2;
                        intRef8 = intRef3;
                        if (((List) objectRef5.element).isEmpty()) {
                            intRef7.element = 1;
                            intRef8.element = 1;
                            objectRef5.element = this.this$0.trySingleHostForStreams(resolverConfig5, (ResolverHostConfig) CollectionsKt.first((List) resolverConfig5.getHosts()), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                            if (((List) objectRef5.element).isEmpty()) {
                                objectRef5.element = this.this$0.tryHostsListForStreams(resolverConfig5, CollectionsKt.drop(resolverConfig5.getHosts(), 1), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                            }
                            if (!resolverConfig5.getSubtitlePaths().isEmpty()) {
                                objectRef4.element = this.this$0.resolveSubtitlesForHosts(resolverConfig5, resolverConfig5.getHosts(), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                            }
                        }
                        if (((List) objectRef4.element).isEmpty()) {
                            objectRef4.element = this.this$0.resolveSubtitlesForHosts(resolverConfig5, CollectionsKt.drop(resolverConfig5.getHosts(), 1), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                        }
                        zIsEmpty = ((Collection) objectRef5.element).isEmpty();
                        i = !zIsEmpty ? 1 : 0;
                        if (!zIsEmpty) {
                            list = (List) objectRef5.element;
                            booleanRef3 = booleanRef;
                            intRef10 = intRef7;
                            i2 = i;
                            list2 = list;
                            objectRef6 = objectRef5;
                            intRef11 = intRef8;
                            if (((List) objectRef4.element).isEmpty()) {
                                this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                                this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                                this.L$2 = intRef10;
                                this.L$3 = intRef11;
                                this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                                this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef3);
                                this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef6);
                                this.L$7 = objectRef4;
                                this.L$8 = list2;
                                this.L$9 = objectRef4;
                                this.I$0 = i2;
                                this.label = 5;
                                subtitles = this.this$0.apiClient.getSubtitles(this.$subjectId, this.$detailPath, intRef10.element, intRef11.element, this);
                                if (subtitles != coroutine_suspended) {
                                    i3 = i2;
                                    objectRef7 = objectRef4;
                                    t = subtitles;
                                    objectRef7.element = t;
                                    i2 = i3;
                                }
                            }
                            List list19 = list2;
                            String str114 = this.$subjectId;
                            int i111 = intRef10.element;
                            int i112 = intRef11.element;
                            List list110 = (List) objectRef4.element;
                            if (i2 != 0) {
                                z = true;
                            } else {
                                z = false;
                            }
                            return new PlayResolutionResult(str114, i111, i112, list19, list110, z);
                        }
                        this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                        this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                        this.L$2 = intRef7;
                        this.L$3 = intRef8;
                        this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                        this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef);
                        this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef5);
                        this.L$7 = objectRef4;
                        this.L$8 = null;
                        this.L$9 = null;
                        this.I$0 = i;
                        this.label = 4;
                        objPostPlay = this.this$0.apiClient.postPlay(this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, this);
                        if (objPostPlay != coroutine_suspended) {
                            intRef9 = intRef7;
                            i2 = i;
                            resolverConfig6 = resolverConfig5;
                            str9 = str8;
                            str10 = str7;
                            list = (List) objPostPlay;
                            str7 = str10;
                            str8 = str9;
                            resolverConfig5 = resolverConfig6;
                            booleanRef3 = booleanRef;
                            intRef10 = intRef9;
                            list2 = list;
                            objectRef6 = objectRef5;
                            intRef11 = intRef8;
                            if (((List) objectRef4.element).isEmpty()) {
                                this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                                this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                                this.L$2 = intRef10;
                                this.L$3 = intRef11;
                                this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                                this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef3);
                                this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef6);
                                this.L$7 = objectRef4;
                                this.L$8 = list2;
                                this.L$9 = objectRef4;
                                this.I$0 = i2;
                                this.label = 5;
                                subtitles = this.this$0.apiClient.getSubtitles(this.$subjectId, this.$detailPath, intRef10.element, intRef11.element, this);
                                if (subtitles != coroutine_suspended) {
                                    i3 = i2;
                                    objectRef7 = objectRef4;
                                    t = subtitles;
                                    objectRef7.element = t;
                                    i2 = i3;
                                }
                            }
                            List list111 = list2;
                            String str115 = this.$subjectId;
                            int i113 = intRef10.element;
                            int i114 = intRef11.element;
                            List list112 = (List) objectRef4.element;
                            if (i2 != 0) {
                                z = true;
                            } else {
                                z = false;
                            }
                            return new PlayResolutionResult(str115, i113, i114, list111, list112, z);
                        }
                    }
                } else {
                    objectRef4 = objectRef2;
                    objectRef5 = objectRef;
                    intRef7 = intRef4;
                    str7 = str3;
                    str8 = str4;
                    resolverConfig5 = resolverConfig2;
                    intRef8 = intRef3;
                    if (((List) objectRef5.element).isEmpty()) {
                        intRef7.element = 1;
                        intRef8.element = 1;
                        objectRef5.element = this.this$0.trySingleHostForStreams(resolverConfig5, (ResolverHostConfig) CollectionsKt.first((List) resolverConfig5.getHosts()), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                        if (((List) objectRef5.element).isEmpty()) {
                            objectRef5.element = this.this$0.tryHostsListForStreams(resolverConfig5, CollectionsKt.drop(resolverConfig5.getHosts(), 1), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                        }
                        if (!resolverConfig5.getSubtitlePaths().isEmpty()) {
                            objectRef4.element = this.this$0.resolveSubtitlesForHosts(resolverConfig5, resolverConfig5.getHosts(), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                        }
                    }
                    if (((List) objectRef4.element).isEmpty()) {
                        objectRef4.element = this.this$0.resolveSubtitlesForHosts(resolverConfig5, CollectionsKt.drop(resolverConfig5.getHosts(), 1), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                    }
                    zIsEmpty = ((Collection) objectRef5.element).isEmpty();
                    i = !zIsEmpty ? 1 : 0;
                    if (!zIsEmpty) {
                        list = (List) objectRef5.element;
                        booleanRef3 = booleanRef;
                        intRef10 = intRef7;
                        i2 = i;
                        list2 = list;
                        objectRef6 = objectRef5;
                        intRef11 = intRef8;
                        if (((List) objectRef4.element).isEmpty()) {
                            this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                            this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                            this.L$2 = intRef10;
                            this.L$3 = intRef11;
                            this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                            this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef3);
                            this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef6);
                            this.L$7 = objectRef4;
                            this.L$8 = list2;
                            this.L$9 = objectRef4;
                            this.I$0 = i2;
                            this.label = 5;
                            subtitles = this.this$0.apiClient.getSubtitles(this.$subjectId, this.$detailPath, intRef10.element, intRef11.element, this);
                            if (subtitles != coroutine_suspended) {
                                i3 = i2;
                                objectRef7 = objectRef4;
                                t = subtitles;
                                objectRef7.element = t;
                                i2 = i3;
                            }
                        }
                        List list113 = list2;
                        String str116 = this.$subjectId;
                        int i115 = intRef10.element;
                        int i116 = intRef11.element;
                        List list114 = (List) objectRef4.element;
                        if (i2 != 0) {
                            z = true;
                        } else {
                            z = false;
                        }
                        return new PlayResolutionResult(str116, i115, i116, list113, list114, z);
                    }
                    this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                    this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                    this.L$2 = intRef7;
                    this.L$3 = intRef8;
                    this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                    this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef);
                    this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef5);
                    this.L$7 = objectRef4;
                    this.L$8 = null;
                    this.L$9 = null;
                    this.I$0 = i;
                    this.label = 4;
                    objPostPlay = this.this$0.apiClient.postPlay(this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, this);
                    if (objPostPlay != coroutine_suspended) {
                        intRef9 = intRef7;
                        i2 = i;
                        resolverConfig6 = resolverConfig5;
                        str9 = str8;
                        str10 = str7;
                        list = (List) objPostPlay;
                        str7 = str10;
                        str8 = str9;
                        resolverConfig5 = resolverConfig6;
                        booleanRef3 = booleanRef;
                        intRef10 = intRef9;
                        list2 = list;
                        objectRef6 = objectRef5;
                        intRef11 = intRef8;
                        if (((List) objectRef4.element).isEmpty()) {
                            this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                            this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                            this.L$2 = intRef10;
                            this.L$3 = intRef11;
                            this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                            this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef3);
                            this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef6);
                            this.L$7 = objectRef4;
                            this.L$8 = list2;
                            this.L$9 = objectRef4;
                            this.I$0 = i2;
                            this.label = 5;
                            subtitles = this.this$0.apiClient.getSubtitles(this.$subjectId, this.$detailPath, intRef10.element, intRef11.element, this);
                            if (subtitles != coroutine_suspended) {
                                i3 = i2;
                                objectRef7 = objectRef4;
                                t = subtitles;
                                objectRef7.element = t;
                                i2 = i3;
                            }
                        }
                        List list115 = list2;
                        String str117 = this.$subjectId;
                        int i117 = intRef10.element;
                        int i118 = intRef11.element;
                        List list116 = (List) objectRef4.element;
                        if (i2 != 0) {
                            z = true;
                        } else {
                            z = false;
                        }
                        return new PlayResolutionResult(str117, i117, i118, list115, list116, z);
                    }
                }
            } else {
                ResolverHostConfig resolverHostConfig = (ResolverHostConfig) CollectionsKt.first((List) resolverConfig8.getHosts());
                String str22 = str2;
                String str23 = str;
                AnonymousClass1 anonymousClass1 = new AnonymousClass1(resolverConfig8, objectRef8, this.this$0, resolverHostConfig, this.$subjectId, this.$detailPath, intRef13, intRef12, str23, str22, booleanRef4, objectRef9, null);
                intRef5 = intRef13;
                intRef6 = intRef12;
                str5 = str22;
                objectRef2 = objectRef9;
                this.L$0 = str23;
                this.L$1 = str5;
                this.L$2 = intRef5;
                this.L$3 = intRef6;
                this.L$4 = resolverConfig8;
                this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef4);
                this.L$6 = objectRef8;
                this.L$7 = objectRef2;
                this.L$8 = SpillingKt.nullOutSpilledVariable(resolverConfig8);
                this.L$9 = SpillingKt.nullOutSpilledVariable(resolverHostConfig);
                this.label = 2;
                if (CoroutineScopeKt.coroutineScope(anonymousClass1, this) != coroutine_suspended) {
                    objectRef3 = objectRef8;
                    resolverConfig3 = resolverConfig8;
                    booleanRef2 = booleanRef4;
                    str6 = str23;
                    objectRef = objectRef3;
                    booleanRef = booleanRef2;
                    resolverConfig2 = resolverConfig3;
                    intRef3 = intRef6;
                    intRef4 = intRef5;
                    str3 = str5;
                    str4 = str6;
                    if (((List) objectRef.element).isEmpty()) {
                        this.L$0 = str4;
                        this.L$1 = str3;
                        this.L$2 = intRef4;
                        this.L$3 = intRef3;
                        this.L$4 = resolverConfig2;
                        this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef);
                        this.L$6 = objectRef;
                        this.L$7 = objectRef2;
                        this.L$8 = null;
                        this.L$9 = null;
                        this.label = 3;
                        resolverConfig4 = this.this$0.getResolverConfig(true, this);
                        if (resolverConfig4 != coroutine_suspended) {
                            objectRef5 = objectRef;
                            str11 = str3;
                            str12 = str4;
                            resolverConfig7 = (ResolverConfig) resolverConfig4;
                            if (resolverConfig7 != null) {
                            }
                            objectRef4 = objectRef2;
                            intRef7 = intRef4;
                            str8 = str12;
                            str7 = str11;
                            resolverConfig5 = resolverConfig2;
                            intRef8 = intRef3;
                            if (((List) objectRef5.element).isEmpty()) {
                                intRef7.element = 1;
                                intRef8.element = 1;
                                objectRef5.element = this.this$0.trySingleHostForStreams(resolverConfig5, (ResolverHostConfig) CollectionsKt.first((List) resolverConfig5.getHosts()), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                                if (((List) objectRef5.element).isEmpty()) {
                                    objectRef5.element = this.this$0.tryHostsListForStreams(resolverConfig5, CollectionsKt.drop(resolverConfig5.getHosts(), 1), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                                }
                                if (!resolverConfig5.getSubtitlePaths().isEmpty()) {
                                    objectRef4.element = this.this$0.resolveSubtitlesForHosts(resolverConfig5, resolverConfig5.getHosts(), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                                }
                            }
                            if (((List) objectRef4.element).isEmpty()) {
                                objectRef4.element = this.this$0.resolveSubtitlesForHosts(resolverConfig5, CollectionsKt.drop(resolverConfig5.getHosts(), 1), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                            }
                            zIsEmpty = ((Collection) objectRef5.element).isEmpty();
                            i = !zIsEmpty ? 1 : 0;
                            if (!zIsEmpty) {
                                list = (List) objectRef5.element;
                                booleanRef3 = booleanRef;
                                intRef10 = intRef7;
                                i2 = i;
                                list2 = list;
                                objectRef6 = objectRef5;
                                intRef11 = intRef8;
                                if (((List) objectRef4.element).isEmpty()) {
                                    this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                                    this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                                    this.L$2 = intRef10;
                                    this.L$3 = intRef11;
                                    this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                                    this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef3);
                                    this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef6);
                                    this.L$7 = objectRef4;
                                    this.L$8 = list2;
                                    this.L$9 = objectRef4;
                                    this.I$0 = i2;
                                    this.label = 5;
                                    subtitles = this.this$0.apiClient.getSubtitles(this.$subjectId, this.$detailPath, intRef10.element, intRef11.element, this);
                                    if (subtitles != coroutine_suspended) {
                                        i3 = i2;
                                        objectRef7 = objectRef4;
                                        t = subtitles;
                                        objectRef7.element = t;
                                        i2 = i3;
                                    }
                                }
                                List list117 = list2;
                                String str118 = this.$subjectId;
                                int i119 = intRef10.element;
                                int i1110 = intRef11.element;
                                List list118 = (List) objectRef4.element;
                                if (i2 != 0) {
                                    z = true;
                                } else {
                                    z = false;
                                }
                                return new PlayResolutionResult(str118, i119, i1110, list117, list118, z);
                            }
                            this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                            this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                            this.L$2 = intRef7;
                            this.L$3 = intRef8;
                            this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                            this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef);
                            this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef5);
                            this.L$7 = objectRef4;
                            this.L$8 = null;
                            this.L$9 = null;
                            this.I$0 = i;
                            this.label = 4;
                            objPostPlay = this.this$0.apiClient.postPlay(this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, this);
                            if (objPostPlay != coroutine_suspended) {
                                intRef9 = intRef7;
                                i2 = i;
                                resolverConfig6 = resolverConfig5;
                                str9 = str8;
                                str10 = str7;
                                list = (List) objPostPlay;
                                str7 = str10;
                                str8 = str9;
                                resolverConfig5 = resolverConfig6;
                                booleanRef3 = booleanRef;
                                intRef10 = intRef9;
                                list2 = list;
                                objectRef6 = objectRef5;
                                intRef11 = intRef8;
                                if (((List) objectRef4.element).isEmpty()) {
                                    this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                                    this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                                    this.L$2 = intRef10;
                                    this.L$3 = intRef11;
                                    this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                                    this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef3);
                                    this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef6);
                                    this.L$7 = objectRef4;
                                    this.L$8 = list2;
                                    this.L$9 = objectRef4;
                                    this.I$0 = i2;
                                    this.label = 5;
                                    subtitles = this.this$0.apiClient.getSubtitles(this.$subjectId, this.$detailPath, intRef10.element, intRef11.element, this);
                                    if (subtitles != coroutine_suspended) {
                                        i3 = i2;
                                        objectRef7 = objectRef4;
                                        t = subtitles;
                                        objectRef7.element = t;
                                        i2 = i3;
                                    }
                                }
                                List list119 = list2;
                                String str119 = this.$subjectId;
                                int i1111 = intRef10.element;
                                int i1112 = intRef11.element;
                                List list1110 = (List) objectRef4.element;
                                if (i2 != 0) {
                                    z = true;
                                } else {
                                    z = false;
                                }
                                return new PlayResolutionResult(str119, i1111, i1112, list119, list1110, z);
                            }
                        }
                    } else {
                        objectRef4 = objectRef2;
                        objectRef5 = objectRef;
                        intRef7 = intRef4;
                        str7 = str3;
                        str8 = str4;
                        resolverConfig5 = resolverConfig2;
                        intRef8 = intRef3;
                        if (((List) objectRef5.element).isEmpty()) {
                            intRef7.element = 1;
                            intRef8.element = 1;
                            objectRef5.element = this.this$0.trySingleHostForStreams(resolverConfig5, (ResolverHostConfig) CollectionsKt.first((List) resolverConfig5.getHosts()), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                            if (((List) objectRef5.element).isEmpty()) {
                                objectRef5.element = this.this$0.tryHostsListForStreams(resolverConfig5, CollectionsKt.drop(resolverConfig5.getHosts(), 1), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                            }
                            if (!resolverConfig5.getSubtitlePaths().isEmpty()) {
                                objectRef4.element = this.this$0.resolveSubtitlesForHosts(resolverConfig5, resolverConfig5.getHosts(), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                            }
                        }
                        if (((List) objectRef4.element).isEmpty()) {
                            objectRef4.element = this.this$0.resolveSubtitlesForHosts(resolverConfig5, CollectionsKt.drop(resolverConfig5.getHosts(), 1), this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, str8, str7);
                        }
                        zIsEmpty = ((Collection) objectRef5.element).isEmpty();
                        i = !zIsEmpty ? 1 : 0;
                        if (!zIsEmpty) {
                            list = (List) objectRef5.element;
                            booleanRef3 = booleanRef;
                            intRef10 = intRef7;
                            i2 = i;
                            list2 = list;
                            objectRef6 = objectRef5;
                            intRef11 = intRef8;
                            if (((List) objectRef4.element).isEmpty()) {
                                this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                                this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                                this.L$2 = intRef10;
                                this.L$3 = intRef11;
                                this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                                this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef3);
                                this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef6);
                                this.L$7 = objectRef4;
                                this.L$8 = list2;
                                this.L$9 = objectRef4;
                                this.I$0 = i2;
                                this.label = 5;
                                subtitles = this.this$0.apiClient.getSubtitles(this.$subjectId, this.$detailPath, intRef10.element, intRef11.element, this);
                                if (subtitles != coroutine_suspended) {
                                    i3 = i2;
                                    objectRef7 = objectRef4;
                                    t = subtitles;
                                    objectRef7.element = t;
                                    i2 = i3;
                                }
                            }
                            List list1111 = list2;
                            String str1110 = this.$subjectId;
                            int i1113 = intRef10.element;
                            int i1114 = intRef11.element;
                            List list1112 = (List) objectRef4.element;
                            if (i2 != 0) {
                                z = true;
                            } else {
                                z = false;
                            }
                            return new PlayResolutionResult(str1110, i1113, i1114, list1111, list1112, z);
                        }
                        this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                        this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                        this.L$2 = intRef7;
                        this.L$3 = intRef8;
                        this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                        this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef);
                        this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef5);
                        this.L$7 = objectRef4;
                        this.L$8 = null;
                        this.L$9 = null;
                        this.I$0 = i;
                        this.label = 4;
                        objPostPlay = this.this$0.apiClient.postPlay(this.$subjectId, this.$detailPath, intRef7.element, intRef8.element, this);
                        if (objPostPlay != coroutine_suspended) {
                            intRef9 = intRef7;
                            i2 = i;
                            resolverConfig6 = resolverConfig5;
                            str9 = str8;
                            str10 = str7;
                            list = (List) objPostPlay;
                            str7 = str10;
                            str8 = str9;
                            resolverConfig5 = resolverConfig6;
                            booleanRef3 = booleanRef;
                            intRef10 = intRef9;
                            list2 = list;
                            objectRef6 = objectRef5;
                            intRef11 = intRef8;
                            if (((List) objectRef4.element).isEmpty()) {
                                this.L$0 = SpillingKt.nullOutSpilledVariable(str8);
                                this.L$1 = SpillingKt.nullOutSpilledVariable(str7);
                                this.L$2 = intRef10;
                                this.L$3 = intRef11;
                                this.L$4 = SpillingKt.nullOutSpilledVariable(resolverConfig5);
                                this.L$5 = SpillingKt.nullOutSpilledVariable(booleanRef3);
                                this.L$6 = SpillingKt.nullOutSpilledVariable(objectRef6);
                                this.L$7 = objectRef4;
                                this.L$8 = list2;
                                this.L$9 = objectRef4;
                                this.I$0 = i2;
                                this.label = 5;
                                subtitles = this.this$0.apiClient.getSubtitles(this.$subjectId, this.$detailPath, intRef10.element, intRef11.element, this);
                                if (subtitles != coroutine_suspended) {
                                    i3 = i2;
                                    objectRef7 = objectRef4;
                                    t = subtitles;
                                    objectRef7.element = t;
                                    i2 = i3;
                                }
                            }
                            List list1113 = list2;
                            String str1111 = this.$subjectId;
                            int i1115 = intRef10.element;
                            int i1116 = intRef11.element;
                            List list1114 = (List) objectRef4.element;
                            if (i2 != 0) {
                                z = true;
                            } else {
                                z = false;
                            }
                            return new PlayResolutionResult(str1111, i1115, i1116, list1113, list1114, z);
                        }
                    }
                }
            }
            return coroutine_suspended;
        }
