# APK Launchpad

A lightweight GitHub Pages portal for opening cloud-hosted Android app testing sessions.

## How it works

- GitHub stores the static website.
- GitHub Pages hosts the launcher page.
- A cloud Android provider runs the APK and streams the interactive session.
- This repository does not store or execute APK files.

## Publish with GitHub Pages

1. Open **Settings → Pages** in this repository.
2. Under **Build and deployment**, choose **Deploy from a branch**.
3. Select branch **main** and folder **/(root)**, then save.
4. After GitHub publishes the site, open the Pages URL shown in Settings → Pages.

## Providers

- [Genymotion Cloud](https://www.genymotion.com/product-cloud/)
- [Appetize](https://appetize.io/)

Check each provider's current APK size, architecture, Android version, pricing, and session limits before uploading. Provider support and availability can change.

## Important

This is a launchpad, not an Android emulator. APK execution happens on the external provider's infrastructure. No APK upload form, credentials, proxy, tunnel, or network-filter circumvention is included. Only test apps you own or are authorized to use.
