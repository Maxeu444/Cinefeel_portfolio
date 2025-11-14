<template>
  <div>
    <div class="text-caption text-grey">{{ label }}</div>
    <div class="text-body-1">{{ value }}</div>
  </div>
</template>

<script setup lang="ts">
defineProps<{ label: string; value: string | null | undefined }>();
</script>
