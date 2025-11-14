export default defineNuxtRouteMiddleware((to, from) => {
  const userStore = useUsersStore();
  const isAuthenticated = computed(() => userStore.isAuthenticated);

  if (!isAuthenticated) {
    return navigateTo("/login");
  }
});
