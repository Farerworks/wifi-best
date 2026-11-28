# Wi-Fi scan throttling

Android limits how often an app may ask for a Wi-Fi scan. Wi-Fi Best works inside these limits
instead of fighting them.

## The limits

| Android version | Foreground app | Background app |
|---|---|---|
| 8.0 / 8.1 (API 26-27) | No fixed limit | Once per 30 minutes |
| 9 and later (API 28+) | 4 calls to `WifiManager.startScan()` in any 2-minute window | Once per 30 minutes |

- A call over the limit returns `false` and no scan runs. The app is not told when the next call
  will be accepted.
- On Android 10 and later the limit can be switched off under
  **Settings > Developer options > Wi-Fi scan throttling**. Android 11+ reports the setting through
  `WifiManager.isScanThrottleEnabled()`; the app reads it and stops counting when throttling is off.
- The system also scans on its own (for example when the Wi-Fi settings screen is open). Every scan,
  whoever started it, ends with the `SCAN_RESULTS_AVAILABLE_ACTION` broadcast, and
  `WifiManager.getScanResults()` returns the latest results.

## What the app does

- `ScanThrottleTracker` counts the app's own `startScan()` calls in a sliding 2-minute window and
  allows at most 4. If the system refuses a call the tracker thought was allowed (the budget was
  used by an earlier run of the app), it treats the window as full from that moment.
- The scan bar shows how many scans are left and, when none are, a countdown until the next one.
  The manual scan button is disabled during the countdown.
- The app never scans on a timer. It scans once when opened with no results, and when the user taps
  the button. It listens for every scan-finished broadcast, so results from system scans show up too.
- When throttled, the last results stay on screen with their age ("3 seconds ago"), taken from the
  newest `ScanResult.timestamp`.

## Why location must be on

Since Android 8.1, `getScanResults()` returns an empty list while the device's location services are
switched off, even when the app holds every permission. The app checks this and shows a notice with
a button to the location settings. The app does not read or store a location.
