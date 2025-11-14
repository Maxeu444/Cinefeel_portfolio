import { describe, it, expect, beforeEach, vi } from "vitest";
import { mount } from "@vue/test-utils";
import RegisterPage from "@/pages/register.vue";
import { createVuetify } from "vuetify";
import * as components from "vuetify/components";
import * as directives from "vuetify/directives";
import { useVuelidate } from "@vuelidate/core";
import { useUsersStore } from "@/stores/users";
import { nextTick, ref } from "vue";
import type { ErrorObject } from "@vuelidate/core";

const createMockError = (message: string): ErrorObject => ({
  $message: message,
  $property: "",
  $propertyPath: "",
  $validator: "",
  $params: {},
  $pending: false,
  $response: null,
  $uid: "1",
});

const createMockField = (message = "Error message") => ({
  $errors: [createMockError(message)],
  $touch: vi.fn(),
  $model: "",
  $dirty: false,
  $error: false,
  $silentErrors: [],
  $externalResults: [],
  $pending: false,
  $path: "",
  $uid: "1",
  $validate: vi.fn(),
  $invalid: false,
  $anyDirty: false,
});

vi.mock("@vuelidate/core");
vi.mock("@/stores/users");

// mock du router
const mockRouterPush = vi.fn();
vi.mock("vue-router", () => ({
  useRouter: () => ({
    push: mockRouterPush,
  }),
}));

vi.mock("@/composables/useI18n", () => ({
  useI18n: () => ({
    t: (key: string) => key,
  }),
}));

describe("RegisterPage", () => {
  let wrapper: any;
  let usersStore: any;
  let mockVuelidate: any;
  const vuetify = createVuetify({ components, directives });
  beforeEach(() => {
    vi.clearAllMocks();

    usersStore = {
      register: vi.fn().mockImplementation(async () => {
        return {
          user: {
            firstName: "Test",
            lastName: "User",
            email: "test@example.com",
          },
        };
      }),
      isAuthenticated: true,
      user: null,
      loading: false,
      error: null,
    };

    vi.mocked(useUsersStore).mockReturnValue(usersStore);

    // Création du mock de vuelidate
    mockVuelidate = {
      firstName: createMockField(),
      lastName: createMockField(),
      email: createMockField(),
      password: createMockField(),
      confirmPassword: createMockField(),
      $model: {},
      $dirty: false,
      $error: false,
      $errors: [],
      $silentErrors: [],
      $externalResults: [],
      $pending: false,
      $path: "",
      $uid: "1",
      $validate: vi.fn().mockResolvedValue(true),
      $reset: vi.fn(),
      $touch: vi.fn(),
      $invalid: false,
      $anyDirty: false,
      $commit: vi.fn(),
      $getResultsForChild: vi.fn(),
      $clearExternalResults: vi.fn(),
    };
    vi.mocked(useVuelidate).mockReturnValue(ref(mockVuelidate));

    wrapper = mount(RegisterPage, {
      global: {
        plugins: [vuetify],
        mocks: {
          $t: (key: string) => key,
          useI18n: () => ({
            t: (key: string) => key,
          }),
        },
      },
    });
  });

  it("affiche correctement le formulaire", () => {
    expect(wrapper.find("h1").exists()).toBe(true);
    expect(wrapper.find("form").exists()).toBe(true);
    expect(wrapper.findAllComponents({ name: "VTextField" }).length).toBe(5);
    expect(
      wrapper.findAllComponents({ name: "VBtn" }).length
    ).toBeGreaterThanOrEqual(2);
  });

  describe("Validation du formulaire", () => {
    it("valide les champs requis et n'appelle pas register quand la validation échoue", async () => {
      // Réinitialise et configure le mock pour retourner false
      mockVuelidate.$validate.mockResolvedValueOnce(false);

      await wrapper.vm.submitForm();
      await nextTick();

      expect(mockVuelidate.$validate).toHaveBeenCalled();
      expect(usersStore.register).not.toHaveBeenCalled();
    });
    it("soumet le formulaire quand la validation réussit", async () => {
      // Réinitialise et configure le mock pour retourner true
      mockVuelidate.$validate.mockResolvedValueOnce(true);

      wrapper.vm.formData.firstName = "John";
      wrapper.vm.formData.lastName = "Doe";
      wrapper.vm.formData.email = "john@example.com";
      wrapper.vm.formData.password = "Password123!";
      wrapper.vm.formData.confirmPassword = "Password123!";

      await wrapper.vm.submitForm();
      await nextTick();

      expect(mockVuelidate.$validate).toHaveBeenCalled();
      expect(usersStore.register).toHaveBeenCalledWith({
        firstName: "John",
        lastName: "Doe",
        email: "john@example.com",
        password: "Password123!",
      });
    });
  });
  describe("Interactions avec le store users", () => {
    it("appelle register avec les bonnes données", async () => {
      // Mock validation success
      mockVuelidate.$validate.mockResolvedValueOnce(true);

      // Modification des propriétés individuellement car formData est reactive
      wrapper.vm.formData.firstName = "Test";
      wrapper.vm.formData.lastName = "User";
      wrapper.vm.formData.email = "test@example.com";
      wrapper.vm.formData.password = "Test1234!";
      wrapper.vm.formData.confirmPassword = "Test1234!";

      await nextTick();
      await wrapper.vm.submitForm();

      expect(mockVuelidate.$validate).toHaveBeenCalled();
      expect(usersStore.register).toHaveBeenCalledWith({
        firstName: "Test",
        lastName: "User",
        email: "test@example.com",
        password: "Test1234!",
      });
    });
    it("redirige après une inscription réussie", async () => {
      // Mock validation success
      mockVuelidate.$validate.mockResolvedValueOnce(true);

      wrapper.vm.formData.firstName = "Test";
      wrapper.vm.formData.lastName = "User";
      wrapper.vm.formData.email = "test@example.com";
      wrapper.vm.formData.password = "Test1234!";
      wrapper.vm.formData.confirmPassword = "Test1234!";

      await wrapper.vm.submitForm();
      expect(mockVuelidate.$validate).toHaveBeenCalled();
      expect(usersStore.register).toHaveBeenCalled();
      expect(mockRouterPush).toHaveBeenCalledWith("/");
    });
    it("gère les erreurs lors de l'inscription", async () => {
      // Mock validation success pour que la soumission se fasse
      mockVuelidate.$validate.mockResolvedValueOnce(true);

      usersStore.register.mockRejectedValueOnce(
        new Error("Registration failed")
      );

      wrapper.vm.formData.firstName = "Test";
      wrapper.vm.formData.lastName = "User";
      wrapper.vm.formData.email = "test@example.com";
      wrapper.vm.formData.password = "Test1234!";
      wrapper.vm.formData.confirmPassword = "Test1234!";

      await wrapper.vm.submitForm();

      expect(mockVuelidate.$validate).toHaveBeenCalled();
      expect(usersStore.register).toHaveBeenCalled();
    });
  });
  it("nettoie le formulaire avec clear", async () => {
    wrapper.vm.formData.firstName = "Test";
    wrapper.vm.formData.lastName = "User";
    wrapper.vm.formData.email = "test@example.com";
    wrapper.vm.formData.password = "Test1234!";
    wrapper.vm.formData.confirmPassword = "Test1234!";

    await wrapper.vm.clear();

    expect(wrapper.vm.formData.firstName).toBe("");
    expect(wrapper.vm.formData.lastName).toBe("");
    expect(wrapper.vm.formData.email).toBe("");
    expect(wrapper.vm.formData.password).toBe("");
    expect(wrapper.vm.formData.confirmPassword).toBe("");
    expect(mockVuelidate.$reset).toHaveBeenCalled();
  });
});
