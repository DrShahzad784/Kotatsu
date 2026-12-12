# Building and releasing

This project uses a dedicated release signing key. GitHub Actions builds and signs
tagged releases with that key, so the signing key does not depend on any developer
machine surviving an OS reinstall.

For the release timeline, the 9.4.2 signing incident, and handoff notes, see
[PROJECT_HISTORY.md](PROJECT_HISTORY.md).

**Never commit the real keystore or its passwords.** A public signing key lets anyone
publish a malicious update that Android will accept as genuine.

The build enforces this: `assembleRelease` and `assembleNightly` fail unless release
signing is configured through `keystore.properties` or the `RELEASE_*` environment
variables.

## One-time signing setup

1. Generate a release keystore and keep it outside the repository:

   ```bash
   keytool -genkeypair -v \
     -keystore kotatsu-undo-release.jks \
     -alias kotatsu-undo \
     -keyalg RSA -keysize 4096 -validity 10000 \
     -dname "CN=Kotatsu-Undo, OU=Mobile, O=Kotatsu-Undo, C=PK"
   ```

2. Store the `.jks` file and both passwords in a password manager or another backup
   that survives reinstalling the OS. Losing this key means every installed user must
   uninstall the app before they can install a future release.

3. Add these repository secrets in
   **GitHub → Settings → Secrets and variables → Actions**:

   | Secret | Value |
   |---|---|
   | `RELEASE_KEYSTORE_BASE64` | The keystore encoded as one line of base64 |
   | `RELEASE_STORE_PASSWORD` | Keystore password |
   | `RELEASE_KEY_ALIAS` | `kotatsu-undo` |
   | `RELEASE_KEY_PASSWORD` | Key password |

   Encode the keystore on Linux with:

   ```bash
   base64 -w0 kotatsu-undo-release.jks
   ```

   On macOS use `base64 -i kotatsu-undo-release.jks`.

## Local release build

Create `keystore.properties` in the repository root (copy
`keystore.properties.example`) and point it at the keystore:

```properties
storeFile=/absolute/path/to/kotatsu-undo-release.jks
storePassword=...
keyAlias=kotatsu-undo
keyPassword=...
```

Then build:

```bash
./gradlew assembleRelease
```

`keystore.properties`, `*.jks`, `*.keystore` and `.signing/` are gitignored.

## Publishing a release

1. Bump `versionCode` and `versionName` in `app/build.gradle`.
2. If parser dependency changed, use a **full 40-char commit hash** from
   `kotatsu-parsers-redo` `master` (JitPack), not a short hash.
3. Add release notes as `docs/release-notes/<tag>.md` (used as GitHub release body and in-app changelog).
4. Commit and push `devel`.
5. Create and push a tag:

   ```bash
   git tag v9.4.9-fork
   git push origin v9.4.9-fork
   ```

The **Release** workflow builds all ABI APKs, signs them with the release key,
generates `SHA256SUMS.txt`, and creates or updates the GitHub release for that tag.
If `docs/release-notes/<tag>.md` exists it is used as the release body; otherwise
GitHub generates the notes.

### CI/resource notes (important)
- Preferred method: **GitHub Actions release workflow** (saves local low-resource machine).
- Workflow uses low-resource Gradle flags (`--max-workers=2`, capped JVM memory). Keep this.
- If a CI build fails after parser updates, check for new parser API enums/usages (e.g. `ContentType` additions) and keep `when(...)` exhaustive or add a safe `else` fallback where appropriate.
- Do not commit signing files (`keystore.properties`, `.signing/`, `*.jks`).

## Signature changes and existing users

Android refuses to update an app when the signing certificate changes. If the key is
lost or replaced, users must:

1. Create a backup in **Settings → Backup and restore → Create data backup**.
2. Uninstall the old app.
3. Install the new APK.
4. Restore the backup.

This happened once for the `9.4.2` debug-signed builds. `9.4.3` is the first release
signed with the permanent release key; future releases signed by the workflow will
update normally.

## F-Droid

F-Droid re-signs apps with its own key, so the certificate used for GitHub releases
does not block an F-Droid submission. F-Droid does require the project to build from
a clean checkout with publicly available dependencies. The parser dependency uses
the public JitPack coordinate `com.github.DrShahzad784:kotatsu-parsers-redo:ca36b52d6b42156d9c8e85462fd67eacf29cf4af`, and
`mavenLocal()` is no longer part of the build.
