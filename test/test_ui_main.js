// A screen writes what it draws on the main thread, whatever resumed the coroutine that writes it. The farm
// answers on the socket's thread; in the app the composition's dispatcher hops back to main, but the Compose
// test runs effects unconfined, so a farm answer there recomposed on the socket's thread and a card leaving the
// screen threw CalledFromWrongThreadException (the J4 journey crashed the app). ui/OnMain.kt holds the three
// doors; this gate holds every screen to them. What "waits on the farm" means is read from net/: the suspend
// functions it declares, never a list written here.
'use strict';
const { read, walk, suite } = require('./lib');

const SRC = 'app/src/main/java/com/muvusoft/agentfarm';
const DOORS = `${SRC}/ui/OnMain.kt`;

const t = suite();

/** Source with comments and string contents blanked (same length, lines kept), so a brace or a call in either
 *  is never read as code and a line number still points at the file. */
function code(src) {
    const blank = s => s.replace(/[^\n]/g, ' ');
    let out = '';
    let i = 0;
    while (i < src.length) {
        const two = src.slice(i, i + 2);
        let end = -1;
        if (two === '//') { end = src.indexOf('\n', i); end = end < 0 ? src.length : end; }
        else if (two === '/*') { end = src.indexOf('*/', i + 2); end = end < 0 ? src.length : end + 2; }
        if (end >= 0) { out += blank(src.slice(i, end)); i = end; continue; }
        if (src[i] === '"') {
            let j = i + 1;
            while (j < src.length && src[j] !== '"' && src[j] !== '\n') { j += src[j] === '\\' ? 2 : 1; }
            out += '"' + blank(src.slice(i + 1, j)) + (src[j] === '"' ? '"' : '');
            i = src[j] === '"' ? j + 1 : j;
            continue;
        }
        out += src[i];
        i++;
    }
    return out;
}

/** The text of the matching bracket pair that opens at `at` (src[at] is the opener). */
function pair(src, at, open, close) {
    let depth = 0;
    for (let i = at; i < src.length; i++) {
        if (src[i] === open) { depth++; } else if (src[i] === close && --depth === 0) { return src.slice(at, i + 1); }
    }
    return src.slice(at);
}

/** Every LaunchedEffect's body: the trailing lambda after its keys. */
function effects(src) {
    const found = [];
    for (const m of src.matchAll(/\bLaunchedEffect\s*\(/g)) {
        const keys = pair(src, m.index + m[0].length - 1, '(', ')');
        const after = m.index + m[0].length - 1 + keys.length;
        const brace = src.slice(after).search(/\S/);
        if (brace >= 0 && src[after + brace] === '{') {
            found.push({ at: src.slice(0, m.index).split('\n').length, body: pair(src, after + brace, '{', '}') });
        }
    }
    return found;
}

/** The calls that wait on the farm, read from net/: suspend extensions of ConnectionManager (manager.x),
 *  suspend members of the screen sources (source.x) and of net objects (Name.x). */
function waits() {
    const res = [];
    for (const f of walk(`${SRC}/net`, ['.kt'])) {
        const src = code(read(f));
        const ext = [...src.matchAll(/\bsuspend\s+fun\s+ConnectionManager\.(\w+)\s*\(/g)].map(m => m[1]);
        if (ext.length) { res.push(new RegExp(`\\bmanager\\.(?:${ext.join('|')})\\s*\\(`)); }
        const members = [...src.matchAll(/\bsuspend\s+fun\s+(\w+)\s*\(/g)].map(m => m[1]);
        if (!members.length) { continue; }
        if (/\bclass\s+\w+Source\b/.test(src)) { res.push(new RegExp(`\\bsource\\.(?:${members.join('|')})\\s*\\(`)); }
        for (const o of src.matchAll(/\bobject\s+(\w+)/g)) { res.push(new RegExp(`\\b${o[1]}\\.(?:${members.join('|')})\\s*\\(`)); }
    }
    return res;
}

// The readers bite.
t.ok(code('val s = "a { b" // c }\n/* d } */ x').indexOf('{') < 0, 'braces in strings and comments are not code');
const sample = code('LaunchedEffect(a, b) {\n  val r = manager.read(f, OP)\n  if (r == null) { return@LaunchedEffect }\n}\nLaunchedEffect(Unit) { delay(1) }');
const found = effects(sample);
t.ok(found.length === 2 && /manager\.read/.test(found[0].body) && !/delay/.test(found[0].body), 'each effect body is read whole and alone');
const WAITS = waits();
t.ok(WAITS.some(re => re.test('manager.read(farmId, OP)')), 'manager.read is read from net/ as waiting on the farm');
t.ok(WAITS.some(re => re.test('manager.request(f, OP)')), 'manager.request is read from net/ as waiting on the farm');
t.ok(WAITS.some(re => re.test('source.run()')), 'a screen source\'s run is read from net/ as waiting on the farm');
t.ok(WAITS.some(re => re.test('ShareSend.send(context, manager, farm, to, shared, gate)')), 'a net object\'s suspend call is read from net/');
t.ok(!WAITS.some(re => re.test('Ops.read(PagesList.serializer(), x)') || re.test('manager.call(farmId, op)')), 'a plain call is not a wait');

const files = walk(SRC, ['.kt']);
t.ok(files.length > 0 && files.includes(DOORS), `${DOORS} is among the sources`);
for (const f of files) {
    if (f === DOORS) { continue; }
    const src = code(read(f));
    t.ok(!/\brememberCoroutineScope\s*\(/.test(src), `${f}: a screen's scope is rememberMainScope(), never rememberCoroutineScope()`);
    t.ok(!/\.collectAsState\s*\(/.test(src), `${f}: a drawn flow is collectOnMain(), never collectAsState()`);
    for (const e of effects(src)) {
        t.ok(!WAITS.some(re => re.test(e.body)), `${f}:${e.at}: an effect that waits on the farm is LaunchedOnMain, never LaunchedEffect`);
    }
}

t.done();
