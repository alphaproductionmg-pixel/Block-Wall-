const { test, before, after } = require('node:test');
const assert = require('node:assert/strict');
const { chromium } = require('playwright');
const path = require('node:path');
const { pathToFileURL } = require('node:url');
let browser;
before(async () => { browser = await chromium.launch({headless: true, executablePath: process.env.CHROME_BIN || undefined}); });
after(async () => { if (browser) await browser.close(); });

async function openPage(width, height) {
  const page = await browser.newPage({viewport: {width, height}});
  const errors = [];
  page.on('pageerror', error => errors.push(error.message));
  // The game and layout must still work without the optional CDN and fonts.
  await page.route(/^https?:/, route => route.abort());
  await page.goto(pathToFileURL(path.resolve('index.html')).href);
  return {page, errors};
}

test('paysage mobile : menu, plateau et commandes jouables', async () => {
  const {page, errors} = await openPage(812, 375);
  await page.locator('[data-mode="local2"]').click();
  await page.locator('#boardGrid .cell').nth(67).click();
  assert.match(await page.locator('#notice').textContent(), /Tour de Red Magma/);
  const board = await page.locator('.board-3d-wrap').boundingBox();
  const controls = await page.locator('.controls-pane').boundingBox();
  assert.ok(board.width > 200, 'plateau assez grand');
  assert.ok(board.x >= controls.x + controls.width, 'plateau à droite des commandes');
  await page.locator('#redH').click();
  await page.locator('.wall-slot').nth(27).click();
  assert.match(await page.locator('#notice').textContent(), /Mur prêt/);
  await page.locator('#redActions [data-action="confirm"]').click();
  assert.match(await page.locator('#notice').textContent(), /Tour de Blue Pulse/);
  await page.locator('#btnUndo').click();
  assert.match(await page.locator('#notice').textContent(), /Tour de Red Magma/);
  assert.deepEqual(errors, []);
  await page.close();
});

test('portrait mobile : demander de tourner l’appareil', async () => {
  const {page, errors} = await openPage(375, 812);
  assert.equal(await page.locator('.rotate-prompt').isVisible(), true);
  assert.deepEqual(errors, []);
  await page.close();
});
