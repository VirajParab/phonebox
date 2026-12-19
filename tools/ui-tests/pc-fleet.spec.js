// Multi-PC live dashboard: pcfleet shows every dashboard computer; overview Fleet chip toggles membership.
const { test, expect } = require('@playwright/test');

const PCS = [
  { id: 'mac', name: 'Mac Mini', active: true, dashboard: true, online: true, cpu: 12, ramUsedGb: 8, ramTotalGb: 16 },
  { id: 'linux', name: 'Debian', active: false, dashboard: true, online: true, cpu: 44, ramUsedGb: 4, ramTotalGb: 8 },
  { id: 'spare', name: 'Spare', active: false, dashboard: false, online: false },
];

async function openFleetPage(page, { pcs = PCS } = {}) {
  await page.addInitScript(({ pcs }) => {
    window.__phoneboxKey = 'pb-key-test';
    window.__pcs = structuredClone(pcs);
    window.__selected = [];
    window.__dash = [];
    window.Android = {
      battery: () => '{}', version: () => 'test', haptic() {}, buzz() {}, setBrightness() {}, setVolumeKeys() {}, is24Hour: () => true,
      transport: () => 'wifi',
      pcs: (key) => (key === 'pb-key-test' ? JSON.stringify(window.__pcs) : '[]'),
      fleet: (key) => {
        if (key !== 'pb-key-test') return '{}';
        const o = {};
        for (const p of window.__pcs) {
          if (!p.dashboard) continue;
          o[p.id] = { online: !!p.online, cpu: p.cpu, ramUsedGb: p.ramUsedGb, ramTotalGb: p.ramTotalGb, host: p.name };
        }
        return JSON.stringify(o);
      },
      setDashboardPc: (key, id, on) => {
        if (key !== 'pb-key-test') return false;
        window.__dash.push([id, on]);
        window.__pcs = window.__pcs.map((p) => (p.id === id ? { ...p, dashboard: !!on } : p));
        return true;
      },
      selectPc: (key, id) => { if (key === 'pb-key-test') window.__selected.push(id); },
    };
  }, { pcs });
  await page.goto('/panel/style.css');
  await page.evaluate(() => {
    localStorage.clear();
    localStorage.setItem('pb-demo-config', JSON.stringify({
      night: { enabled: false }, rules: [], shortcuts: [], display: { language: 'en' },
      pages: [{ id: 'fleet', title: 'Fleet', enabled: true, widgets: [
        { id: 'f1', type: 'pcfleet', x: 0, y: 0, w: 12, h: 4, options: { title: 'Fleet' } },
        { id: 'f2', type: 'pcremote', x: 0, y: 4, w: 6, h: 2, options: { title: 'Remote', computer: 'linux' } },
      ] }],
    }));
  });
  await page.goto('/panel/');
  await expect(page.locator('.w-title').first()).toHaveText('Fleet');
}

test('pcfleet shows every dashboard computer with live stats', async ({ page }) => {
  await openFleetPage(page);
  const cards = page.locator('.w-pcfleet .fleet-card');
  await expect(cards).toHaveCount(2);
  await expect(cards.nth(0)).toContainText('Mac Mini');
  await expect(cards.nth(0)).toContainText('12%');
  await expect(cards.nth(1)).toContainText('Debian');
  await expect(cards.nth(1)).toContainText('44%');
  await cards.nth(1).click();
  await expect.poll(() => page.evaluate(() => window.__selected)).toEqual(['linux']);
});

test('pcremote binds to a named computer', async ({ page }) => {
  await openFleetPage(page);
  const remote = page.locator('.w-pcremote .fleet-card');
  await expect(remote).toContainText('Debian');
  await expect(remote).toContainText('44%');
});

test('overview Fleet chip toggles dashboard membership', async ({ page }) => {
  await openFleetPage(page);
  await page.waitForFunction(() => typeof window.openOverview === 'function');
  await page.evaluate(() => window.openOverview());
  await expect(page.locator('#overview')).toBeVisible();
  const wraps = page.locator('#ovPcs .ov-pc-wrap');
  await expect(wraps).toHaveCount(3);
  const spareDash = wraps.nth(2).locator('.ov-pc-dash');
  await expect(spareDash).not.toHaveClass(/\bon\b/);
  await spareDash.click();
  await expect.poll(() => page.evaluate(() => window.__dash)).toEqual([['spare', true]]);
  await expect(spareDash).toHaveClass(/\bon\b/);
});
