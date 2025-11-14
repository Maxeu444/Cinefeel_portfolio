<template>
  <v-container>
    <div class="header-title">
      <h1>{{ $t("profile.title") }}</h1>
      <p class="font-italic">
        {{ $t("profile.subtitle") }}
      </p>
    </div>

    <UserPersonnalInfos />

    <FeaturesFavourites />

    <FeaturesWatchListCard />
  </v-container>
</template>

<script setup lang="ts">
import auth from "~/middleware/auth";

definePageMeta({
  middleware: auth,
});
</script>

<style scoped>
.header-title {
  border-left: 8px solid #fff45b;
  padding: 0 0 0 8px;
  margin-bottom: 32px;
}
</style>
