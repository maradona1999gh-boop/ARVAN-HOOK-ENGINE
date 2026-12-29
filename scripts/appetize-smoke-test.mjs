import fs from "node:fs/promises";
import path from "node:path";
import { chromium } from "playwright";

const buildId = process.env.APPETIZE_BUILD_ID;
const packageId = process.env.APP_PACKAGE_ID || "com.arvan.hookengine";
const outputDir = path.resolve("test-results");

if (!buildId) {
  throw new Error("APPETIZE_BUILD_ID is missing. Check the Appetize upload step and API token.");
}

await fs.mkdir(outputDir, { recursive: true });

const browser = await chromium.launch({ headless: true, args: ["--no-sandbox"] });
let session;

try {
  const page = await browser.newPage({ viewport: { width: 1280, height: 900 } });
  page.on("console", message => {
    if (message.type() === "error") console.error("[browser]", message.text());
  });
  page.on("pageerror", error => console.error("[pageerror]", error.message));

  await page.setContent(`<!doctype html>
    <html><head><meta charset="utf-8"><title>ARVAN Appetize smoke test</title>
    <style>body{font:16px sans-serif;background:#101426;color:#fff;padding:24px}
    iframe{width:420px;height:860px;border:0;background:#222}</style></head>
    <body><h1>ARVAN HOOK ENGINE — automated smoke test</h1>
    <iframe id="appetize" allow="autoplay; fullscreen"></iframe></body></html>`);

  await page.locator("#appetize").evaluate((frame, id) => {
    frame.src = "https://appetize.io/embed/" + encodeURIComponent(id);
  }, buildId);

  // Load Appetize's documented JavaScript SDK bootstrap.
  await page.addScriptTag({ content: `
    (function () {
      const n = window, i = document, o = i.getElementsByTagName("script")[0], t = i.createElement("script");
      t.src = "https://js.appetize.io/embed.js";
      t.async = 1;
      o.parentNode.insertBefore(t, o);
      const ready = new Promise(resolve => { t.onload = resolve; });
      n.appetize = { getClient: (...args) => ready.then(() => n.appetize.getClient(...args)) };
    })();
  ` });

  await page.waitForFunction(() => window.appetize && typeof window.appetize.getClient === "function", null, { timeout: 30000 });

  const result = await page.evaluate(async ({ packageId }) => {
    const client = await window.appetize.getClient("#appetize");
    const activeSession = await client.startSession();
    window.__arvanAppetizeSession = activeSession;

    await activeSession.launchApp(packageId);
    await new Promise(resolve => setTimeout(resolve, 8000));

    const ui = await activeSession.getUI();
    const shot = await activeSession.screenshot("base64");

    return {
      ui,
      screenshotBase64: shot.data,
      mimeType: shot.mimeType || "image/png",
      app: activeSession.app || null,
      device: activeSession.device || null
    };
  }, { packageId });

  session = true;

  const uiText = typeof result.ui === "string" ? result.ui : JSON.stringify(result.ui, null, 2);
  await fs.writeFile(path.join(outputDir, "appetize-ui.json"), uiText, "utf8");

  const imageData = result.screenshotBase64.replace(/^data:image\/\w+;base64,/, "");
  await fs.writeFile(path.join(outputDir, "appetize-screen.png"), Buffer.from(imageData, "base64"));

  const containsPackage = uiText.includes(packageId);
  const summary = [
    "# ARVAN HOOK ENGINE — Appetize smoke test",
    "",
    `- Build ID: ${buildId}`,
    `- Expected Android package: ${packageId}`,
    `- UI tree returned: ${result.ui != null}`,
    `- Package ID visible in UI tree: ${containsPackage}`,
    `- Screenshot: appetize-screen.png`,
    "",
    "This is a launch/screenshot smoke test, not a complete functional or visual QA pass."
  ].join("\n");
  await fs.writeFile(path.join(outputDir, "summary.md"), summary, "utf8");

  if (!result.ui) throw new Error("Appetize returned an empty UI tree.");
  console.log(summary);
} finally {
  if (session) {
    // Release the hosted device session even if later evidence handling fails.
    await browser.close();
  } else {
    await browser.close();
  }
}
