METHOD=com.example.data.api.PlayerLaunchPayload.effectiveStreams
    public final List<StreamOption> effectiveStreams() {
        return !this.streams.isEmpty() ? this.streams : CollectionsKt.listOfNotNull(this.selectedStream);
    }
