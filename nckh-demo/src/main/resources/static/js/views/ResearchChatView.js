import { t } from "../i18n.js";
import { fileLink, get, post, requestMultipart } from "../api.js";
import { date, h, icon, modal, state, toast, url } from "../ui.js";

function messageMarkup(message, endpoint) {
  const mine = message.senderId === state.actor?.id;
  const attachment = message.attachment;
  const link = attachment ? fileLink(endpoint + "/" + url(message.id) + "/file") : "";
  const image =
    attachment && ["image/png", "image/jpeg"].includes(attachment.contentType)
      ? '<img class="chat-image" src="' + h(link) + '" alt="' + h(attachment.name) + '" loading="lazy">'
      : "";
  return (
    '<article class="chat-message' +
    (mine ? " chat-message-own" : "") +
    '" data-message-id="' +
    h(message.id) +
    '">' +
    "<header><strong>" +
    h(message.senderName) +
    "</strong><small>" +
    h(date(message.sentAt)) +
    "</small></header>" +
    (message.body ? "<p>" + h(message.body) + "</p>" : "") +
    (attachment
      ? '<div class="chat-attachment">' +
        image +
        '<p class="chat-file-name">' +
        icon("file") +
        h(attachment.name) +
        '</p><div class="chat-file-actions">' +
        '<button type="button" class="button secondary small" data-chat-preview data-type="' +
        h(attachment.contentType) +
        '" data-name="' +
        h(attachment.name) +
        '">' +
        h(t("Xem trước")) +
        "</button>" +
        '<a href="' +
        h(link + "?download=true") +
        '">' +
        h(t("Tải tệp")) +
        "</a></div></div>"
      : "") +
    "</article>"
  );
}

async function openAttachmentPreview(endpoint, button) {
  const { name, type } = button.dataset;
  const messageId = button.closest("[data-message-id]").dataset.messageId;
  const path = endpoint + "/" + url(messageId) + "/file/preview";
  if (type === "application/pdf") {
    modal(
      name,
      () => '<iframe class="chat-preview-frame" src="' + h(fileLink(path)) + '" title="' + h(name) + '"></iframe>'
    );
    return;
  }
  if (type === "image/png" || type === "image/jpeg") {
    modal(name, () => '<img class="chat-image-preview" src="' + h(fileLink(path)) + '" alt="' + h(name) + '">');
    return;
  }
  const preview = await get(path);
  if (!button.isConnected) return;
  modal(
    name,
    () =>
      '<div class="chat-document-preview">' +
      preview.sections
        .map(
          (section) =>
            "<section>" +
            (section.slideNumber == null
              ? ""
              : "<h3>" + h(t("Slide {number}", { number: section.slideNumber })) + "</h3>") +
            "<pre>" +
            h(section.text || t("Tệp không có nội dung chữ để xem trước.")) +
            "</pre></section>"
        )
        .join("") +
      (preview.sections.length ? "" : "<p>" + h(t("Tệp không có nội dung chữ để xem trước.")) + "</p>") +
      (preview.truncated
        ? '<p class="subtle">' + h(t("Bản xem trước chỉ hiển thị phần nội dung đầu tiên.")) + "</p>"
        : "") +
      "</div>"
  );
}

export async function renderResearchChat(endpoint) {
  const messages = await get(endpoint);
  return (
    '<section class="workspace-chat panel" data-chat-endpoint="' +
    h(endpoint) +
    '" aria-labelledby="chat-heading">' +
    '<div class="section-bar"><h2 id="chat-heading">' +
    h(t("Trao đổi đề tài")) +
    "</h2>" +
    '<button type="button" class="button secondary small" data-chat-older' +
    (messages.length < 50 ? " hidden" : "") +
    ">" +
    h(t("Tin nhắn trước")) +
    "</button></div>" +
    '<p class="subtle" data-chat-empty' +
    (messages.length ? " hidden" : "") +
    ">" +
    h(t("Chưa có tin nhắn.")) +
    "</p>" +
    '<div class="chat-log" role="log" aria-labelledby="chat-heading" tabindex="0">' +
    messages.map((message) => messageMarkup(message, endpoint)).join("") +
    "</div>" +
    '<form class="chat-composer"><label for="chat-body">' +
    h(t("Tin nhắn")) +
    "</label>" +
    '<textarea id="chat-body" name="body" rows="2" maxlength="2000"></textarea>' +
    '<div class="chat-upload"><label for="chat-file">' +
    h(t("Đính kèm ảnh hoặc tài liệu · tối đa 10 MB")) +
    "</label>" +
    '<input id="chat-file" name="file" type="file" accept=".png,.jpg,.jpeg,.pdf,.docx,.pptx,.zip">' +
    '<button type="button" class="button secondary small" data-chat-clear hidden>' +
    h(t("Bỏ tệp")) +
    "</button></div>" +
    '<button type="submit" class="button">' +
    h(t("Gửi tin nhắn")) +
    "</button></form>" +
    '<p class="chat-status" role="status"></p></section>'
  );
}

export function bindResearchChat(container) {
  const chat = container.querySelector("[data-chat-endpoint]");
  if (!chat) return;
  const endpoint = chat.dataset.chatEndpoint;
  const log = chat.querySelector(".chat-log");
  const older = chat.querySelector("[data-chat-older]");
  const empty = chat.querySelector("[data-chat-empty]");
  const status = chat.querySelector(".chat-status");
  const form = chat.querySelector("form");
  const input = form.elements.body;
  const fileInput = form.elements.file;
  const send = form.querySelector('button[type="submit"]');
  const clear = form.querySelector("[data-chat-clear]");
  let refreshing;

  log.addEventListener("click", async (event) => {
    const button = event.target.closest("[data-chat-preview]");
    if (!button || button.disabled) return;
    button.disabled = true;
    try {
      await openAttachmentPreview(endpoint, button);
    } catch (error) {
      toast(error.message, true);
    } finally {
      button.disabled = false;
    }
  });

  fileInput.onchange = () => {
    clear.hidden = !fileInput.files.length;
  };
  clear.onclick = () => {
    fileInput.value = "";
    clear.hidden = true;
    fileInput.focus();
  };

  function refreshMessages() {
    refreshing ??= get(endpoint)
      .then((messages) => {
        if (!chat.isConnected) return;
        const last = Number(log.lastElementChild?.dataset.messageId ?? 0);
        const fresh = messages.filter((message) => message.id > last);
        if (!fresh.length) return;
        const nearEnd = log.scrollHeight - log.scrollTop - log.clientHeight < 65;
        if (last && fresh.length === 50) log.replaceChildren();
        log.insertAdjacentHTML("beforeend", fresh.map((message) => messageMarkup(message, endpoint)).join(""));
        if (last === 0 || fresh.length === 50) older.hidden = messages.length < 50;
        empty.hidden = true;
        if (nearEnd) log.scrollTop = log.scrollHeight;
      })
      .finally(() => {
        refreshing = undefined;
      });
    return refreshing;
  }

  older.onclick = async () => {
    const first = log.firstElementChild?.dataset.messageId;
    if (!first) return;
    older.disabled = true;
    try {
      const messages = await get(endpoint + "?before=" + first);
      if (first !== log.firstElementChild?.dataset.messageId) return;
      const height = log.scrollHeight;
      log.insertAdjacentHTML("afterbegin", messages.map((message) => messageMarkup(message, endpoint)).join(""));
      log.scrollTop += log.scrollHeight - height;
      older.hidden = messages.length < 50;
      status.textContent = "";
    } catch (error) {
      status.textContent = error.message;
    } finally {
      older.disabled = false;
    }
  };

  form.onsubmit = async (event) => {
    event.preventDefault();
    const body = input.value.trim();
    const file = fileInput.files[0];
    if (send.disabled) return;
    if (!body && !file) {
      status.textContent = t("Nhập tin nhắn hoặc chọn một tệp.");
      return;
    }
    if (file && (!file.size || file.size > 10 * 1024 * 1024)) {
      status.textContent = t("Tệp phải có nội dung và không vượt quá 10 MB.");
      return;
    }
    send.disabled = true;
    try {
      if (file) await requestMultipart(endpoint, { body }, file);
      else await post(endpoint, { body });
      if (input.value.trim() === body) input.value = "";
      if (file && fileInput.files[0] === file) {
        fileInput.value = "";
        clear.hidden = true;
      }
      status.textContent = "";
      await refreshing?.catch(() => {});
      await refreshMessages();
      log.scrollTop = log.scrollHeight;
    } catch (error) {
      status.textContent = error.message;
    } finally {
      send.disabled = false;
    }
  };

  async function poll() {
    if (!chat.isConnected) return;
    try {
      if (!document.hidden) await refreshMessages();
    } catch (error) {
      if (error.status === 401 || error.status === 403 || error.status === 404) {
        form.hidden = true;
        status.textContent = error.message;
        return;
      }
    }
    setTimeout(poll, 2500);
  }

  log.scrollTop = log.scrollHeight;
  chat.addEventListener("research-chat-notification", () => refreshMessages().catch(() => {}));
  setTimeout(poll, 2500);
}
