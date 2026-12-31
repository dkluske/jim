# Coding agent conventions

## Styling

- For styling components, text, and shapes, always use the generalized tokens exposed by `MaterialTheme` and
  `MaterialTheme.current`.
- Do not add styling literals directly in views when an appropriate theme token exists. This includes colors, spacing,
  sizes, typography, and shapes.
- If a needed styling token is missing, ask the user for approval before adding it to the theme. Do not introduce a
  local or one-off substitute while waiting for approval.

## Actions

- Use `IconButton` with an icon for icon-only actions. Do not use text characters or glyphs as substitutes for icons.

## Localization

- Put all user-facing UI text in the Lyricist `Strings` model and provide translations for every supported language.
- Read localized text from `LocalStrings.current` in composables. Do not hard-code user-facing strings in views.

## Verification

- Verify code changes by compiling the project before reporting the work as complete.
- For shared UI changes, run `./gradlew :sharedUI:compileKotlinJvm` (or `gradlew.bat :sharedUI:compileKotlinJvm` on
  Windows).
- If a change affects another module or target, compile the relevant module or target as well. Report any compile
  failures and existing warnings accurately.
