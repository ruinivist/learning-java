# Repository Instructions

## Git & Commits
- Use **lowercase phrasal conventional commits**: `<type>[(scope)]: <lowercase phrasal summary>`
  - Examples: `feat: add arrays and collections mastery suite`, `fix: handle null rows in 2d array diff`, `chore: configure root gitignore`
  - Keep type, optional scope, and description lowercase; use concise imperative/phrasal phrasing; no trailing period.

## Project Structure & Tooling
- Zero-dependency OpenJDK project (`javac` / `java`, no Maven/Gradle).
- Run `./collections-practice/test.sh` (or `./collections-practice/test.sh 01` for a single module) to compile with `-Xlint:all` and execute test suites.
- Exercise stubs throw `TestSuite.todo()` so unimplemented methods report `[TODO]` without aborting the suite; do not implement exercise solutions unless explicitly asked.
