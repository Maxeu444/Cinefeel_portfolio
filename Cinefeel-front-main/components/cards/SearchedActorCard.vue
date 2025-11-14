<template>
  <v-card
    class="position-relative cursor-pointer"
    @click="router.push({ path: `/actor-${props.id}` })"
  >
    <v-icon
      v-if="!props.profile_path"
      style="height: 262px; width: 100%"
      size="100"
      >mdi-image-off</v-icon
    >

    <v-img
      v-else
      :src="`${runtimeConfig.public.images}/${props.profile_path}`"
      :alt="props.name"
      style="height: 262px"
      cover
    ></v-img>

    <v-card-text>
      <p class="font-weight-bold text-body-1 text-no-wrap text-truncate">
        {{ props.name }}
      </p>
    </v-card-text>
  </v-card>
</template>

<script setup lang="ts">
const runtimeConfig = useRuntimeConfig();

const router = useRouter();

const props = defineProps({
  id: {
    type: Number,
  },
  name: {
    type: String,
  },
  profile_path: {
    type: String,
  },
});
</script>
