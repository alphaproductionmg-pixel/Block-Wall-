const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');

// Test the supplied game's actual rule functions without running the UI.
const html = fs.readFileSync('jeux/wall-block.html', 'utf8');
const script = html.match(/<script>\s*([\s\S]*?)<\/script>/)?.[1];
assert.ok(script, 'Le script du jeu doit être présent');
const start = script.indexOf('function isWallBlockingStep(');
const end = script.indexOf('function chooseAIMove(', start);
assert.ok(start >= 0 && end > start, 'Fonctions de règles introuvables');
const context = vm.createContext({});
vm.runInContext(`const GRID_SIZE = 9; let state = {};\n${script.slice(start, end)}`, context);
const run = code => vm.runInContext(code, context);
function setup(pawns, walls = []) {
  context.pawns = pawns.map((p, i) => ({...p, goalRow: i === 0 ? 0 : 8, walls: 10}));
  context.walls = walls;
  run('state = {pawns, walls: new Set(walls), unlimitedWalls: true}')
}
const has = (moves, r, c) => moves.some(p => p.r === r && p.c === c);

test('déplacements initiaux et limites', () => {
  setup([{r:8,c:4},{r:0,c:4}]);
  const moves = run('getValidMoves(0)');
  assert.equal(moves.length, 3);
  assert.ok(has(moves, 7, 4)); assert.ok(!has(moves, 9, 4));
});
test('saut droit et diagonales en cas de blocage', () => {
  setup([{r:4,c:4},{r:3,c:4}]);
  assert.ok(has(run('getValidMoves(0)'), 2, 4));
  setup([{r:4,c:4},{r:3,c:4}], ['H:2:4']);
  const moves = run('getValidMoves(0)');
  assert.ok(!has(moves, 2, 4)); assert.ok(has(moves, 3, 3)); assert.ok(has(moves, 3, 5));
});
test('murs croisés ou superposés interdits', () => {
  setup([{r:8,c:4},{r:0,c:4}], ['H:4:4']);
  assert.equal(run("canPlaceWall('V',4,4)"), false);
  assert.equal(run("canPlaceWall('H',4,5)"), false);
  assert.equal(run("canPlaceWall('H',0,0)"), true);
});
test('un mur ne peut pas enfermer un joueur', () => {
  setup([{r:4,c:4},{r:0,c:4}], ['H:3:3','H:4:4','V:4:3']);
  assert.equal(run("canPlaceWall('V',3,4)"), false);
});
test('chemin vers chaque ligne de victoire', () => {
  setup([{r:8,c:4},{r:0,c:4}]);
  assert.equal(run('shortestPath(8,4,0).dist'), 8);
  assert.equal(run('shortestPath(0,4,8).dist'), 8);
});
