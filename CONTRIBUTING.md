# Contributing

## How a change gets in

1. Open an issue first, unless the change is small. A security problem goes through [SECURITY.md](SECURITY.md).
2. Branch from `develop`: `feature/<name>`, `fix/<name>` or `chore/<name>`.
3. Open a pull request against `develop`. It is merged as one commit when the tests pass.

`main` is what people install, so it only takes `develop`, at a release. Nobody pushes to either branch directly.

A release: a pull request to `develop` sets `VERSION`, the version in the `implementation` line of both READMEs, and turns
"Unreleased" in `CHANGELOG.md` into that version. Then a pull request takes `develop` into `main` with a merge commit.
The tag `v<version>` and the GitHub release, with the signed app, are made from that commit automatically.

## Rules

- Java and the Android SDK only, no other dependency. Android 8 is the oldest version it runs on.
- No internet permission, no account, no ads, nothing collected. A change that needs one of these does not fit.
- The app asks for neither camera nor microphone: the phone's own camera app records, the text only lies over it.
- `haze-prompter` is the window and the moving text, `app` is where the texts are kept. What another app could use goes
  into the library.
- Every change in behaviour that a computer can check comes with a test: `./gradlew testDebugUnitTest lintDebug`. Say in
  the pull request on which phone you tried the window itself.
- Texts on the screen and `README.md` are in English and Turkish; change both together.
- Use fictional names, addresses and values in tests and examples.
- Contributions are accepted under the Apache License 2.0, as in `LICENSE`.
