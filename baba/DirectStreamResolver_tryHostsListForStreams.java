    /* JADX INFO: Access modifiers changed from: private */
    public final List<StreamOption> tryHostsListForStreams(ResolverConfig config, List<ResolverHostConfig> hosts, String subjectId, String detailPath, int se, int ep, String lang, String aid) {
        Iterator<ResolverHostConfig> it = hosts.iterator();
        while (it.hasNext()) {
            List<StreamOption> listTrySingleHostForStreams = trySingleHostForStreams(config, it.next(), subjectId, detailPath, se, ep, lang, aid);
            if (!listTrySingleHostForStreams.isEmpty()) {
                return listTrySingleHostForStreams;
            }
        }
        return CollectionsKt.emptyList();
    }
