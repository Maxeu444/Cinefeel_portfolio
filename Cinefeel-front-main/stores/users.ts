import type {
  AuthResponse,
  User,
  UserLoginData,
  UserRegisterData,
} from "~/interfaces/users.interface";

export const useUsersStore = defineStore(
  "users",
  () => {
    const runtimeConfig = useRuntimeConfig();
    const messageStore = useMessageStore();

    // État de chargement global pour les actions (login, register, etc.)
    const loading = ref(false);

    // Stockage des messages d'erreur potentiels
    const error = ref<string | null>(null);

    // Données de l'utilisateur connecté
    const user = ref<AuthResponse["user"] | null>(null);

    // Getter : retourne les infos de l'utilisateur connecté
    const getUser = computed(() => user.value);

    // Vérifie si un utilisateur est connecté (présence d’un user)
    const isAuthenticated = computed(() => user.value !== null);

    // Définit un nouvel utilisateur dans le state
    const setUser = (newUser: AuthResponse["user"]) => {
      user.value = { ...newUser };
    };

    // Supprime toutes les infos d'auth (utilisé lors de logout)
    const clearAuth = () => {
      user.value = null;
    };

    // Récupère les infos du user connecté depuis le back (`/users/me`)
    const fetchUser = async () => {
      try {
        const response = await $fetch<User>(
          `${runtimeConfig.public.backend}users/me`,
          {
            credentials: "include",
          }
        );
        user.value = response;
      } catch (error) {
        console.error("Erreur lors de la récupération de l'utilisateur", error);
        clearAuth();
      }
    };

    // Connexion d’un utilisateur
    const login = async (loginData: UserLoginData) => {
      loading.value = true;
      error.value = null;

      try {
        await $fetch<AuthResponse>(
          `${runtimeConfig.public.backend}auth/login`,
          {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: loginData,
            credentials: "include",
          }
        );
        await fetchUser();
      } catch (err: any) {
        error.value = err.message || "Erreur lors de la connexion";
        messageStore.message = error.value;
        throw err;
      } finally {
        loading.value = false;
      }
    };

    // Inscription d’un nouvel utilisateur
    const register = async (userData: UserRegisterData) => {
      loading.value = true;
      error.value = null;

      try {
        await $fetch<AuthResponse>(
          `${runtimeConfig.public.backend}auth/signup`,
          {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: userData,
            credentials: "include",
          }
        );

        await fetchUser();
      } catch (err: any) {
        error.value = err.message || "Erreur lors de l'inscription";
        messageStore.message = error.value;
        throw err;
      } finally {
        loading.value = false;
      }
    };

    // Vérifie si l'utilisateur est encore connecté'
    const checkAuth = async () => {
      if (!user.value) return false;

      try {
        await $fetch(`${runtimeConfig.public.backend}auth/verify`, {
          credentials: "include",
        });
        return true;
      } catch {
        clearAuth();
        return false;
      }
    };

    const logout = async () => {
      try {
        await $fetch(`${runtimeConfig.public.backend}auth/logout`, {
          method: "POST",
          credentials: "include",
        });
      } catch (e) {
        console.error("Erreur lors du logout", e);
      } finally {
        clearAuth();
        navigateTo("/"); // ou autre redirection
      }
    };

    // Met à jour les infos du profil utilisateur
    const updateProfile = async (payload: {
      firstName: string;
      lastName: string;
      email: string;
      avatar?: string;
      avatarType?: string;
    }) => {
      try {
        const response = await $fetch<AuthResponse>(
          `${runtimeConfig.public.backend}users/me`,
          {
            method: "PATCH",
            headers: {
              "Content-Type": "application/json",
            },
            body: payload,
            credentials: "include",
          }
        );

        user.value = response.user;
        return response.user;
      } catch (err: any) {
        const message =
          err?.data?.message || err.message || "Erreur lors de la mise à jour";
        error.value = message;
        throw new Error(message);
      }
    };

    //  SUPPRESSION DU COMPTE UTILISATEUR CONNECTÉ
    const deleteAccount = async () => {
      if (!user.value) return;

      loading.value = true;
      error.value = null;

      try {
        await $fetch(`${runtimeConfig.public.backend}users/me`, {
          method: "DELETE",
          credentials: "include",
        });

        // Suppression locale
        clearAuth();

        // Message de succès à afficher après redirection
        messageStore.setMessage("Votre compte a bien été supprimé.");

        // Redirection
        navigateTo("/");
      } catch (err: any) {
        error.value =
          err?.data?.message ||
          err.message ||
          messageStore.setMessage(
            "Une erreur est survenue lors de la suppression du compte."
          );
        messageStore.message = error.value;
        throw err;
      } finally {
        loading.value = false;
      }
    };

    return {
      loading,
      error,
      user,
      getUser,
      isAuthenticated,
      fetchUser,
      login,
      register,
      setUser,
      clearAuth,
      checkAuth,
      updateProfile,
      deleteAccount,
      logout,
    };
  },
  {
    persist: true,
  }
);
