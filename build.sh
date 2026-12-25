#!/bin/sh
# ./build.sh <dir with the Forestry 1.19.2 and IC2 Classic jars>   (JDK 17+)
set -e
cd "$(dirname "$0")"
libs=$(echo "$1"/*1_19_2*.jar | tr ' ' ':')
rm -rf build && mkdir -p build/classes
javac --release 17 -proc:none -implicit:none -sourcepath stubs -cp "$libs" -d build/classes $(find src -name '*.java')
cp -r src/main/resources/. build/classes/
cp COPYING COPYING.LESSER CREDITS.md build/classes/META-INF/
jar --create --file build/ic2forestry-1.19.2-1.0.3.jar --manifest manifest.txt -C build/classes .
