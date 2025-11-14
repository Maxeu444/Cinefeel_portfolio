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
            v-if="movie?.backdrop_path === null"
            style="height: 320px; width: 100%"
            size="100"
            >mdi-image-off</v-icon
          >
          <v-img
            v-else
            :src="`${runtimeConfig.public.images}/${movie?.backdrop_path}`"
            class="rounded"
          />
          <CommonPlatformList v-if="usersStore.isAuthenticated" />
        </v-col>

        <v-col cols="12" md="6">
          <!-- titre et note de l'oeuvre -->
          <div class="d-flex justify-space-between align-center">
            <div class="d-flex ga-3 align-center">
              <h1>{{ movie?.title }}</h1>
              <CommonMovieDetailsReviewCircle
                :vote_average="movie?.vote_average"
              />
            </div>
          </div>

          <!-- date de sortie, durée, budget -->
          <p class="text-grey font-italic">
            {{ movie?.release_date }}
            - {{ movie?.runtime }} min -
            {{
              movie?.budget != 0
                ? "$" + movie?.budget
                : $t("films.unknown_budget")
            }}
          </p>

          <div class="d-flex justify-space-between">
            <!-- chips pour le nom des genres -->
            <div class="d-flex flex-wrap my-2 ga-1">
              <v-chip
                v-for="(genre, index) in movie?.genres"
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
                :title="movie.title"
                :poster="movie.poster_path"
                type="movie"
              />

              <FeaturesWatchListButton
                v-if="usersStore.isAuthenticated"
                :id="
                  Array.isArray(route.params.id)
                    ? route.params.id[0]
                    : route.params.id
                "
                :title="movie.title"
                :poster="movie.poster_path"
                :type="'movie'"
              />
            </div>
          </div>

          <!-- résumé de l'oeuvre -->
          <div>
            <p>
              {{ movie?.overview ? movie.overview : $t("films.no_summary") }}
            </p>
          </div>
        </v-col>
      </v-row>

      <v-row>
        <v-col cols="12" md="6">
          <h2>{{ $t("films.casting") }}</h2>

          <!-- cartes des acteurs -->
          <div class="d-flex flex-wrap">
            <v-col
              v-for="(card, index) in movie?.cast"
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
            v-if="videoKey"
            ref="el"
            :src="`https://www.youtube.com/embed/${videoKey}`"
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
import type { Movie } from "../interfaces/movies.interface";
import { useStreamingStore } from "~/stores/streaming";

const route = useRoute();
const router = useRouter();
const runtimeConfig = useRuntimeConfig();
const messageStore = useMessageStore();
const moviesStore = useMoviesStore();
const usersStore = useUsersStore();

const el = ref(null);
const { width } = useElementSize(el);
const height = computed(() => (315 * width.value) / 560);

const movie = ref<any>(null);
const status = ref<"pending" | "success" | "error">("pending");
const streamingStore = useStreamingStore();

const videoKey = computed(() => movie.value?.videos?.results?.[0]?.key ?? null);

onMounted(async () => {
  try {
    const input: Movie = await $fetch(
      `${runtimeConfig.public.backend}api/tmdb/movie-${route.params.id}`
    );

    movie.value = {
      title: input.title,
      backdrop_path: input.backdrop_path,
      poster_path: input.poster_path,
      cast: input.credits?.cast.filter((_: any, index: any) => index < 12),
      release_date: useDateFormat(
        new Date(input.release_date),
        "DD MMMM YYYY",
        {
          locales: "fr-FR",
        }
      ).value,
      runtime: input.runtime,
      credits: input.credits,
      budget: input.budget,
      genres: input.genres,
      vote_average: input.vote_average,
      overview: input.overview,
      videos:
        Array.isArray(input.videos?.results) && input.videos.results.length > 0
          ? input.videos
          : { results: [] },
    };

    await streamingStore.fetchStreamingPlatforms(
      "movie",
      route.params.id.toString(),
      input.title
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
  moviesStore.resetMovies();
});
</script>
