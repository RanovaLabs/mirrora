#!/bin/zsh
# Regression test against a running Mirrora on an emulator/TV reachable by adb.
#   tools/mirrorsim/run.sh            handshake + encrypted mirroring stream
#   tools/mirrorsim/run.sh --music    also streams an ALAC tone (wraps, drops, reorders)
#   other options: --no-video --vanish --name N --id ID --remote R (see MirrorSim.java)
# Needs: JDK 17, ffmpeg, python3, a debug build compiled (./gradlew compileDebugJavaWithJavac).
set -e
HERE=${0:A:h}; ROOT=${HERE:h:h}
ADB=${ADB:-$HOME/Library/Android/sdk/platform-tools/adb}
export ANDROID_SERIAL=${ANDROID_SERIAL:-emulator-5554}   # never a real TV that happens to be connected
JAVA_HOME=${JAVA_HOME:-/opt/homebrew/opt/openjdk@17}
OUT=$ROOT/build/mirrorsim; mkdir -p $OUT

CLASSES=$ROOT/app/build/intermediates/javac/debug/compileDebugJavaWithJavac/classes
JARS=$(for n in dd-plist-1.28 eddsa-0.3.0 curve25519-java-0.5.0 slf4j-api-2.0.13; do find ~/.gradle/caches/modules-2 -name "$n.jar" | head -1; done | paste -sd: -)
CP=$CLASSES:$ROOT/app/src/main/resources:$JARS
$JAVA_HOME/bin/javac -d $OUT -cp $CP $HERE/MirrorSim.java

[ -f $OUT/test.h264 ] || ffmpeg -v error -y -f lavfi -i testsrc2=size=1280x720:rate=30 -t 3 \
  -c:v libx264 -profile:v high -pix_fmt yuv420p -g 1000 -bf 0 -x264-params keyint=1000:scenecut=0 -f h264 $OUT/test.h264

# The control port is random; Mirrora logs it at start. Relaunch the app if logcat was cleared.
PORT=$($ADB logcat -d | grep -o "AirPlay control server listening on port: [0-9]*" | tail -1 | grep -o "[0-9]*$" || true)
[ -n "$PORT" ] || { echo "No control port in logcat: relaunch Mirrora (or reinstall) and retry."; exit 1; }
$ADB forward tcp:7200 tcp:$PORT >/dev/null
python3 $HERE/handshake_test.py 7200
$JAVA_HOME/bin/java -cp $CP:$OUT MirrorSim 7200 $ADB ${STREAM:-$OUT/test.h264} ${HOLD:-6} "$@"
