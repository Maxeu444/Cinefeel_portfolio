<template>
  <div class="avatar-edit-container" @click="triggerUpload">
    <v-avatar size="100" class="d-block mx-auto">
      <img :src="preview || defaultAvatar" alt="Avatar" />
    </v-avatar>
    <div class="avatar-edit-overlay">
      <v-icon>mdi-pencil</v-icon>
    </div>
    <input
      ref="fileInput"
      type="file"
      accept="image/*"
      hidden
      @change="handleChange"
    />
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";
const props = defineProps<{ initialPreview: string | null }>();
const emit = defineEmits<{
  (e: "file-selected", file: File, preview: string): void;
}>();

const fileInput = ref<HTMLInputElement | null>(null);
const preview = ref(props.initialPreview);
const defaultAvatar = "/images/no-user.webp";

const triggerUpload = () => {
  fileInput.value?.click();
};

const handleChange = (event: Event) => {
  const file = (event.target as HTMLInputElement).files?.[0];
  if (!file) return;
  const reader = new FileReader();
  reader.onload = (e) => {
    const result = e.target?.result as string;
    preview.value = result;
    emit("file-selected", file, result);
  };
  reader.readAsDataURL(file);
};
</script>

<style scoped>
.avatar-edit-container {
  position: relative;
  cursor: pointer;
  display: inline-block;
  width: 100px;
  height: 100px;
  margin-bottom: 16px;
}
.avatar-edit-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}
.avatar-edit-container:hover .avatar-edit-overlay {
  opacity: 1;
}

.avatar-edit-container img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
</style>
