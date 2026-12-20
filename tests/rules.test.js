const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');

const html = fs.readFileSync('index.html', 'utf8');
const script = html.match(/<script>\s*([\s\S]*?)<\/script>/)?.[1];
assert.ok(script, 'Le script du jeu doit être exécutable');
const beforeHandlers = script.split("['blueH','redH'].forEach")[0];
const context = vm.createContext({ document: { getElementById: () => ({}) }, setTimeout });
vm.runInContext(beforeHandlers, context);
function run(code) { return vm.runInContext(code, context); }
function setup(pawns, walls = []) {
  context.pawns = pawns; context.walls = walls;
  run('state = {pawns, walls, count: pawns.length, turn: 0, undo: []}');
}
const has = (moves, r, c) => moves.some(p => p.r === r && p.c === c);

test('déplacements initiaux et limites du plateau', () => {
  setup([{r:8,c:4},{r:0,c:4}]);
  const moves = run('moves(0)');
  assert.equal(moves.length, 3);
  assert.ok(has(moves, 7, 4)); assert.ok(!has(moves, 9, 4));
});
test('saut et diagonales si le saut est bloqué', () => {
  setup([{r:4,c:4},{r:3,c:4}]);
  assert.ok(has(run('moves(0)'), 2, 4));
  setup([{r:4,c:4},{r:3,c:4}], [{r:2,c:4,o:'H'}]);
  const moves = run('moves(0)');
  assert.ok(!has(moves, 2, 4));
  assert.ok(has(moves, 3, 3)); assert.ok(has(moves, 3, 5));
});
test('murs croisés ou superposés interdits', () => {
  setup([{r:8,c:4},{r:0,c:4}], [{r:4,c:4,o:'H'}]);
  assert.equal(run("canPlaceWall({r:4,c:4,o:'V'})"), false);
  assert.equal(run("canPlaceWall({r:4,c:5,o:'H'})"), false);
  assert.equal(run("canPlaceWall({r:0,c:0,o:'H'})"), true);
});
test('un mur ne doit pas enfermer un joueur', () => {
  setup([{r:4,c:4},{r:0,c:4}], [
    {r:3,c:3,o:'H'}, {r:4,c:4,o:'H'}, {r:4,c:3,o:'V'}
  ]);
  assert.equal(run("pathExists(0, {r:3,c:4,o:'V'})"), false);
  assert.equal(run("canPlaceWall({r:3,c:4,o:'V'})"), false);
});
test('chaque joueur possède sa propre ligne de victoire', () => {
  assert.equal(run('goal({r:0,c:4},0)'), true);
  assert.equal(run('goal({r:8,c:4},1)'), true);
  assert.equal(run('goal({r:4,c:8},2)'), true);
  assert.equal(run('goal({r:4,c:0},3)'), true);
});
