#!/bin/sh
APP_HOME=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
export PATH="$JAVA_HOME/bin:$PATH"
exec java -cp "$APP_HOME/.gradle-dist/lib/*:$APP_HOME/.gradle-dist/lib/plugins/*" org.gradle.launcher.GradleMain "$@"
