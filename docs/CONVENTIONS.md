# and_AgentFarm — Conventions

Binding on every change in this repo. These are the house rules of `vsc_AgentFarm`
(`docs/CONVENTIONS.md` there, `_REF/agentfarm-dev.md` on the agent side) carried to a
phone: same names, same gates, same record. The human copies are in the vault project
`PRS.MuratVural_DEV_AND.AgentFarm`: `10_Notes/Tasarım İlkeleri.md` (design) and
`10_Notes/A-SOP - Android Otonom Geliştirme ve Test Çalışma Yöntemi - 260930.md`
(the dev/test loop). The two sides never contradict; change one, change the other.

---

## 0. Where things run

Nothing is built, installed or emulated on the user's PC. GitHub Actions builds and runs
the emulator; Firebase Test Lab runs real devices on `[testlab]`; App Distribution
delivers on `[deliver]`. Local work is editing plus the node repo gate. Details: the SOP.
The CI reads the private `vsc_AgentFarm` (real pages, the contract's owner) with the secret `VSC_READ_KEY`, a
read-only deploy key of that repo; `.github/workflows/vsc-access.yml` proves every Monday that it still opens it.
This repo's logs and artifacts are public: nothing of `vsc_AgentFarm` (a file, its code, a commit subject) is
ever printed or uploaded — screenshots and reports only.

## 1. Code architecture

| Layer | Path (`app/src/main/java/com/muvusoft/agentfarm/`) | Rule |
|---|---|---|
| Entry | `MainActivity.kt` | composition and wiring only, never logic |
| Core | `core/` | pure Kotlin: protocol models, state reducers, formatters, verdict functions. No `android.*`, `androidx.*` or other app layer (`test/test_core_purity.js`). Unit-tested on the JVM (`app/src/test`) |
| Network | `net/` | WebSocket client, discovery, reconnect/replay |
| UI | `ui/` | Compose screens: the main work (Now, Conversation, question/permission card, new session, Menu) and the app's own screens (pairing, farms, settings), plus the WebView frame for every other Agent Farm page; `ui/components/` holds each shared component once. A screen only draws: data and actions come from bridge ops |
| Surfaces | `widget/` | home-screen widget and quick settings tile: they draw `core/` texts (the StatusLine), never a second derivation |

- **Size:** target under 300 lines, hard limit 500 (`test/test_file_size.js`). Extract before growing; never append to a file that is already long.
- **Callbacks are passed by name.** A parameter defaulting to a no-op (`{}`) can be left off and nothing notices (vsc X-267, the wiring gate). Use named arguments or an options object past two or three parameters.
- **One verdict, one function.** A screen asks `core/` for a verdict (connection state, who started a session, what "Default" resolves to) and prints it; it never re-derives it from pieces. Two derivations are two answers that will disagree.
- **A screen writes what it draws on the main thread** (`ui/OnMain.kt`, held by `test/test_ui_main.js`). The farm answers on the socket's thread, and only the app's own composition dispatcher hops back to main: the Compose test runs effects unconfined, so there a farm answer recomposed on the socket's thread and J4's card leaving the screen crashed the app (`CalledFromWrongThreadException`, CI 47296563176). A screen's scope is `rememberMainScope()`, a drawn flow is `collectOnMain()`, and an effect that waits on the farm (a suspend call `net/` declares) is `LaunchedOnMain(...)` — never `rememberCoroutineScope()`, `collectAsState()` or a `LaunchedEffect` around such a call.
- **A notification is posted again only when what it says changed** (`core/notify/OnChange.kt`). Android silently drops a package's notification UPDATES past about five a second ("Package enqueue rate is … Shedding", logged at most once in 5 s). The link's status notification was posted on every frame of the farm, so a question's reminder or a turn's update could be dropped (measured in CI 47306129064). A quiet minute posts the status once again, so an update Android dropped is not left standing (CI 47310885449 still shed the status four times). The alert E2E tests each start from a calm second for the same reason.

## 2. Parity with Agent Farm

- **The main work has native screens; everything else is Agent Farm's own page** (the B path, the user's decision of 2026-10-16; design: vault `10_Notes/A-PLN - Telefon Yeniden Tasarımı B Yolu - Yerel Ana Ekranlar ve Kullanıcı Yolculuğu Testleri - 261016`). Now, Conversation, the question/permission card, new session and the Menu are Compose screens; every other page is served by `vsc_AgentFarm/src/remote/` and opens from the Menu in the WebView frame, passing vsc's phone-fit gate. **A native screen only draws:** it reads bridge ops and the live session channel and never re-derives a rule the PC owns, so what doubles is drawing, never logic. A page moves to native only by a decision, one page at a time.
- **No list is ever asked for whole.** A screen shows the phone's last copy at once, then the fresh one, then pages on scroll (20 rows, 30 messages); a reconnect catches up from where it stopped, never reloads. The journeys J8 and J9 check it from the scripted farm's request log.
- **The contract is Agent Farm's.** Its owner is `vsc_AgentFarm/src/remote/contract`; this repo carries the versioned copy in `contract/`, refreshed with `node tools/sync_contract.js` in the same work item as the change. `docs/PROTOKOL-VE-MIMARI.md` describes it; `test/test_contract.js` holds the copy, the owner and the document together.
- **Every phone capability that reads data or triggers an action is an existing bridge op**, called through a `call` frame. A missing one is added in `vsc_AgentFarm` under `_REF/agentfarm-dev.md` (the vsc parity gate) in the same work item. The phone never reaches around the bridge.
- **No new launch door.** Remotely opened pages are the desktop's own doors. A native "new session" (share, voice, widget) uses the Telegram `/new` launch verdict and inherits the last launch (`seedLastLaunch`); `sessions.start` records without inheriting, so it is not used.
- When `net/` lands, a test derives every frame kind and event type from `contract/` and fails on one with no Kotlin model (a rule is measured by reading the source, never by a list in the test).

## 3. Design — the five names, on a phone

The vsc names are kept so one word still carries a whole instruction. A phone has no hover,
so the instrument changes; the principles do not.

| Name | On the phone |
|---|---|
| **DENSITY** | Maximum information, minimum space, minimum taps. A fact the user can see must not cost a navigation. Ask of every element: "can they have this by long-press?" |
| **AFTip** | The shared detail sheet (`ui/components/`): long-press, or an ⓘ, opens a scrollable bottom sheet with the whole text. Anything that is TEXT or could grow into text goes there, never into a truncated label. It **yields to the hand**: any tap outside, Back, or typing closes it, and it never covers the control being pressed. |
| **SHORTHAND** | Short, unambiguous form on the row or chip; the sheet opens with the long form as its first line (`R3` → `Round 3 — …`). Never an abbreviation the user has to learn. |
| **MIRROR** | A chip or selector shows its CURRENT value; its sheet opens with that value, a blank line, then the description — and follows the value when it changes. |
| **ONE SUBJECT** | An object with several detail sheets gives each its own subject; no fact in two of them. |

The rest of the house rules, as they apply here:

- **One look, one file.** Colours (Agent Farm's icon: the green hub, the navy ground, the blue-grey nodes; light and dark), type sizes and spacing live in `core/theme/Tokens.kt`; `ui/theme/AppTheme.kt` reads every slot, `colors.xml` repeats only the window background, and `test/test_theme_tokens.js` holds them together. The farm's web pages get the same values, so a page opened on the phone looks like part of the app: vsc keeps a copy of this file's palette and sizes (`test/phone_tokens.json`, made by `node tools/theme_phone.js --tokens` in `vsc_AgentFarm`, which reads this repo beside it) and builds `media/theme-phone.css` from it; a change here is followed there in the same work item, and vsc's `test_theme_phone.js` fails while the copy differs. Shared pieces (session rows, message blocks, the question card, the composer, skeleton and stale/error states) live once in `ui/components/`.
- **Cockpit, not literature.** Buttons, tabs, chips: 1–3 words. Guidance goes in the sheet.
- **The shape states the arithmetic.** Switch = independent on/off; radio or badge+chip = exactly one; chip = an action. Draw what the code enforces.
- **A selected control stays selected:** fill + border + check mark + `selected` semantics. Never colour alone.
- **"Default" never stands alone.** `Default → sonnet`; the axis travels in the value (`effort: high` chosen here, `effort → low` resolved). An unknown value is shown as itself, never as the first option.
- **A text filter box has ✕ inside it**, Back clears or dismisses, and a live filter keeps focus and caret across recomposition.
- **Time:** every clock through one `core/` helper — short in a row, full with UTC and offset in the sheet. A missing timestamp prints nothing.
- **Copy:** one copy path; the ✓ appears only after the write happened.
- **The app speaks the language its farm's pages are drawn in; English is the main one.** Every word the app shows — screens, TalkBack labels, notifications, `core/` verdict sentences — is written in English first (`res/values/strings.xml`); a translation is a `res/values-<lang>/strings.xml` carrying every translatable word with the same placeholders (Turkish: `values-tr`), and `test/test_shell_strings.js` holds it to the main file (a missing, extra or misshapen word is red). Which language: the farm tells the language it draws its pages in at every `welcome` (`lang`, `agentFarm.language` resolved), so a native screen reads like the farm page beside it; the newest telling wins and a farm repeating itself changes nothing (`core/lang/AppLanguage`), with no farm telling one the phone's own. The language actually drawn is resolved by `AppLanguage.effective` — the told one if the app has words for it, else the phone's first such language, else English — never by Android's resource matching (English is the default resources, not `values-en`, so a phone listing English before Turkish would match Turkish). `MainActivity` applies that one locale as an override configuration and is redrawn when it changes (its state carried across); a notification, a channel's name or the widget built off-screen reads its words through `Context.inAppLanguage()` (`net/AppLocale.kt`). The `core/` verdict sentences go through `core/lang/Words`: the English sentence is the key, `WordsTr.kt` its Turkish, `test/test_core_words.js` holds every key, catalog and `values-<lang>` together. A sentence is a getter, never a `const val` or an object's constructor argument, so it is read in the language of the moment it is shown. **It is a global product:** nothing that depends on language or place — shown words, the read-aloud voice, dictation, date and number formats — is fixed to Turkish or to the developer's machine; it follows the user's choice, else the phone's language. The read-aloud voice and dictation ask one function, `core/speech/VoiceLanguage` (Settings > Read aloud > Voice language; "Phone language" by default). `test/test_shell_strings.js` fails on a Turkish letter in `strings.xml` or in any `app/src/main` literal.
- **The shell's words live in `res/values/strings.xml`** (the default locale): a screen's text, a TalkBack label, a dialog, a notification channel name through `R.string`, never a Kotlin literal; `core/` verdict sentences stay in `core/` (pure, JVM-tested). `test/test_shell_strings.js` holds it, both ways (every name exists, every string is used).
- **TalkBack reads what the eye groups:** a label + detail + switch row is ONE `toggleable` node (`Role.Switch`), a screen title and section titles are `heading()`, a row with a long press names both gestures (`onClickLabel` / `onLongClickLabel`), an icon-only button has a label. The system font scale is honoured (no fixed text heights; the CI shoots `main-font200` at 200%).
- **A backlog code never reaches the user** (`test/test_no_dev_codes.js`). Codes live in comments, commit bodies and backlog records.
- **Making things:** one form per object and every route opens it; the refusal is shown in the form; saving a whole form can remove a field and never removes one it never showed.
- **A wait is an answer.** Connecting, reconnecting, a parked run, a question pending: one shape — kind · reason (the source's own sentence) · since · what clears it.
- **Destructive actions** (kill switch, critical tool calls) take a native confirmation (the "Kritik Komut Kalkanı" in `Tasarım İlkeleri.md`).

## 4. Looking at it

- **Work is done when the user's journey it serves passes** (`docs/test-plan.md`, J1–J10): the journey test does what the user does against the scripted farm, asserts what is ON SCREEN (never internal state), measures taps and milliseconds against the target on the LAN and mobile profiles, shoots every step, and checks from the farm's request log how much was asked for. CI writes `journeys.txt`; the commit body quotes it. A test against a placeholder page proves the plumbing, never the experience — the CI's old farm pages were blank placeholders and nothing caught that the real phone was unusable.
- **A visual change is not done until its step shots were looked at** (emulator job artifacts; SOP section 4) — light and dark, portrait and landscape, font 200%. String and unit tests pass on layouts nobody drew. A visible milestone's shots go to the user (local `docs/Screenshots/` + a Notices line) without being asked. "To be tried on the user's phone" never finishes a work item.
- **Shoot the scene, not the montage:** one capture per state, at its own size.
- **Draw the arity the user actually gets:** empty · one · many · too-many are different layouts; add the smallest first.
- **Light and dark, portrait and landscape**, with the app's English words, the user's own (Turkish) data and a real distribution of states in fixtures.
- **A scene that needs a press presses it** in the UI test; two scenes whose captures are identical are one scene with two labels.
- **When the question is a number, measure it** from the UI tree (bounds from `uiautomator dump` / Compose semantics): clipped text, a name squeezed to zero width, siblings overlapping.
- **Prove the capture:** `screen-state.txt` records the rotation and night mode actually in effect for each shot.
- Screenshots shared with the user go to `docs/Screenshots/` (local only) named `YYYYMMDD-HHMMSS_<build>-<env>-<screen>-<result>.png`.

## 5. Tests and gates

- **Local gate** — `.githooks/pre-commit` runs `node test/run-all.js` (encoding, tracked-file credentials, dev codes, file size, core purity, changelog/version, pipeline shape) and `tools/scan_staged.js` (staged credentials). Seconds, no Android build. Enable per clone: `git config core.hooksPath .githooks`. Never `--no-verify` without the user's say-so.
- **Cloud gate** — every push: the same repo gate, unit tests, emulator instrumentation, the journey tests (`journeys.txt`), screenshots. A journey step past its time target alone does not fail the emulator run (`scripts/ci/timing-only.js`, held by `test/test_timing_only.js`): the CI emulator's own frame floor is in every such step, so it is a warning, the run summary's list and a red line in `journeys.txt` and the test plan — and the journey is still not done. Every other failure (a look, a check, the economy, another test, a crash) fails the run. `[testlab]` real devices at milestones; `[deliver]` to the phone only after the emulator passes (a marker counts only in the commit's title line: the workflow's `markers` job reads that line alone), its release note naming at most three journeys to try.
- **The scripted farm speaks the contract's real shapes.** `tools/fakehost/` answers with the shapes of the contract's real-output examples and `test/test_fake_host.js` holds it to them; a scenario that drifts from what Agent Farm really sends is a test of nothing. The op answers the native screens read (`console.sessions` and its `view: "summary"`, `sessions.read`, `sessions.recent` with `view: "page"`, `needs.list`) are held to the contract's `ops` — the fields the phone reads, with Agent Farm's real answers as examples, which vsc holds to the code that builds them — by `test/test_scripted_farm.js`. Every value comes from the vsc source or a capture, never invented (the fake host once said `running` where the farm says `working`, and a real farm's stop never worked).
- **The journey harness.** `POST /_test/scenario {profile: none|lan|mobile}` redraws the farm (500-session history, a 2,000-message conversation, three Console cards) on that network (every frame delayed 0 / 50 / 300 ms) and empties its log; `POST /_test/turn {id, ask?|permission?, stepMs?}` runs a turn over time with the contract's events; `GET /_test/log` is every call with its rows and bytes, plus the findings (a call past a page) and the live channel's open watches, frames, rows and bytes; a `watch` is answered the way Agent Farm's hub answers it (`tools/fakehost/live.js`, held by `test/test_scripted_farm_live.js`). A journey test (`androidTest/Journey.kt`) times each step against its target, shoots it, checks the log and writes `journeys.txt`, which CI puts in the job summary and the artifact. Each step line also carries the frames Android drew during it and the slowest (`androidTest/Frames.kt`, frame metrics): the emulator's floor, so the app's own share is the step less its frames; it never changes a step's pass or fail.
- **Derive the rule from the source**, never from a list written in the test: a list is right the day it is written and wrong the day the next field is added.
- **A shape assertion is a shape:** compare positions, never a character budget; read files through `test/lib.js`, which normalises CRLF.
- **Prove a guard bites:** break the thing on purpose, see the test fail, restore from your own copy (never `git checkout --`, which restores HEAD and takes uncommitted work with it). Name the mutation in the commit body.
- **A red test nobody can explain is fixed or deleted in the turn it is found** — never carried as a known failure.
- **Fixtures** live in temp directories, never inside `test/`.

## 6. The record — commit, changelog, version

- **Commit title:** `v#.# - <version>: <lowercase summary>` for a release (`[deliver]`), otherwise `v#.# - <lowercase summary> (not released)`. `#.#` is the repo's global commit counter: the last `v#.#` in `git log` + 1; unformatted commits also consume a number. The counter starts at `v1.13`.
- **Commit body:** what changed, file by file; `Verification:` with the local gate figures (`N files / M passed / 0 failed`) and the CI run that proves the rest; `Limit:` for anything not covered; the attribution line. Work is not "done" until that CI run is green and its screenshots were looked at.
- **One job, one commit**, and only your own paths: parallel sessions share the working tree, so `git status` before staging.
- **Version:** `appVersion` in `app/build.gradle.kts` is the release number; `versionName` = `<appVersion>-b<CI run>`, `versionCode` = the CI run. A release bumps `appVersion` and adds `## <version> - <title> (<YYYY-MM-DD>)` to `CHANGELOG.md` — user-facing, in English like the app — and the phone's release notes are read from that entry (`scripts/ci/deliver.sh`). `test/test_changelog.js` holds the two together.
- **Docs travel with the change:** protocol → `docs/PROTOKOL-VE-MIMARI.md`; scenarios and results → `docs/test-plan.md`; conventions → this file and its human copy.

## 7. Encoding and the shell

The constitution's rules apply (`_REF/shell.md`: a payload goes to a file, never inline; never
rewrite a repo file through Windows PowerShell `Get-Content`/`Set-Content`).
`test/test_encoding.js` (ported from vsc) fails on mojibake, stray control characters and a
leading BOM in `.kt .kts .xml .md .yml .sh .js .json .properties`; repair with `--fix`.
