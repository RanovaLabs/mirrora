#!/bin/zsh
# Publishes an APK people can download without Google Play:
#   https://github.com/RanovaLabs/mirrora/releases          (the file, as Mirrora-<version>.apk)
#   https://ranovalabs.github.io/mirrora/download.html      (the page that links to it)
#
#   tools/publish-apk.sh <file.apk>
#
# The file must be Play Console's "Signed, universal APK" (App bundle explorer > the version >
# Downloads). Locally built APKs have the upload key, so people who installed one couldn't
# update from Google Play. Commit and push the source of the version first: the release tags it.
set -e
[ -f "$1" ] || { echo "usage: $0 <signed universal apk from Play Console>"; exit 1; }
apk=${1:A}
cd "${0:A:h}/.."
export JAVA_HOME=${JAVA_HOME:-/opt/homebrew/opt/openjdk@17}
export PATH=$JAVA_HOME/bin:$PATH
REPO=RanovaLabs/mirrora
PLAY_CERT=270c901256cf8c04663bfad49817dbb2a517ad2ed343ddd9b2c38b07517a89b4
bt=$(ls -d ~/Library/Android/sdk/build-tools/*/ | sort -V | tail -1)

badge=$($bt/aapt2 dump badging "$apk" | head -1)
[[ $badge == *"name='com.ranovalabs.mirror'"* ]] || { echo "Not Mirrora: $badge"; exit 1; }
v=$(echo "$badge" | sed -E "s/.*versionName='([^']*)'.*/\1/")
$bt/apksigner verify --print-certs "$apk" | grep -q "^Signer #1 certificate SHA-256 digest: $PLAY_CERT" \
  || { echo "Not signed by Google Play: download the signed, universal APK from Play Console."; exit 1; }
grep -q "versionName = \"$v\"" app/build.gradle.kts || { echo "The source here isn't version $v."; exit 1; }
git diff --quiet HEAD -- app && [ "$(git rev-parse HEAD)" = "$(git ls-remote origin main | cut -f1)" ] \
  || { echo "Commit and push the source first."; exit 1; }

file=Mirrora-$v.apk
tmp=$(mktemp -d); trap 'rm -rf "$tmp"' EXIT
cp "$apk" "$tmp/$file"
sha=$(shasum -a 256 "$tmp/$file" | cut -d' ' -f1)
size=$(stat -f %z "$tmp/$file" | awk '{ printf "%.1f MB", $1/1000000 }')

# Release notes: the English ones from the store listing.
python3 - "$v" > "$tmp/notes.md" <<'PY'
import re, sys
s = open("store/listing.md").read().split(f"## Release notes ({sys.argv[1]})", 1)[1].split("\n## ")[0]
m = re.search(r"<en-US>\n(.*?)\n</en-US>", s, re.S)
print((m.group(1) if m else s).strip().replace("• ", "- "))
PY
printf '\nFor Android TV and Google TV. This APK has the same signature as the Google Play version.\n\nSHA-256: `%s`\n' $sha >> "$tmp/notes.md"
gh release create "v$v" "$tmp/$file" -R $REPO --target "$(git rev-parse HEAD)" --title "Mirrora $v" --notes-file "$tmp/notes.md"

python3 - "$v" "$file" "$size" "$sha" "https://github.com/$REPO/releases/download/v$v/$file" <<'PY'
import re, sys
v, name, size, sha, url = sys.argv[1:]
p = "docs/download.html"
s = open(p).read()
block = f'''<!-- APK -->
  <a class="apk" href="{url}"><span><b>Mirrora {v}</b><small>Android TV and Google TV &middot; {size}</small></span><span class="get">Download APK</span></a>
  <p class="sha">SHA-256 of {name}: {sha}</p>
  <!-- /APK -->'''
open(p, "w").write(re.sub(r"<!-- APK -->.*?<!-- /APK -->", lambda m: block, s, flags=re.S))
PY
git add docs/download.html
git commit -q -m "Website: offer Mirrora $v as an APK"
git push -q origin main
echo "Published https://ranovalabs.github.io/mirrora/download.html ($file, $size)"
