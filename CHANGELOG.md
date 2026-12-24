# Changelog

All notable changes to DeathsToDiscord are documented here.

## 1.5.2

### Changed

- Updated the Gradle wrapper to `9.9.4`.
- Updated the Paper API to `26.4.1.build.88-beta`.
- Use Paper's bundled Gson instead of an independently pinned version.
- Modernized `/d2d reload` command registration.
- Added automated compatibility tests for Paper 26.2, 26.3, 26.4 and 26.4.1 API dependencies.

### Fixed

- Corrected the historical player-data directory.

## 1.5.1

### Changed

- Updated the Gradle wrapper from `9.8.0` to `9.8.2`.
- Updated Gson from `2.14.0` to `2.15.0`.
- Updated the Paper API from `26.3.build.178-stable` to `26.3.build.244-stable`.

## 1.5.0

### Changed

- Promoted the Paper 26.3 compatibility release line to version `1.5.0`.
- Bumped actions/setup-java from 5 to 6.
- Bumped the Gradle wrapper from `9.7.1` to `9.8.0`.
- Updated the Paper API compile and test runtime target to `26.3.build.178-stable` while retaining `api-version: '26.2'` and Java 25.
- Validated the plugin's scheduler, player discovery, scoreboard, event, Adventure, plugin metadata, world-path, and SnakeYAML API usage against Paper 26.3 beta; no Java source migration or `api-version` bump was required.
- Completed manual Paper 26.3 beta server testing for startup, existing configuration and Discord state reuse, `/d2d reload`, death-triggered updates, ALL/TOP modes, zero-death handling, historical/offline players, restart synchronization, and server logs with no compatibility regressions found.

## 1.4.2

### Changed

- Added Dependabot configuration to check Gradle dependencies, the Gradle wrapper, and GitHub Actions weekly on the `dev` branch.
- Paper API updates are excluded from Dependabot so Paper compatibility changes remain manually controlled.

### Fixed

- Fixed issue #33: webhook validation now accepts only HTTPS Discord webhook endpoints, rejects ordinary Discord/channel and non-Discord URLs, and message creation replaces an existing `wait` query parameter instead of appending a duplicate.
- Fixed issue #34: an explicitly present `max-discord-content-characters` setting with a YAML null value is now rejected instead of being mistaken for an omitted legacy setting and silently defaulted to `1900`.
- Fixed issue #35: unchecked filesystem, scheduler, world, and Paper profile lookup failures during historical-player discovery are now handled as best-effort failures so startup discovery still completes and the initial Discord synchronization can proceed.

### Dependencies
- Update `actions/setup-java` to `5`
- Update `com.google.code.gson:gson` to `2.14.0`
- Update `actions/checkout` to `7`
- Update `org.junit.platform:junit-platform-launcher` to `6.1.3`
- Update `org.junit.jupiter:junit-jupiter` to `6.1.3`
- Update `gradle-wrapper` to `9.7.1`
- Update `gradle/actions` to `6`
- Update `actions/upload-artifact` to `7`
- Update `io.papermc.paper:paper-api` to `26.2.build.121-stable`

## 1.4.1

### Fixed

- Fixed issue #7: deaths that occur while a Discord update is in flight now trigger one fresh follow-up update instead of being missed.
- Fixed issue #8: historical-player discovery is cached, filesystem work and leaderboard formatting run asynchronously, and Bukkit profile/score lookups are spread across bounded tick batches to prevent large player histories from stalling one server tick on every update.
- Fixed issue #9: overlapping updates can no longer create multiple initial Discord leaderboard messages.
- Fixed issue #10: Discord updates are serialized so an older leaderboard snapshot cannot finish after and overwrite a newer snapshot.
- Fixed issue #11: Discord HTTP 429 responses honor the requested retry delay and retry without dropping the pending leaderboard update.
- Fixed issue #12: a deleted Discord leaderboard message is detected and recreated automatically on the next update.
- Fixed issue #15: Discord response payloads are parsed with a JSON parser instead of formatting-sensitive string searches.
- Fixed issue #16: Discord message IDs now live in a dedicated state file, are bound to a non-secret webhook fingerprint, migrate from legacy configuration, and cannot cross webhook reload sessions.
- Fixed issue #17: invalid mode, count, delay, boolean, URL, objective, and Discord content-limit settings now produce clear configuration errors instead of being silently normalized or ignored.
- Fixed issue #18: `/d2d reload` tab completion is no longer shown to senders without `d2d.admin`.
- Fixed issue #19: leaderboard updates now use Discord-native timestamps that render in each viewer's locale and timezone.
- Fixed issue #20: player names are escaped before being placed in Discord Markdown.
- Fixed issue #21: event handling, commands, configuration, player discovery, score collection, message formatting, Discord networking, JSON parsing, request coordination, and persisted state are now separated into focused components.
- Fixed issue #29: transient Discord PATCH failures caused by timeouts, connection errors, HTTP 408 responses, or HTTP 5xx responses now retry with bounded exponential backoff.
- Fixed issue #30: messages whose creation completes while the plugin is being disabled are cleaned up without relying on a new plugin-scheduled task.
- Fixed issue #31: malformed Discord retry delays are capped at five minutes so a single HTTP 429 response cannot stall updates for years.
- Fixed issue #32: Discord message state is written with atomic replacement and a recovery backup to prevent interrupted writes from creating duplicate leaderboard messages.
- Historical-player discovery now merges Bukkit's complete offline-player registry with first-world player-data files so existing scores remain visible when a player's `.dat` file is stored elsewhere.

### Security

- Fixed issue #13: malformed webhook URLs and Discord request failures can no longer expose webhook tokens in logs or administrator-facing errors.
