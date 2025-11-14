<template>
  <v-container>
    <v-btn
      prepend-icon="mdi-arrow-left"
      class="elevation-0 text-capitalize text-red border-0 border-opacity-100"
      color="transparent"
      @click="router.back()"
    >
      {{ $t("general.back") }}
    </v-btn>
    <!-- skeleton de chargement de la page -->
    <CommonMovieSkeleton v-if="status === 'pending'" />

    <div v-else>
      <v-row class="mt-2">
        <v-col cols="12" md="6">
          <!-- backdrop poster du film -->
          <v-icon
            v-if="serie?.backdrop_path === null"
            style="height: 320px; width: 100%"
            size="100"
            >mdi-image-off</v-icon
          >
          <v-img
            v-else
            :src="`${runtimeConfig.public.images}/${serie?.backdrop_path}`"
            class="rounded"
          />

          <LazyCommonPlatformList v-if="usersStore.isAuthenticated" />
        </v-col>

        <v-col cols="12" md="6">
          <!-- titre et note de l'oeuvre -->
          <div class="d-flex justify-space-between align-center">
            <div class="d-flex ga-3 align-center">
              <h1>{{ serie?.name }}</h1>
              <CommonMovieDetailsReviewCircle
                :vote_average="serie?.vote_average"
              />
            </div>
          </div>

          <!-- date de sortie, nombre d'épisodes, budget -->
          <p class="text-grey font-italic">
            {{ serie?.first_air_date }}
            - {{ serie?.number_of_seasons }} {{ $t("series.seasons") }} -
            {{ serie?.number_of_episodes }} {{ $t("series.episodes") }}
          </p>

          <div class="d-flex justify-space-between">
            <!-- chips pour le nom des genres -->
            <div class="d-flex flex-wrap my-2 ga-1">
              <v-chip
                v-for="(genre, index) in serie?.genres"
                :key="index"
                variant="outlined"
              >
                {{ genre.name }}
              </v-chip>
            </div>

            <div>
              <!-- toggle des favoris n'apparait que si l'utilisateur est connecté -->
              <FeaturesAddToFavorites
                v-if="usersStore.isAuthenticated"
                :id="
                  Array.isArray(route.params.id)
                    ? route.params.id[0]
                    : route.params.id
                "
                :title="serie.name"
                :poster="serie.poster_path"
                type="tv"
              />

              <FeaturesWatchListButton
                v-if="usersStore.isAuthenticated"
                :title="serie.name"
                :poster="serie.poster_path"
                :type="'tv'"
                :id="
                  Array.isArray(route.params.id)
                    ? route.params.id[0]
                    : route.params.id
                "
              />
            </div>
          </div>

          <!-- résumé de l'oeuvre -->
          <div>
            <p>
              {{ serie?.overview ? serie.overview : $t("series.no_summary") }}
            </p>
          </div>
        </v-col>
      </v-row>

      <v-row>
        <v-col cols="12" md="6">
          <h2>{{ $t("series.casting") }}</h2>

          <!-- cartes des acteurs -->
          <div class="d-flex flex-wrap">
            <v-col
              v-for="(card, index) in serie?.cast"
              :key="index"
              cols="6"
              lg="3"
              style="padding: 4px"
            >
              <CardsActorCard
                :id="card.id"
                :profile_path="card.profile_path"
                :name="card.name"
                :character="card.character"
              />
            </v-col>
          </div>
        </v-col>
        <v-col cols="12" md="6">
          <!-- vidéo de trailer -->
          <iframe
            v-if="serie?.videos?.results && serie.videos.results.length > 0"
            ref="el"
            :src="`https://www.youtube.com/embed/${serie?.videos.results[0].key}`"
            frameborder="0"
            class="rounded"
            width="100%"
            :height="height"
          />
        </v-col>
      </v-row>
    </div>
  </v-container>
</template>
<script setup lang="ts">
import { useDateFormat } from "@vueuse/core";
import type { Serie } from "../interfaces/series.interface";
import { useStreamingStore } from "~/stores/streaming";

const route = useRoute();
const router = useRouter();
const runtimeConfig = useRuntimeConfig();
const messageStore = useMessageStore();
const seriesStore = useSeriesStore();
const usersStore = useUsersStore();

const el = ref(null);
const { width } = useElementSize(el);
const height = computed(() => (315 * width.value) / 560);

const serie = ref<any>(null);
const status = ref<"pending" | "success" | "error">("pending");
const streamingStore = useStreamingStore();

onMounted(async () => {
  try {
    const input: Serie = await $fetch(
      `${runtimeConfig.public.backend}api/tmdb/serie-${route.params.id}`
    );

    serie.value = {
      name: input.name,
      backdrop_path: input.backdrop_path,
      poster_path: input.poster_path,
      cast: input.credits?.cast.filter((_: any, index: any) => index < 12),
      first_air_date: useDateFormat(
        new Date(input.first_air_date),
        "DD MMMM YYYY",
        { locales: "fr-FR" }
      ).value,
      number_of_episodes: input.number_of_episodes,
      number_of_seasons: input.number_of_seasons,
      credits: input.credits,
      genres: input.genres,
      vote_average: input.vote_average,
      overview: input.overview,
      videos:
        input.videos?.results?.length > 0 ? input.videos : { results: [] },
    };

    await streamingStore.fetchStreamingPlatforms(
      "tv",
      route.params.id.toString(),
      input.name
    );
    status.value = "success";
  } catch (err: any) {
    messageStore.showMessage = true;
    messageStore.message =
      err?.data?.status_message || err.message || "Erreur lors du chargement";
    status.value = "error";
  }
});

onBeforeRouteLeave(() => {
  seriesStore.resetSeries();
});
</script>
