# Testing evidence - Banana Quiz

Run 1-3 Nov 2026, with the UI-redesign checks added 28 Nov 2026, on Windows
11, Temurin JDK 17.0.20.1. The checks live in
`.agent_workspace/tests/` (not submitted, kept out of src):
`MiniTest.java` for the engine and files, `SessionProbe.java` for window
count, `SizeProbe.java` for window sizes, `LiveBoardProbe.java` for the
leaderboard polling inside the quiz, `SaveFlowProbe.java` which replays
the answer-to-score flow on a copy of the real data, and
`ShotProbe.java` / `WindowShotProbe.java` for the screenshots. Everything
runs with `-Duser.home` pointed at a fake folder so my real accounts and
scores never get touched.

## Build

```
javac -Xlint:all -d bin src/module-info.java src/com/bananaquiz/engine/*.java src/com/bananaquiz/peripherals/*.java
```

Compiles clean on JDK 17, no errors and no warnings (`-Xlint:all` is on,
so a warning would show).

## Headless checks (46/46 passed)

Login / identity:

- default Ada account created on first run, password `hello23` accepted
- wrong password rejected, unknown user rejected
- Ada has role admin, signups get role user
- signup: new user can log in, duplicate name rejected, name with `:` rejected,
  password under 4 chars rejected
- users survive restart (file round trip), Ada stays admin after reload
- session file resolves to the right user, logout deletes it, expired session
  is rejected and the file removed
- legacy 3 column users.txt (written before the role column existed) rewritten
  to 4 columns on first load; Ada still admin, an old user still logs in with
  role user (this is the check for the "old file loses admin" bug)

Leaderboard:

- three scores saved, then a broken line and a line with non-numeric scores
  added to scores.txt by hand; both bad lines get skipped and all three real
  scores still show (check for the "one bad line kills the board" bug)
- higher score ranks first, equal score ranks by fewer tries
- one entry per player: a second, worse game by the same name adds no row and
  doesn't push the best one down; a better game takes the top spot. the file
  still keeps every game (check for bug 18)

Quiz engine:

- live API answered during this run, question and image came back
- offline path tested directly: bundled `banana1.png` loads, flagged offline,
  solution 4
- correct answer scores, wrong one doesn't, timeout (`miss()`) counts a try
  without a point

Settings:

- new user starts at the defaults: 20s, live leaderboard on, offline tag on
- save then reload gives back the same values (file round trip)
- one user's saved values don't show up for another user (per-user lines)
- seconds written outside 10-60 by hand get pulled back into range
- saving the same user again leaves one line per key and doesn't touch other
  users' lines in the shared file

## Window probes

`SessionProbe` starts the login window twice and counts the visible frames:

- with a saved session: 1 window (the menu), login stays hidden
- with no session: 1 window (the login form)

Both have to be 1. This is the check for the "two windows on startup" bug,
where `main()` used to re-show a login frame the constructor had already
disposed.

`SizeProbe` opens all five windows and shows each one first (the native
peer applies maximise and the real layout when you show it, so measuring a
hidden frame gives stale numbers), then checks each one against its own
minimum size and the taskbar-aware usable screen area:

```
screen: 1536x864
login : 340x289 min 340x260 ok covers placed
menu  : 340x344 min 340x300 ok covers placed
set   : 360x300 min 360x300 ok covers placed
board : 480x507 min 480x380 ok covers placed
quiz  : 1550x830 min 620x600 maximised ok covers placed
ALL OK
```

The quiz is the only maximised window so I check that it *covers* the
usable area instead of matching it exactly. Windows hangs its resize
borders 7px off each edge when maximised on purpose, so the frame reports
1550x830 at -7,-7 over a 1536x816 usable area.

`LiveBoardProbe` opens the quiz with the live leaderboard on and checks
the polling for real:

- the poll timer is running when the window opens
- a score written to scores.txt from "outside" shows up in the table after
  one poll interval, nobody pressing refresh
- the timer is still running after that poll
- `stopLive()` really stops it (check for the leaked timer bug, bug 2 below)
- a fresh panel shows the full list, other players' rows included

`SaveFlowProbe` runs the real flow on a copy of my actual `users.txt` and
`scores.txt`: open the board, open the quiz as the logged-in user, answer
one question, then check the score got to scores.txt with no save button,
the live panel reloaded itself, and a fresh board window shows the same
rows. It writes screenshots of the quiz and the leaderboard window, which
I then read back.

## GUI smoke test

`QuizLoginGUI` launched from `bin`, window came up and stayed there 6s
with nothing on the console, then closed. `QuizGUI` the same way, ran for
27s through a live fetch, the image fade-in, the last-5-seconds timer
pulse and a full timeout, stdout and stderr both empty.

The screenshots are captured with `java.awt.Robot` and read back, so I'm
looking at the actual layout instead of trusting the code. That's how I
found the blurry picture and the collapsed picture panel:

- `FadeImagePanel` at 460/500/700px wide rendered to PNG and compared
  against the original 660x360 source. The 700px render went from 28KB of
  soft output to 49KB with crisp strokes after the scaling fix.
- the full screen quiz window at 1550x830: picture panel, digit buttons and
  the live leaderboard all there and the right size
- the menu and settings windows, checking the new Settings button and that
  a saved 45s value comes back preselected in the dropdown
- the leaderboard window and the quiz's live panel as a normal user, both
  showing every player's rows after I dropped the role filter (bug 17)

## Manual checks (do these on camera / before recording)

- wrong password shows the reject dialog
- signup then login with the new account
- logout clears session, restarting the app asks for login again
- "remember me" skips login next start until the 30 min expiry
- restarting while a session is saved shows the menu, not two windows
  (bug fix)
- after answering, the 0-9 buttons go grey during the 1.8s pause (bug fix)
- menu/logout during that pause doesn't freeze or throw (bug fix)
- answer a question, scores.txt grows a line by itself, no save button
  (bug fix)
- let the timer run out, that saves too (bug fix)
- leaderboard shows everyone the full ranked list, window and quiz panel
  (bug fix)
- one entry per player on the board, best game counts (bug fix)
- leaderboard has a back button that returns to the menu (bug fix)
- disconnect wifi mid-quiz: question tagged (offline) and still playable
- quiz window opens maximised, menu/login/leaderboard stay small and centred
- the picture is sharp, not soft (bug fix)
- live leaderboard down the right edge updates on its own while playing
- settings: change seconds per question, start a new quiz, countdown starts
  from the new value
- settings: turn the live leaderboard off, the right hand panel is gone
- settings: turn the offline tag off, an offline question has no (offline)
  label but still plays
- settings screen's back button returns to the menu

## New features this pass

Live leaderboard while playing:

- `BoardPanel` holds the scores table and is shared by the standalone
  leaderboard window and the panel in the quiz, so the row logic only
  exists in one place
- the quiz shows it down the right edge, 330px wide, when the setting is on
- it re-reads `scores.txt` every 5s, so a score saved in another window
  turns up without anyone pressing refresh. it also refreshes straight
  after a save and on each new question
- the poll timer stops on menu and on logout, and `removeNotify()` stops it
  too, so a closed window can't keep ticking (same pattern as bug 2)
- the standalone leaderboard window polls the same way now, so a score
  saved while it's open updates the table by itself

Auto-save:

- I got rid of the save score button; `QuizGUI.autoSave()` writes the
  current score after every answer, right or wrong, and after a timeout,
  then reloads the live panel
- that puts one line per answer in scores.txt, so the board's best-game
  row keeps up as the player improves, and quitting mid-game still leaves
  the last answer on disk
- with no button there's no "already saved this game" state and nothing to
  grey out, so the save handler and the `saved` flag went with it

Settings:

- `Settings` engine class keeps per-user values in
  `~/.bananaquiz/settings.txt`, one `user:key=value` line each, next to the
  other data files
- three options: seconds per question (10/15/20/30/45/60), show the live
  leaderboard, tag questions that loaded offline
- values get clamped to 10-60s on load, so a hand edited file can't make
  the timer silly
- saving rewrites only that user's lines and leaves everyone else's alone
- `SettingsGUI` opens from a new button on the menu and has a back button
- the quiz reads the values when it opens, so a change comes in on the
  next quiz

## Bugs fixed this pass

1. the digit buttons stayed clickable during the pause, so you could get
   free points
2. the 1.8s next-question timer survived menu/logout and fired on a dead
   window
3. save score could be spammed, one row per click in scores.txt
4. admin leaderboard was capped at 10 rows while the docs said "all"
5. one malformed scores.txt line hid every score
6. skipping during a load let two fetches run at once, so the answer could
   belong to a different picture than the one on screen; fetches now hand
   back an immutable result and only the current load commits it
7. menu or logout during a load restarted the countdown on the closed
   window and fetched again forever
8. a load failure left the answer at -1 with the timer still running
9. an old 3 column users.txt set Ada's role to user, so the admin upgrade
   never fired
10. the api response stream was left open on a read error, and the bundled
    image stream was never closed
11. the timer label kept its old value while the next question loaded
12. run.bat kept launching stale classes after a failed compile
13. signup left the typed password in the field
14. windows opened below their own minimum size because the minimum was set
    after pack()
15. the quiz picture was blurry: the 660x360 api image was pre-scaled down
    to 460x250 and then stretched again to fit the panel, so two resamples
    stacked on top of each other. now the full size image is kept and
    scaled once, at paint time, with bilinear interpolation and a quality
    hint
16. the picture panel collapsed to a ~10px sliver with scrollbars when the
    quiz went full screen, because the centre column was wrapped in a
    GridBagLayout with default (zero weight) constraints so it only ever
    got its preferred height
17. the leaderboard showed a normal user only their own rows, so an account
    with no saves said "no scores yet" even though scores were there, and
    nobody else's score ever showed up. everyone gets the same full ranked
    list now, in the window and in the quiz panel, and the # column is the
    real position in that list
18. every saved game added another row, so one player ended up filling the
    leaderboard with their own entries (the same name at rank 1 and rank
    2). the board shows one entry per player now, their best game, while
    scores.txt still keeps every game
19. the score only got to scores.txt if you remembered to press save, and
    only once per game, so closing the window lost the run. every answer
    saves itself now, timeout included, and the live panel reloads straight
    after

## UI redesign checks (28 Nov 2026)

- `MiniTest`: 46/46 still pass after the Javadoc and constructor changes
- `QuizKeyBindingsTest`: 4/4 — number row and numpad 0-9 bound in the
  focused-window input map, the handler receives the right digit, and a
  reinstall replaces the old handler
- `KeyboardProbe`: 4/4 live checks — a digit during loading does nothing,
  a digit after load counts one try, a repeat during the answer pause is
  ignored
- `AnimationProbe`: 9/9 — 200 background ticks stay in bounds, paint at
  0x0 and 800x500 does not throw, both timers stop on removeNotify/empty,
  and two bursts stay inside the 40-particle pool
- `UiShotProbe`: screenshots of login, menu, leaderboard, settings, quiz
  and a confetti frame. Frames are painted straight from the Swing tree
  (`paintAll`) instead of grabbing the screen, so a browser window on top
  cannot replace the capture. `ShotAssertProbe` checks the quiz frame is
  navy and has no browser logo pixel; the frames were also eyeballed for
  contrast and a visible background
- `QuizVisualProbe`: 3/3 — caption is light on the dark background, digit
  panel and live board panel are transparent so the animation shows
  through. This caught two regressions the earlier screenshots missed
- `javadoc -Xdoclint:missing`: 0 warnings; `javac -Xlint:all` clean
- `MiniTest` needs `banana1.png` on the classpath (the harness copies it
  beside the compiled checks). With that resource present the offline
  checks are stable; without it the four offline checks fail even though
  the live API answered
