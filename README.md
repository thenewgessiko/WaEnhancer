# WaEnhancer — Root & No-Root

[![Release](https://img.shields.io/github/v/release/thenewgessiko/WaEnhancer)](https://github.com/thenewgessiko/WaEnhancer/releases)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue)](LICENSE)
[![LSPatch](https://img.shields.io/badge/LSPatch-1.2-purple)](https://github.com/JingMatrix/LSPatch)

An independent fork of WaEnhancer focused on Root and No-Root compatibility, preserving the original interface and feature implementation.

## Version 1.7.1

Based on [upstream 1.7.1-63808526](https://github.com/Waenhancer-Dev/WaEnhancer/tree/1.7.1-63808526) with support for WhatsApp 2.26.49.93. See the [changelog](changelog.txt).

DEV01 passed launch and settings checks on WhatsApp and WhatsApp Business. The framework matrix below includes earlier tests.

## Compatibility

| Framework | WhatsApp | WhatsApp Business |
|---|---|---|
| LSPatch 1.2 Local | Tested | Tested |
| LSPatch 1.2 Integrated | Tested | Tested |
| LSPosed | Not retested | Not retested |
| Vector | Not retested | Not retested |

Tested on Samsung Galaxy A52, Android 14, Xposed API 102.

## Highlights

- No-root support through JingMatrix LSPatch.
- Automatic framework detection.
- Local and Integrated Mode detection.
- Integrated module runtime confirmation.
- Preference synchronization diagnostics.
- Independent update system.
- Improved dashboard stability.
- Original settings interface preserved.

## Installation

Download the appropriate module APK from [Releases](https://github.com/thenewgessiko/WaEnhancer/releases).

### No-Root

1. Back up your chats and module settings.
2. Install JingMatrix LSPatch 1.2.
3. Install WaEnhancer.
4. Configure your target application using Local or Integrated Mode.
5. Open the target application and verify the module status.

Integrated Mode requires updating the embedded module when changing versions.

### Root

Use LSPosed or Vector and enable the module for the intended application. Root environments have not been retested during this fork's development cycle.

## Features

See the [original feature documentation](docs/README.md).

## Support

Report bugs through [GitHub Issues](https://github.com/thenewgessiko/WaEnhancer/issues).

## Disclaimer

This is an unofficial modification. Use at your own risk. Account restrictions or compatibility issues may occur. Root-only features may be unavailable in no-root environments.

This repository distributes the module, not modified WhatsApp APKs.

## Credits

- [Waenhancer-Dev](https://github.com/Waenhancer-Dev/WaEnhancer)
- [JingMatrix](https://github.com/JingMatrix)
- All upstream contributors.

## License

GNU General Public License v3.0. See [LICENSE](LICENSE).
