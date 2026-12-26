#!/bin/sh
# Script used to collect together and archive the various distributions.

# The MacOS distribution can only be created on a MacOS platform
# but this can be commented out for running this on other platforms.
#
# The Source distribution is built from the committed files of this git
# repository (git archive HEAD), so commit your changes first.  It also needs
# the sibling ../MyJavaLib folder for the third party sources; comment that
# part out to run this script on a system without it.
#
# Run "ant clean install" first.

# Work from the project folder, wherever this script is run from.
cd "$(dirname "$0")/.." || exit 1

# The version number in the file names comes from build.xml.
VERSION=$(sed -n 's/.*<property name="version" value="\([^"]*\)".*/\1/p' build.xml)
if [ -z "$VERSION" ]; then
    echo "No version property found in build.xml" >&2
    exit 1
fi

# Copy the files that every distribution carries into the given folder.
copy_common() {
    mkdir -p "$1/Licenses" "$1/Examples"
    cp Licenses/*.* "$1/Licenses/."
    cp -R Examples/. "$1/Examples/."
    rm -rf "$1/Examples/VL0_Example_3/a502_panair_model"
    find "$1" -name .DS_Store -delete
    cp -R docs "$1/."
    cp README.txt "$1/."
}

# Build the windows distribution.
DEST_FILE_PFX="AeroLS_${VERSION}_Windows"
DEST_DIR="dist/"$DEST_FILE_PFX
rm -rf $DEST_DIR
copy_common $DEST_DIR
cp dist/AeroLS.jar $DEST_DIR/.
fold -s $DEST_DIR/README.txt > $DEST_DIR/tmp.txt
mv $DEST_DIR/tmp.txt $DEST_DIR/README.txt
# Give the readme and license text DOS line endings.  The example files are left as they are.
for f in $DEST_DIR/README.txt $DEST_DIR/Licenses/*.txt; do
    awk '{ sub(/\r$/, ""); printf "%s\r\n", $0 }' "$f" > $DEST_DIR/tmp.txt
    mv $DEST_DIR/tmp.txt "$f"
done
cd dist
rm -f $DEST_FILE_PFX.zip
zip -9 -r $DEST_FILE_PFX.zip $DEST_FILE_PFX
cd ..

# Build the Linux distribution.
DEST_FILE_PFX="AeroLS_${VERSION}_Linux_and_Others"
DEST_DIR="dist/"$DEST_FILE_PFX
rm -rf $DEST_DIR
copy_common $DEST_DIR
cp dist/AeroLS.jar $DEST_DIR/.
tar -cvzf dist/$DEST_FILE_PFX.tgz -C dist $DEST_FILE_PFX

# Build the source code distribution.
DEST_FILE_PFX="AeroLS_${VERSION}_Source"
DEST_DIR="dist/"$DEST_FILE_PFX
rm -rf $DEST_DIR
mkdir -p $DEST_DIR
git archive HEAD | tar -x -C $DEST_DIR
rm -f $DEST_DIR/.gitignore $DEST_DIR/.gitattributes
mkdir -p $DEST_DIR/dist
cp dist/AeroLS.jar $DEST_DIR/dist/.
mkdir $DEST_DIR/Third_Party
cp -r ../MyJavaLib/JARs/jscience-4.3 $DEST_DIR/Third_Party/.
rm -rf $DEST_DIR/Third_Party/jscience-4.3/api
cp -r ../MyJavaLib/JARs/JSR-275_0.9.4_mod $DEST_DIR/Third_Party/.
cp -r ../MyJavaLib/NativeJavaApplicationStub $DEST_DIR/Third_Party/.
cp -r ../MyJavaLib/JarBundler-master $DEST_DIR/Third_Party/.
# Leave out the git data and Finder files of the third party folders.
find $DEST_DIR -name .git -prune -exec rm -rf {} +
find $DEST_DIR -name .DS_Store -delete
cd dist
rm -f $DEST_FILE_PFX.zip
zip -9 -r $DEST_FILE_PFX.zip $DEST_FILE_PFX
cd ..

# Build the MacOS distribution.
DEST_FILE_PFX="AeroLS_${VERSION}_MacOS"
DEST_DIR="dist/"$DEST_FILE_PFX
rm -rf $DEST_DIR dist/$DEST_FILE_PFX.dmg
copy_common $DEST_DIR
cp -R dist/AeroLS.app $DEST_DIR/AeroLS.app
ln -s /Applications $DEST_DIR/Applications
./scripts/makeDmg.sh $DEST_DIR "AeroLS" dist/$DEST_FILE_PFX.dmg "AeroLS.app"
