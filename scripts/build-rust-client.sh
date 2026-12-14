#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
API_LEVEL="${ANDROID_NATIVE_API_LEVEL:-28}"
NDK_DIR="${ANDROID_NDK_HOME:-${ANDROID_NDK_ROOT:-}}"
SDK_DIR="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"

if [[ -z "$SDK_DIR" && -f "$ROOT_DIR/local.properties" ]]; then
  SDK_DIR="$(sed -n 's/^sdk.dir=//p' "$ROOT_DIR/local.properties" | head -n1)"
fi

if [[ ! -d "$NDK_DIR/toolchains/llvm/prebuilt" ]]; then
  NDK_DIR=""
fi
if [[ -z "$NDK_DIR" && -n "$SDK_DIR" ]]; then
  if [[ -d "$SDK_DIR/ndk/28.2.13676358" ]]; then
    NDK_DIR="$SDK_DIR/ndk/28.2.13676358"
  else
    NDK_DIR="$(find "$SDK_DIR/ndk" -mindepth 1 -maxdepth 1 -type d 2>/dev/null | sort -V | tail -n1 || true)"
  fi
fi
if [[ -z "$NDK_DIR" ]]; then
  echo "Android NDK not found. Install NDK 28.2.13676358 or set ANDROID_NDK_HOME." >&2
  exit 1
fi

case "$(uname -s):$(uname -m)" in
  Linux:x86_64) HOST_TAG="linux-x86_64" ;;
  Darwin:x86_64) HOST_TAG="darwin-x86_64" ;;
  Darwin:arm64) HOST_TAG="darwin-arm64" ;;
  *)
    echo "Unsupported build host: $(uname -s) $(uname -m)" >&2
    exit 1
    ;;
esac

TOOLCHAIN="$NDK_DIR/toolchains/llvm/prebuilt/$HOST_TAG/bin"
if [[ ! -d "$TOOLCHAIN" ]]; then
  echo "Android NDK toolchain not found: $TOOLCHAIN" >&2
  exit 1
fi

read -r -a TARGET_ABI_LIST <<< "${TARGET_ABIS:-arm64-v8a armeabi-v7a x86_64}"
LLVM_AR="$TOOLCHAIN/llvm-ar"

# Android 15+ devices may use 16 KB memory pages.
export RUSTFLAGS="${RUSTFLAGS:+$RUSTFLAGS }-C link-arg=-Wl,-z,max-page-size=16384"

for ABI in "${TARGET_ABI_LIST[@]}"; do
  case "$ABI" in
    arm64-v8a)
      TARGET="aarch64-linux-android"
      CLANG_PREFIX="aarch64-linux-android"
      ;;
    armeabi-v7a)
      TARGET="armv7-linux-androideabi"
      CLANG_PREFIX="armv7a-linux-androideabi"
      ;;
    x86_64)
      TARGET="x86_64-linux-android"
      CLANG_PREFIX="x86_64-linux-android"
      ;;
    *)
      echo "Unsupported Android ABI: $ABI" >&2
      exit 1
      ;;
  esac

  LINKER="$TOOLCHAIN/${CLANG_PREFIX}${API_LEVEL}-clang"
  if [[ ! -x "$LINKER" ]]; then
    echo "Android linker not found: $LINKER" >&2
    exit 1
  fi

  TARGET_KEY="${TARGET//-/_}"
  TARGET_UPPER="${TARGET_KEY^^}"
  export "CARGO_TARGET_${TARGET_UPPER}_LINKER=$LINKER"
  export "CC_${TARGET_KEY}=$LINKER"
  export "AR_${TARGET_KEY}=$LLVM_AR"

  echo "Building Rust client for $ABI ($TARGET)"
  rustup target add "$TARGET"
  cargo build --manifest-path "$ROOT_DIR/Cargo.toml" --release --target "$TARGET" --bin skrepa

  OUTPUT="$ROOT_DIR/target/$TARGET/release/skrepa"
  DEST_DIR="$ROOT_DIR/app/src/main/jniLibs/$ABI"
  if [[ ! -f "$OUTPUT" ]]; then
    echo "Rust client binary not found: $OUTPUT" >&2
    exit 1
  fi
  mkdir -p "$DEST_DIR"
  cp "$OUTPUT" "$DEST_DIR/libclient.so"
  chmod 755 "$DEST_DIR/libclient.so"
  echo "Packaged $DEST_DIR/libclient.so"
done
