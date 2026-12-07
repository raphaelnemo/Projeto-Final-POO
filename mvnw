#!/bin/sh
# ----------------------------------------------------------------------------
# Licensed to the Apache Software Foundation (ASF) under one
# or more contributor license agreements.  See the NOTICE file
# distributed with this work for additional information
# regarding copyright ownership.  The ASF licenses this file
# to you under the Apache License, Version 2.0 (the
# "License"); you may not use this file except in compliance
# with the License.  You may obtain a copy of the License at
#
#    http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing,
# software distributed under the License is distributed on an
# "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
# KIND, either express or implied.  See the License for the
# specific language governing permissions and limitations
# under the License.
# ----------------------------------------------------------------------------

# ----------------------------------------------------------------------------
# Apache Maven Wrapper startup batch script, version 3.3.2
# ----------------------------------------------------------------------------

set -euf
[ "${MVNW_VERBOSE-}" != true ] || set -x

native_path() { printf %s\\n "$1"; }
case "$(uname)" in
CYGWIN* | MINGW*)
  [ -z "${JAVA_HOME-}" ] || JAVA_HOME="$(cygpath --unix "$JAVA_HOME")"
  native_path() { cygpath --path --windows "$1"; }
  ;;
esac

set_java_home() {
  if [ -n "${JAVA_HOME-}" ]; then
    if [ -x "$JAVA_HOME/jre/sh/java" ]; then
      JAVACMD="$JAVA_HOME/jre/sh/java"
    else
      JAVACMD="$JAVA_HOME/bin/java"
    fi
    if [ ! -x "$JAVACMD" ]; then
      die "The JAVA_HOME environment variable is not defined correctly, so Apache Maven cannot be started. JAVA_HOME is set to \"$JAVA_HOME\", but \"\$JAVA_HOME/bin/java\" does not exist."
    fi
  else
    JAVACMD="$(
      'set' +e
      'unset' -f command 2>/dev/null
      'command' -v java
    )" || :
    if [ ! -x "${JAVACMD-}" ]; then
      die "The JAVA_HOME environment variable is not defined correctly, so Apache Maven cannot be started."
    fi
  fi
}

hash_string() {
  str="${1:-}" h=0
  while [ -n "$str" ]; do
    char="${str%"${str#?}"}"
    h=$(((h * 31 + $(LC_CTYPE=C printf %d "'$char")) % 4294967296))
    str="${str#?}"
  done
  printf %x\\n $h
}

 verbose() { :; }
[ "${MVNW_VERBOSE-}" != true ] || verbose() { printf %s\\n "${1-}"; }

die() {
  printf %s\\n "$1" >&2
  exit 1
}

trim() {
  printf "%s" "${1}" | tr -d '[:space:]'
}

scriptDir="$(dirname "$0")"
scriptName="$(basename "$0")"

distributionUrl=""
distributionSha256Sum=""
while IFS="=" read -r key value || [ -n "$key" ]; do
  case "${key-}" in
  distributionUrl) distributionUrl=$(trim "${value-}") ;;
  distributionSha256Sum) distributionSha256Sum=$(trim "${value-}") ;;
  esac
done <"$scriptDir/.mvn/wrapper/maven-wrapper.properties"
[ -n "$distributionUrl" ] || die "cannot read distributionUrl in $scriptDir/.mvn/wrapper/maven-wrapper.properties"

case "${distributionUrl##*/}" in
maven-mvnd-*bin.*)
  USE_MVND=true
  _mvnd_type=${distributionUrl##*-bin.}
  case "$(uname -s)-$(uname -m)" in
  Linux-x86_64) distributionUrl="${distributionUrl%-bin.*}-linux-amd64.${_mvnd_type}" ;;
  Linux-aarch64) distributionUrl="${distributionUrl%-bin.*}-linux-aarch64.${_mvnd_type}" ;;
  Darwin-x86_64) distributionUrl="${distributionUrl%-bin.*}-darwin-amd64.${_mvnd_type}" ;;
  Darwin-arm64) distributionUrl="${distributionUrl%-bin.*}-darwin-aarch64.${_mvnd_type}" ;;
  CYGWIN* | MINGW*) distributionUrl="${distributionUrl%-bin.*}-windows-amd64.zip" ;;
  *) die "Cannot find native maven-mvnd binary for $(uname -s)-$(uname -m)." ;;
  esac
  MVN_CMD=mvnd.sh
  ;;
*)
  USE_MVND=false
  MVN_CMD="mvn${scriptName#mvnw}"
  ;;
esac

if [ -n "${MVNW_REPOURL-}" ]; then
  MVNW_REPO_PATTERN=$([ "$USE_MVND" = false ] && printf %s "/org/apache/maven/" || printf %s "/maven/mvnd/")
  distributionUrl="$MVNW_REPOURL$MVNW_REPO_PATTERN${distributionUrl#*"$MVNW_REPO_PATTERN"}"
fi

distributionUrlName="${distributionUrl##*/}"
distributionUrlNameMain="${distributionUrlName%.*}"
distributionUrlNameMain="${distributionUrlNameMain%-bin}"
MAVEN_USER_HOME="${MAVEN_USER_HOME:-$HOME/.m2}"
MAVEN_HOME_PARENT="$MAVEN_USER_HOME/wrapper/dists/$distributionUrlNameMain"
MAVEN_HOME_NAME=$(hash_string "$distributionUrl")
MAVEN_HOME="$MAVEN_HOME_PARENT/$MAVEN_HOME_NAME"

exec_maven() {
  unset MVNW_VERBOSE MVNW_USERNAME MVNW_PASSWORD MVNW_REPOURL || :
  exec "$MAVEN_HOME/bin/$MVN_CMD" "$@" || die "cannot exec $MAVEN_HOME/bin/$MVN_CMD"
}

if [ -d "$MAVEN_HOME" ]; then
  verbose "found existing MAVEN_HOME at $MAVEN_HOME"
  exec_maven "$@"
fi

case "${distributionUrl-}" in
*?-bin.zip | *?maven-mvnd-?*-?*.zip | *?maven-mvnd-?*-?*.tar.gz) ;;
*) die "distributionUrl is not valid, must match *-bin.zip or maven-mvnd-*.zip, but found '${distributionUrl-}'" ;;
esac

if [ -x "${TMPDIR:-/tmp}" ]; then
  TMP_DOWNLOAD_DIR="${TMPDIR:-/tmp}/mvn-wrapper-$(date +%s)-$$"
else
  TMP_DOWNLOAD_DIR="/tmp/mvn-wrapper-$(date +%s)-$$"
fi
mkdir -p "$TMP_DOWNLOAD_DIR"
trap 'rm -rf "$TMP_DOWNLOAD_DIR"' EXIT

mkdir -p "$MAVEN_HOME_PARENT"

verbose "Couldn't find MAVEN_HOME, downloading and installing it ..."
verbose "Downloading from: $distributionUrl"
verbose "Downloading to: $TMP_DOWNLOAD_DIR/$distributionUrlName"

if command -v curl >/dev/null 2>&1; then
  if [ -z "${MVNW_USERNAME:+x}" ]; then
    curl -f -L -o "$TMP_DOWNLOAD_DIR/$distributionUrlName" "$distributionUrl" || die "Failed to download $distributionUrl"
  else
    curl -f -L -u "${MVNW_USERNAME:-}:${MVNW_PASSWORD:-}" -o "$TMP_DOWNLOAD_DIR/$distributionUrlName" "$distributionUrl" || die "Failed to download $distributionUrl"
  fi
elif command -v wget >/dev/null 2>&1; then
  if [ -z "${MVNW_USERNAME:+x}" ]; then
    wget -O "$TMP_DOWNLOAD_DIR/$distributionUrlName" "$distributionUrl" || die "Failed to download $distributionUrl"
  else
    wget --http-user="${MVNW_USERNAME:-}" --http-password="${MVNW_PASSWORD:-}" -O "$TMP_DOWNLOAD_DIR/$distributionUrlName" "$distributionUrl" || die "Failed to download $distributionUrl"
  fi
else
  die "Timed out: Please install curl or wget to download Maven"
fi

unzip -q -d "$TMP_DOWNLOAD_DIR" "$TMP_DOWNLOAD_DIR/$distributionUrlName"
extractedDir="$(find "$TMP_DOWNLOAD_DIR" -mindepth 1 -maxdepth 1 -type d | head -n 1)"
mv "$extractedDir" "$MAVEN_HOME"

exec_maven "$@"
