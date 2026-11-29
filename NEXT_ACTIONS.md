# Immediate Actions - High-Value Files

Based on AST analysis, here are the concrete next steps.

## Summary

- **Files Present:** 1/249 (0.4%)
- **Function parity:** 2/8927 matched (target 4) — 0.0%
- **Class/type parity:** 0/22094 matched — 0.0%
- **Combined symbol parity:** 2/31021 matched (target 4) — 0.0%
- **Average inline-code cosine:** 0.33 (function body across 1 matched files)
- **Average documentation cosine:** 1.00 (doc text across 1 matched files)
- **Cheat-zeroed Files:** 0
- **Critical Issues:** 1 files with <0.60 function similarity
- **Needs Review:** 0 files with 0.60-0.84 function similarity
- **Excellent:** 0 files with >=0.85 function similarity

## Priority 1: Fix Incomplete High-Dependency Files

No incomplete high-dependency files detected.

## Priority 2: Port Missing High-Value Files

Critical missing files (>10 dependencies):

No missing high-value files detected.

## Detailed Work Items

Every matched file is listed below with function and type symbol parity.

### 1. core.literals

- **Target:** `core.Literals`
- **Similarity:** 0.33
- **Dependents:** 0
- **Priority Score:** 206.7
- **Functions:** 2/2 matched (target 4)
- **Missing functions:** _none_
- **Types:** 0/0 matched
- **Missing types:** _none_

## Success Criteria

For each file to be considered "complete":
- **Similarity ≥ 0.85** (Excellent threshold)
- All public APIs ported
- All tests ported
- Documentation ported
- port-lint header present

## Reexport / Wiring Modules

These files match `reexport_modules` patterns in `.ast_distance_config.json`. They are filtered out of
normal priority and missing-file ladders because they are wiring
modules, not direct logic ports. Consult them for call-site routing;
do not treat them as the next implementation target by default.

### Missing

| Source | Expected target | Deps | Source path | Expected path |
|--------|-----------------|------|-------------|---------------|
| `Wdk.mod` | `windows.wdk.Mod` | 0 | `Windows/Wdk/mod.rs` | `windows/wdk/Mod.kt` |
| `Win32.mod` | `windows.win32.Mod` | 0 | `Windows/Win32/mod.rs` | `windows/win32/Mod.kt` |
| `Windows.mod` | `windows.Mod` | 0 | `Windows/mod.rs` | `windows/Mod.kt` |
| `core.mod` | `core.Mod` | 0 | `core/mod.rs` | `core/Mod.kt` |
| `lib` | `Lib` | 0 | `lib.rs` | `Lib.kt` |

