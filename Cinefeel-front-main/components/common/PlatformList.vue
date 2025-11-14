<template>
  <v-col cols="12">
    <h2 class="mb-2">{{ $t("streaming.availableOn") }}</h2>

    <div v-if="platforms.length > 0" class="d-flex flex-wrap ga-3">
      <v-btn
        v-for="platform in platforms"
        :key="platform.name"
        :href="platform.url"
        target="_blank"
        class="text-capitalize"
        color="white"
        size="large"
        variant="outlined"
      >
        <v-avatar size="24" start>
          <v-img :src="platform.logo" cover />
        </v-avatar>
        {{ platform.name }}
      </v-btn>
    </div>

    <div
      v-else
      class="text-grey text-subtitle-2 font-italic mt-2 d-flex align-center ga-2"
    >
      <v-icon size="18" color="grey">mdi-alert-circle-outline</v-icon>
      {{ $t("streaming.noLink") }}
    </div>
  </v-col>
</template>
<script setup>
const streamingStore = useStreamingStore();

const { platforms } = storeToRefs(streamingStore);
</script>
