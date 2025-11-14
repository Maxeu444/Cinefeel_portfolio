<template>
  <v-fab
    v-if="isVisible"
    href="#"
    icon="mdi-arrow-up"
    class="scroll-btn"
    color="primary"
  ></v-fab>
</template>

<script setup lang="ts">
import { ref } from "vue";
const isVisible = ref(false);

const handleScroll = () => {
  if (window.scrollY > 400) {
    isVisible.value = true;
  } else {
    isVisible.value = false;
  }
};

onMounted(() => {
  window.addEventListener("scroll", handleScroll);
});

onUnmounted(() => {
  window.removeEventListener("scroll", handleScroll);
});
</script>

<style scoped>
.scroll-btn {
  position: fixed;
  bottom: 80px;
  right: 80px;
}
</style>
