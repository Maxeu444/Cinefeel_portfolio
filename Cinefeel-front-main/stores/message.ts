export const useMessageStore = defineStore("message", () => {
  const showMessage: Ref<boolean> = ref(false);
  const message: Ref<string | unknown> = ref("");
  let timeout: ReturnType<typeof setTimeout> | null = null;

  const setMessage = (text: string, duration = 2000) => {
    message.value = text;
    showMessage.value = true;

    if (timeout) clearTimeout(timeout);

    timeout = setTimeout(() => {
      showMessage.value = false;
      message.value = "";
    }, duration);
  };

  return {
    showMessage,
    message,
    setMessage,
  };
});
