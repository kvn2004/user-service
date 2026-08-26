#!/bin/sh
# Apache Maven Wrapper script
# https://maven.apache.org/wrapper/
set -e

MAVEN_VERSION="3.9.9"
WRAPPER_DIR="${HOME}/.m2/wrapper/dists/apache-maven-${MAVEN_VERSION}"
MAVEN_URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/${MAVEN_VERSION}/apache-maven-${MAVEN_VERSION}-bin.tar.gz"

if [ ! -f "${WRAPPER_DIR}/bin/mvn" ]; then
    mkdir -p "${WRAPPER_DIR}"
    echo "Downloading Apache Maven ${MAVEN_VERSION}..."
    if command -v curl > /dev/null 2>&1; then
        curl -fsSL "${MAVEN_URL}" | tar -xz -C "${WRAPPER_DIR}" --strip-components=1
    elif command -v wget > /dev/null 2>&1; then
        wget -q -O - "${MAVEN_URL}" | tar -xz -C "${WRAPPER_DIR}" --strip-components=1
    else
        echo "ERROR: curl or wget is required to download Maven." >&2
        exit 1
    fi
fi

exec "${WRAPPER_DIR}/bin/mvn" "$@"
