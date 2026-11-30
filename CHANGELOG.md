# Changelog

## 0.1.3

- Exposes Win32 `setFilePointerEx` and `readFile` in the Kotlin bindings.
- Preserves 64-bit file positions across the native, JNI, and Node bridges.
  Win32 failures return a zero BOOL. The native test exercises a sparse file
  beyond 4 GiB, short reads, EOF, and invalid handles.
