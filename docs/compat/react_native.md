# React Native

- Current version: 2.0.0
- Requires enioka Scan version: 3.1.0 or above

## Installing the plugin

The React Native integration dependency can be installed with the following command:

```bash
$ npm install @enioka/enioka-scan-react-native-integration
```

Because React Native modules are compiled before the main app, the plugin already includes the
dependency for the core enioka Scan library (version is `[3.1.0,)`). But you still need to add the
dependencies for the individual providers you want in your app's `build.gradle`:

```groovy
dependencies {
    // wanted device-specific providers (e.g. Camera and Honeywell integrated)
    implementation group: 'com.enioka.scanner', name: 'provider-os-camera', version: 'X.Y.Z'
    implementation group: 'com.enioka.scanner', name: 'provider-os-honeywell-integrated', version: 'X.Y.Z'
}
```

Finally, you need to activate the plugin's package in the `reactHost` of your main Application class:

```kotlin
// Import the package
import com.enioka.scanner.integration.EniokaScanPackage

class MainApplication : Application(), ReactApplication {

  override val reactHost: ReactHost by lazy {
    getDefaultReactHost(
      context = applicationContext,
      packageList =
        PackageList(this).packages.apply { 
          // Register the package here
          add(EniokaScanPackage())
        },
    )
  }
    
  // ...
}
```

## Using the plugin

You can import individual functions from '@enioka/react-native-plugin-enioka-scan' and call them
directly.

All functions besides `getDefaultExtras` return a Promise that will be resolved upon completion,
with the returned data if applicable, and rejected upon error.

```tsx
import {
    bindToScannerService,
    getAvailableProviders,
    getDefaultExtras,
} from '@enioka/enioka-scan-react-native-integration'

// ...

const intentExtras = getDefaultExtras();
await bindToScannerService(intentExtras);
const providers = await getAvailableProviders();
```

Asynchronous ScannerService events, like status changes or scan results, will be sent via the
`NativeEventEmitter`. You can subscribe to individual events like so:

```tsx
import { NativeEventEmitter, NativeModules } from 'react-native';

// Initialize the EventEmitter
const { EniokaScanModule } = NativeModules;
const eventEmitter = new NativeEventEmitter(EniokaScanModule);

// Add listeners to specific events
const listener = eventEmitter.addListener("ScanResult", event => { console.log(event) });

// Free listeners when they are no longer needed
listener.remove();
```

## Emitted events

:::{method} "ScanResult" -> Array<{ barcode: string, symbology: string }>

Triggered when barcodes are scanned 
:::

:::{method} "ServiceConnected" -> {}

Triggered when the service binds to the module
:::

:::{method} "ServiceDisconnected" -> {}

Triggered when the service unbinds from the module
:::

:::{method} "ProviderDiscoveryEnded" -> {}

Triggered when the service finished provider discovery
:::

:::{method} "ScannerInitEnded" -> {}

Triggered when the service finished initializing all scanners
:::

:::{method} "ScannerStatusChanged" -> { provider: string, newStatus: string }

Triggered when a scanner connects or disconnects
:::

## Exposed functions

:::{method} getDefaultExtras() -> Record<string, boolean | string[]>

:returns: The default value of the intent extras expected by the Scanner Service.
:::

:::{method} bindToScannerService(intentExtras) -> Promise<void>

Starts and binds eniokaScan's ScannerService.

:param Record<string, boolean | string[]> intentExtras: The ScannerSearchOption fields passed to the service as intent extras
:::

:::{method} unbindFromScannerService() -> Promise<void>

Unbinds eniokaScan's ScannerService.
:::

:::{method} restartScannerDiscovery() -> Promise<void>

Disconnects all currently-connected scanners then starts the initialization process all over again.
:::

:::{method} restartProviderDiscovery() -> Promise<void>

Clears the cache of discovered scanner providers and re-starts their discovery. This is a costly
operation.
:::

:::{method} getAvailableProviders() -> Promise<Array<string>>

Returns the list of keys of currently-available scanner providers, useful to tune scanner search
options at runtime.
:::

:::{method} updateScannerSearchOptions(intentExtras) -> Promise<void>

Updates the service's scanner search options using the provided intent extras.

:param Record<string, boolean | string[]> intentExtras: The ScannerSearchOption fields
:::

:::{method} pause() -> Promise<void>

The service keeps the scanners for itself but does not need it immediately. It may free whatever
resources it has, or ignore this call. Idempotent.
:::

:::{method} resume() -> Promise<void>

Reverse the effects of pause(). The scanners are once again ready to scan after this call.
Idempotent.
:::

:::{method} disconnect() -> Promise<void>

Disconnect all scanners from the service (the app does not need the scanner anymore).
In case scanners are needed again, restartScannerDiscovery() will need to be called first.
:::

:::{method} startScannerCompatActivity(intentExtras) -> Promise<void>

Starts the ScannerCompatActivity.

:param Record<string, boolean | string[]> intentExtras: The ScannerSearchOption fields passed to the activity as intent extras
:::

:::{method} startActivityByName(targetActivity, intentExtras) -> Promise<void>

Starts the requested activity.

:param string targetActivity: The full classpath name of the activity, i.e. "com.enioka.scanner.activities.ScannerCompatActivity"
:param Record<string, boolean | string[]> intentExtras: The ScannerSearchOption fields passed to the activity as intent extras
:::

## Changelog

**2.0.0**

- Requires enioka Scan version: 3.1.0 or above
- Add event `"ScanResult"`
- Add event `"ServiceConnected"`
- Add event `"ServiceDisconnected"`
- Add event `"ProviderDiscoveryEnded"`
- Add event `"ScannerInitEnded"`
- Add event `"ScannerStatusChanged"`
- Add function `bindToScannerService`
- Add function `unbindFromScannerService`
- Add function `restartScannerDiscovery`
- Add function `restartProviderDiscovery`
- Add function `getAvailableProviders`
- Add function `updateScannerSearchOptions`
- Add function `pause`
- Add function `resume`
- Add function `disconnect`
- Update function `startScannerCompatActivity`: now returns a Promise<void>
- Update function `startActivityByName`: now returns a Promise<void>

**1.0.1**

- Requires enioka Scan version: 3.1.0 or above
- Add `getDefaultExtras`
- Add `startScannerCompatActivity`
- Add `startActivityByName`

**1.0.0**

Non-functional test version, do not use.