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

    <!-- Skeleton de chargement de la page -->
    <CommonMovieSkeleton v-if="status === 'pending'" />

    <div v-else>
      <v-row class="mt-2">
        <v-col cols="12" sm="4">
          <!-- Backdrop poster du film -->
          <v-icon
            v-if="actor?.profile_path === null"
            style="height: 320px; width: 100%"
            size="100"
            >mdi-image-off</v-icon
          >
          <v-img
            v-else
            :src="`${runtimeConfig.public.images}/${actor?.profile_path}`"
            class="rounded"
          />
        </v-col>
        <v-col cols="12" sm="8">
          <!-- Backdrop poster du film -->
          <div class="mb-4">
            <h1>{{ actor?.name }}</h1>
            <p class="font-italic text-subtitle-2 text-grey">
              {{ $t("actors.alias") }}:
              {{ actor?.also_known_as.map((name) => name).join(", ") }}
            </p>
          </div>

          <div class="d-flex flex-column ga-4 mb-2">
            <h2>{{ $t("actors.biography") }}</h2>
            <div
              ref="bioContent"
              :style="{
                maxHeight: showFullBio
                  ? bioContent?.scrollHeight + 'px'
                  : '100px',
                overflow: 'hidden',
                transition: 'max-height 0.5s ease-in-out',
              }"
            >
              <p class="text-body-2">
                {{
                  actor?.biography !== ""
                    ? actor?.biography
                    : $t("actors.no_biography")
                }}
              </p>
            </div>

            <div v-if="actor?.biography !== ''" class="d-flex justify-end">
              <v-btn
                @click="toggleBio"
                color="primary"
                class="mt-2 text-white"
                width="fit"
              >
                {{
                  showFullBio
                    ? $t("general.read_less")
                    : $t("general.read_more")
                }}
              </v-btn>
            </div>
          </div>

          <div class="d-flex flex-column ga-4 mb-2">
            <h3>{{ $t("actors.personnal_infos") }}</h3>
            <v-row>
              <v-col cols="6" md="4" class="d-flex flex-column">
                <h4>{{ $t("actors.date_of_birth") }}</h4>
                <p>
                  {{
                    actor?.birthday
                      ? useDateFormat(
                          new Date(actor?.birthday),
                          "DD MMMM YYYY",
                          {
                            locales: "fr-FR",
                          }
                        )
                      : $t("general.blank_female")
                  }}
                </p>
              </v-col>
              <v-col cols="6" md="4" class="d-flex flex-column">
                <h4>{{ $t("actors.place_of_birth") }}</h4>
                <p>
                  {{
                    actor?.place_of_birth
                      ? actor.place_of_birth
                      : $t("general.blank_male")
                  }}
                </p>
              </v-col>

              <v-col cols="6" md="4" class="d-flex flex-column">
                <h4>{{ $t("actors.known_for") }}</h4>
                <p>
                  {{ actor?.known_for_department }}
                </p>
              </v-col>
              <v-col
                v-if="actor?.deathday"
                cols="6"
                md="4"
                class="d-flex flex-column"
              >
                <h4>{{ $t("actors.date_of_death") }}</h4>
                <p>
                  {{
                    useDateFormat(new Date(actor?.deathday), "DD MMMM YYYY", {
                      locales: "fr-FR",
                    })
                  }}
                </p>
              </v-col>
            </v-row>

            <div class="d-flex flex-column ga-4 mb-4">
              <h3>{{ $t("actors.image_gallery") }}</h3>
              <v-row v-if="images" class="flex-nowrap overflow-scroll">
                <v-col
                  v-for="image in images"
                  :key="image.file_path"
                  cols="6"
                  sm="3"
                >
                  <v-img
                    :src="`${runtimeConfig.public.images}/${image.file_path}`"
                    class="rounded"
                  />
                </v-col>
              </v-row>
            </div>
            <v-row v-if="visibleKnownFor">
              <v-col cols="12">
                <h3>{{ $t("actors.known_movies") }}</h3>
              </v-col>
              <v-col
                v-for="element in visibleKnownFor"
                :key="element.id"
                cols="6"
                sm="3"
              >
                <CardsMovieCardSmall
                  v-if="element.media_type === 'movie'"
                  :id="element.id"
                  :title="element.title ?? ''"
                  :poster_path="element.poster_path ?? ''"
                  :vote_average="element.vote_average"
                />
                <CardsSerieCardSmall
                  v-else
                  :id="element.id"
                  :title="element.name ?? ''"
                  :poster_path="element.poster_path ?? ''"
                  :vote_average="element.vote_average"
                />
              </v-col>

              <v-col cols="12" class="text-center mt-4">
                <v-btn
                  @click="showAllKnownFor = !showAllKnownFor"
                  color="primary"
                  class="text-white"
                >
                  {{
                    showAllKnownFor
                      ? $t("general.show_less")
                      : $t("general.show_more")
                  }}
                </v-btn>
              </v-col>
            </v-row>
          </div>
        </v-col>
      </v-row>
    </div>
  </v-container>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useDateFormat } from "@vueuse/core";
import type { Actor, ActorImage } from "~/interfaces/actors.interface";

const route = useRoute();
const router = useRouter();
const runtimeConfig = useRuntimeConfig();
const messageStore = useMessageStore();

const showFullBio = ref(false);
const bioHeight = ref(0);
const bioContent = ref<HTMLElement | null>(null);

const toggleBio = () => {
  showFullBio.value = !showFullBio.value;
};

const actor = ref<Actor | null>(null);
const status = ref<"pending" | "success" | "error">("pending");
const images = ref<ActorImage[]>([]);
const showAllKnownFor = ref(false);

const sortedKnownFor = computed(
  () =>
    actor.value?.knownFor
      ?.slice()
      .sort((a, b) => b.vote_average - a.vote_average) || []
);

const visibleKnownFor = computed(() =>
  showAllKnownFor.value
    ? sortedKnownFor.value
    : sortedKnownFor.value.slice(0, 8)
);

onMounted(async () => {
  try {
    const data = await $fetch<Actor>(
      `${runtimeConfig.public.backend}api/tmdb/actor-${route.params.id}`
    );
    actor.value = data;
    images.value = data?.images || [];
    status.value = "success";
  } catch (err: any) {
    status.value = "error";
    messageStore.showMessage = true;
    messageStore.message =
      err?.data?.status_message || "Erreur lors du chargement de l'acteur.";
  }

  // Calcul de la hauteur du bloc biographie
  if (bioContent.value) {
    bioHeight.value = bioContent.value.scrollHeight;
  }
});
</script>

<style scoped>
.slide-enter-active,
.slide-leave-active {
  transition: max-height 0.5s ease-in-out;
}

.slide-enter,
.slide-leave-to {
  max-height: 0;
  overflow: hidden;
}

.slide-enter-to,
.slide-leave {
  max-height: 1000px;
}

.fade-enter-active,
.fade-leave-active {
  transition: all 0.4s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(10px);
}
.fade-enter-to,
.fade-leave-from {
  opacity: 1;
  transform: translateY(0);
}
</style>
