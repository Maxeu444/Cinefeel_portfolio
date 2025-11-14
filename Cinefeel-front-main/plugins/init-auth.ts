export default defineNuxtPlugin(async (nuxtApp) => {
  const usersStore = useUsersStore();
  const router = useRouter();
  const route = useRoute();

  if (!usersStore.getUser) {
    await usersStore.fetchUser();
  }

  const isAuth = !!usersStore.getUser;

  const publicPages = ["/login", "/register"];

  if (!isAuth && !publicPages.includes(route.path)) {
    router.push("/login");
  }
});
