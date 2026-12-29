# Appetize automated testing setup

The `Appetize Android Smoke Test` workflow builds the Android APK, uploads it to Appetize, launches it through the Appetize JavaScript SDK, and saves a screenshot plus the UI hierarchy as a GitHub Actions artifact.

## One-time setup

1. In Appetize, open **Organization → API Tokens** and generate a token with the least-privileged role that permits app uploads (Developer is normally sufficient).
2. In this GitHub repository, open **Settings → Secrets and variables → Actions → New repository secret**.
3. Add:
   - `APPETIZE_API_TOKEN`: the API token from Appetize. Keep it secret; never commit it or paste it into chat.
   - `APPETIZE_PUBLIC_KEY` (optional): the existing Appetize build ID/public key if you want the upload action to update that Appetize app. If omitted, the action creates a new Appetize app/build.
4. Merge this workflow into `main`.
5. Open **Actions → Appetize Android Smoke Test → Run workflow**.

## Results

The workflow publishes an `ARVAN-APPETIZE-TEST-RESULTS` artifact containing:
- `appetize-screen.png`: screenshot captured from the hosted Android device.
- `appetize-ui.json`: UI hierarchy returned by Appetize.
- `summary.md`: smoke-test summary.

The Appetize session is started and controlled by the workflow runner. This is automated CI testing; it does not create a persistent live control channel from ChatGPT to the emulator. A separate authenticated relay service would be required for that, and should not expose an Appetize token or session credential publicly.

## References

- Appetize REST API: https://docs.appetize.io/rest-api
- Appetize JavaScript SDK: https://docs.appetize.io/javascript-sdk
- Appetize touch automation: https://docs.appetize.io/javascript-sdk/automation/touch-interactions
- Appetize GitHub Action: https://github.com/appetizeio/github-action-appetize
