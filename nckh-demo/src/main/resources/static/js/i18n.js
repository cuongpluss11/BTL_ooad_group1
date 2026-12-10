import english from "./messages-en.js";

export function readPreference(key) {
  try {
    return localStorage.getItem(key);
  } catch {
    return null;
  }
}

export function savePreference(key, value) {
  try {
    localStorage.setItem(key, value);
  } catch {
    /* Preferences still apply for the current page. */
  }
}

const languageKey = "nckh-language";
let language = readPreference(languageKey) === "en" ? "en" : "vi";

export const getLanguage = () => language;
export const getLocale = () => (language === "en" ? "en-GB" : "vi-VN");

export function setLanguage(value) {
  language = value === "en" ? "en" : "vi";
  savePreference(languageKey, language);
}

export function t(message, values) {
  const text = language === "en" && Object.hasOwn(english, message) ? english[message] : message;
  return values ? text.replace(/\{(\w+)\}/g, (placeholder, name) => values[name] ?? placeholder) : text;
}
