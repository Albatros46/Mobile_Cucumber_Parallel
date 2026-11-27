# Mobile BDD in Parallel · Cucumber, Appium, Android

[![mobile-bdd](https://github.com/Albatros46/Mobile_Cucumber_Parallel/actions/workflows/mobile-bdd.yml/badge.svg)](https://github.com/Albatros46/Mobile_Cucumber_Parallel/actions/workflows/mobile-bdd.yml)
![Java 21](https://img.shields.io/badge/Java-21-blue)
![Cucumber 8.0](https://img.shields.io/badge/Cucumber-8.0-blue)
![Appium 3.9](https://img.shields.io/badge/Appium-3.9-blue)
![UiAutomator2 8.7](https://img.shields.io/badge/UiAutomator2-8.7-blue)
![Android 13 + 15](https://img.shields.io/badge/Android-13%20%2B%2015-blue)

Cucumber scenarios drive Sauce Labs My Demo App on Android through Appium. Scenarios run in parallel, one per device: each scenario borrows a free device from a pool for its whole lifetime, and the number of parallel threads follows the number of connected devices.

## How parallel devices work

| Component | Job |
| --- | --- |
| DeviceDiscovery / AdbDevices | Devices come from `-Ddevices=udid1,udid2` or from `adb devices`. Only state `device` is kept. `adb` is found via `-Dadb`, then `ANDROID_HOME` or `ANDROID_SDK_ROOT` `platform-tools`, otherwise `PATH`. |
| DevicePool | Blocking borrow with a timeout that names the busy devices. Release is allowed only by the holder, and always runs in a `finally`. Each device gets its own uiautomator2 `systemPort` from 8200, so two sessions never collide on one host. |
| DeviceParallelism | A JUnit Platform `LauncherSessionListener` that sets `cucumber.execution.parallel.config.fixed.parallelism` and `fixed.max-pool-size` to the device count before discovery. An explicit value on the command line wins. |
| Hooks | `@Before` borrows a device, starts the session, and logs `device=<udid> systemPort=<port>` into the scenario. `@After` attaches a screenshot and the page source on failure, quits the session, and releases the device. |
| World + PicoContainer | State per scenario. |

## Scenarios

| Feature | Scenarios |
| --- | --- |
| catalog.feature | The first product shows its name and price. |
| product.feature | The product page shows the product that was opened. Plus raises the quantity. Minus lowers the quantity again. |
| cart.feature | Adding the first product puts it in the cart. Two of the same product make two items. Removing the only product empties the cart. |
| login.feature | A valid user logs in. Scenario Outline "A login that is refused shows a message" with 3 examples: empty user -> "Username is required"; empty password -> "Enter Password"; locked alice@example.com -> "Sorry this user has been locked out." |

11 scenarios. `@smoke` is on 3 of them. Only the first catalog card is used: in My Demo App 2.3.0 any other card crashes the app (defect documented in the Mobile POM Framework repository as MDA-03).

## Unit tests without a device

15 tests, JUnit 5 tag `unit`:

- adb output parsing: header, blank lines, offline/unauthorized, emulator and USB serials, daemon start lines, long format
- distinct systemPorts
- duplicate udids and ports are rejected
- borrow timeout message
- only the holder can release
- 8 threads and 3 devices never share a device
- parallelism follows the device count, with a floor of one
- the launcher listener sets both Cucumber limits

## Results

11 scenarios green, 2 runs in a row, on one Android 15 emulator (about 4.5 min per run).

Control run: with the add-to-cart tap removed, the three cart scenarios failed and the other eight stayed green (11 scenarios: 8 passed, 3 failed); the tap was restored afterwards.

CI runs two devices at the same time as a matrix: Android 13 (API 33, google_apis image) and Android 15 (API 35). Each job has one emulator and its own Cucumber report artifact.

### What the second device found

The first CI run was green on Android 13 but red on Android 15: two scenarios failed with `StaleElementReferenceException`. The cart list was read after it had re-rendered, and the password field re-rendered between lookup and typing. Locally the emulator was fast enough to hide this. The fix is in `BasePage`: size, texts and typing now happen inside one wait that retries on a stale element, and a list is only accepted if the texts actually collected still meet the expected count. After the fix both devices are green.

## Why two CI jobs and not two emulators in one job

Two emulators on one hosted runner compete for KVM, memory, and console ports. One emulator per job is more stable and also shows API-level differences. The pool's thread safety with several devices on one host is proven by the unit tests. Locally, `-Ddevices=a,b` runs scenarios on two devices at once.

## Run it

    npm ci
    scripts\download-apps.ps1
    scripts\create-emulator.ps1 -AvdHome <folder>
    scripts\start-emulator.ps1 -AvdHome <folder>
    set ANDROID_HOME
    npm run appium

`scripts\download-apps.ps1` has a `.sh` equivalent. The download is SHA-256 checked. `npm run appium` binds 127.0.0.1.

    mvn test -DexcludedGroups=unit
    mvn test -Dgroups=unit
    mvn test -DexcludedGroups=unit -Dcucumber.filter.tags=@smoke
    mvn test -DexcludedGroups=unit -Ddevices=emulator-5554,emulator-5556

Reports: `target/cucumber-report.html`, `target/cucumber.json`.

## App and licence

Sauce Labs My Demo App 2.3.0 is a third-party app owned by Sauce Labs. It is not included in this repository and is downloaded from the official release page at test time, for testing purposes only. No licence file is published in its repository, so no redistribution rights are assumed. This project is not affiliated with Sauce Labs. "Sauce Labs" and "My Demo App" are trademarks of Sauce Labs, Inc.; this project is not endorsed or sponsored by Sauce Labs.

When a scenario fails, CI attaches a screenshot and the page source of the app to the Cucumber report artifact (kept 14 days), for test diagnosis only.

The demo login accounts are the public ones shown on the app's own login screen.

## Structure

    src/test/java/com/servet/mobilebdd/
      RunCucumberTest
      device/
        AdbDevices
        DeviceDiscovery
        DeviceSlot
        DevicePool
        DeviceParallelism
      driver/
        DriverFactory
        World
      hooks/
        Hooks
      pages/
        BasePage
        AndroidIds
        CatalogPage
        ProductPage
        CartPage
        LoginPage
      steps/
        ShopSteps
        LoginSteps
    src/test/resources/
      features/*.feature
      junit-platform.properties
      META-INF/services/org.junit.platform.launcher.LauncherSessionListener
    scripts/
    .github/workflows/mobile-bdd.yml

## Next steps

A device cloud.
