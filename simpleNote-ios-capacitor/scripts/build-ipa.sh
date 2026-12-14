#!/usr/bin/env bash
set -euo pipefail
REPO_ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
STAGE_DIR="/tmp/almi-build-stage"
ICON_OUT="/tmp/almi-icons"
SWIFT_BIN="/Applications/Xcode.app/Contents/Developer/Toolchains/XcodeDefault.xctoolchain/usr/bin/swift"
MACOS_SDK="/Applications/Xcode.app/Contents/Developer/Platforms/MacOSX.platform/Developer/SDKs/MacOSX.sdk"
XCODEBUILD_BIN="/Applications/Xcode.app/Contents/Developer/usr/bin/xcodebuild"
PLIST_BUDDY="/usr/libexec/PlistBuddy"

rm -rf "$STAGE_DIR" "$ICON_OUT" /tmp/almi-sim-derived /tmp/almi-ipa-derived /tmp/almi-payload
mkdir -p "$STAGE_DIR/simpleNote-ios-capacitor/www" "$ICON_OUT" /tmp/swift-modcache

# 1. Render all Almi PNG icons
"$SWIFT_BIN" -module-cache-path /tmp/swift-modcache -sdk "$MACOS_SDK" \
  "$REPO_ROOT/simpleNote-ios-capacitor/scripts/render-icons.swift" "$ICON_OUT"

# 2. Stage runtime web files + freshly rendered Almi PNG icons into www/
for f in index.html supabase-config.js supabase-client.js app.js style.css privacy.html terms.html manifest.json sw.js icon.svg; do
  cp "$REPO_ROOT/simpleNote-ios/$f" "$STAGE_DIR/simpleNote-ios-capacitor/www/$f"
done
cp "$ICON_OUT/icon-512.png" "$STAGE_DIR/simpleNote-ios-capacitor/www/icon-512.png"
cp "$ICON_OUT/icon-192.png" "$STAGE_DIR/simpleNote-ios-capacitor/www/icon-192.png"
cp "$ICON_OUT/apple-touch-icon.png" "$STAGE_DIR/simpleNote-ios-capacitor/www/apple-touch-icon.png"
cp "$ICON_OUT/apple-touch-icon-precomposed.png" "$STAGE_DIR/simpleNote-ios-capacitor/www/apple-touch-icon-precomposed.png"

# 3. Stage Capacitor iOS Xcode project
cp -R "$REPO_ROOT/simpleNote-ios-capacitor/ios" "$STAGE_DIR/simpleNote-ios-capacitor/ios"

inject_ios_bundle_metadata() {
  local APP_BUNDLE="$1"
  cp "$ICON_OUT/AppIcon60x60@2x.png" "$APP_BUNDLE/AppIcon60x60@2x.png"
  cp "$ICON_OUT/AppIcon60x60@3x.png" "$APP_BUNDLE/AppIcon60x60@3x.png"
  cp "$ICON_OUT/AppIcon76x76@2x~ipad.png" "$APP_BUNDLE/AppIcon76x76@2x~ipad.png"
  cp "$ICON_OUT/AppIcon.png" "$APP_BUNDLE/AppIcon.png"

  "$PLIST_BUDDY" -c "Delete :CFBundleIcons" "$APP_BUNDLE/Info.plist" 2>/dev/null || true
  "$PLIST_BUDDY" -c "Add :CFBundleIcons dict" "$APP_BUNDLE/Info.plist"
  "$PLIST_BUDDY" -c "Add :CFBundleIcons:CFBundlePrimaryIcon dict" "$APP_BUNDLE/Info.plist"
  "$PLIST_BUDDY" -c "Add :CFBundleIcons:CFBundlePrimaryIcon:CFBundleIconFiles array" "$APP_BUNDLE/Info.plist"
  "$PLIST_BUDDY" -c "Add :CFBundleIcons:CFBundlePrimaryIcon:CFBundleIconFiles:0 string AppIcon60x60" "$APP_BUNDLE/Info.plist"
  "$PLIST_BUDDY" -c "Add :CFBundleIcons:CFBundlePrimaryIcon:CFBundleIconFiles:1 string AppIcon" "$APP_BUNDLE/Info.plist"
  "$PLIST_BUDDY" -c "Add :CFBundleIcons:CFBundlePrimaryIcon:UIPrerenderedIcon bool true" "$APP_BUNDLE/Info.plist"

  # Face ID usage description for optional App Lock
  "$PLIST_BUDDY" -c "Delete :NSFaceIDUsageDescription" "$APP_BUNDLE/Info.plist" 2>/dev/null || true
  "$PLIST_BUDDY" -c "Add :NSFaceIDUsageDescription string Gunakan Face ID untuk membuka kunci jurnal keuangan Almi." "$APP_BUNDLE/Info.plist"

  # Custom URL scheme almi:// for OAuth PKCE & Password Recovery deep links
  "$PLIST_BUDDY" -c "Delete :CFBundleURLTypes" "$APP_BUNDLE/Info.plist" 2>/dev/null || true
  "$PLIST_BUDDY" -c "Add :CFBundleURLTypes array" "$APP_BUNDLE/Info.plist"
  "$PLIST_BUDDY" -c "Add :CFBundleURLTypes:0 dict" "$APP_BUNDLE/Info.plist"
  "$PLIST_BUDDY" -c "Add :CFBundleURLTypes:0:CFBundleURLName string com.almi.simplenote" "$APP_BUNDLE/Info.plist"
  "$PLIST_BUDDY" -c "Add :CFBundleURLTypes:0:CFBundleURLSchemes array" "$APP_BUNDLE/Info.plist"
  "$PLIST_BUDDY" -c "Add :CFBundleURLTypes:0:CFBundleURLSchemes:0 string almi" "$APP_BUNDLE/Info.plist"
}

# 4. Build Debug iOS Simulator App (iphonesimulator16.2)
"$XCODEBUILD_BIN" \
  -project "$STAGE_DIR/simpleNote-ios-capacitor/ios/App/App.xcodeproj" \
  -scheme Almi \
  -configuration Debug \
  -sdk iphonesimulator16.2 \
  -derivedDataPath /tmp/almi-sim-derived \
  CODE_SIGNING_ALLOWED=NO \
  CODE_SIGN_IDENTITY="" \
  CODE_SIGNING_REQUIRED=NO \
  build
inject_ios_bundle_metadata "/tmp/almi-sim-derived/Build/Products/Debug-iphonesimulator/Almi.app"

# 5. Build Release iOS Device App (iphoneos16.2) & package Almi-iOS.ipa
"$XCODEBUILD_BIN" \
  -project "$STAGE_DIR/simpleNote-ios-capacitor/ios/App/App.xcodeproj" \
  -scheme Almi \
  -configuration Release \
  -sdk iphoneos16.2 \
  -derivedDataPath /tmp/almi-ipa-derived \
  CODE_SIGNING_ALLOWED=NO \
  CODE_SIGN_IDENTITY="" \
  CODE_SIGNING_REQUIRED=NO \
  AD_HOC_CODE_SIGNING_ALLOWED=YES \
  build
inject_ios_bundle_metadata "/tmp/almi-ipa-derived/Build/Products/Release-iphoneos/Almi.app"

mkdir -p /tmp/almi-payload/Payload
cp -R /tmp/almi-ipa-derived/Build/Products/Release-iphoneos/Almi.app /tmp/almi-payload/Payload/Almi.app
(cd /tmp/almi-payload && /usr/bin/zip -qry /tmp/Almi-iOS.ipa Payload)

if mkdir -p "$REPO_ROOT/simpleNote-ios-capacitor/build" 2>/dev/null && [ -w "$REPO_ROOT/simpleNote-ios-capacitor/build" ]; then
  cp /tmp/Almi-iOS.ipa "$REPO_ROOT/simpleNote-ios-capacitor/build/Almi-iOS.ipa" 2>/dev/null || true
fi
if [ -w "/Users/admin/Documents/JOKI/catat-simpel" ]; then
  cp /tmp/Almi-iOS.ipa "/Users/admin/Documents/JOKI/catat-simpel/Almi-iOS.ipa" 2>/dev/null || true
fi

ls -lh /tmp/Almi-iOS.ipa /tmp/almi-sim-derived/Build/Products/Debug-iphonesimulator/Almi.app
