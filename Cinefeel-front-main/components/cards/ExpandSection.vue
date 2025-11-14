<template>
  <v-expand-transition>
    <v-sheet v-if="selectedItem" height="fit">
      <div class="d-flex flex-column fill-height pa-4 ga-2">
        <v-row>
          <v-col cols="12" md="6">
            <v-icon
              v-if="selectedItem.backdrop_path === null"
              class="details-image"
              size="100"
              >mdi-image-off</v-icon
            >

            <img
              v-else
              :src="`${runtimeConfig.public.images}/${selectedItem.backdrop_path}`"
              :alt="selectedItem.title || selectedItem.name"
              class="details-image cursor-pointer"
              cover
              @click="
                router.push({
                  path: selectedItem.title
                    ? `/movie-${selectedItem.id}`
                    : `/serie-${selectedItem.id}`,
                })
              "
            />
          </v-col>

          <v-col cols="12" md="6" class="d-flex flex-column ga-2">
            <div class="d-flex ga-2 align-center">
              <a
                v-if="selectedItem.title"
                :href="`/movie-${selectedItem.id}`"
                class="media-link text-h6 text-white text-decoration-none"
              >
                {{ selectedItem.title || selectedItem.name }}
              </a>

              <a
                v-else
                :href="`/serie-${selectedItem.id}`"
                class="media-link text-h6 text-white text-decoration-none"
              >
                {{ selectedItem.title || selectedItem.name }}
              </a>
              <CommonMovieDetailsReviewCircle
                :vote_average="selectedItem.vote_average"
              />
            </div>

            <div class="d-flex align-center">
              <FeaturesAddToFavorites
                v-if="selectedItem.id && usersStore.isAuthenticated"
                :id="selectedItem.id"
                type="movie"
                :title="selectedItem.title || selectedItem.name"
                :poster="selectedItem.poster_path"
              />

              <FeaturesWatchListButton
                v-if="selectedItem.id && usersStore.isAuthenticated"
                :title="selectedItem.title || selectedItem.name"
                :poster="selectedItem.poster_path"
                :type="selectedItem.mediaType || 'movie'"
                :id="selectedItem.id"
              />
            </div>

            <div
              ref="overviewContent"
              :style="{
                maxHeight: showFullText ? overviewHeight + 'px' : '100px',
                overflow: 'hidden',
                transition: 'max-height 0.5s ease-in-out',
              }"
            >
              <p class="text-body-2">
                {{
                  selectedItem?.overview !== ""
                    ? selectedItem?.overview
                    : $t("films.no_summary")
                }}
              </p>
            </div>

            <div
              v-if="selectedItem?.overview !== ''"
              class="d-flex justify-end"
            >
              <v-btn
                @click="toggleBio"
                color="primary"
                class="mt-2 text-white"
                width="fit"
                size="small"
              >
                {{
                  showFullText
                    ? $t("general.read_less")
                    : $t("general.read_more")
                }}
              </v-btn>
            </div>
          </v-col>
        </v-row>
      </div>
    </v-sheet>
  </v-expand-transition>
</template>

<script setup lang="ts">
const runtimeConfig = useRuntimeConfig();
const router = useRouter();
const props = defineProps({
  selectedItem: {
    type: Object as () => Record<string, any> | null,
    required: false,
    default: null,
  },
});

const usersStore = useUsersStore();

const showFullText = ref(false);
const overviewHeight = ref(0);
const overviewContent = ref<HTMLElement | null>(null);

const toggleBio = () => {
  showFullText.value = !showFullText.value;
  if (overviewContent.value) {
    overviewHeight.value = overviewContent.value.scrollHeight;
  }
};

onMounted(() => {
  calculateOverviewHeight();
});

watch(
  () => props.selectedItem,
  () => {
    calculateOverviewHeight();
  }
);

const calculateOverviewHeight = () => {
  if (overviewContent.value) {
    overviewHeight.value = overviewContent.value.scrollHeight;
  }
};
</script>

<style scoped>
.details-image {
  height: auto;
  width: 100%;
  flex-shrink: 0;
  object-fit: cover;
  border-radius: 4px;
}

.media-link:hover {
  text-decoration: underline !important;
}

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
</style>
