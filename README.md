# Banana Quiz - CIS046-3

Java Swing quiz using the Banana API. Log in first (default `Ada` / `hello23`, Ada is admin), then you get Play banana quiz, Leaderboard and Settings.

## setup

needs Java 17.

```bat
run.bat
```

or by hand:

```bat
javac --module-path lib -d bin src/module-info.java src/com/bananaquiz/engine/*.java src/com/bananaquiz/peripherals/*.java
copy src\banana1.png bin\
java -p "bin;lib" -m BananaQuiz/com.bananaquiz.peripherals.QuizLoginGUI
```

## files

only what is tracked in git:

```text
banana-quiz/
├── run.bat
├── README.md
├── .gitignore
├── lib/
│   └── flatlaf-3.6.jar
└── src/
    ├── module-info.java
    ├── banana1.png
    └── com/bananaquiz/
        ├── engine/
        │   ├── BananaFetch.java
        │   ├── Board.java
        │   ├── QuizEngine.java
        │   └── Settings.java
        └── peripherals/
            ├── AnimatedBackground.java
            ├── BoardGUI.java
            ├── BoardPanel.java
            ├── ConfettiLayer.java
            ├── FadeImagePanel.java
            ├── FlatButtonUI.java
            ├── LoginData.java
            ├── MenuGUI.java
            ├── QuizGUI.java
            ├── QuizKeyBindings.java
            ├── QuizLoginGUI.java
            ├── RingTimer.java
            ├── RoundedBorder.java
            ├── SettingsGUI.java
            └── Theme.java
```

`lib/flatlaf-3.6.jar` is the only dependency and has to stay next to `bin`
on the module path. player data, sessions and scores live in
`~/.bananaquiz/` at runtime and are not part of the repo.

## notes

- questions come from https://marcconrad.com/uob/banana/api.php?out=csv&base64=yes
- if the api is down the quiz uses the bundled `banana1.png` instead and tags
  the question (offline). that tag can be turned off in Settings
- passwords sit in `~/.bananaquiz/users.txt` hashed (SHA-256 + salt), never as
  plain text
- there's a session token in `~/.bananaquiz/session.cookie` that expires after
  30 mins
- every answer writes itself into `~/.bananaquiz/scores.txt`, so there's no
  save button anymore
- the leaderboard shows everyone the same full list, one row per player
  (their best game), highest score first, with a current column for each
  player's latest run so a game in progress is visible to everyone
- the quiz opens full screen with the leaderboard down the right edge. it
  re-reads scores.txt every 5 seconds so a score saved somewhere else turns
  up without pressing anything, and the Leaderboard window does the same.
  both stop polling when the window closes. you can turn the panel off in
  Settings
- settings are per user in `~/.bananaquiz/settings.txt`: seconds per question
  (10-60), live leaderboard on/off, offline tag on/off. a change only comes
  in from the next quiz
