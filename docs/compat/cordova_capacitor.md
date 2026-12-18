# Cordova and Capacitor

- Current version: 2.0.1
- Requires enioka Scan version: 3.1.0 or above

## Installing the plugin

### Cordova

Cordova has its own plugin system. You can add the integration dependency using:

```bash
$ cordova plugin add @enioka/enioka-scan-cordova-capacitor-integration
```

The plugin does not include any android dependency for enioka Scan. This means you need to add the
enioka Scan android dependencies for the core library and the individual providers you want in your
`config.xml`:

```xml
<platform name="android">
    <!-- Core library, mandatory -->
    <framework src="com.enioka.scanner:enioka-scan-core:X.Y.Z" />
    <!-- Provider-specific addons, e.g. Android Camera and Honeywell Integrated -->
    <framework src="com.enioka.scanner:provider-os-camera:X.Y.Z" />
    <framework src="com.enioka.scanner:provider-os-honeywell-integrated:X.Y.Z" />
</platform>
```

You may then refresh your Android platform with `prepare`.

### Capacitor

Capacitor supports Cordova modules installed with npm, it therefore uses the same dependency:

```bash
$ npm install @enioka/enioka-scan-cordova-capacitor-integration
```

You also need to add the enioka Scan android dependencies to your `android/app/build.gradle`:

```groovy
dependencies {
    // core library - mandatory
    implementation group: 'com.enioka.scanner', name: 'enioka-scan-core', version: 'X.Y.Z'
    // wanted device-specific providers (e.g. Camera and Honeywell integrated)
    implementation group: 'com.enioka.scanner', name: 'provider-os-camera', version: 'X.Y.Z'
    implementation group: 'com.enioka.scanner', name: 'provider-os-honeywell-integrated', version: 'X.Y.Z'
}
```

## Using the plugin

The plugin is accessible via the EniokaScanPlugin exported module, and can be accessed via
regular javascript code like so:

```js
function foo() 
{
    EniokaScanPlugin.bindToScannerService(
        EniokaScanPlugin.getDefaultExtras(),
        function(res){
            // success callback -> called with barcode scan results
            let asString = '';
            for (const result of res) {
                asString += (result?.symbology ?? 'None') + ': ' + (result?.barcode ?? 'None') + '\n';
            }
            document.getElementById('scanresult').innerText = asString;
        },
        function(res){
            // error callback -> called when the service is no longer available
            console.log('Scan Service disconnected');
            document.getElementById('scanresult').innerText = 'Scanner disconnected';
        },
    );
}
```

In Cordova plugins, all methods expect a success and failure callback.

For most functions, they will behave as expected: the success callback is called upon completion of
the function, with the returned data when applicable, and the failure callback is called if an error
occurs.

However, for the `bindToScannerService` function, the intended behavior was altered to send
important information back to the javascript code:

- the success callback becomes a "scanSuccessfulCallback", called whenever barcode scanning results
  are available.
- the failure callback becomes a "serviceDisconnectedCallback", called whenever the Scanner Service
  disconnects from the plugin, meaning the binding process needs to be restarted before using it
  again.

## Exposed functions

:::{method} getDefaultExtras() -> Record<string, boolean | string[]>

:returns: The default value of the intent extras expected by the Scanner Service.
:::

:::{method} bindToScannerService(intentExtras, scanSuccessfulCallback, serviceDisconnectedCallback) -> void

Starts and binds eniokaScan's ScannerService.

:param Record<string, boolean | string[]> intentExtras: The ScannerSearchOption fields passed to the service as intent extras
:param (Array<{barcode - string, symbology - string}>) => void scanSuccessfulCallback: The callback used when barcodes are scanned
:param () => void serviceDisconnectedCallback: The callback used when the service disconnects
:::

:::{method} unbindFromScannerService(successCallback, errorCallback) -> void

Unbinds eniokaScan's ScannerService.

:param () => void successCallback: The callback used upon success
:param () => void errorCallback: The callback used upon failure
:::

:::{method} restartScannerDiscovery(successCallback, errorCallback) -> void

Disconnects all currently-connected scanners then starts the initialization process all over again.

:param () => void successCallback: The callback used upon success
:param () => void errorCallback: The callback used upon failure
:::

:::{method} restartProviderDiscovery(successCallback, errorCallback) -> void

Clears the cache of discovered scanner providers and re-starts their discovery. This is a costly
operation.

:param () => void successCallback: The callback used upon success
:param () => void errorCallback: The callback used upon failure
:::

:::{method} getAvailableProviders(successCallback, errorCallback) -> void

Returns the list of keys of currently-available scanner providers, useful to tune scanner search
options at runtime.

:param (Array<string>) => void successCallback: The callback called with the providers list upon success
:param () => void errorCallback: The callback used upon failure
:::

:::{method} updateScannerSearchOptions(intentExtras, successCallback, errorCallback) -> void

Updates the service's scanner search options using the provided intent extras.

:param Record<string, boolean | string[]> intentExtras: The ScannerSearchOption fields
:param () => void successCallback: The callback used upon success
:param () => void errorCallback: The callback used upon failure
:::

:::{method} pause(successCallback, errorCallback) -> void

The service keeps the scanners for itself but does not need it immediately. It may free whatever
resources it has, or ignore this call. Idempotent.

:param () => void successCallback: The callback used upon success
:param () => void errorCallback: The callback used upon failure
:::

:::{method} resume(successCallback, errorCallback) -> void

Reverse the effects of pause(). The scanners are once again ready to scan after this call.
Idempotent.

:param () => void successCallback: The callback used upon success
:param () => void errorCallback: The callback used upon failure
:::

:::{method} disconnect(successCallback, errorCallback) -> void

Disconnect all scanners from the service (the app does not need the scanner anymore).
In case scanners are needed again, restartScannerDiscovery() will need to be called first.

:param () => void successCallback: The callback used upon success
:param () => void errorCallback: The callback used upon failure
:::

:::{method} startScannerCompatActivity(intentExtras, successCallback, errorCallback) -> void

Starts the ScannerCompatActivity.

:param Record<string, boolean | string[]> intentExtras: The ScannerSearchOption fields passed to the activity as intent extras
:param () => void successCallback: The callback used upon success
:param () => void errorCallback: The callback used upon failure
:::

:::{method} startActivityByName(targetActivity, intentExtras, successCallback, errorCallback) -> void

Starts the requested activity.

:param string targetActivity: The full classpath name of the activity, i.e. "com.enioka.scanner.activities.ScannerCompatActivity"
:param Record<string, boolean | string[]> intentExtras: The ScannerSearchOption fields passed to the activity as intent extras
:param () => void successCallback: The callback used upon success
:param () => void errorCallback: The callback used upon failure
:::

## Changelog

**2.0.1**

- Update README: update documentation link

**2.0.0**

- Requires enioka Scan version: 3.1.0 or above
- Add function `bindToScannerService`
- Add function `unbindFromScannerService`
- Add function `restartScannerDiscovery`
- Add function `restartProviderDiscovery`
- Add function `getAvailableProviders`
- Add function `updateScannerSearchOptions`
- Add function `pause`
- Add function `resume`
- Add function `disconnect`

**1.0.1**

- Requires enioka Scan version: 3.1.0 or above
- Add function `getDefaultExtras`
- Add function `startScannerCompatActivity`
- Add function `startActivityByName`

**1.0.0**

Non-functional test version, do not use.