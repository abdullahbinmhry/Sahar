#!/bin/bash
set -eu
cd "$(dirname "$0")"
O=$(mktemp -d)
trap 'rm -rf "$O"' EXIT
java com.sun.tools.javac.Main -d "$O" src/FriendMessage.java src/Plan.java src/Reading.java src/Book.java tests/*.java
for c in Check BookTest ReadingTest FriendTest;do java -ea -cp "$O" app.injaz.musahar.$c;done
java -ea -cp "$O" TimingTest
