import type { Platform } from "~/interfaces/plateform";

export const useStreamingStore = defineStore("streaming", () => {
  const platforms = ref<Platform[]>([]);
  const runtimeConfig = useRuntimeConfig();

  const fetchStreamingPlatforms = async (
    type: "movie" | "tv",
    id: string | number,
    title: string
  ) => {
    try {
      platforms.value = await $fetch<Platform[]>(
        `${
          runtimeConfig.public.backend
        }api/streaming/${type}/${id}?title=${encodeURIComponent(title)}`,
        {
          method: "GET",
          credentials: "include",
        }
      );
    } catch (error) {
      platforms.value = [];
      throw error;
    }
  };

  return {
    platforms,
    fetchStreamingPlatforms,
  };
});
