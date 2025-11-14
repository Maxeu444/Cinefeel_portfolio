import { describe, it, expect, vi, beforeEach } from "vitest";
import { mountSuspended } from "@nuxt/test-utils/runtime";
import AddToFavorites from "../features/AddToFavorites.vue";

interface MockFavorite {
  tmdbId: number;
  mediaId?: number;
  isFavorite: boolean;
}

// Mock des stores
const mockMediasStore = {
  getFavorites: [] as MockFavorite[],
  addOrUpdateMedia: vi.fn(),
  deleteMedia: vi.fn(),
  fetchUserMedias: vi.fn(),
};

const mockUsersStore = {
  user: { id: 1 } as { id: number } | null,
};

// Mock des composables
vi.mock("~/stores/medias", () => ({
  useMediasStore: () => mockMediasStore,
}));

vi.mock("~/stores/users", () => ({
  useUsersStore: () => mockUsersStore,
}));

describe("AddToFavorites", () => {
  beforeEach(() => {
    // Reset des mocks
    vi.clearAllMocks();
    mockMediasStore.getFavorites = [];
    mockMediasStore.addOrUpdateMedia = vi.fn().mockResolvedValue(undefined);
    mockMediasStore.deleteMedia = vi.fn().mockResolvedValue(undefined);
    mockMediasStore.fetchUserMedias = vi.fn().mockResolvedValue(undefined);
    mockUsersStore.user = { id: 1 };
  });

  const defaultProps = {
    id: 123,
    type: "movie",
    title: "Test Movie",
    poster: "/test-poster.jpg",
    statusId: 1,
  };

  describe("Rendu du composant", () => {
    it("devrait afficher le bouton", async () => {
      const wrapper = await mountSuspended(AddToFavorites, {
        props: defaultProps,
      });

      const button = wrapper.find("button");
      expect(button.exists()).toBe(true);
    });

    it("devrait afficher l'icône heart-outline quand ce n'est pas un favori", async () => {
      mockMediasStore.getFavorites = [];

      const wrapper = await mountSuspended(AddToFavorites, {
        props: defaultProps,
      });

      const button = wrapper.find("button");
      expect(button.exists()).toBe(true);
      // Vérification de la présence de l'icone mdi-heart-outline
      expect(wrapper.html()).toContain("mdi-heart-outline");
    });

    it("devrait afficher l'icône heart quand c'est un favori", async () => {
      mockMediasStore.getFavorites = [
        { tmdbId: 123, mediaId: 1, isFavorite: true },
      ];

      const wrapper = await mountSuspended(AddToFavorites, {
        props: defaultProps,
      });

      // Vérification de la présence de l'icone mdi-heart
      expect(wrapper.html()).toContain("mdi-heart");
    });
  });

  describe("Fonctionnalité de clic", () => {
    it("devrait appeler toggleFavorite au clic", async () => {
      const wrapper = await mountSuspended(AddToFavorites, {
        props: defaultProps,
      });

      const button = wrapper.find("button");
      await button.trigger("click");

      // Au moins une des fonctions du store devrait être appelée
      expect(
        mockMediasStore.addOrUpdateMedia.mock.calls.length +
          mockMediasStore.deleteMedia.mock.calls.length
      ).toBeGreaterThan(0);
    });

    it("devrait ajouter aux favoris quand ce n'est pas encore un favori", async () => {
      mockMediasStore.getFavorites = [];

      const wrapper = await mountSuspended(AddToFavorites, {
        props: defaultProps,
      });

      const button = wrapper.find("button");
      await button.trigger("click");

      expect(mockMediasStore.addOrUpdateMedia).toHaveBeenCalledWith(1, {
        isFavorite: true,
        statusId: 1,
        mediaType: "movie",
        title: "Test Movie",
        poster: "/test-poster.jpg",
        tmdbId: 123,
      });

      expect(mockMediasStore.fetchUserMedias).toHaveBeenCalledWith(1);
    });

    it("devrait supprimer des favoris quand c'est déjà un favori", async () => {
      mockMediasStore.getFavorites = [
        { tmdbId: 123, mediaId: 456, isFavorite: true },
      ];

      const wrapper = await mountSuspended(AddToFavorites, {
        props: defaultProps,
      });

      const button = wrapper.find("button");
      await button.trigger("click");

      expect(mockMediasStore.deleteMedia).toHaveBeenCalledWith(
        1,
        456,
        "favorite"
      );
      expect(mockMediasStore.fetchUserMedias).toHaveBeenCalledWith(1);
    });

    it("ne devrait rien faire si l'utilisateur n'est pas connecté", async () => {
      mockUsersStore.user = null;

      const wrapper = await mountSuspended(AddToFavorites, {
        props: defaultProps,
      });

      const button = wrapper.find("button");
      await button.trigger("click");

      expect(mockMediasStore.addOrUpdateMedia).not.toHaveBeenCalled();
      expect(mockMediasStore.deleteMedia).not.toHaveBeenCalled();
    });
  });

  describe("Différents types de médias", () => {
    it("devrait fonctionner avec des séries", async () => {
      const seriesProps = {
        id: "456",
        type: "series",
        title: "Test Series",
        poster: "/test-series.jpg",
        statusId: 2,
      };

      mockMediasStore.getFavorites = [];

      const wrapper = await mountSuspended(AddToFavorites, {
        props: seriesProps,
      });

      const button = wrapper.find("button");
      await button.trigger("click");

      expect(mockMediasStore.addOrUpdateMedia).toHaveBeenCalledWith(1, {
        isFavorite: true,
        statusId: 2,
        mediaType: "series",
        title: "Test Series",
        poster: "/test-series.jpg",
        tmdbId: Number(seriesProps.id),
      });
    });

    it("devrait gérer les IDs de type string", async () => {
      const props = {
        ...defaultProps,
        id: "789",
      };

      mockMediasStore.getFavorites = [];

      const wrapper = await mountSuspended(AddToFavorites, {
        props,
      });

      const button = wrapper.find("button");
      await button.trigger("click");

      expect(mockMediasStore.addOrUpdateMedia).toHaveBeenCalledWith(
        1,
        expect.objectContaining({
          tmdbId: 789,
        })
      );
    });
  });

  describe("Gestion des erreurs", () => {
    it("devrait gérer les erreurs lors de l'ajout aux favoris", async () => {
      mockMediasStore.getFavorites = [];
      mockMediasStore.addOrUpdateMedia = vi
        .fn()
        .mockRejectedValue(new Error("Erreur API"));

      const consoleSpy = vi
        .spyOn(console, "error")
        .mockImplementation(() => {});

      const wrapper = await mountSuspended(AddToFavorites, {
        props: defaultProps,
      });

      const button = wrapper.find("button");
      await button.trigger("click");

      expect(consoleSpy).toHaveBeenCalledWith(
        "Erreur lors du changement de favori :",
        expect.any(Error)
      );

      consoleSpy.mockRestore();
    });
  });
});
