#!/bin/sh
# ----------------------------------------------------------------------------
# Licensed to the Apache Software Foundation (ASF) under one
# or more contributor license agreements. See the NOTICE file
# distributed with this work for additional information
# regarding copyright ownership. The ASF licenses this file
# to you under the Apache License, Version 2.0 (the
# "License"); you may not use this file except in compliance
# with the License. You may obtain a copy of the License at
#
#    http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing,
# software distributed under the License is distributed on an
# "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
# KIND, either express or implied. See the License for the
# specific language governing permissions and limitations
# under the License.
# ----------------------------------------------------------------------------

# Apache Maven Wrapper (only-script, simplified) - versao shell

set -e

MVNW_DIR="$(cd "$(dirname "$0")" && pwd)"
PROPS_FILE="$MVNW_DIR/.mvn/wrapper/maven-wrapper.properties"

if [ ! -f "$PROPS_FILE" ]; then
    echo "[ERRO] Nao encontrado: $PROPS_FILE" >&2
    exit 1
fi

DIST_URL=$(grep '^distributionUrl=' "$PROPS_FILE" | cut -d '=' -f2- | tr -d '\r')

if [ -z "$DIST_URL" ]; then
    echo "[ERRO] distributionUrl nao encontrado em $PROPS_FILE" >&2
    exit 1
fi

DIST_FILE=$(basename "$DIST_URL")
DIST_NAME=$(echo "$DIST_FILE" | sed 's/-bin\.zip$//')

WRAPPER_HOME="${HOME}/.m2/wrapper/dists/${DIST_NAME}"
MVN_EXEC="${WRAPPER_HOME}/${DIST_NAME}/bin/mvn"

if [ ! -x "$MVN_EXEC" ]; then
    echo "Baixando Apache Maven a partir de $DIST_URL ..."
    mkdir -p "$WRAPPER_HOME"

    if command -v curl >/dev/null 2>&1; then
        curl -fsSL "$DIST_URL" -o "$WRAPPER_HOME/$DIST_FILE"
    elif command -v wget >/dev/null 2>&1; then
        wget -q "$DIST_URL" -O "$WRAPPER_HOME/$DIST_FILE"
    else
        echo "[ERRO] curl ou wget necessarios" >&2
        exit 1
    fi

    echo "Extraindo Maven ..."
    if command -v unzip >/dev/null 2>&1; then
        unzip -q "$WRAPPER_HOME/$DIST_FILE" -d "$WRAPPER_HOME"
    else
        echo "[ERRO] unzip nao encontrado" >&2
        exit 1
    fi

    rm -f "$WRAPPER_HOME/$DIST_FILE"
    chmod +x "$MVN_EXEC"
fi

exec "$MVN_EXEC" "$@"
