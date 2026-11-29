# Walkthrough preparation

Record your own screen and explanation. This is a checklist, not a script to read aloud. Keep the final video between three and four minutes, with four minutes as the hard maximum.

## Before recording

- Run the app and tests yourself using the README.
- Read each of the four source files. Ask for an explanation of anything unclear.
- Use data/demo.txt so the demonstration does not affect personal records.
- Keep the terminal and the relevant code files ready to switch between.
- Have the repository README and roadmap open.

## Order and timing

1. **Problem, about 30 seconds:** explain the practice-tracking problem and your personal connection to baseball.
2. **Live demo, about 60–90 seconds:** add a session, list it, show progress and the weekly range, exit and restart to show persistence, and demonstrate confirmed deletion. Use a short note so typing does not dominate the video.
3. **Code, about 60–90 seconds:** pick two parts you understand. Good options are lastSevenDays in PracticeTracker and the save-before-update workflow in Main/SessionFile. Explain why both boundaries are included and why memory changes only after saving.
4. **Next steps, about 20–30 seconds:** show the roadmap and choose a future feature such as editing or weekly goals.

## Understanding check

Before recording, explain these without reading an answer:

- Why does the weekly start date subtract six days, not seven?
- What happens if the data file is missing? What happens if one line is malformed?
- Why does splitting with a negative limit keep an empty notes field?
- How does the temporary file reduce the risk of losing existing data?
- Why are records saved before tracker.add or replaceSessions runs?
- How is the displayed session number converted into an array-list index?
- What does a copy returned by getSessions protect against?
- What assistance was used during implementation, and which parts have you personally reviewed?

Do not claim work was completed over several weeks when the implementation commits show the actual date. The retained earlier commits show the original planning work.

## After recording

1. Upload to an unlisted/public video link or another host the graders can access.
2. Check playback and access without being signed in to your account.
3. Add the actual link under Demo in the root README and commit it.
4. Enter that link in Ed's video submission field.
5. Enter the public repository URL in Ed's repository field.
6. Review both before submitting them yourself.
