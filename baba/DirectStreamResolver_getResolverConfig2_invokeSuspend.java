        /* JADX WARN: Code duplicated, block: B:36:0x00d0 A[Catch: all -> 0x002b, TryCatch #1 {all -> 0x002b, blocks: (B:7:0x0024, B:34:0x00cb, B:36:0x00d0, B:38:0x00e6), top: B:50:0x0024 }] */
        /* JADX WARN: Code duplicated, block: B:38:0x00e6 A[Catch: all -> 0x002b, TRY_LEAVE, TryCatch #1 {all -> 0x002b, blocks: (B:7:0x0024, B:34:0x00cb, B:36:0x00d0, B:38:0x00e6), top: B:50:0x0024 }] */
        /* JADX WARN: Code duplicated, block: B:40:0x00f2  */
        @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
        public final Object invokeSuspend(Object obj) throws Throwable {
            long jCurrentTimeMillis;
            ResolverConfig resolverConfig;
            boolean z;
            Mutex mutex;
            DirectStreamResolver directStreamResolver;
            Mutex mutex2;
            ResolverConfig resolverConfig2;
            Object resolverConfig3;
            ResolverConfig resolverConfig4;
            Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int i = this.label;
            try {
                if (i == 0) {
                    ResultKt.throwOnFailure(obj);
                    jCurrentTimeMillis = System.currentTimeMillis();
                    resolverConfig = DirectStreamResolver.this.cachedConfig;
                    if (!this.$forceRefresh && resolverConfig != null && jCurrentTimeMillis - DirectStreamResolver.this.configFetchedAtMs < 300000) {
                        return resolverConfig;
                    }
                    Mutex mutex3 = DirectStreamResolver.this.configMutex;
                    DirectStreamResolver directStreamResolver2 = DirectStreamResolver.this;
                    z = this.$forceRefresh;
                    this.L$0 = SpillingKt.nullOutSpilledVariable(resolverConfig);
                    this.L$1 = mutex3;
                    this.L$2 = directStreamResolver2;
                    this.J$0 = jCurrentTimeMillis;
                    this.Z$0 = z;
                    this.label = 1;
                    if (mutex3.lock(null, this) != coroutine_suspended) {
                        mutex = mutex3;
                        directStreamResolver = directStreamResolver2;
                    }
                    return coroutine_suspended;
                }
                if (i != 1) {
                    if (i != 2) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    resolverConfig4 = (ResolverConfig) this.L$3;
                    directStreamResolver = (DirectStreamResolver) this.L$2;
                    mutex2 = (Mutex) this.L$1;
                    try {
                        ResultKt.throwOnFailure(obj);
                        resolverConfig3 = obj;
                        resolverConfig2 = (ResolverConfig) resolverConfig3;
                        if (resolverConfig2 != null) {
                            directStreamResolver.cachedConfig = resolverConfig2;
                            directStreamResolver.configFetchedAtMs = System.currentTimeMillis();
                            if (!StringsKt.isBlank(resolverConfig2.getDefaultGuestToken())) {
                                directStreamResolver.identityStore.seedTokenIfBlank(resolverConfig2.getDefaultGuestToken());
                            }
                        } else {
                            resolverConfig2 = resolverConfig4;
                        }
                        mutex = mutex2;
                        mutex.unlock(null);
                        return resolverConfig2;
                    } catch (Throwable th) {
                        th = th;
                        mutex2.unlock(null);
                        throw th;
                    }
                }
                boolean z2 = this.Z$0;
                jCurrentTimeMillis = this.J$0;
                DirectStreamResolver directStreamResolver3 = (DirectStreamResolver) this.L$2;
                mutex = (Mutex) this.L$1;
                resolverConfig = (ResolverConfig) this.L$0;
                ResultKt.throwOnFailure(obj);
                z = z2;
                directStreamResolver = directStreamResolver3;
                long jCurrentTimeMillis2 = System.currentTimeMillis();
                resolverConfig2 = directStreamResolver.cachedConfig;
                if (z || resolverConfig2 == null || jCurrentTimeMillis2 - directStreamResolver.configFetchedAtMs >= 300000) {
                    DekhoApiClient dekhoApiClient = directStreamResolver.apiClient;
                    this.L$0 = SpillingKt.nullOutSpilledVariable(resolverConfig);
                    this.L$1 = mutex;
                    this.L$2 = directStreamResolver;
                    this.L$3 = resolverConfig2;
                    this.J$0 = jCurrentTimeMillis;
                    this.J$1 = jCurrentTimeMillis2;
                    this.label = 2;
                    resolverConfig3 = dekhoApiClient.getResolverConfig(this);
                    if (resolverConfig3 != coroutine_suspended) {
                        resolverConfig4 = resolverConfig2;
                        mutex2 = mutex;
                        resolverConfig2 = (ResolverConfig) resolverConfig3;
                        if (resolverConfig2 != null) {
                            directStreamResolver.cachedConfig = resolverConfig2;
                            directStreamResolver.configFetchedAtMs = System.currentTimeMillis();
                            if (!StringsKt.isBlank(resolverConfig2.getDefaultGuestToken())) {
                                directStreamResolver.identityStore.seedTokenIfBlank(resolverConfig2.getDefaultGuestToken());
                            }
                        } else {
                            resolverConfig2 = resolverConfig4;
                        }
                        mutex = mutex2;
                    }
                    return coroutine_suspended;
                }
                mutex.unlock(null);
                return resolverConfig2;
            } catch (Throwable th2) {
                th = th2;
                mutex2 = mutex;
                mutex2.unlock(null);
                throw th;
            }
        }
