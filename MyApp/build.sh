#!/bin/sh
set -e

APP=$(cd "$(dirname "$0")" && pwd)
SDK=/root/android-sdk
BT=$SDK/build-tools/34.0.0
AJAR=$SDK/platforms/android-34/android.jar
QEMU=qemu-x86_64

cd "$APP"
rm -rf build
mkdir -p build/gen build/classes res/mipmap res/drawable res/raw assets/fonts

# 0. Take the BQ files and trim the logo's transparent padding
cp "$APP/../new_icon.png" res/mipmap/ic_launcher.png
cp "$APP/../BackGroundBQ.png" res/drawable/background.png
cp "$APP/../InGameBackGroundBQ.png" res/drawable/ingame_background.png
cp "$APP/../InGameBackGround2.png" res/drawable/ingame_background2.png
cp "$APP/../lvl_chooser_background.png" res/drawable/lvl_chooser_background.png
cp "$APP/../ingamebackground3_1.png" res/drawable/ingame_background3_1.png
cp "$APP/../ingamebackground3_2.png" res/drawable/ingame_background3_2.png
cp "$APP/../ingamebackground3_3.png" res/drawable/ingame_background3_3.png
cp "$APP/../ingamebackground3_4.png" res/drawable/ingame_background3_4.png
cp "$APP/../ingamebackground3_5.png" res/drawable/ingame_background3_5.png
python3 "$APP/make_bomb_frames.py" "$APP/../BombAnim.png" res/drawable
python3 "$APP/crop_logo.py" "$APP/../LogoBQ.png" res/drawable/logo.png
python3 "$APP/crop_logo.py" "$APP/../PlayButton.png" res/drawable/play_button.png
python3 "$APP/crop_logo.py" "$APP/../SettingsButton.png" res/drawable/settings_button.png
python3 "$APP/crop_logo.py" "$APP/../SettingsWindowBQ.png" res/drawable/settings_window.png
python3 "$APP/crop_logo.py" "$APP/../TurnedOff.png" res/drawable/turned_off.png
python3 "$APP/crop_logo.py" "$APP/../TurnedOn.png" res/drawable/turned_on.png
python3 "$APP/crop_logo.py" "$APP/../language_left.png" res/drawable/language_left.png
python3 "$APP/crop_logo.py" "$APP/../language_right.png" res/drawable/language_right.png
python3 "$APP/crop_logo.py" "$APP/../lvl_chooser_button.png" res/drawable/lvl_chooser_button.png
cp "$APP/../PlayButtonSound.mp3" res/raw/play_button_sound.mp3
cp "$APP/../Animation1.mp4" res/raw/animation1.mp4
cp "$APP/../Animation2.mp4" res/raw/animation2.mp4
cp "$APP/../Animation3ENG.mp4" res/raw/animation3eng.mp4
cp "$APP/../Animation3UKR.mp4" res/raw/animation3ukr.mp4
cp "$APP/../Run!.mp3" res/raw/run_music.mp3
cp "$APP/../zero-cool.regular.ttf" assets/fonts/zero-cool.ttf

# 1. Compile resources (aapt2 from the SDK is x86-64, so run it via qemu)
$QEMU $BT/aapt2 compile --dir res -o build/res.zip

# 2. Link resources + manifest, generate R.java
$QEMU $BT/aapt2 link \
  -o build/base.apk \
  -I "$AJAR" \
  -A "$APP/assets" \
  --manifest AndroidManifest.xml \
  --java build/gen \
  -R build/res.zip \
  --min-sdk-version 21 \
  --target-sdk-version 34 \
  --version-code 1 \
  --version-name 1.0

# 3. Compile Java
find build/gen src -name '*.java' > build/sources.txt
javac -source 8 -target 8 -encoding UTF-8 -cp "$AJAR" -d build/classes @build/sources.txt

# 4. Convert classes to DEX
find build/classes -name '*.class' > build/classlist.txt
mkdir -p build/dexout
xargs $BT/d8 --lib "$AJAR" --output build/dexout < build/classlist.txt

# 5. Put classes.dex into the APK
python3 -c "import zipfile; z=zipfile.ZipFile('build/base.apk','a'); z.write('build/dexout/classes.dex','classes.dex'); z.close()"

# 6. Align and sign
$QEMU $BT/zipalign -f 4 build/base.apk build/aligned.apk

if [ ! -f "$APP/debug.jks" ]; then
  keytool -genkeypair \
    -keystore "$APP/debug.jks" \
    -storepass 123456 -keypass 123456 \
    -alias debug -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=MyApp, OU=MyApp, O=MyApp, L=NA, ST=NA, C=UA" -noprompt
fi

$BT/apksigner sign \
  --ks "$APP/debug.jks" \
  --ks-pass pass:123456 \
  --key-pass pass:123456 \
  --out "$APP/app.apk" \
  build/aligned.apk

$BT/apksigner verify --print-certs "$APP/app.apk"
ls -lh "$APP/app.apk"
