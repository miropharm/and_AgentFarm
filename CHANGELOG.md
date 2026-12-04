# Changelog

User-facing changes to the Agent Farm Android app, newest first. Each build's release notes on the phone are read from its own heading here.

## 0.2.12 - An answered Notices question leaves your phone (2026-12-04)

- A question an agent left on Notices now leaves your phone within seconds once it is answered, declined, settled by its agent or removed on the computer - in any window - or answered by itself at its deadline. Its "answers itself soon" reminder leaves with it. Until now both stayed on the phone as if the question still waited.
- Other notices (news, reports) stay where they are.
- While the farm is busy, a question's "answers itself soon" reminder and a turn's updated notification no longer get lost: the connection notification is now updated only when what it says changes, so it no longer uses up the share Android allows the app's notifications.
- Needs Agent Farm 4.94.0 or newer on the computer for answered questions to leave; with an older one nothing changes there.
- To try first: answer a Notices question on the computer and watch its notification leave the phone.

## 0.2.11 - A failed turn rings on your phone (2026-12-04)

- When an agent's turn fails on the computer - the engine refused it, a plan limit, an outage - the phone now rings on Notices with the agent's name and the fault in its own words. Until now such a turn came as an ordinary finished turn, on the silent turn channel.
- With Read aloud set to read turns too, it is read in the farm's own words ("developer, error: ..."), and Headset mode listens for your next instruction after it, as after a finished turn.
- The session's next turn takes the failure's place in your notifications, so one session never leaves two behind.
- Needs Agent Farm 4.94.0 or newer on the computer to tell a failed turn apart; with an older one nothing changes.
- To try first: nothing to set up - the next turn that fails on the computer rings here.

## 0.2.10 - The headset button: hear how the farm is, answer it, or start a session, by voice (2026-10-18)

- This is the first build to reach your phone with 0.2.9's headset mode (0.2.9 itself was never delivered): its notes below come with it.
- One press of the headset's button, with Headset mode on: the phone says how the farm is in one sentence - what waits for you, then what is running and for how long - and reads the first question waiting for you, which you answer by voice the same way.
- Two presses: "Which agent?" - say its name, then what it should do. Your words are read back and, unless you say "cancel" within 3 seconds, a new session opens with them, set up like that agent's last launch. The phone then says it is open, or reads the farm's own reason when it did not open; with the farm unreachable, it waits on the phone and goes when the farm answers again.
- A press while something is being read cuts it: the button always does what you just asked.
- Recent sessions on Now no longer stay loading when you scroll to their end before the fresh list arrives, or while the link is down.
- Needs Agent Farm 4.10.0 or newer on the computer for the button; everything else works with 4.3.0 or newer.
- To try first: with Headset mode on and your headset connected, press its button once and listen; then press it twice and start a session by voice.

## 0.2.9 - Headset mode: answer the farm by voice with the phone in your pocket (2026-10-18)

- Headset mode, in Settings: with a headset on, a question is read aloud, a short tone plays and you answer by voice. What you said is read back, and unless you say "cancel" within 3 seconds it goes to the question. Silence sends nothing.
- Also after a finished turn (a second switch under it): when a finished turn is read aloud, say that session's next instruction and it goes to the session the same way.
- The microphone is used only while the mode is on, only through a headset (wired, USB or Bluetooth) and only for the few seconds after the tone; with no headset the mode waits and reads nothing through the loudspeaker. A question whose conversation is on screen is answered there, not by voice.
- An answer said while the farm is unreachable waits on the phone and goes when the farm answers again.
- A new session started from Now opens in its own conversation, and Back returns to Now with its card running.
- A freshly paired phone whose link dropped before its first event no longer misses what came meanwhile.
- The Stop and Share screens show the running turn picked at once.
- Needs Agent Farm 4.3.0 or newer on the computer.
- To try first: turn Headset mode on with your headset connected, let an agent ask you something and answer it by voice.

## 0.2.8 - The app's own Now, conversations and Menu, a link that rests to spare the battery, and your farm's language (2026-10-18)

- The app opens on its own Now: what waits for you (answer a question or a permission right there), what is running, and your recent sessions. The last copy shows at once, then the fresh one; older sessions load as you scroll.
- A session opens in the app's own Conversation: it follows the talk live, keeps a running turn in view and writes to a session the Console hosts. The bar with the session's name, Back and Stop stays above the keyboard.
- The + on Now starts a new session from a sheet, set up like your last launch.
- The Menu lists the farm's pages in their groups, then the phone's own. A page opens under the app's top bar, and a session or Now link on it opens the app's own screen.
- A notification for a question or a finished turn opens its conversation.
- An idle link rests to spare the battery: the farm wakes the phone with a push when a question, a permission or a finished turn arrives, and the link opens again when you bring the app forward.
- The app speaks the language your farm's pages are drawn in (English or Turkish) and changes the moment you change it in Agent Farm; with no farm telling one, it follows the phone.
- Needs Agent Farm 4.3.0 or newer on the computer.
- To try first: answer a waiting question on Now; open a session and write to it; change Agent Farm's language and watch the app follow.

## 0.2.7 - Share pictures, save exports, wake the PC, and get woken by the farm (2026-10-16)

- Share a picture to Agent Farm and pick a running session: it goes to the computer and into the message, so the agent sees it (up to 5 MB). A share can also open a new session with an agent, using the setup that agent last started with.
- An export made on a farm page (Notices, Turns, a conversation, Tasks, Analytics, a workflow, setting sets) is saved on the phone where you choose. The Console's attach button and the imports pick files from the phone.
- When the farm has something for you and the app is not connected, it can wake the app with a push that carries no content; the app then connects and shows it. Needs Google Play services on the phone.
- A sleeping PC can be woken from the phone (Wake-on-LAN) when the phone is on the same network, and the farm opens as soon as it answers.
- A farm whose address changed is found again on your network, with no new pairing. A network that comes back is used at once.
- A notification can stop a running turn. Workflow questions show their options as buttons, and a mission that ends is announced.
- A share made while the farm was unreachable waits up to 6 hours and tells you how it went.
- A farm whose VS Code is closed says so, shows its last state and can open Agent Farm from there.
- The app's frame and an open page follow the phone's light or dark theme live. Alerts follow a notice's importance and the farm's mute.
- The privacy policy is published with the app (PRIVACY.md).
- Some of these need Agent Farm 3.992.0 or newer on the computer.

## 0.2.6 - The speaker buttons on Agent Farm's pages read aloud on the phone (2026-10-07)

- On a page opened on the phone (a conversation, the Console, Notices, Needs You, Now, the wiki), the speaker button now reads with the phone's own voice instead of making the computer speak in another room.
- The text is read the way Agent Farm reads it on the computer: code, links and lists said in words, in the text's own language when the phone has a voice for it, otherwise in your voice language.
- While it reads, the button shows a stop square, and a small player sits above the tab bar: previous paragraph, pause, next paragraph, stop and the speed.
- A phone call or another player pauses the reading; the play button goes on from that paragraph. Leaving the page ends it, and a question from an agent cuts in.
- Needs Agent Farm 3.876.0 or newer on the computer; with an older one the pages work as before.

## 0.2.5 - A shared text meets Agent Farm's remote check, and you can answer it (2026-10-05)

- A text shared into a session now passes the same check as a Telegram message: over today's remote budget, or carrying a command that cannot be undone (like rm -rf or git reset --hard), it is not sent at once, and the screen shows Agent Farm's own reason.
- Send anyway asks for your fingerprint or screen lock, then sends the same text with your yes. A message stopped by both checks is asked about twice, then goes.
- Picking another session or farm after the question starts over, so a yes is never spent on a different session.

## 0.2.4 - Scan the pairing QR code inside the app (2026-10-02)

- The pairing screen has a Scan QR code button: it opens a scanner inside the app, reads the code Agent Farm shows and pairs at once. Not every camera app opens a pairing link, so this is the one way that always works.
- The app asks for no camera permission: the scanner screen is Google's own.
- A phone without Google Play services says so and points to the other way: copy the pairing link in Agent Farm (Toolbox > Services > Agent Farm app) and paste it.

## 0.2.3 - A conversation opens on the phone (2026-10-01)

- Tapping a session in Agent Farm's pages (a Sessions row, a task's run, a chain's next leg) opens that conversation right on the phone instead of on the computer. Back returns to the page you came from.
- Needs Agent Farm 3.777.0 or newer on the computer; an older one answers "not available".

## 0.2.2 - Read aloud and dictation in your language (2026-10-01)

- Reading aloud and dictation are no longer fixed to Turkish: they follow the phone's language.
- Settings > Read aloud > Voice language picks another one; "Phone language" always says which language it is right now.
- If the phone has no voice for that language, Settings says so and how to add one.

## 0.2.1 - The app speaks Agent Farm's language: English (2026-10-01)

- Every word the app shows is now English, like Agent Farm itself: screens, settings, notifications and their buttons, the link status line, pairing messages, the widget and the quick settings tile.
- Reading aloud and dictation still use Turkish, the language you speak to your agents.
- When pairing cannot reach the farm, the message says where to look on the computer: Toolbox > Services > Agent Farm app.

## 0.2.0 - Agent Farm on the phone: pairing, pages, questions, dictation (2026-10-01)

- Pair with Agent Farm on your computer: scan the QR code shown in Agent Farm; the link is encrypted and locked to that computer. When the link drops it reconnects by itself, and what you sent meanwhile is held and delivered.
- Agent Farm's own pages open on the phone (the Now page, sessions, settings); a link on a page opens the next page, Back goes back.
- When an agent asks a question or a permission, a notification arrives and its lock-screen buttons answer it. A question answered on the computer leaves the phone by itself.
- Read aloud: questions, permission requests and (if you choose) a finished turn's summary are read aloud. Settings > Read aloud (off by default).
- Text boxes on the pages get a microphone: speak, and the phone writes it.
- Share text from any app into a running session.
- A home-screen widget and a quick settings tile: connected or not, what waits, what runs; a tap opens the Now page. The widget's microphone lets you speak and pick the session the words go to.
- TalkBack support and a clean layout at the largest font size.
- An optional app lock; locking deletes the data the pages keep on the phone. Settings has a battery optimization row.

## 0.1.0 - First test build (2026-09-30)

- The app's first test build: it shows "Hello, Agent Farm" and its version on launch. The real features (watching sessions, writing to agents, notifications) come in later builds.
- Follows the phone's dark theme.
- New builds install over the one on the phone as an update; there is no need to remove the old one.
