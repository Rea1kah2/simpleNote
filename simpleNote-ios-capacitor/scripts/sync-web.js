const fs = require('fs');
const path = require('path');

const srcDir = path.resolve(__dirname, '../../simpleNote-ios');
const outDir = path.resolve(__dirname, '../www');
const appIconDst = path.resolve(__dirname, '../ios/App/App/Assets.xcassets/AppIcon.appiconset/AppIcon.png');
const tmpAppIconSrc = '/tmp/almi-icon-1024.png';

const runtimeFiles = [
  'index.html',
  'supabase-config.js',
  'supabase-client.js',
  'app.js',
  'style.css',
  'privacy.html',
  'terms.html',
  'manifest.json',
  'sw.js',
  'icon.svg',
  'icon-192.png',
  'icon-512.png',
  'apple-touch-icon.png',
  'apple-touch-icon-precomposed.png'
];

fs.rmSync(outDir, { recursive: true, force: true });
fs.mkdirSync(outDir, { recursive: true });

let copied = 0;
for (const file of runtimeFiles) {
  const from = path.join(srcDir, file);
  const to = path.join(outDir, file);
  if (fs.existsSync(from)) {
    fs.copyFileSync(from, to);
    copied += 1;
  } else {
    console.warn(`Warning: missing web asset ${from}`);
  }
}

if (fs.existsSync(tmpAppIconSrc)) {
  fs.mkdirSync(path.dirname(appIconDst), { recursive: true });
  fs.copyFileSync(tmpAppIconSrc, appIconDst);
  console.log(`Copied 1024x1024 AppIcon to ${appIconDst}`);
}

console.log(`Synced ${copied} Almi web runtime files to ${outDir}`);
