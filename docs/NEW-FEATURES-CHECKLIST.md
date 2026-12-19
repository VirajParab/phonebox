# New features checklist

Personal build list for PhoneBox extensions discussed for this fork/work:
simultaneous multi-PC control, a talking AI agent with alerts, and a task manager with reminders.

Use `[x]` when done. Security notes are intentional — these features control real machines.

---

## 1. Multi-PC control (Linux + Mac at once) — live dashboard

Today PhoneBox can **pair several computers and switch** between them. Goal: **live stats from several PCs on one screen**.

- [x] Design: one primary panel PC + dashboard set (fan-in of `/api/state`), not switch-only
- [x] Phone-side registry: `dashboard` membership in pairing prefs, health cache, `pcsJson` / `fleetJson`
- [x] Proxy: `X-PhoneBox-Computer` routes allowlisted GETs to a secondary paired agent
- [x] Overview Fleet chip + hold-to-toggle on Computers widget
- [x] `pcfleet` + `pcremote` widgets and **Fleet** page template
- [x] Harden secondary paths: reads only (`/api/state`, `/api/config`, `/api/procs`, `/api/quotas`); no loopback `:8765` exposure
- [ ] Later: fan-out writes (run shortcut / wake) across selected machines with per-PC confirm

---

## 2. Talking AI agent (updates + alerts)

- [ ] Design say-vs-do boundaries: what the agent may speak/notify vs what it may run on a PC
- [ ] Alert/update pipeline: spoken or panel alerts for PC events (sessions, failures, battery, rules)
- [ ] Gate AI actions: allow-listed shortcuts only + explicit confirm before controlling any PC
- [ ] Voice I/O on the phone panel (talk to agent, hear spoken updates)
- [ ] Prompt-injection hardening: untrusted text must not trigger machine control

---

## 3. Task manager + reminders

- [ ] Data model: tasks, due dates, repeats, priorities, optional linked PCs
- [ ] Panel widgets/pages: create, complete, snooze, lists, reminders
- [ ] Wire reminders into PhoneBox notifications + AI spoken alerts
- [ ] Decide storage/sync (local agent vs phone vs multi-PC)
- [ ] Avoid add-ons that copy `config.json` (Wi-Fi / webhook keys) — use push API or a dedicated store

---

## Suggested order

1. ~~Multi-PC live dashboard~~ (done)
2. Task model + panel UI (useful without AI)
3. Alerts/notifications bridge
4. Talking AI (notify-only first, then gated actions)
5. Fan-out control writes across selected PCs

---

## Related docs

- [SECURITY.md](../SECURITY.md) — loopback, Wi-Fi pairing, proxy warning
- [GUIDE.md](GUIDE.md) — widgets, webhooks, browser panel
- [ROADMAP.md](ROADMAP.md) — upstream planned work
- [COMMUNITY-ADDONS.md](COMMUNITY-ADDONS.md) — reminders add-on note about `config.json` copies
