const { test, before, after } = require('node:test');
const assert = require('node:assert/strict');
const { chromium } = require('playwright');
const path = require('node:path');
const { pathToFileURL } = require('node:url');
let browser;
before(async () => { browser = await chromium.launch({headless: true, executablePath: process.env.CHROME_BIN || undefined}); });
after(async () => { if (browser) await browser.close(); });

async function openPage() {
  const page = await browser.newPage({viewport: {width: 1200, height: 900}});
  const errors = [];
  page.on('pageerror', error => errors.push(error.message));
  // Isolate game logic from third-party network access; production uses Tailwind CDN.
  await page.route('https://cdn.tailwindcss.com/**', route => route.fulfill({
    contentType: 'text/javascript',
    body: `document.write('<style>.hidden{display:none!important}#boardWrapper{width:400px;height:400px;position:relative}</style>')`
  }));
  await page.route('https://fonts.googleapis.com/**', route => route.abort());
  await page.route('https://fonts.gstatic.com/**', route => route.abort());
  await page.goto(pathToFileURL(path.resolve('jeux/wall-block.html')).href);
  return {page, errors};
}

test('partie locale : déplacement, mur, annulation et redémarrage', async () => {
  const {page, errors} = await openPage();
  await page.locator('#modePVP').click();
  assert.equal(await page.locator('#p2Name').textContent(), 'Joueur 2');
  assert.match(await page.locator('#turnLabel').textContent(), /Joueur 1/);
  const canvas = page.locator('#boardCanvas');
  const box = await canvas.boundingBox();
  assert.ok(box && box.width > 0 && box.height > 0);
  // Same proportions as the supplied canvas geometry, for cell (7,4).
  const pad = box.width * .06, board = box.width * .88, gap = board * .022;
  const cell = (board - gap * 8) / 9, step = cell + gap;
  await canvas.click({position: {x: pad + 4 * step + cell / 2, y: pad + 7 * step + cell / 2}});
  assert.match(await page.locator('#turnLabel').textContent(), /Joueur 2/);
  assert.equal(await page.locator('#moveCount').textContent(), '1 coups');
  await page.locator('#btnToolWallP2').click();
  await canvas.click({position: {x: pad + 3 * step + cell / 2, y: pad + 3 * step + cell / 2}});
  assert.equal(await page.locator('#moveCount').textContent(), '1 coups');
  assert.match(await page.locator('#turnLabel').textContent(), /Joueur 2/);
  assert.equal(await page.locator('#wallConfirmation').isVisible(), true);
  await page.locator('#btnConfirmWall').click();
  assert.equal(await page.locator('#moveCount').textContent(), '2 coups');
  await page.locator('#btnUndo').click();
  assert.equal(await page.locator('#moveCount').textContent(), '1 coups');
  await page.locator('#btnRestart').click();
  assert.equal(await page.locator('#moveCount').textContent(), '0 coups');
  assert.deepEqual(errors, []);
  await page.close();
});

test('modes, murs et choix des pions', async () => {
  const {page, errors} = await openPage();
  await page.locator('#wallMode10').click();
  assert.match(await page.locator('#p1WallsText').textContent(), /10/);
  await page.locator('#wallModeInf').click();
  assert.equal(await page.locator('#p1WallsText').textContent(), '∞');
  await page.locator('#btnRotate').click();
  assert.equal((await page.locator('#wallOrientBadge').textContent()).trim(), 'VERTICAL');
  await page.locator('#p1EmojiPicker button').nth(1).click();
  assert.equal(await page.locator('#p1Avatar').textContent(), '👑');
  assert.deepEqual(errors, []);
  await page.close();
});

test('menu : chaque jeu s’ouvre et permet de revenir', async () => {
  const page = await browser.newPage();
  const errors = [];
  page.on('pageerror', error => errors.push(error.message));
  await page.route('https://cdn.tailwindcss.com/**', route => route.fulfill({contentType:'text/javascript',body:'document.write("<style>.hidden{display:none!important}#boardWrapper{width:400px;height:400px}</style>")'}));
  await page.route('https://fonts.googleapis.com/**', route => route.abort());
  await page.goto(pathToFileURL(path.resolve('index.html')).href);
  for (const [name, title] of [['Wall Block', 'WALL'], ['Bomb Wall', 'BOMB'], ['Portal Quoridor', 'PORTAL']]) {
    await page.getByRole('link', {name: new RegExp(name, 'i')}).click();
    assert.match(await page.title(), new RegExp(title, 'i'));
    await page.getByRole('link', {name: /Menu des jeux/}).click();
    assert.match(await page.title(), /Wall Games/);
  }
  assert.deepEqual(errors, []);
  await page.close();
});


test('aperçu du mur : annuler, pivoter, invalide et réinitialiser', async () => {
  const {page, errors} = await openPage();
  const canvas = page.locator('#boardCanvas');
  const clickCell = async (r, c) => {
    const box = await canvas.boundingBox();
    const pad = box.width * .06, board = box.width * .88, gap = board * .022;
    const cell = (board - gap * 8) / 9, step = cell + gap;
    await canvas.click({position:{x:pad+c*step+cell/2,y:pad+r*step+cell/2}});
  };
  await page.locator('#modePVP').click();
  await page.locator('#wallMode10').click();
  await page.locator('#btnToolWall').click();
  await clickCell(3,3);
  assert.equal(await page.locator('#moveCount').textContent(), '0 coups');
  assert.match(await page.locator('#p1WallsText').textContent(), /10/);
  await page.locator('#btnCancelWall').click();
  assert.equal(await page.locator('#wallConfirmation').isVisible(), false);
  assert.match(await page.locator('#turnLabel').textContent(), /Joueur 1/);
  await clickCell(3,3);
  await page.locator('#btnRotate').click();
  assert.match(await page.locator('#wallConfirmationText').textContent(), /vertical/);
  await page.locator('#btnConfirmWall').click();
  assert.equal(await page.locator('#moveCount').textContent(), '1 coups');
  assert.match(await page.locator('#p1WallsText').textContent(), /9/);
  await clickCell(3,3);
  assert.equal(await page.locator('#btnConfirmWall').isDisabled(), true);
  assert.match(await page.locator('#wallConfirmationText').textContent(), /invalide/);
  await page.locator('#btnRestart').click();
  assert.equal(await page.locator('#wallConfirmation').isVisible(), false);
  assert.equal(await page.locator('#moveCount').textContent(), '0 coups');
  assert.deepEqual(errors, []);
  await page.close();
});

test('tactile : une sélection demande confirmation sans jouer deux fois', async () => {
  const page = await browser.newPage({viewport:{width:700,height:400}, hasTouch:true, isMobile:true});
  await page.route('https://cdn.tailwindcss.com/**', route => route.fulfill({contentType:'text/javascript',body:'document.write("<style>.hidden{display:none!important}#boardWrapper{width:300px;height:300px;position:relative}</style>")'}));
  await page.route('https://fonts.googleapis.com/**', route => route.abort());
  await page.goto(pathToFileURL(path.resolve('jeux/wall-block.html')).href);
  await page.locator('#modePVP').tap();
  await page.locator('#btnToolWall').tap();
  const canvas = page.locator('#boardCanvas');
  await canvas.tap({position:{x:130,y:130}});
  assert.equal(await page.locator('#moveCount').textContent(), '0 coups');
  assert.equal(await page.locator('#wallConfirmation').isVisible(), true);
  await page.locator('#btnConfirmWall').tap();
  assert.equal(await page.locator('#moveCount').textContent(), '1 coups');
  assert.match(await page.locator('#turnLabel').textContent(), /Joueur 2/);
  await page.close();
});


test('chaque joueur possède ses commandes, seul le joueur actif peut les utiliser', async () => {
  const {page, errors} = await openPage();
  await page.locator('#modePVP').click();
  assert.equal(await page.locator('#btnToolWall').isEnabled(), true);
  assert.equal(await page.locator('#btnToolWallP2').isDisabled(), true);
  const canvas = page.locator('#boardCanvas');
  const box = await canvas.boundingBox();
  const pad = box.width * .06, board = box.width * .88, gap = board * .022;
  const cell = (board - gap * 8) / 9, step = cell + gap;
  await canvas.click({position:{x:pad+4*step+cell/2,y:pad+7*step+cell/2}});
  assert.equal(await page.locator('#btnToolWall').isDisabled(), true);
  assert.equal(await page.locator('#btnToolWallP2').isEnabled(), true);
  await page.locator('#btnToolWallP2').click();
  await page.locator('#btnRotateP2').click();
  assert.equal((await page.locator('#wallOrientBadgeP2').textContent()).trim(), 'VERTICAL');
  await page.locator('#modeAI').click();
  assert.equal(await page.locator('#btnToolWallP2').isDisabled(), true);
  assert.deepEqual(errors, []);
  await page.close();
});
