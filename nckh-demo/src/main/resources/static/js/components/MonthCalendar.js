import { getLocale, t } from "../i18n.js";
import { h, parseDate } from "../ui.js";

const vietnamDay = new Intl.DateTimeFormat("sv-SE", {
  timeZone: "Asia/Ho_Chi_Minh",
  year: "numeric",
  month: "2-digit",
  day: "2-digit"
});

export function monthCalendar(events) {
  const entries = events
    .flatMap(([value, label, kind]) => {
      const when = parseDate(value);
      return when ? [[vietnamDay.format(when), label, kind]] : [];
    })
    .sort(([a], [b]) => a.localeCompare(b));
  return '<month-calendar class="panel" data-events="' + h(JSON.stringify(entries)) + '"></month-calendar>';
}

class MonthCalendar extends HTMLElement {
  connectedCallback() {
    this.events = JSON.parse(this.dataset.events);
    this.today = vietnamDay.format(new Date());
    this.month = new Date(this.today.slice(0, 7) + "-01T00:00:00Z");
    this.innerHTML =
      '<div class="month-heading"><button type="button" aria-label="' +
      h(t("Tháng trước")) +
      '">‹</button><strong aria-live="polite"></strong><button type="button" aria-label="' +
      h(t("Tháng sau")) +
      '">›</button></div><div class="month-body"></div>';
    this.querySelectorAll("button").forEach((button, index) => {
      button.onclick = () => {
        this.month.setUTCMonth(this.month.getUTCMonth() + (index ? 1 : -1));
        this.draw();
      };
    });
    this.draw();
  }

  draw() {
    const format = (day, options) => day.toLocaleDateString(getLocale(), { timeZone: "UTC", ...options });
    this.querySelector("strong").textContent = format(this.month, { month: "long", year: "numeric" });
    const prefix = this.month.toISOString().slice(0, 7);
    const events = this.events.filter(([key]) => key.startsWith(prefix));
    const cells = Array.from(
      { length: 7 },
      (_, i) => "<small>" + h(format(new Date(Date.UTC(2024, 0, 1 + i)), { weekday: "short" })) + "</small>"
    );
    cells.push("<span></span>".repeat((this.month.getUTCDay() + 6) % 7));
    const last = new Date(Date.UTC(this.month.getUTCFullYear(), this.month.getUTCMonth() + 1, 0)).getUTCDate();
    for (let day = 1; day <= last; day++) {
      const key = prefix + "-" + String(day).padStart(2, "0");
      const matches = events.filter(([date]) => date === key);
      const dots = [...new Set(matches.map(([, , kind]) => kind))].map(dot).join("");
      cells.push(
        '<span class="month-day"' +
          (key === this.today ? ' aria-current="date"' : "") +
          ' title="' +
          h(matches.map(([, label]) => label).join(" · ")) +
          '">' +
          day +
          "<i>" +
          dots +
          "</i></span>"
      );
    }
    this.querySelector(".month-body").innerHTML =
      '<div class="month-grid">' +
      cells.join("") +
      '</div><p class="month-today">◎ ' +
      h(t("Hôm nay")) +
      " · " +
      h(format(new Date(this.today + "T00:00:00Z"), { day: "numeric", month: "short" })) +
      "</p>" +
      events
        .map(
          ([key, label, kind]) =>
            '<div class="month-event">' + dot(kind) + "<b>" + key.slice(-2) + "</b> " + h(label) + "</div>"
        )
        .join("");
  }
}

function dot(kind) {
  return '<span aria-hidden="true" class="month-dot ' + h(kind) + '"></span>';
}

customElements.define("month-calendar", MonthCalendar);
