Dear MUHAMMAD AMEER BAKSH, Rs. 2000 received in easypaisa account ***********7033 from FARHAN ALI (PK**FAYSPKKA****3447) via Raast on 23-06-2026 at 20:33:46. Trx ID: 51731157182.#!/bin/sh

APP_HOME=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)

if ! command -v java >/dev/null 2>&1; then
    echo "Java was not found"
    exit 1
fi

exec java \
    -cp "$APP_HOME/.gradle-dist/lib/*:$APP_HOME/.gradle-dist/lib/plugins/*" \
    org.gradle.launcher.GradleMain "$@"
