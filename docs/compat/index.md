# Compatibility plugins for non-native frameworks

Starting with version 3.1.0, enioka-scan provides plugins that facilitate its integration with
non-native applications by exposing wrappers for the library's activity and service.

:::{toctree}
:caption: Currently supported frameworks
:numbered: false
:maxdepth: 2

react_native
cordova_capacitor
:::

As their release cycle will become decoupled from the main library, all compatibility plugins will
have individual version numbers on npm. It is recommended to always use the latest version available.

## Troubleshooting

Because your application's manifest will have to be merged with the enioka Scan dependencies, make
sure the following properties match the ones used in enioka Scan (which are not the default values):

- in gradle.properties:
  `android.enableJetifier=true`
- in AndroidManifest.xml:
  `android.allowBackup=true`

If your app is unable to launch the ScannerCompatActivity, make sure your theme in the
`res/values/styles.xml` of the Android platform files is compatible with `Theme.MaterialComponents`,
as our activity uses `Theme.Material3.Light.NoActionBar`.

## Planned improvements

- More complete code examples will be made available on GitHub.
