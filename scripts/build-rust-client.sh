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
BUILD_JOBS_PER_ABI="${BUILD_JOBS_PER_ABI:-2}"
LOG_DIR="$ROOT_DIR/target/android-build-logs"
mkdir -p "$LOG_DIR"

# Install targets before starting parallel Cargo processes to avoid rustup lock contention.
declare -A ABI_TARGETS=(
  [arm64-v8a]="aarch64-linux-android"
  [armeabi-v7a]="armv7-linux-androideabi"
  [x86_64]="x86_64-linux-android"
)
declare -A ABI_CLANG_PREFIXES=(
  [arm64-v8a]="aarch64-linux-android"
  [armeabi-v7a]="armv7a-linux-androideabi"
  [x86_64]="x86_64-linux-android"
)

for ABI in "${TARGET_ABI_LIST[@]}"; do
  TARGET="${ABI_TARGETS[$ABI]:-}"
  if [[ -z "$TARGET" ]]; then
    echo "Unsupported Android ABI: $ABI" >&2
    exit 1
  fi
  rustup target add "$TARGET"
done

build_abi() (
  ABI="$1"
  TARGET="${ABI_TARGETS[$ABI]}"
  CLANG_PREFIX="${ABI_CLANG_PREFIXES[$ABI]}"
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
  export RUSTFLAGS="${RUSTFLAGS:+$RUSTFLAGS }-C link-arg=-Wl,-z,max-page-size=16384"

  BUILD_DIR="$ROOT_DIR/target/android/$ABI"
  LOG_FILE="$LOG_DIR/$ABI.log"
  echo "Building Rust client for $ABI ($TARGET) with $BUILD_JOBS_PER_ABI Cargo jobs"
  cargo build --manifest-path "$ROOT_DIR/Cargo.toml" --target-dir "$BUILD_DIR" --jobs "$BUILD_JOBS_PER_ABI" --release --target "$TARGET" --bin skrepa >"$LOG_FILE" 2>&1 || {
    cat "$LOG_FILE" >&2
    return 1
  }

  OUTPUT="$BUILD_DIR/$TARGET/release/skrepa"
  DEST_DIR="$ROOT_DIR/app/src/main/jniLibs/$ABI"
  if [[ ! -f "$OUTPUT" ]]; then
    echo "Rust client binary not found: $OUTPUT" >&2
    return 1
  fi
  mkdir -p "$DEST_DIR"
  cp "$OUTPUT" "$DEST_DIR/libclient.so"
  chmod 755 "$DEST_DIR/libclient.so"
  echo "Packaged $DEST_DIR/libclient.so"
)

PIDS=()
for ABI in "${TARGET_ABI_LIST[@]}"; do
  build_abi "$ABI" &
  PIDS+=("$!")
done

BUILD_FAILED=0
for INDEX in "${!PIDS[@]}"; do
  if ! wait "${PIDS[$INDEX]}"; then
    BUILD_FAILED=1
  fi
done

if [[ "$BUILD_FAILED" -ne 0 ]]; then
  echo "At least one Android ABI build failed." >&2
  exit 1
fi

echo "All Android Rust client ABIs built and packaged successfully."
