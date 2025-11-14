<template>
  <v-card class="mb-6 d-flex flex-column pa-4 ga-4">
    <p class="text-h6">{{ $t("profile.my_personal_infos") }}</p>

    <div class="d-flex align-center" v-if="user">
      <v-avatar size="64" class="mr-4">
        <img :src="avatarDataUrl" alt="Avatar" class="avatar-img" />
      </v-avatar>
      <v-spacer></v-spacer>
      <v-btn
        icon
        @click="openEditModal"
        aria-label="Modifier les informations"
        color="primary"
      >
        <v-icon>mdi-pencil</v-icon>
      </v-btn>
      <v-btn
        icon
        @click="isDeleteModalOpen = true"
        aria-label="Modifier les informations"
        color="red"
        class="ml-5"
      >
        <v-icon>mdi-delete</v-icon>
      </v-btn>
    </div>

    <v-row>
      <v-col cols="12" sm="6" md="4">
        <InfoField :label="$t('general.first_name')" :value="user?.firstName" />
      </v-col>
      <v-col cols="12" sm="6" md="4">
        <InfoField :label="$t('general.last_name')" :value="user?.lastName" />
      </v-col>
      <v-col cols="12" sm="6" md="4">
        <InfoField :label="$t('general.email')" :value="user?.email" />
      </v-col>
    </v-row>

    <p class="text-end font-italic text-subtitle-1 text-blue-grey-lighten-3">
      {{ $t("profile.member_since") }} {{ formatted }}
    </p>
  </v-card>

  <!-- Modale d'édition -->
  <v-dialog v-model="isEditModalOpen" max-width="500">
    <v-card>
      <v-card-title class="modal-title">{{
        $t("profile.modify_infos")
      }}</v-card-title>
      <v-card-text class="d-flex flex-column align-center ga-4">
        <AvatarUploader
          :initial-preview="editForm.avatarPreview"
          @file-selected="onAvatarSelected"
        />

        <v-text-field
          class="w-100"
          v-model="editForm.firstName"
          :label="$t('general.first_name')"
          variant="outlined"
          :error-messages="v$.firstName.$errors.map((e: any) => e.$message)"
          @blur="v$.firstName.$touch"
        />
        <v-text-field
          class="w-100"
          v-model="editForm.lastName"
          :label="$t('general.last_name')"
          variant="outlined"
          :error-messages="v$.lastName.$errors.map((e: any) => e.$message)"
          @blur="v$.lastName.$touch"
        />
      </v-card-text>
      <v-card-actions>
        <v-spacer></v-spacer>
        <v-btn color="error" @click="closeEditModal">{{
          $t("general.cancel")
        }}</v-btn>
        <v-btn color="primary" @click="saveChanges">{{
          $t("general.save")
        }}</v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>

  <v-dialog v-model="isDeleteModalOpen" max-width="500" height="170">
    <v-card rounded="true">
      <div class="rounded-2xl shadow-lg p-6 w-full max-w-md">
        <h2 class="text-xl font-semibold mb-4 text-center">
          {{ $t("profile.delete_account") }}
        </h2>
        <p class="mb-6 text-center text-gray-700">
          {{ $t("profile.delete_account_confirmation") }}
        </p>
        <div class="flex d-flex justify-center space-x-4">
          <v-btn
            @click="confirmDelete"
            color="primary"
            class="px-4 py-2 rounded-xl bg-red-600 text-white hover:bg-red-700 transition mr-4"
          >
            {{ $t("profile.delete_account_confirmer") }}
          </v-btn>
          <v-btn
            @click="isDeleteModalOpen = false"
            color="red"
            class="px-4 py-2 rounded-xl bg-gray-300 hover:bg-gray-400 transition"
          >
            {{ $t("general.cancel") }}
          </v-btn>
        </div>
      </div>
    </v-card>
  </v-dialog>
</template>

<script setup lang="ts">
import { ref, computed, reactive, watch } from "vue";
import { useI18n } from "vue-i18n";
import { useVuelidate } from "@vuelidate/core";
import { required, email, helpers } from "@vuelidate/validators";
import { useDateFormat } from "@vueuse/core";
import { useUsersStore } from "@/stores/users";
import AvatarUploader from "~/components/user/AvatarUploader.vue";
import InfoField from "~/components/user/InfoField.vue";

const { t } = useI18n();
const usersStore = useUsersStore();
const user = computed(() => usersStore.getUser);
const formatted = useDateFormat(user.value?.createdAt, "DD MMMM YYYY");
const isEditModalOpen = ref(false);
const isDeleteModalOpen = ref(false);

const editForm = reactive({
  firstName: "",
  lastName: "",
  email: user.value?.email,
  avatarFile: null as File | null,
  avatarPreview: null as string | null,
});

const avatarDataUrl = computed(() =>
  user.value?.avatar && user.value?.avatarType
    ? `data:${user.value.avatarType};base64,${user.value.avatar}`
    : "/images/no-user.webp"
);

watch(
  () => user.value,
  (u) => {
    if (u) {
      editForm.firstName = u.firstName;
      editForm.lastName = u.lastName;
      editForm.email = u.email;
      editForm.avatarPreview =
        u.avatar && u.avatarType
          ? `data:${u.avatarType};base64,${u.avatar}`
          : null;
    }
  },
  { immediate: true }
);

// Validation
const nameFormat = helpers.regex(/^[a-zA-Z\u00C0-\u017F ]*$/);
const rules = computed(() => ({
  firstName: {
    required: helpers.withMessage(t("validators.first_name"), required),
    nameFormat: helpers.withMessage(
      t("validators.first_name_error"),
      nameFormat
    ),
  },
  lastName: {
    required: helpers.withMessage(t("validators.last_name"), required),
    nameFormat: helpers.withMessage(
      t("validators.last_name_error"),
      nameFormat
    ),
  },
}));
const v$ = useVuelidate(rules, editForm);

const openEditModal = () => {
  isEditModalOpen.value = true;
};

const closeEditModal = () => {
  isEditModalOpen.value = false;
  v$.value.$reset();
};

const onAvatarSelected = (file: File, preview: string) => {
  editForm.avatarFile = file;
  editForm.avatarPreview = preview;
};

const saveChanges = async () => {
  const isValid = await v$.value.$validate();
  if (!isValid) return;

  const formData: any = {
    id: user.value?.id,
    firstName: editForm.firstName,
    lastName: editForm.lastName,
    email: editForm.email,
  };

  if (editForm.avatarFile) {
    const compressed = await compressImage(editForm.avatarFile);
    const base64 = await toBase64(compressed);
    formData.avatar = base64.split(",")[1];
    formData.avatarType = compressed.type;
  }

  const updated = await usersStore.updateProfile(formData);
  if (updated) closeEditModal();
};

const compressImage = (
  file: File,
  maxWidth = 800,
  quality = 0.7
): Promise<File> =>
  new Promise((resolve) => {
    const img = new Image();
    const reader = new FileReader();
    reader.onload = (e) => {
      img.src = e.target?.result as string;
      img.onload = () => {
        const canvas = document.createElement("canvas");
        const ctx = canvas.getContext("2d")!;
        let [w, h] = [img.width, img.height];
        if (w > maxWidth) {
          h = (maxWidth / w) * h;
          w = maxWidth;
        }
        canvas.width = w;
        canvas.height = h;
        ctx.drawImage(img, 0, 0, w, h);
        canvas.toBlob(
          (blob) => {
            if (blob) {
              resolve(new File([blob], file.name, { type: file.type }));
            } else resolve(file);
          },
          file.type,
          quality
        );
      };
    };
    reader.readAsDataURL(file);
  });

const toBase64 = (file: File): Promise<string> =>
  new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(reader.result as string);
    reader.onerror = reject;
    reader.readAsDataURL(file);
  });

const confirmDelete = async () => {
  try {
    await usersStore.deleteAccount();
  } catch (error) {
    alert(t("profile.accountDeleteError"));
  }
};
</script>

<style scoped>
.modal-title {
  border-top: 8px solid #fff45b;
}
.avatar-img {
  width: inherit;
  height: 100%;
  object-fit: cover;
}
</style>
