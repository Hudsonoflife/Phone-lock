# PhoneLock

A personal-use Android self-lock app: lock the whole phone for a fixed
duration (default 2 hours), and schedule the next lock for a time tomorrow.

## How it works

- **Lock now**: starts a 2-hour lock and immediately shows a full-screen lock
  activity with a countdown. The app uses Android's screen-pinning
  (`startLockTask`) plus Device Admin so the lock screen can't just be swiped
  away, and re-shows itself after a reboot if the lock hasn't expired yet.
- **Schedule tomorrow**: pick a time on the main screen, tap "Set tomorrow's
  lock time", and `AlarmManager` will trigger the same lock screen at that
  time the next day.
- **Ending early**: holding the "Hold to end early (10s)" button for the full
  10 seconds ends the lock. This is deliberately slow so it isn't an
  accidental tap-to-escape, but it is always there.

## Important limits (by design, for safety)

This is **not** an unremovable lock, on purpose:

1. Android always lets you exit screen pinning by holding **Back + Recents**
   for a few seconds — that's an OS-level gesture this app cannot disable
   without full Device Owner provisioning (which requires wiping the phone
   and setting it up via ADB before any accounts are added — a much heavier,
   riskier setup not included here).
2. You can always remove Device Admin from **Settings → Security → Device
   admin apps**, which immediately ends the lock.
3. Emergency (911) calls always work regardless of what this app does —
   that's enforced by Android itself.

These escape hatches exist so a bug in this app, or a change of mind, can
never actually strand you. If you want it meaningfully harder to quit on a
whim, the honest move is social: give your charging cable or the phone
itself to someone else for the lock window, rather than relying on software
to be inescapable.

## Building the APK (GitHub Actions)

1. Create a new, empty GitHub repo.
2. Push this whole folder to it (`git init && git add -A && git commit -m "init" && git remote add origin <your-repo-url> && git push -u origin main`).
3. GitHub Actions will automatically run the included workflow
   (`.github/workflows/build.yml`) on push, or you can trigger it manually
   from the Actions tab ("Run workflow").
4. When it finishes, open the workflow run and download the
   **PhoneLock-debug-apk** artifact — that's your `app-debug.apk`.

## Installing on your phone

1. Copy the APK to your phone (email it to yourself, use a cloud drive, or
   `adb push`).
2. On your phone, allow "Install unknown apps" for whichever app you used to
   open the file (Settings will prompt you the first time).
3. Open the APK to install, then open PhoneLock and tap **Enable device
   admin** once before using Lock Now.

## Setup checklist inside the app

1. Open PhoneLock → **Enable device admin** → confirm.
2. Test with **Lock now for 2 hours** once, somewhere you don't mind being
   locked out, to see the countdown and confirm the exit button works.
3. Use the time picker + **Set tomorrow's lock time** to schedule the next
   day's lock.
