# APK Launchpad

A lightweight GitHub Pages portal for opening cloud-hosted Android app testing sessions.

## How it works

- GitHub stores the static website and deployment workflow.
- GitHub Pages hosts the launcher page.
- A cloud Android provider runs the APK and streams the interactive session.
- This repository does not store or execute APK files.

## Publish with GitHub Pages

1. Open **Settings → Pages** in this repository.
2. Under **Build and deployment**, set **Source** to **GitHub Actions**.
3. The workflow in `.github/workflows/pages.yml` deploys the site automatically whenever changes are pushed to `main`.
4. Open the Pages URL shown in Settings → Pages after the workflow completes.

## Providers

- [Spawndroid](https://app.spawndroid.io/) — check current free-plan limits, file-size limits, and session restrictions.
- [Genymotion Cloud](https://www.genymotion.com/product-cloud/)
- [Appetize](https://appetize.io/)

Check each provider's current APK size, architecture, Android version, pricing, and session limits before uploading. Provider support and availability can change.

## Important

This is a launchpad, not an Android emulator. APK execution happens on the external provider's infrastructure. No APK upload form, credentials, proxy, tunnel, or network-filter circumvention is included. Only test apps you own or are authorized to use.
