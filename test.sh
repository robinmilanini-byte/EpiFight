#!/bin/bash
# test.sh — lance les tests et la vérification de couverture, comme le CI et le hook pre-push.
# Équivalent à : ./gradlew check
# (les arguments sont transmis à Gradle : ./test.sh --info, ./test.sh core:test...)
cd "$(dirname "$0")" || exit 1
exec ./gradlew check "$@"
