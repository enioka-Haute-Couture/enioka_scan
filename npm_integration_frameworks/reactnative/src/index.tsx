import { NativeModules } from 'react-native';

const EniokaScanModule = NativeModules.EniokaScanModule

/**
 * Starts an activity following a given classpath.
 * @param targetActivity string, classpath of the activity to start, e.g. "com.enioka.scanner.activities.ScannerCompatActivity"
 * @param intentExtras Record<string, boolean | string[]>, extras passed to the activity intent
 */
export async function startActivityByName(targetActivity: string, intentExtras: Record<string, boolean | string[]>): Promise<void> {
    return EniokaScanModule.startActivityByName(targetActivity, intentExtras);
}

/**
 * Starts eniokaScan's default ScannerCompatActivity.
 * @param intentExtras Record<string, boolean | string[]>, extras passed to the activity intent
 */
export async function startScannerCompatActivity(intentExtras: Record<string, boolean | string[]>): Promise<void> {
    return EniokaScanModule.startActivityByName("com.enioka.scanner.activities.ScannerCompatActivity", intentExtras);
}

/**
 * Starts and binds eniokaScan's ScannerService.
 *
 * Service-related events will be communicated to the javascript code via the NativeEventEmitter with the following event names and types:
 * - "ScanResult": Array<{ barcode: string, symbology: string }>, triggered when barcodes are scanned
 * - "ServiceConnected": {}, triggered when the service binds to the module
 * - "ServiceDisconnected": {}, triggered when the service unbinds from the module
 * - "ProviderDiscoveryEnded": {}, triggered when the service finished provider discovery
 * - "ScannerInitEnded": {}, triggered when the service finished initializing all scanners
 * - "ScannerStatusChanged": { provider: string, newStatus: string }, triggered when a scanner connects or disconnects
 *
 * You can listen to those events by using the following code:
 * ```
 * import { NativeEventEmitter, NativeModules } from 'react-native';
 * const { EniokaScanModule } = NativeModules;
 * const eventEmitter = new NativeEventEmitter(EniokaScanModule);
 * const listener = eventEmitter.addListener(eventName, eventObject => { console.log(eventObject) }); // to register a listener that will handle a specific event
 * listener.remove(); // to cleanup a listener
 * ```
 *
 * @param intentExtras Record<string, boolean | string[]>, extras passed to the activity intent
 */
export async function bindToScannerService(intentExtras: Record<string, boolean | string[]>): Promise<void> {
    return EniokaScanModule.bindScanService(intentExtras);
}

/**
 * Unbinds eniokaScan's ScannerService.
 */
export async function unbindFromScannerService(): Promise<void> {
    return EniokaScanModule.unbindScanService();
}

/**
 * Disconnects all currently-connected scanners then starts the initialization process all over again.
 */
export async function restartScannerDiscovery(): Promise<void> {
    return EniokaScanModule.restartScannerDiscovery();
}

/**
 * Clears the cache of discovered scanner providers and re-starts their discovery. This is a costly operation.
 */
export async function restartProviderDiscovery(): Promise<void> {
    return EniokaScanModule.restartProviderDiscovery();
}

/**
 * Returns the list of keys of currently-available scanner providers, useful to tune scanner search options at runtime.
 */
export async function getAvailableProviders(): Promise<Array<string>> {
    return EniokaScanModule.getAvailableProviders();
}

/**
 * Updates the service's scanner search options.
 * @param intentExtras Record<string, boolean | string[]>, extras passed to the activity intent
 */
export async function updateScannerSearchOptions(intentExtras: Record<string, boolean | string[]>): Promise<void> {
    return EniokaScanModule.updateScannerSearchOptions(intentExtras);
}

/**
 * The service keeps the scanners for itself but does not need it immediately. It may free whatever resources it has, or ignore this call. Idempotent.
 */
export async function pause(): Promise<void> {
    return EniokaScanModule.pause();
}

/**
 * Reverse the effects of pause(). The scanners are once again ready to scan after this call. Idempotent.
 */
export async function resume(): Promise<void> {
    return EniokaScanModule.resume();
}

/**
 * Disconnect all scanners from the service (the app does not need the scanner anymore).
 * In case scanners are needed again, restartScannerDiscovery() will need to be called first.
 */
export async function disconnect(): Promise<void> {
    return EniokaScanModule.disconnect();
}

export function getDefaultExtras(): Record<string, boolean | string[]> {
    return {
        "startSearchOnServiceBind": true,
        "useBlueTooth": true,
        "allowIntentDevices": true,
        "allowLaterConnections": true,
        "allowInitialSearch": true,
        "allowPairingFlow": true,
        "allowedProviderKeys": [],
        "excludedProviderKeys": [],
        "symbologySelection": [],
    };
}