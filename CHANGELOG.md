# Changelog

## 1.15.0

- Target Minecraft 26.4 with Paper API 26.4 build 71 alpha, Java 25 and the checksum-verified Gradle 9.9.4 wrapper. Keep PlaceholderAPI 2.12.3 optional.
- Process menu changes on the following server tick. Check the current menu, player permissions and badge ownership before acting. Respect cancelled clicks and apply the navigation cooldown to both color pages.
- Preserve grants when a color definition is temporarily unavailable. Recheck color permissions for active formatting. Preserve permission-based badge selections while the player is offline.
- Reject invalid save structures and expiry values before writes. Keep the current configuration when a YAML reload fails.
- Validate texture paths and parse bounded Minecraft-Heads responses as JSON. Disable HTTP redirects for API requests.
- Leave overhead names to the server. Remove TextDisplay and ArmorStand entities, the per-tick player scan and the TAB API dependency. Existing `nametag` settings are ignored.
- Keep badge and color placeholders for chat and TAB. Test prefix spacing before and after a badge expires. Handle missing UltraPermissions user data in previews.
- Extend the server tests and CI matrix for 26.4 while keeping the 26.2 and 26.3 checks.

## 1.14.4

- Add Minecraft 26.3 support using the pinned Paper API `26.3.build.253-stable` and retain source compatibility with `26.2.build.110-stable`.
- Create inventory titles through the Adventure component API.
- Add the checksum-verified Gradle 9.1.0 wrapper and reproducible JAR ordering and timestamps.
- Remove the Gradle execution-time project access warning and track the expanded resource version as a task input.
- Add a separate disposable-server test plugin and runner covering startup, menu metadata, custom heads, renderers, permissions, optional integrations, reload, persistence and expiry after a restart.
- Run the compatibility checks in GitHub Actions and generate release notes from the actual release changes.
- Keep author `slyph`, the `com.slyph.cloverbadges` package, `api-version: '1.16'`, HEX support, editable GUI configuration and existing player-data formats.
