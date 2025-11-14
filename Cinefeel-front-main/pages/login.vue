<template>
  <v-container class="d-flex flex">
    <!-- bloc avec logo -->
    <div
      class="d-none d-md-flex justify-center align-center w-50"
      style="height: 80vh"
    >
      <img src="../assets/images/logo.png" alt="" style="width: 250px" />
    </div>

    <!-- bloc avec le formulaire de connexion-->
    <div class="w-md-50 d-flex flex-column justify-md-center ga-4 relative">
      <!-- bouton de retour à l'accueil -->
      <v-btn
        to="/"
        prepend-icon="mdi-arrow-left"
        class="elevation-0 text-red absolute top-2 left-2 py-1"
        color="transparent"
        style="
          width: fit-content;
          height: fit-content;
          text-transform: none;
          font-size: 12px;
        "
      >
        {{ $t("general.back_home") }}
      </v-btn>

      <div>
        <h1 class="mb-2" style="line-height: 36px">
          {{ $t("general.happy") }}
        </h1>
        <p class="font-italic">
          {{ $t("general.please_connect") }}
        </p>
      </div>

      <!-- formulaire de connexion -->
      <form class="d-flex flex-column ga-2">
        <v-text-field
          v-model="formData.email"
          variant="outlined"
          :error-messages="v$.email.$errors.map((e: any) => e.$message)"
          :label="$t('general.email')"
          required
          @blur="v$.email.$touch"
          @input="v$.email.$touch"
        ></v-text-field>

        <v-text-field
          v-model="formData.password"
          variant="outlined"
          :error-messages="v$.password.$errors.map((e: any) => e.$message)"
          :type="showPassword ? 'text' : 'password'"
          :append-inner-icon="showPassword ? 'mdi-eye' : 'mdi-eye-off'"
          :label="$t('general.password')"
          required
          @click:append-inner="showPassword = !showPassword"
          @blur="v$.password.$touch"
          @input="v$.password.$touch"
        ></v-text-field>

        <div
          class="d-flex flex-column flex-md-row justify-space-between ga-4 w-100 mb-4"
        >
          <v-btn
            class="flex-md-1 text-white w-md-33"
            @click="submitForm()"
            color="primary"
            >{{ $t("general.log") }}</v-btn
          >
          <v-btn
            class="flex-md-1 text-white w-md-33"
            color="red"
            @click="clear"
            >{{ $t("general.erase") }}</v-btn
          >
        </div>

        <v-alert
          v-if="errorMessage"
          border="start"
          border-color="red"
          elevation="2"
          color="error"
        >
          {{ errorMessage }}
        </v-alert>

        <a
          href="/register"
          class="text-center text-decoration-none text-primary"
          >{{ $t("general.no_account") }}</a
        >
      </form>
    </div>
  </v-container>
</template>

<script setup lang="ts">
import { reactive, ref } from "vue";
import { email, helpers, required } from "@vuelidate/validators";
import { useUsersStore } from "~/stores/users";
import { useRouter } from "vue-router";
import useVuelidate from "@vuelidate/core";

const { t } = useI18n();

const usersStore = useUsersStore();
const router = useRouter();

const showPassword = ref(false);

const formData = reactive({
  email: "",
  password: "",
});

const errorMessage = ref("");

// règles du formulaire
const rules = computed(() => {
  return {
    email: {
      required: helpers.withMessage(t("validators.email"), required),
      email: helpers.withMessage(t("validators.email_error"), email),
    },
    password: {
      required: helpers.withMessage(t("validators.password"), required),
    },
  };
});

const v$ = useVuelidate(rules, formData);

// fonction pour clear le formulaire
const clear = () => {
  formData.email = "";
  formData.password = "";
  errorMessage.value = "";
  v$.value.$reset();
};

// fonction pour soumettre le formulaire
const submitForm = async () => {
  const isFormCorrect = await v$.value.$validate();
  if (!isFormCorrect) return;

  try {
    await usersStore.login({
      email: formData.email,
      password: formData.password,
    });

    // Redirection vers la page d'accueil après connexion réussie
    router.push("/");
  } catch (error: any) {
    errorMessage.value = t("validators.invalid_credentials");
    console.error(t("validators.login_error"), error);
  }
};
</script>
