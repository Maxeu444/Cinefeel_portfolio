<template>
  <v-container class="d-flex flex">
    <!-- bloc avec logo -->
    <div
      class="d-none d-md-flex justify-center align-center w-50"
      style="height: 80vh"
    >
      <img src="../assets/images/logo.png" alt="" style="width: 250px" />
    </div>

    <!-- bloc avec le formulaire d'inscription-->
    <div class="w-md-50 d-flex flex-column ga-4 relative">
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
          {{ $t("general.intuitive_experience") }}
        </h1>
        <p class="font-italic">
          {{ $t("general.intuitive_subtitle") }}
        </p>
      </div>

      <!-- formulaire d'inscription -->
      <form class="d-flex flex-column ga-2">
        <v-text-field
          v-model="formData.firstName"
          :counter="15"
          variant="outlined"
          :error-messages="v$.firstName.$errors.map((e: any) => e.$message)"
          :label="$t('general.first_name')"
          required
          @blur="v$.firstName.$touch"
          @input="v$.firstName.$touch"
        ></v-text-field>

        <v-text-field
          v-model="formData.lastName"
          :counter="15"
          variant="outlined"
          :error-messages="v$.lastName.$errors.map((e: any) => e.$message)"
          :label="$t('general.last_name')"
          required
          @blur="v$.lastName.$touch"
          @input="v$.lastName.$touch"
        ></v-text-field>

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

        <v-text-field
          v-model="formData.confirmPassword"
          variant="outlined"
          :error-messages="v$.confirmPassword.$errors.map((e: any) => e.$message)"
          :type="showConfirmPassword ? 'text' : 'password'"
          :append-inner-icon="showConfirmPassword ? 'mdi-eye' : 'mdi-eye-off'"
          :label="$t('general.confirm_password')"
          required
          @click:append-inner="showConfirmPassword = !showConfirmPassword"
          @blur="v$.confirmPassword.$touch"
          @input="v$.confirmPassword.$touch"
        ></v-text-field>

        <div
          class="d-flex flex-column flex-md-row justify-space-between ga-4 w-100 mb-2"
        >
          <v-btn
            class="flex-md-1 text-white w-md-33"
            @click="submitForm()"
            color="primary"
            >{{ $t("general.register") }}</v-btn
          >
          <v-btn
            class="flex-md-1 text-white w-md-33"
            color="red"
            @click="clear"
            >{{ $t("general.erase") }}</v-btn
          >
        </div>

        <a
          href="/login"
          class="text-center text-decoration-none text-primary"
          >{{ $t("general.already_account") }}</a
        >
      </form>
    </div>
  </v-container>
</template>

<script setup lang="ts">
import { reactive } from "vue";
import { useVuelidate } from "@vuelidate/core";
import { email, helpers, required, sameAs } from "@vuelidate/validators";
import { useUsersStore } from "~/stores/users";
import { useRouter } from "vue-router";
const { t } = useI18n();

const usersStore = useUsersStore();
const router = useRouter();

const showPassword = ref(false);
const showConfirmPassword = ref(false);

const formData = reactive({
  firstName: "",
  lastName: "",
  email: "",
  password: "",
  confirmPassword: "",
});

const passwordFormat = helpers.regex(
  /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[\W_]).{8,}$/
);

const nameFormat = helpers.regex(/^[a-zA-Z\u00C0-\u017F ]*$/);

// règles du formulaire
const rules = computed(() => {
  return {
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
    email: {
      required: helpers.withMessage(t("validators.email"), required),
      email: helpers.withMessage(t("validators.email_error"), email),
    },
    password: {
      required: helpers.withMessage(t("validators.password"), required),
      mustBeFormated: helpers.withMessage(
        t("validators.password_error"),
        passwordFormat
      ),
    },
    confirmPassword: {
      required: helpers.withMessage(t("validators.password"), required),
      sameAsPassword: helpers.withMessage(
        t("validators.confirm_password_error"),
        sameAs(formData.password)
      ),
    },
  };
});

const v$ = useVuelidate(rules, formData);

// fonction pour clear le formulaire
const clear = () => {
  v$.value.$reset();

  Object.keys(formData).forEach((key) => {
    formData[key as keyof typeof formData] = "";
  });
};

const submitForm = async () => {
  const result = await v$.value.$validate();
  if (!result) return;

  try {
    await usersStore.register({
      firstName: formData.firstName,
      lastName: formData.lastName,
      email: formData.email,
      password: formData.password,
    });

    if (usersStore.isAuthenticated) {
      router.push("/");
    }
  } catch (error) {
    console.error(t("validators.registration_error"), error);
  }
};
</script>
