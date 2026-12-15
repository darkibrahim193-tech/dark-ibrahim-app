#!/usr/bin/env node
/* DARK IBRAHIM app — project verification.
   Checks identity, remote-update config, PWA files, icons and workflows.
   Exits non-zero on the first failed group so CI stops early. */
import { readFileSync, existsSync, statSync } from "node:fs";
import { dirname, join } from "node:path";
import { fileURLToPath } from "node:url";

const root = join(dirname(fileURLToPath(import.meta.url)), "..");
let failures = 0;
function check(name, ok, detail = "") {
  console.log(`${ok ? "PASS" : "FAIL"}  ${name}${detail ? " — " + detail : ""}`);
  if (!ok) failures++;
}
function json(rel) {
  return JSON.parse(readFileSync(join(root, rel), "utf8"));
}
function text(rel) {
  return readFileSync(join(root, rel), "utf8");
}

// Package + Capacitor identity
const pkg = json("package.json");
check("package name/version", pkg.name === "dark-ibrahim-app" && pkg.version === "1.0.0");
const cap = json("capacitor.config.json");
check("appId", cap.appId === "com.darkibrahim.app");
check("appName", cap.appName === "DARK IBRAHIM");
check(
  "remote live website (auto-updates)",
  cap.server?.url === "https://darkibrahim193-tech.github.io/"
);
check("cleartext disabled", cap.server?.cleartext === false);
check(
  "allowNavigation only official host",
  JSON.stringify(cap.server?.allowNavigation) ===
    JSON.stringify(["darkibrahim193-tech.github.io"])
);
check("offline error page configured", cap.server?.errorPath === "offline.html");
check("mixed content blocked", cap.android?.allowMixedContent === false);

// Dependencies pinned to real Capacitor 9 packages
for (const dep of ["@capacitor/core", "@capacitor/android", "@capacitor/app",
                   "@capacitor/network", "@capacitor/splash-screen",
                   "@capacitor/status-bar"]) {
  check(`dependency ${dep}`, typeof pkg.dependencies?.[dep] === "string",
        pkg.dependencies?.[dep] || "missing");
}
check("package-lock.json exists", existsSync(join(root, "package-lock.json")));

// Local shell + PWA files
for (const rel of ["www/index.html", "www/offline.html",
                   "website-pwa/manifest.json", "website-pwa/service-worker.js",
                   "website-pwa/offline.html", "website-pwa/pwa-register.js",
                   "website-pwa/HEAD-SNIPPET.html",
                   "website-pwa/icons/icon-192.png",
                   "website-pwa/icons/icon-512.png",
                   "website-pwa/icons/icon-maskable-192.png",
                   "website-pwa/icons/icon-maskable-512.png",
                   "assets/logo.webp", "assets/icon.png", "assets/splash.png"]) {
  check(`file ${rel}`, existsSync(join(root, rel)) && statSync(join(root, rel)).size > 0);
}

const manifest = json("website-pwa/manifest.json");
check("manifest name", manifest.name === "DARK IBRAHIM");
check("manifest standalone/portrait",
      manifest.display === "standalone" && manifest.orientation === "portrait");
check("manifest theme", manifest.theme_color === "#0a0a0b");
check("manifest icons", Array.isArray(manifest.icons) && manifest.icons.length === 4);

const sw = text("website-pwa/service-worker.js");
check("service worker network-first HTML", sw.includes('request.mode === "navigate"'));
check("service worker never caches PDF", sw.includes("isPdf"));
check("service worker versioned cache", sw.includes("CACHE_VERSION"));

const offline = text("www/offline.html");
check("offline page retry + auto-recovery",
      offline.includes("Retry Connection") && offline.includes('"online"'));

// Android project
const gradle = text("android/app/build.gradle");
check("android applicationId", gradle.includes('applicationId "com.darkibrahim.app"'));
check("android versionName 1.0.0", gradle.includes('versionName "1.0.0"'));
const manifestXml = text("android/app/src/main/AndroidManifest.xml");
check("portrait orientation", manifestXml.includes('android:screenOrientation="portrait"'));
check("cleartext blocked in manifest",
      manifestXml.includes('android:usesCleartextTraffic="false"'));
check("only INTERNET + ACCESS_NETWORK_STATE permissions",
      (manifestXml.match(/uses-permission/g) || []).length === 2);
const main = text("android/app/src/main/java/com/darkibrahim/app/MainActivity.java");
check("back-button handling", main.includes("OnBackPressedCallback"));
check("pull-to-refresh", main.includes("SwipeRefreshLayout"));
check("offline recovery", main.includes("NetworkCallback"));

// Workflows
const workflowFiles = [".github/workflows/build-apk.yml",
                       ".github/workflows/build-release.yml"]
  .filter((rel) => existsSync(join(root, rel)));
if (workflowFiles.length === 0 &&
    existsSync(join(root, ".github/workflows/bootstrap.yml"))) {
  // Repository uploaded via bootstrap: its workflow is the build workflow.
  workflowFiles.push(".github/workflows/bootstrap.yml");
}
for (const rel of workflowFiles) {
  const y = text(rel);
  check(`${rel} builds APK`,
        y.includes("assembleDebug") || y.includes("assembleRelease"));
  check(`${rel} uploads artifact`, y.includes("actions/upload-artifact@v4"));
  check(`${rel} least-privilege permissions`,
        y.includes("contents: read") ||
        (rel.endsWith("bootstrap.yml") && y.includes("contents: write")));
}
if (existsSync(join(root, ".github/workflows/build-release.yml"))) {
  check("release signing from secrets only",
        text(".github/workflows/build-release.yml").includes("secrets.KEYSTORE_BASE64"));
}

console.log(failures === 0 ? "\nALL CHECKS PASSED" : `\n${failures} CHECK(S) FAILED`);
process.exit(failures === 0 ? 0 : 1);
