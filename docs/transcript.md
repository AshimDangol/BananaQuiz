# Video transcript - CIS046-3 (~10 mins) - Banana Quiz

Hi, I'm [name]. This is my banana quiz, login is Ada / hello23.

## 0:00-1:00 demo

I run run.bat from the repo root, it builds and opens the login. Wrong
password gets rejected, signup makes a hashed user, the session file means
I don't have to log in again next time until it expires, and logout clears
it.

The menu's got Play banana quiz, Leaderboard, Settings and Logout. The
quiz opens full screen, a live banana image comes down from the API with a
missing number in it and I pick 0-9. 20 seconds a question by default,
changeable per user in Settings, along with the live leaderboard and the
offline tag. I can answer by clicking a digit or typing 0-9 on the keyboard;
both go through the same scoring method. Every answer saves itself,
timeouts too, so there's no save button to press anymore. The windows have
a slowly drifting banana background and a right answer throws a short
burst of confetti. While I play there's a leaderboard down the right edge
picking up new scores by itself, and the Leaderboard window does the same.
Everyone sees the whole list, one row per player, best game first.

## 1:00-2:00 architecture + interop

Swing GUI, engine classes underneath, one API over HTTPS, local files in
~/.bananaquiz. There's a diagram in docs/architecture.md. The banana
request is api.php?out=csv&base64=yes, the reply is a base64 image plus
an int after the last comma, I decode it and show it with ImageIO. 6
second timeout, and if that fails I fall back to the bundled banana1.png
and tag the question offline. That's the distributed part of the
architecture: my client runs locally but the puzzle data comes from a
remote API server over HTTPS, and the files only hold login state and
scores. Real request and response samples are in docs/evidence.md.

## 2:00-3:45 version control

Git from day 1, repo's on GitHub as BananaQuiz. Small commits, tags v0.1
to v0.3. Each feature went on its own branch - auth-hashing, gui-events
and so on - merged into master, so the history is one straight line. On
a team we'd use pull requests and review, I just reviewed my own
diffs.

## 3:45-5:30 events

The quiz's buttons are ActionEvents handled in one actionPerformed: the
digit answers, skip, menu, logout. The other windows use small listeners
of their own. The timers are Swing Timers: one every second for the
countdown, a one-shot one for the pause before the next question, a 450ms
status flash, a 150ms pulse for the last 5 seconds, a 35ms one fading the
picture in, and the 5s poll refreshing the leaderboard. Everything on the
event thread. The API fetch is on a SwingWorker so the window doesn't
freeze while it's loading.

## 5:30-7:15 identity

SHA-256 with a per-user salt in users.txt, never plain text. The session
file holds a UUID and a 30 minute expiry, like a cookie. Roles are a
fourth column: Ada's admin, signups are user, and files written before the
column existed default to user. The menu greets you with your role and the
leaderboard shows everyone, but role is never read from a form so you
can't give yourself admin. The weakness is that SHA-256 is a fast hash, a
real app would want bcrypt, and the file permissions are just whatever the
system gives them.

## 7:15-9:15 evaluation

I went with the banana CSV because the image comes back with the answer in
one fetch, no second request. Splitting on the last comma is simple but it
would break if the format ever changed, though the offline fallback covers
me if that happens. File sessions are easy but someone could steal the
file, the expiry at least limits it. If I had more time: bcrypt, a
database, more admin pages.

## 9:15-10:00 close

Everything runs from run.bat, Java 17. The git history shows how it got
here. References are in the comments and the README. Thanks.

Refs: TomatoFull example (Marc Conrad), Banana API docs, stackoverflow
threads, login-form blog, unit slides.
