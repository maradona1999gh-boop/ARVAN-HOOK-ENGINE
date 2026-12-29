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
let activeSession;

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

  // Appetize requires the iframe source to be set before getClient(selector).
  await page.locator("#appetize").evaluate((frame, id) => {
    frame.src = "https://appetize.io/embed/" + encodeURIComponent(id);
  }, buildId);

  // Load the official SDK directly; do not replace its global window.appetize object.
  await page.addScriptTag({ url: "https://js.appetize.io/embed.js" });
  await page.waitForFunction(
    () => window.appetize && typeof window.appetize.getClient === "function",
    null,
    { timeout: 30000 }
  );

  const result = await page.evaluate(async ({ packageId }) => {
    const client = await window.appetize.getClient("#appetize");
    const session = await client.startSession();
    try {
      await session.launchApp(packageId);
      await new Promise(resolve => setTimeout(resolve, 10000));

      const ui = await session.getUI();
      const shot = await session.screenshot("base64");

      return {
        ui,
        screenshotBase64: shot.data,
        mimeType: shot.mimeType || "image/png",
        app: session.app || null,
        device: session.device || null
      };
    } finally {
      await session.end();
    }
  }, { packageId });

  const uiText = typeof result.ui === "string" ? result.ui : JSON.stringify(result.ui, null, 2);
  await fs.writeFile(path.join(outputDir, "appetize-ui.json"), uiText, "utf8");

  const imageData = result.screenshotBase64.replace(/^data:image\\/\\w+;base64,/, "");
  await fs.writeFile(path.join(outputDir, "appetize-screen.png"), Buffer.from(imageData, "base64"));

  const containsPackage = uiText.includes(packageId);
  const summary = [
    "# ARVAN HOOK ENGINE — Appetize smoke test",
    "",
    `- Build ID: ${buildId}`,
    `- Expected Android package: ${packageId}`,
    `- UI tree returned: ${result.ui != null}`,
    `- Package ID visible in UI tree: ${containsPackage}`,
    "- Screenshot: appetize-screen.png",
    "",
    "This is a launch/screenshot smoke test, not a complete functional or visual QA pass."
  ].join("\\n");
  await fs.writeFile(path.join(outputDir, "summary.md"), summary, "utf8");

  if (!result.ui) throw new Error("Appetize returned an empty UI tree.");
  if (!result.screenshotBase64) throw new Error("Appetize returned an empty screenshot.");
  console.log(summary);
} finally {
  await browser.close();
}
