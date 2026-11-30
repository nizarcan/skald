## Building from source

Developer reference for how to build Skald from source

### Prerequisites

* The latest [Android Studio][AndroidStudio]
* The latest JDK, and Android SDK + NDK
	* You can manage all of these from within Android Studio.\
	  ![](https://files.catbox.moe/zhrvz9.png)
	* Android Studio has likely already prompted you to install the SDK and JDK. You likely still
	  have to install the NDK, though
* The standard toolset for building C projects, which is covered by installing 
something like `build-essentials` on Ubuntu, required for building FFmpeg.

### Cloning the repository

Clone Skald along with its submodules.

```sh
git clone --recurse-submodules https://github.com/nizarcan/skald.git
cd skald
# to update submodules later:
git submodule update --remote --merge --recursive
```

### local.properties

Create `local.properties` in *both* Skald's folder and `vendor/androidx-media`. Point it
to the location of the Android SDK, for example:

```properties
sdk.dir=/home/foob/Android/Sdk
```

If you opened Skald in Android Studio, `local.properties` will likely already be in Skald's
folder, but it will not be in `vendor/androidx-media`.

### Building

You can either build from the command line or from within Android
Studio (![run button](https://files.catbox.moe/gr5204.png)).

#### Gradle tasks overview

| Task                         | Description                                                                              |
|------------------------------|------------------------------------------------------------------------------------------|
| `:app:packageDefaultRelease` | Package a release APK with default flavour. For signing, see the env vars below          |
| `:app:packageFdroidRelease`  | Package a release APK with fdroid flavour. For signing, see the env vars below           |
| `:app:assembleDefaultDebug`  | Package a debug APK with default flavour. Equivalent to the run button in Android Studio |
| `:app:assembleFdroidDebug`   | Package a debug APK with fdroid flavour.                                                 |

#### Environment variables overview

| Variable                 | Description                                  |
|--------------------------|----------------------------------------------|
| `SIGNING_STORE_FILE`     | Path to a keystore, used for signing the APK |
| `SIGNING_STORE_PASSWORD` | Keystore's password                          |
| `SIGNING_KEY_ALIAS`      | Which key in the keystore to sign with       |
| `SIGNING_KEY_PASSWORD`   | Password for that key                        |

[AndroidStudio]: https://developer.android.com/studio
