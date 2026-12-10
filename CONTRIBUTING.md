# Contributing

## Build and test

Requires JDK 17 or newer.

```
./mvnw -B clean verify
```

Unit tests run in `test`, integration tests (`*IT`) in `verify`. To work on one module:
`./mvnw -q -pl checker -am test`.

## Adding a probe

A probe observes one JDK behavior that may differ between releases.

1. Create a class in `probes/src/main/java/dev/jdkcompat/probes/` implementing `Probe`:
   `id()`, `title()`, `category()`, `sinceJdk()`, `explanation()` and `run()`.
2. `run()` returns an ordered `LinkedHashMap<String, String>` of deterministic observations only
   (no timestamps, paths, PIDs or random values).
3. Register it in `ProbeRegistry`.
4. Add a test that checks it returns a non-empty map and does not throw.
5. The `probes` module compiles with `--release 11`, so use only Java 11 APIs directly. Use
   reflection for newer APIs and report `<absent>` when missing.

Do not assert specific cross-version differences in committed tests; they depend on the JDKs
installed.

## Working on the API change checker
The module `apidiff` (package `dev.jdkcompat.apidiff`) has no dependency on the other modules.
`./mvnw -q -pl apidiff -am verify` builds and tests it; `scripts/real-library-demo.sh` runs it on
public Gson jars (needs network). `RealLibraryIT` does the same inside the build and only runs with
`-Dapidiff.realLibs=true`.

### Adding or changing a rule
1. Add a `Change.Kind` with its group and severity, if the rule needs a new kind.
2. Emit it from `ApiDiffer` (`diffClass`, `diffFields` or `diffMethods`).
3. If an application can be affected by it, handle the kind in `UsageScanner`.
4. Add a test in `ApiDifferTest` (and `UsageScannerTest` for usage). Tests build small libraries
   with `SyntheticJars` from source strings, so no binary fixtures are committed.
5. Document the rule in the README rule table.

## Style

Keep changes small, add tests for new behavior, use Conventional Commit messages
(`feat:`, `fix:`, `docs:`, `chore:`). Public dependencies only. The dashboard must keep binding to
loopback by default.
